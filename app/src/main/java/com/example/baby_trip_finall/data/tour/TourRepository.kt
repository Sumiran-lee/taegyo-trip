package com.example.baby_trip_finall.data.tour

import com.example.baby_trip_finall.BuildConfig
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** TourAPI는 이용시간/휴무일/주차/소개 같은 텍스트 필드에 진짜 HTML 태그를 그대로 섞어서 내려준다 */
private fun String.cleanApiText(): String =
    replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
        .replace(Regex("<[^>]+>"), "")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace(Regex("&#39;|&apos;"), "'")
        .replace(Regex("[ \\t]*\\n[ \\t]*"), "\n")
        .replace(Regex("\\n{2,}"), "\n")
        .trim()

enum class AccessibilityFilter(val label: String, val field: (BarrierFreeItem) -> String) {
    GENTLE_ROUTE("완만한 접근로", BarrierFreeItem::route),
    RESTROOM("화장실 있음", BarrierFreeItem::restroom),
    PARKING("주차장 있음", BarrierFreeItem::parking),
    ELEVATOR("엘리베이터 있음", BarrierFreeItem::elevator),
    STROLLER("유모차 이동 가능", BarrierFreeItem::stroller),
    LACTATION_ROOM("수유실 있음", BarrierFreeItem::lactationroom)
}

/** 화면에 보여줄 수 있게 다듬은 장소 모델 */
data class TourPlace(
    val id: String,
    val contentTypeId: String,
    val title: String,
    val address: String,
    val imageUrl: String?,
    val tel: String?,
    val latitude: Double?,
    val longitude: Double?,
    /** 관광명소는 "산지"/"바다"/"도심", 숙소는 "호텔"/"모텔"/"펜션" 등 */
    val subCategory: String? = null,
    /** TourAPI가 항목마다 같이 내려주는 표준 지역코드(시/도) */
    val areaCode: String? = null,
    val sigunguCode: String? = null
)

data class TourPlaceDetail(
    val id: String,
    val contentTypeId: String,
    val title: String,
    val address: String,
    val imageUrl: String?,
    val tel: String?,
    val overview: String?,
    /** 이용시간/영업시간/체크인·체크아웃 시간을 통합한 표시용 문구 */
    val useTime: String?,
    /** 휴무일 */
    val restDate: String?,
    /** 주차 가능 여부 */
    val parking: String?,
    /** 유모차 대여 가능 여부 (관광지에만 있음) */
    val babyCarriageAllowed: String?,
    /** 아이 동반 편의시설(놀이방 등) 보유 여부 (음식점에만 있음) */
    val hasKidsFacility: Boolean?,
    /** 무장애여행 정보 — (표시용 라벨, 값) 쌍. 조사되지 않은 곳은 비어있다 */
    val accessibilityBadges: List<Pair<String, String>>,
    val latitude: Double?,
    val longitude: Double?
)

/** 홈 화면 카테고리 탭 ↔ TourAPI contentTypeId 매핑 */
enum class TourCategory(val contentTypeId: Int, val label: String) {
    ATTRACTION(12, "관광명소"), // 관광지
    FOOD(39, "음식점"),        // 음식점(카페 제외)
    CAFE(39, "카페"),          // 음식점 중 cat3="A05020900"(카페/전통찻집)만
    STAY(32, "숙박"),          // 숙박
    ACTIVITY(28, "레포츠"),    // 홈 "내 주변 맞춤 힐링 & 나들이"의 "이런 활동" 필터 전용(요가원·체험 등)
    WELLNESS(12, "웰니스"),    // 웰니스관광(요가원·스파·명상센터 등) — WellnessTursmService 전용
    CULTURE(14, "문화시설"),   // 공연장/영화관·박물관/미술관/전시관·도서관(+관광지의 아쿠아리움/천문대)
    SHOPPING(38, "쇼핑")       // 백화점/쇼핑몰·아웃렛/면세점/전문매장·상가(대형마트·시장은 "마트" 탭 몫)
}

/** TourAPI에서 음식점(39) 중 카페/전통찻집을 가리키는 세부 분류 코드 */
private const val CAFE_CAT3 = "A05020900"

