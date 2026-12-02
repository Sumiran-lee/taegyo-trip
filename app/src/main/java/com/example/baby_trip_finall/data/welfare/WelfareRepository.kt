package com.example.baby_trip_finall.data.welfare

import android.util.Xml
import com.example.baby_trip_finall.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.util.concurrent.TimeUnit

data class WelfareListItem(
    val servId: String,
    val servNm: String,
    val servDgst: String?,
    /** 소관기관 — 지자체는 담당부서(bizChrDeptNm) */
    val agencyName: String?,
    /** 지자체 항목만 채워진다 */
    val ctpvNm: String?,
    val sggNm: String?,
    val servDtlLink: String?,
    val themes: List<String>,
    val isLocal: Boolean
)

data class WelfareDetail(
    val servId: String,
    val servNm: String,
    val agencyName: String?,
    val ctpvNm: String?,
    val sggNm: String?,
    val servDgst: String?,
    /** 지원대상 — 지자체 sprtTrgtCn / 중앙부처 tgtrDtlCn */
    val targetContent: String?,
    /** 선정기준 — 지자체만 있다 */
    val selectionCriteria: String?,
    val benefitContent: String?,
    /** 지자체는 신청방법 문장 하나, 중앙부처는 관련기관 목록(신청/조사/결정 등)이라 이름을 다르게 준다 */
    val applyMethod: String?,
    val contactEntries: List<Pair<String, String>>,
    /** 관련기관/처리절차 — 신청·조사·결정 등 단계별 기관명→안내문 */
    val relatedEntries: List<Pair<String, String>>,
    val isLocal: Boolean
)

/** 한국사회보장정보원 복지서비스 API(B554287) */
object WelfareRepository {
    private const val LOCAL_BASE = "https://apis.data.go.kr/B554287/LocalGovernmentWelfareInformations"
    private const val NATIONAL_BASE = "https://apis.data.go.kr/B554287/NationalWelfareInformationsV001"

    private const val PREGNANCY_LIFE_CODE = "007"
    private const val PAGE_SIZE = 100

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private var nationalCache: List<WelfareListItem>? = null
    private var localCache: List<WelfareListItem>? = null

    /** 중앙부처 임신·출산 지원(전국 공통, 지역 무관) */
    suspend fun getNationalPregnancyBenefits(): Result<List<WelfareListItem>> = withContext(Dispatchers.IO) {
        nationalCache?.let { return@withContext Result.success(it) }
        runCatching {
            val items = fetchAllPages(
                url = "$NATIONAL_BASE/NationalWelfarelistV001",
                listParams = mapOf("callTp" to "L", "srchKeyCode" to "", "lifeArray" to PREGNANCY_LIFE_CODE),
                isLocal = false
            )
            nationalCache = items
            items
        }
    }

