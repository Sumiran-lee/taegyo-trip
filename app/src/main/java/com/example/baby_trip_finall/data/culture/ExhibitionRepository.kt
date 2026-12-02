package com.example.baby_trip_finall.data.culture

import com.example.baby_trip_finall.BuildConfig
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query
import java.time.LocalDate

/** 한국문화정보원(KCISA) "전시정보(통합)" — 국립박물관 포함 23개 기관의 전시 소식을 모아준다 */
data class Exhibition(
    val id: String,
    val title: String,
    val institution: String,
    val venue: String?,
    val periodText: String?,
    val periodStart: LocalDate?,
    val periodEnd: LocalDate?,
    /** DESCRIPTION 필드 */
    val description: String?,
    val imageUrl: String?,
    val detailUrl: String?
) {
    /** null=기간을 못 읽어서 모름(지어내지 않는다), true/false=오늘이 그 기간 안인지 */
    fun isOngoing(today: LocalDate = LocalDate.now()): Boolean? {
        val start = periodStart ?: return null
        val end = periodEnd ?: return null
        return !today.isBefore(start) && !today.isAfter(end)
    }
}

private interface ExhibitionApiService {
    @GET("https://api.kcisa.kr/openapi/API_CCA_145/request")
    suspend fun getExhibitions(
        @Query("serviceKey") serviceKey: String,
        @Query("numOfRows") numOfRows: Int,
        @Query("pageNo") pageNo: Int
    ): ResponseBody
}

private object ExhibitionApiClient {
    val service: ExhibitionApiService by lazy {
        val logging = okhttp3.logging.HttpLoggingInterceptor().apply {
            level = okhttp3.logging.HttpLoggingInterceptor.Level.BASIC
        }
        val httpClient = okhttp3.OkHttpClient.Builder()
            .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
        retrofit2.Retrofit.Builder()
            .baseUrl("https://api.kcisa.kr/openapi/")
            .client(httpClient)
            .build()
            .create(ExhibitionApiService::class.java)
    }
}

private val PERIOD_REGEX = Regex("""(\d{4})-(\d{2})-(\d{2})\s*~\s*(\d{4})-(\d{2})-(\d{2})""")

private fun parsePeriod(text: String): Pair<LocalDate?, LocalDate?> {
    val m = PERIOD_REGEX.find(text) ?: return null to null
    return try {
        val g = m.groupValues
        val start = LocalDate.of(g[1].toInt(), g[2].toInt(), g[3].toInt())
        val end = LocalDate.of(g[4].toInt(), g[5].toInt(), g[6].toInt())
        start to end
    } catch (e: Exception) {
        null to null
    }
}

/** <style>...</style>/<script>...</script> 통째로 먼저 잘라낸다 */
private val STYLE_OR_SCRIPT_BLOCK_REGEX =
    Regex("""<(style|script)\b[^>]*>.*?</\1>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))

private fun cleanHtml(raw: String): String =
    androidx.core.text.HtmlCompat.fromHtml(
        raw.replace(STYLE_OR_SCRIPT_BLOCK_REGEX, ""),
        androidx.core.text.HtmlCompat.FROM_HTML_MODE_LEGACY
    )
        .toString()
        .trim()

/** API_CCA_145 응답 XML을 [Exhibition] 목록으로 바꾼다 */
private fun parseExhibitionsXml(xml: String): List<Exhibition> {
    val results = mutableListOf<Exhibition>()
    val parser = android.util.Xml.newPullParser()
    parser.setInput(java.io.StringReader(xml))
    var eventType = parser.eventType
    var currentTag: String? = null
    var title = ""
    var institution = ""
    var venue = ""
    var period = ""
    var eventPeriod = ""
    var description = ""
    var image = ""
    var url = ""
    var localId = ""
    while (eventType != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
        when (eventType) {
            org.xmlpull.v1.XmlPullParser.START_TAG -> {
                currentTag = parser.name
                if (currentTag == "item") {
                    title = ""; institution = ""; venue = ""; period = ""; eventPeriod = ""; description = ""; image = ""; url = ""; localId = ""
                }
            }
            org.xmlpull.v1.XmlPullParser.TEXT -> {
                val text = parser.text.orEmpty()
                if (text.isNotBlank()) {
                    when (currentTag) {
                        "TITLE" -> title = text.trim()
                        "CNTC_INSTT_NM" -> institution = text.trim()
                        "EVENT_SITE" -> venue = text.trim()
                        "PERIOD" -> period = text.trim()
                        "EVENT_PERIOD" -> eventPeriod = text.trim()
                        "DESCRIPTION" -> description += text
                        "IMAGE_OBJECT" -> image = text.trim()
                        "URL" -> url = text.trim()
                        "LOCAL_ID" -> localId = text.trim()
                    }
                }
            }
            org.xmlpull.v1.XmlPullParser.END_TAG -> {
                if (parser.name == "item" && institution.isNotBlank() && title.isNotBlank()) {
                    var (start, end) = parsePeriod(period)
                    if (start == null || end == null) {
                        val (s2, e2) = parsePeriod(eventPeriod)
                        start = start ?: s2
                        end = end ?: e2
                    }
                    results.add(
                        Exhibition(
                            id = localId.ifBlank { title + institution },
                            title = cleanHtml(title),
                            institution = cleanHtml(institution),
                            venue = venue.ifBlank { null }?.let { cleanHtml(it) },
                            periodText = period.ifBlank { eventPeriod.ifBlank { null } },
                            periodStart = start,
                            periodEnd = end,
                            description = description.trim().ifBlank { null }?.let { cleanHtml(it) },
                            imageUrl = image.ifBlank { null },
                            detailUrl = url.ifBlank { null }
                        )
                    )
                }
                currentTag = null
            }
        }
        eventType = parser.next()
    }
    return results
}

object ExhibitionRepository {
    suspend fun getExhibitions(maxPages: Int = 3, pageSize: Int = 100): Result<List<Exhibition>> {
        // 페이지를 순서대로 하나씩 기다리면 토글 한 번 누를 때마다 그 합만큼 그대로 로딩이 걸린다
        val results = coroutineScope {
            (1..maxPages).map { page ->
                async {
                    try {
                        val body = ExhibitionApiClient.service.getExhibitions(
                            serviceKey = BuildConfig.EXHIBITION_API_KEY,
                            numOfRows = pageSize,
                            pageNo = page
                        ).use { it.string() }
                        Result.success(parseExhibitionsXml(body))
                    } catch (e: Exception) {
                        Result.failure(e)
                    }
                }
            }.map { it.await() }
        }
        if (results.all { it.isFailure }) {
            return Result.failure(results.first().exceptionOrNull()!!)
        }
        val all = mutableListOf<Exhibition>()
        for (result in results) {
            all += result.getOrNull().orEmpty()
        }
        return Result.success(all.distinctBy { "${it.title}|${it.institution}|${it.periodText}" })
    }
}