/** 관광지(12)를 "테마"로 필터링하기 위한 분류 — TourAPI 실제 대/중분류를 그대로 쓴다 */
private val ATTRACTION_SEA_CAT3 = setOf(
    "A01011100", // 해안절경
    "A01011200", // 해수욕장
    "A01011300", // 섬
    "A01011400", // 항구/포구
    "A01011600"  // 등대
)

private val ATTRACTION_CAT2_LABELS = mapOf(
    "A0201" to "역사/문화유적",
    "A0202" to "휴양/공원",
    "A0203" to "체험",
    "A0204" to "산업관광",
    "A0205" to "건축/조형물"
)

/** 필터 버튼에 순서대로 보여줄 관광지 테마 전체 목록 */
val ATTRACTION_THEME_OPTIONS = listOf("산/계곡", "바다/해안", "역사/문화유적", "휴양/공원", "체험", "산업관광", "건축/조형물", "기타")

internal fun resolveAttractionTheme(cat1: String, cat3: String): String? {
    if (cat3.isBlank()) return null
    val cat2 = cat3.take(5)
    if (cat1 == "A01" && cat2 == "A0101") {
        return if (cat3 in ATTRACTION_SEA_CAT3) "바다/해안" else "산/계곡"
    }
    return ATTRACTION_CAT2_LABELS[cat2] ?: "기타"
}

private val STAY_CAT3_LABELS = mapOf(
    "B02010100" to "호텔",
    "B02010500" to "콘도",
    "B02010600" to "유스호스텔",
    "B02010700" to "펜션",
    "B02010900" to "모텔",
    "B02011000" to "민박",
    "B02011100" to "게스트하우스",
    "B02011200" to "홈스테이",
    "B02011300" to "레지던스",
    "B02011600" to "한옥"
)

/** 필터 버튼에 순서대로 보여줄 숙소 유형 전체 목록 */
val STAY_TYPE_OPTIONS = STAY_CAT3_LABELS.values.toList()

private val FOOD_CAT3_LABELS = mapOf(
    "A05020100" to "한식",
    "A05020400" to "중식",
    "A05020300" to "일식",
    "A05020200" to "양식",
    CAFE_CAT3 to "카페"
)

/** "음식점 유형" 필터 버튼에 순서대로 보여줄 목록 — 카페는 별도 토글이라 여기 안 들어간다 */
val FOOD_TYPE_OPTIONS = listOf("한식", "중식", "일식", "양식")

private val CULTURE_LCLS2_LABELS = mapOf(
    "VE06" to "공연장/영화관",
    "VE07" to "박물관/미술관/과학관/전시관"
)
private const val CULTURE_LCLS2_LIBRARY = "VE09"
private const val CULTURE_LIBRARY_LCLS3 = "VE090300"
/** 관광지(12)의 아쿠아리움/천문대(신분류체계 소분류) */
private val CULTURE_AQUARIUM_OBSERVATORY_LCLS3 = setOf("VE020400", "VE020500")

private fun resolveCultureTheme(lclsSystm2: String, lclsSystm3: String): String =
    if (lclsSystm2 == CULTURE_LCLS2_LIBRARY) {
        if (lclsSystm3 == CULTURE_LIBRARY_LCLS3) "도서관" else "기타"
    } else {
        CULTURE_LCLS2_LABELS[lclsSystm2] ?: "기타"
    }

/** 필터 버튼에 순서대로 보여줄 문화시설 테마 전체 목록 */
val CULTURE_THEME_OPTIONS = listOf("공연장/영화관", "박물관/미술관/과학관/전시관", "도서관", "아쿠아리움/천문대", "기타")

private val SHOPPING_LCLS2_LABELS = mapOf(
    "SH01" to "백화점",
    "SH02" to "쇼핑몰/아웃렛",
    "SH04" to "면세점",
    "SH05" to "전문매장/상가"
)

/** 대형마트(SH03)·시장(SH06) */
internal val SHOPPING_MART_TAB_LCLS2 = setOf("SH03", "SH06")