    /** 지자체 임신·출산 지원 */
    suspend fun getLocalPregnancyBenefits(province: String): Result<List<WelfareListItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val all = localCache ?: fetchAllPages(
                url = "$LOCAL_BASE/LcgvWelfarelist",
                listParams = mapOf("callTp" to "D", "lifeArray" to PREGNANCY_LIFE_CODE),
                isLocal = true
            ).also { localCache = it }
            all.filter { it.ctpvNm == province }
        }
    }

    suspend fun getDetail(servId: String, isLocal: Boolean): Result<WelfareDetail> = withContext(Dispatchers.IO) {
        runCatching {
            val (url, params) = if (isLocal) {
                "$LOCAL_BASE/LcgvWelfaredetailed" to mapOf("servId" to servId)
            } else {
                "$NATIONAL_BASE/NationalWelfaredetailedV001" to mapOf("callTp" to "D", "servId" to servId)
            }
            val xml = httpGet(url, params)
            parseDetail(xml, isLocal)
        }
    }

    private suspend fun fetchAllPages(url: String, listParams: Map<String, String>, isLocal: Boolean): List<WelfareListItem> {
        val (totalCount, firstPage) = fetchListPage(url, listParams, isLocal, pageNo = 1)
        if (firstPage.isEmpty()) return emptyList()
        val totalPages = (totalCount + PAGE_SIZE - 1) / PAGE_SIZE
        if (totalPages <= 1) return firstPage
        val restPages = coroutineScope {
            (2..totalPages).map { page ->
                async(Dispatchers.IO) {
                    try {
                        fetchListPage(url, listParams, isLocal, pageNo = page).second
                    } catch (e: Exception) {
                        emptyList()
                    }
                }
            }.map { it.await() }
        }
        return firstPage + restPages.flatten()
    }

    private fun fetchListPage(url: String, listParams: Map<String, String>, isLocal: Boolean, pageNo: Int): Pair<Int, List<WelfareListItem>> {
        val params = mutableMapOf("pageNo" to pageNo.toString(), "numOfRows" to PAGE_SIZE.toString())
        params.putAll(listParams)
        val xml = httpGet(url, params)
        return parseList(xml, isLocal)
    }

    private fun httpGet(baseUrl: String, params: Map<String, String>): String {
        val urlBuilder = baseUrl.toHttpUrl().newBuilder()
        urlBuilder.addQueryParameter("serviceKey", BuildConfig.WELFARE_API_KEY)
        params.forEach { (k, v) -> urlBuilder.addQueryParameter(k, v) }
        val request = Request.Builder().url(urlBuilder.build()).get().build()
        client.newCall(request).execute().use { response ->
            return response.body?.string().orEmpty()
        }
    }

    private fun parseList(xml: String, isLocal: Boolean): Pair<Int, List<WelfareListItem>> {
        val parser: XmlPullParser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))
        var totalCount = 0
        var current: MutableMap<String, String>? = null
        var tag: String? = null
        val items = mutableListOf<WelfareListItem>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    tag = parser.name
                    if (tag == "servList") current = mutableMapOf()
                }
                XmlPullParser.TEXT -> {
                    val text = normalizeLineBreaks(parser.text)
                    val t = tag
                    if (!text.isNullOrEmpty() && t != null) {
                        val map = current
                        if (map != null) {
                            map[t] = text
                        } else if (t == "totalCount") {
                            totalCount = text.toIntOrNull() ?: 0
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "servList" && current != null) {
                        val map = current!!
                        val servId = map["servId"].orEmpty()
                        if (servId.isNotBlank()) {
                            val rawThemes = map["intrsThemaNmArray"] ?: map["intrsThemaArray"]
                            items += WelfareListItem(
                                servId = servId,
                                servNm = map["servNm"].orEmpty(),
                                servDgst = map["servDgst"],
                                agencyName = if (isLocal) map["bizChrDeptNm"] else (map["jurOrgNm"] ?: map["jurMnofNm"]),
                                ctpvNm = map["ctpvNm"],
                                sggNm = map["sggNm"],
                                servDtlLink = map["servDtlLink"],
                                themes = rawThemes?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList(),
                                isLocal = isLocal
                            )
                        }
                        current = null
                    }
                    tag = null
                }
            }
            event = parser.next()
        }
        return totalCount to items
    }

    private val REPEATED_CONTAINER_TAGS = setOf("inqplCtadrList", "applmetList")

    private fun normalizeLineBreaks(text: String?): String? =
        text?.replace("\r\n", "\n")?.replace('\r', '\n')?.trim()?.takeIf { it.isNotEmpty() }

    private fun parseDetail(xml: String, isLocal: Boolean): WelfareDetail {
        val parser: XmlPullParser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))
        val flat = mutableMapOf<String, String>()
        val contactEntries = mutableListOf<Pair<String, String>>()
        val relatedEntries = mutableListOf<Pair<String, String>>()
        var repeatedEntry: MutableMap<String, String>? = null
        var repeatedTag: String? = null
        var tag: String? = null
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    tag = parser.name
                    if (tag in REPEATED_CONTAINER_TAGS) {
                        repeatedEntry = mutableMapOf()
                        repeatedTag = tag
                    }
                }
                XmlPullParser.TEXT -> {
                    val text = normalizeLineBreaks(parser.text)
                    val t = tag
                    if (!text.isNullOrEmpty() && t != null) {
                        val entry = repeatedEntry
                        if (entry != null) entry[t] = text else flat[t] = text
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name in REPEATED_CONTAINER_TAGS && repeatedEntry != null) {
                        val entry = repeatedEntry!!
                        // 지자체 문의처는 기관명(wlfareInfoReldNm)+연락처(wlfareInfoReldCn)
                        val name = entry["wlfareInfoReldNm"] ?: entry["servSeDetailNm"]
                        val value = entry["wlfareInfoReldCn"] ?: entry["servSeDetailLink"]
                        if (!name.isNullOrBlank()) {
                            val pair = name to value.orEmpty()
                            if (repeatedTag == "inqplCtadrList") contactEntries += pair else relatedEntries += pair
                        }
                        repeatedEntry = null
                        repeatedTag = null
                    }
                    tag = null
                }
            }
            event = parser.next()
        }
        return WelfareDetail(
            servId = flat["servId"].orEmpty(),
            servNm = flat["servNm"].orEmpty(),
            agencyName = if (isLocal) flat["bizChrDeptNm"] else flat["jurMnofNm"],
            ctpvNm = flat["ctpvNm"]?.takeIf { it != "-" },
            sggNm = flat["sggNm"]?.takeIf { it != "-" },
            servDgst = flat["servDgst"] ?: flat["wlfareInfoOutlCn"],
            targetContent = flat["sprtTrgtCn"] ?: flat["tgtrDtlCn"],
            selectionCriteria = flat["slctCritCn"],
            benefitContent = flat["alwServCn"],
            applyMethod = flat["aplyMtdCn"],
            contactEntries = contactEntries,
            relatedEntries = relatedEntries,
            isLocal = isLocal
        )
    }
}