/** 필터 버튼에 순서대로 보여줄 쇼핑 테마 전체 목록 */
val SHOPPING_THEME_OPTIONS = SHOPPING_LCLS2_LABELS.values.toList() + "기타"

private fun resolveSubCategory(contentTypeId: String, cat1: String, cat3: String, lclsSystm2: String = "", lclsSystm3: String = ""): String? = when (contentTypeId) {
    TourCategory.ATTRACTION.contentTypeId.toString() -> resolveAttractionTheme(cat1, cat3)
    TourCategory.STAY.contentTypeId.toString() -> STAY_CAT3_LABELS[cat3]
    TourCategory.FOOD.contentTypeId.toString() -> FOOD_CAT3_LABELS[cat3]
    TourCategory.CULTURE.contentTypeId.toString() -> resolveCultureTheme(lclsSystm2, lclsSystm3)
    TourCategory.SHOPPING.contentTypeId.toString() -> SHOPPING_LCLS2_LABELS[lclsSystm2] ?: "기타"
    else -> null
}

fun placeholderEmojiFor(contentTypeId: String): String = when (contentTypeId) {
    TourCategory.ATTRACTION.contentTypeId.toString() -> "🧳"
    TourCategory.STAY.contentTypeId.toString() -> "🛏️"
    TourCategory.FOOD.contentTypeId.toString() -> "🍽️" // 음식점/카페 공용(둘 다 contentTypeId 39)
    TourCategory.CULTURE.contentTypeId.toString() -> "🎭"
    TourCategory.SHOPPING.contentTypeId.toString() -> "🛍️"
    else -> "📍"
}

private fun String.toHttpsImageUrl(): String =
    if (startsWith("http://")) "https://" + removePrefix("http://") else this

object TourRepository {
    suspend fun getPlaces(regionText: String, category: TourCategory): Result<List<TourPlace>> {
        return try {
            val (areaCode, sigunguCode) = TourAreaCodeRepository.resolve(regionText)
                ?: return Result.failure(IllegalStateException("지역 정보를 찾을 수 없어요: $regionText"))

            val response = TourApiClient.service.getAreaBasedList(
                serviceKey = BuildConfig.TOUR_API_KEY,
                areaCode = areaCode,
                sigunguCode = sigunguCode,
                contentTypeId = category.contentTypeId,
                arrange = "Q",
                numOfRows = 100,
                pageNo = 1,
                mobileOs = "AND",
                mobileApp = "BabyTrip",
                type = "json"
            )

            val places = extractItems<TourItem>(response)
                .filter { it.title.isNotBlank() }
                .filter { item ->
                    // 음식점(39)은 카페/전통찻집(cat3=A05020900)과 일반 음식점이 섞여서 오니 탭에 맞게 걸러낸다
                    when (category) {
                        TourCategory.FOOD -> item.cat3 != CAFE_CAT3
                        TourCategory.CAFE -> item.cat3 == CAFE_CAT3
                        TourCategory.SHOPPING -> item.lclsSystm2 !in SHOPPING_MART_TAB_LCLS2
                        else -> true
                    }
                }
                .map { it.toTourPlace() }
                .dedupedById()

            val extra = if (category == TourCategory.CULTURE) fetchAquariumsAndObservatories(regionText = regionText) else emptyList()
            val filtered = if (category == TourCategory.CULTURE) (places + extra).filterNot { it.title.contains("카페") } else places + extra
            Result.success(filtered.dedupedById())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 좌표 기준으로 가까운 순(locationBasedList2, arrange=E)으로 장소를 받아온다 */
    suspend fun getPlacesNear(
        lat: Double,
        lon: Double,
        category: TourCategory,
        radiusMeters: Int = 5000,
        cat1: String? = null,
        cat2: String? = null,
        cat3: String? = null,
        lclsSystm2: String? = null
    ): Result<List<TourPlace>> {
        return try {
            val response = TourApiClient.service.getLocationBasedList(
                serviceKey = BuildConfig.TOUR_API_KEY,
                mapX = lon,
                mapY = lat,
                radius = radiusMeters,
                contentTypeId = category.contentTypeId,
                cat1 = cat1,
                cat2 = cat2,
                cat3 = cat3,
                lclsSystm2 = lclsSystm2,
                arrange = "E",
                numOfRows = 100,
                pageNo = 1,
                mobileOs = "AND",
                mobileApp = "BabyTrip",
                type = "json"
            )
            val places = extractItems<TourItem>(response)
                .filter { it.title.isNotBlank() }
                .filter { item ->
                    when (category) {
                        TourCategory.FOOD -> item.cat3 != CAFE_CAT3
                        TourCategory.CAFE -> item.cat3 == CAFE_CAT3
                        TourCategory.SHOPPING -> lclsSystm2 != null || item.lclsSystm2 !in SHOPPING_MART_TAB_LCLS2
                        else -> true
                    }
                }
                .map { it.toTourPlace() }
                .dedupedById()
            val extra = if (category == TourCategory.CULTURE) fetchAquariumsAndObservatories(lat = lat, lon = lon, radiusMeters = radiusMeters) else emptyList()
            val filtered = if (category == TourCategory.CULTURE) (places + extra).filterNot { it.title.contains("카페") } else places + extra
            Result.success(filtered.dedupedById())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun fetchAquariumsAndObservatories(
        lat: Double? = null,
        lon: Double? = null,
        radiusMeters: Int? = null,
        regionText: String? = null
    ): List<TourPlace> {
        return try {
            val response = if (lat != null && lon != null && radiusMeters != null) {
                TourApiClient.service.getLocationBasedList(
                    serviceKey = BuildConfig.TOUR_API_KEY,
                    mapX = lon,
                    mapY = lat,
                    radius = radiusMeters,
                    contentTypeId = TourCategory.ATTRACTION.contentTypeId,
                    lclsSystm2 = "VE02",
                    arrange = "E",
                    numOfRows = 100,
                    pageNo = 1,
                    mobileOs = "AND",
                    mobileApp = "BabyTrip",
                    type = "json"
                )
            } else if (!regionText.isNullOrBlank()) {
                val (areaCode, sigunguCode) = TourAreaCodeRepository.resolve(regionText) ?: return emptyList()
                TourApiClient.service.getAreaBasedList(
                    serviceKey = BuildConfig.TOUR_API_KEY,
                    areaCode = areaCode,
                    sigunguCode = sigunguCode,
                    contentTypeId = TourCategory.ATTRACTION.contentTypeId,
                    lclsSystm2 = "VE02",
                    arrange = "Q",
                    numOfRows = 100,
                    pageNo = 1,
                    mobileOs = "AND",
                    mobileApp = "BabyTrip",
                    type = "json"
                )
            } else {
                return emptyList()
            }
            extractItems<TourItem>(response)
                .filter { it.title.isNotBlank() && it.lclsSystm3 in CULTURE_AQUARIUM_OBSERVATORY_LCLS3 }
                .map { it.toTourPlace().copy(subCategory = "아쿠아리움/천문대") }
                .dedupedById()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /** 관광지(12)를 신분류체계(lclsSystm1/2/3)로 정밀하게 걸러 가져온다 */
    suspend fun getAttractionsByLclsSystem(
        lat: Double? = null,
        lon: Double? = null,
        radiusMeters: Int? = null,
        regionText: String? = null,
        areaCode: String? = null,
        sigunguCode: String? = null,
        lclsSystm1: String? = null,
        lclsSystm2: String? = null,
        lclsSystm3: String? = null,
        excludeLclsSystm3: Set<String> = emptySet(),
        // 좌표도 지역코드도 없을 때 emptyList() 대신 전국 조회를 허용한다
        allowNationwide: Boolean = false
    ): List<TourPlace> {
        return try {
            val response = if (lat != null && lon != null && radiusMeters != null) {
                TourApiClient.service.getLocationBasedList(
                    serviceKey = BuildConfig.TOUR_API_KEY,
                    mapX = lon,
                    mapY = lat,
                    radius = radiusMeters,
                    contentTypeId = TourCategory.ATTRACTION.contentTypeId,
                    lclsSystm1 = lclsSystm1,
                    lclsSystm2 = lclsSystm2,
                    lclsSystm3 = lclsSystm3,
                    arrange = "E",
                    numOfRows = 100,
                    pageNo = 1,
                    mobileOs = "AND",
                    mobileApp = "BabyTrip",
                    type = "json"
                )
            } else if (areaCode != null) {
                TourApiClient.service.getAreaBasedList(
                    serviceKey = BuildConfig.TOUR_API_KEY,
                    areaCode = areaCode,
                    sigunguCode = sigunguCode,
                    contentTypeId = TourCategory.ATTRACTION.contentTypeId,
                    lclsSystm1 = lclsSystm1,
                    lclsSystm2 = lclsSystm2,
                    lclsSystm3 = lclsSystm3,
                    arrange = "Q",
                    numOfRows = 100,
                    pageNo = 1,
                    mobileOs = "AND",
                    mobileApp = "BabyTrip",
                    type = "json"
                )
            } else if (!regionText.isNullOrBlank()) {
                val (resolvedAreaCode, resolvedSigunguCode) = TourAreaCodeRepository.resolve(regionText) ?: return emptyList()
                TourApiClient.service.getAreaBasedList(
                    serviceKey = BuildConfig.TOUR_API_KEY,
                    areaCode = resolvedAreaCode,
                    sigunguCode = resolvedSigunguCode,
                    contentTypeId = TourCategory.ATTRACTION.contentTypeId,
                    lclsSystm1 = lclsSystm1,
                    lclsSystm2 = lclsSystm2,
                    lclsSystm3 = lclsSystm3,
                    arrange = "Q",
                    numOfRows = 100,
                    pageNo = 1,
                    mobileOs = "AND",
                    mobileApp = "BabyTrip",
                    type = "json"
                )
            } else if (allowNationwide) {
                TourApiClient.service.getAreaBasedList(
                    serviceKey = BuildConfig.TOUR_API_KEY,
                    areaCode = null,
                    sigunguCode = null,
                    contentTypeId = TourCategory.ATTRACTION.contentTypeId,
                    lclsSystm1 = lclsSystm1,
                    lclsSystm2 = lclsSystm2,
                    lclsSystm3 = lclsSystm3,
                    arrange = "Q",
                    numOfRows = 200,
                    pageNo = 1,
                    mobileOs = "AND",
                    mobileApp = "BabyTrip",
                    type = "json"
                )
            } else {
                return emptyList()
            }
            extractItems<TourItem>(response)
                .filter { it.title.isNotBlank() && it.lclsSystm3 !in excludeLclsSystm3 }
                .map { it.toTourPlace() }
                .dedupedById()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /** 표준 지역코드(areaCode/sigunguCode)로 바로 지역기반 조회를 한다 */
    suspend fun getPlacesByAreaCode(areaCode: String, sigunguCode: String?, category: TourCategory): Result<List<TourPlace>> {
        return try {
            val response = TourApiClient.service.getAreaBasedList(
                serviceKey = BuildConfig.TOUR_API_KEY,
                areaCode = areaCode,
                sigunguCode = sigunguCode,
                contentTypeId = category.contentTypeId,
                arrange = "Q",
                numOfRows = 100,
                pageNo = 1,
                mobileOs = "AND",
                mobileApp = "BabyTrip",
                type = "json"
            )
            val places = extractItems<TourItem>(response)
                .filter { it.title.isNotBlank() }
                .filter { item ->
                    when (category) {
                        TourCategory.FOOD -> item.cat3 != CAFE_CAT3
                        TourCategory.CAFE -> item.cat3 == CAFE_CAT3
                        TourCategory.SHOPPING -> item.lclsSystm2 !in SHOPPING_MART_TAB_LCLS2
                        else -> true
                    }
                }
                .map { it.toTourPlace() }
                .dedupedById()
            Result.success(places)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 키워드로 검색한다 */
    suspend fun searchByKeyword(keyword: String, regionText: String): Result<List<TourPlace>> {
        return try {
            val (areaCode, sigunguCode) = TourAreaCodeRepository.resolve(regionText)
                ?: return Result.failure(IllegalStateException("지역 정보를 찾을 수 없어요: $regionText"))

            val response = TourApiClient.service.searchKeyword(
                serviceKey = BuildConfig.TOUR_API_KEY,
                keyword = keyword,
                areaCode = areaCode,
                sigunguCode = sigunguCode,
                arrange = "Q",
                numOfRows = 50,
                pageNo = 1,
                mobileOs = "AND",
                mobileApp = "BabyTrip",
                type = "json"
            )
            val places = extractRawItems(response)
                .map { it.toTourPlaceRaw() }
                .filter { it.title.isNotBlank() }
                .dedupedById()
            Result.success(places)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun List<TourPlace>.dedupedById(): List<TourPlace> =
        filter { it.id.isNotBlank() }.distinctBy { it.id }

    private fun com.google.gson.JsonObject.toTourPlaceRaw() = TourPlace(
        id = stringField("contentid"),
        contentTypeId = stringField("contenttypeid"),
        title = stringField("title"),
        address = listOf(stringField("addr1"), stringField("addr2")).filter { it.isNotBlank() }.joinToString(" "),
        imageUrl = stringField("firstimage").takeIf { it.isNotBlank() }?.toHttpsImageUrl(),
        tel = stringField("tel").takeIf { it.isNotBlank() },
        latitude = stringField("mapy").toDoubleOrNull(),
        longitude = stringField("mapx").toDoubleOrNull(),
        subCategory = resolveSubCategory(stringField("contenttypeid"), stringField("cat1"), stringField("cat3"))
    )

    /** 웰니스관광(요가원·스파·명상센터 등) */
    suspend fun getWellnessPlaces(regionText: String): Result<List<TourPlace>> {
        return try {
            val response = TourApiClient.service.getWellnessAreaBasedList(
                serviceKey = BuildConfig.TOUR_API_KEY,
                numOfRows = 200,
                pageNo = 1,
                mobileOs = "AND",
                mobileApp = "BabyTrip",
                type = "json",
                langDivCd = "K"
            )
            val all = extractRawItems(response)
                .map { it.toWellnessPlace() }
                .filter { it.title.isNotBlank() }
            val parts = regionText.trim().split(Regex("\\s+"))
            val province = parts.getOrNull(0).orEmpty()
            val city = parts.getOrNull(1).orEmpty()
            val filtered = all.filter { item ->
                province.isNotBlank() && item.address.startsWith(province) &&
                    (city.isBlank() || city == "전체" || item.address.contains(city))
            }
            Result.success(filtered.dedupedById())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun com.google.gson.JsonObject.toWellnessPlace() = TourPlace(
        id = stringField("contentid"),
        contentTypeId = stringField("contenttypeid"),
        title = stringField("title"),
        address = stringField("baseAddr"),
        imageUrl = stringField("orgImage").takeIf { it.isNotBlank() }?.toHttpsImageUrl(),
        tel = stringField("tel").takeIf { it.isNotBlank() },
        latitude = stringField("mapY").toDoubleOrNull(),
        longitude = stringField("mapX").toDoubleOrNull()
    )

    /** 상세화면 갤러리용 — 대표사진 말고 그 장소의 다른 사진들을 더 가져온다 */
    suspend fun getPlaceImages(contentId: String): Result<List<String>> {
        return try {
            val response = TourApiClient.service.getDetailImages(
                serviceKey = BuildConfig.TOUR_API_KEY,
                contentId = contentId,
                imageYN = "Y",
                numOfRows = 20,
                pageNo = 1,
                mobileOs = "AND",
                mobileApp = "BabyTrip",
                type = "json"
            )
            val urls = extractItems<DetailImageItem>(response)
                .mapNotNull { it.originimgurl.takeIf { url -> url.isNotBlank() }?.toHttpsImageUrl() }
            Result.success(urls)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPlaceDetail(contentId: String, contentTypeId: String): Result<TourPlaceDetail> {
        return try {
            // detailCommon2와 detailIntro2를 따로따로 병렬로 부른다
            coroutineScope {
                val commonDeferred = async {
                    runCatching {
                        val response = TourApiClient.service.getDetailCommon(
                            serviceKey = BuildConfig.TOUR_API_KEY,
                            contentId = contentId,
                            mobileOs = "AND",
                            mobileApp = "BabyTrip",
                            type = "json"
                        )
                        extractItems<DetailCommonItem>(response).firstOrNull()
                    }.getOrNull()
                }
                val introDeferred = async {
                    runCatching {
                        val response = TourApiClient.service.getDetailIntro(
                            serviceKey = BuildConfig.TOUR_API_KEY,
                            contentId = contentId,
                            contentTypeId = contentTypeId,
                            mobileOs = "AND",
                            mobileApp = "BabyTrip",
                            type = "json"
                        )
                        extractRawItems(response).firstOrNull()
                    }.getOrNull()
                }
                val common = commonDeferred.await()
                val introJson = introDeferred.await()

                if (common == null && introJson == null) {
                    return@coroutineScope Result.failure(IllegalStateException("상세 정보를 찾을 수 없어요"))
                }

                fun introField(vararg keys: String): String? = introJson?.let { json ->
                    keys.firstNotNullOfOrNull { key ->
                        json.get(key)?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }
                    }
                }?.cleanApiText()?.takeIf { it.isNotBlank() }

                // 숙박은 체크인/체크아웃이 따로 있어서 한 줄로 합쳐 보여준다
                val useTime = if (contentTypeId == TourCategory.STAY.contentTypeId.toString()) {
                    val checkIn = introField("checkintime")
                    val checkOut = introField("checkouttime")
                    listOfNotNull(
                        checkIn?.let { "체크인 $it" },
                        checkOut?.let { "체크아웃 $it" }
                    ).joinToString(" · ").takeIf { it.isNotBlank() }
                } else {
                    // "opentime"은 쇼핑(38, 대형마트/시장 포함)의 영업시간 필드
                    introField("usetime", "opentimefood", "usetimeculture", "usetimeleports", "opentime")
                }

                Result.success(
                    TourPlaceDetail(
                        id = common?.contentid ?: contentId,
                        contentTypeId = contentTypeId,
                        title = common?.title.orEmpty(),
                        address = common?.let { listOf(it.addr1, it.addr2).filter { s -> s.isNotBlank() }.joinToString(" ") }.orEmpty(),
                        imageUrl = common?.firstimage?.takeIf { it.isNotBlank() }?.toHttpsImageUrl(),
                        tel = common?.tel?.takeIf { it.isNotBlank() },
                        overview = common?.overview?.takeIf { it.isNotBlank() }?.cleanApiText()?.takeIf { it.isNotBlank() },
                        useTime = useTime,
                        restDate = introField("restdate", "restdatefood", "restdateculture", "restdateleports"),
                        parking = introField("parking", "parkingfood", "parkinglodging", "parkingculture", "parkingleports"),
                        babyCarriageAllowed = introField("chkbabycarriage"),
                        hasKidsFacility = introField("kidsfacility")?.let { it == "1" },
                        accessibilityBadges = fetchAccessibilityBadges(contentId),
                        latitude = common?.mapy?.toDoubleOrNull(),
                        longitude = common?.mapx?.toDoubleOrNull()
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 무장애여행 상세정보를 불러온다 */
    suspend fun getAccessibilityInfo(contentId: String): BarrierFreeItem? {
        return try {
            val response = TourApiClient.service.getDetailWithTour(
                serviceKey = BuildConfig.TOUR_API_KEY,
                contentId = contentId,
                numOfRows = 1,
                pageNo = 1,
                mobileOs = "AND",
                mobileApp = "BabyTrip",
                type = "json"
            )
            extractItems<BarrierFreeItem>(response).firstOrNull()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getGeneralParkingInfo(contentId: String, contentTypeId: String): String? {
        return try {
            val response = TourApiClient.service.getDetailIntro(
                serviceKey = BuildConfig.TOUR_API_KEY,
                contentId = contentId,
                contentTypeId = contentTypeId,
                mobileOs = "AND",
                mobileApp = "BabyTrip",
                type = "json"
            )
            val json = extractRawItems(response).firstOrNull() ?: return null
            listOf("parking", "parkingfood", "parkinglodging", "parkingculture", "parkingleports")
                .firstNotNullOfOrNull { key -> json.get(key)?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() } }
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun fetchAccessibilityBadges(contentId: String): List<Pair<String, String>> {
        val item = getAccessibilityInfo(contentId) ?: return emptyList()

        // 영유아 동반 여행에 가장 와닿는 항목(수유실·유모차·유아용 의자)을 먼저
        return listOfNotNull(
            item.lactationroom.takeIf { it.isNotBlank() }?.let { "수유실" to it },
            item.stroller.takeIf { it.isNotBlank() }?.let { "유모차" to it },
            item.babysparechair.takeIf { it.isNotBlank() }?.let { "유아용 의자" to it },
            item.elevator.takeIf { it.isNotBlank() }?.let { "엘리베이터" to it },
            item.restroom.takeIf { it.isNotBlank() }?.let { "화장실" to it },
            item.wheelchair.takeIf { it.isNotBlank() }?.let { "휠체어" to it },
            item.route.takeIf { it.isNotBlank() }?.let { "접근로" to it },
            item.parking.takeIf { it.isNotBlank() }?.let { "장애인 주차" to it }
        )
    }

    private fun TourItem.toTourPlace() = TourPlace(
        id = contentid,
        contentTypeId = contenttypeid,
        title = title,
        address = listOf(addr1, addr2).filter { it.isNotBlank() }.joinToString(" "),
        imageUrl = firstimage.takeIf { it.isNotBlank() }?.toHttpsImageUrl(),
        tel = tel.takeIf { it.isNotBlank() },
        latitude = mapy.toDoubleOrNull(),
        longitude = mapx.toDoubleOrNull(),
        subCategory = resolveSubCategory(contenttypeid, cat1, cat3, lclsSystm2, lclsSystm3),
        areaCode = areacode.takeIf { it.isNotBlank() },
        sigunguCode = sigungucode.takeIf { it.isNotBlank() }
    )
}

/** 두 좌표 사이의 대략적인 직선 거리(km)를 하버사인 공식으로 계산한다 */
fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return earthRadiusKm * c
}

/** "10:00~18:00" 형태의 시간 범위를 뽑아내는 정규식 — "-"로 쓴 곳도 같이 잡는다 */
private val TIME_RANGE_REGEX = Regex("""(\d{1,2}):(\d{2})\s*[~\-]\s*(\d{1,2}):(\d{2})""")

/** [TourPlaceDetail.useTime] 같은 이용시간 문구에서 "지금 영업중인지"를 대략 판단한다 */
fun businessHoursStatus(useTime: String?, now: java.time.LocalTime = java.time.LocalTime.now()): String? {
    if (useTime.isNullOrBlank()) return null
    val match = TIME_RANGE_REGEX.find(useTime) ?: return null
    val (oh, om, ch, cm) = match.destructured
    val open = runCatching { java.time.LocalTime.of(oh.toInt(), om.toInt()) }.getOrNull() ?: return null
    val close = runCatching { java.time.LocalTime.of(ch.toInt(), cm.toInt()) }.getOrNull() ?: return null
    if (close <= open) return null
    val range = "%02d:%02d~%02d:%02d".format(open.hour, open.minute, close.hour, close.minute)
    return when {
        now.isBefore(open) -> "영업 전 · $range"
        now.isBefore(close) -> "영업중 · $range"
        else -> "금일 영업 종료"
    }
}

/** 상세 소개(overview)는 몇 문단짜리 긴 글이라 목록 카드엔 한 줄 요약만 보여준다 */
fun oneLineSummary(overview: String?, maxLength: Int = 42): String? {
    val cleaned = overview?.replace(Regex("\\s+"), " ")?.trim()
    if (cleaned.isNullOrBlank()) return null
    val firstSentenceEnd = cleaned.indexOf(". ").let { if (it in 1 until maxLength) it + 1 else -1 }
    val candidate = if (firstSentenceEnd > 0) cleaned.substring(0, firstSentenceEnd) else cleaned.take(maxLength)
    return if (candidate.length < cleaned.length && !candidate.endsWith(".")) "$candidate…" else candidate
}
