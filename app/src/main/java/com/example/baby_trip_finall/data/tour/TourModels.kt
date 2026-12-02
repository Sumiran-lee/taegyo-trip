package com.example.baby_trip_finall.data.tour

import com.google.gson.JsonElement

data class TourApiResponse(
    val response: ResponseWrapper
)

data class ResponseWrapper(
    val header: HeaderWrapper,
    val body: BodyWrapper
)

data class HeaderWrapper(
    val resultCode: String,
    val resultMsg: String
)

data class BodyWrapper(
    val items: JsonElement? = null,
    val numOfRows: Int = 0,
    val pageNo: Int = 0,
    val totalCount: Int = 0
)

/** areaCode2 응답 아이템 */
data class AreaCodeItem(
    val code: String = "",
    val name: String = ""
)

/** areaBasedList2 응답 아이템 */
data class TourItem(
    val contentid: String = "",
    val contenttypeid: String = "",
    val title: String = "",
    val addr1: String = "",
    val addr2: String = "",
    val firstimage: String = "",
    val firstimage2: String = "",
    val tel: String = "",
    val mapx: String = "",
    val mapy: String = "",
    val areacode: String = "",
    val sigungucode: String = "",
    /** 대분류 코드 — 관광지(12)에서 자연("A01")/인문("A02")을 구분하는 데 쓴다 */
    val cat1: String = "",
    val cat3: String = "",
    /** 신분류체계 중분류 코드 */
    val lclsSystm2: String = "",
    /** 신분류체계 소분류 코드 */
    val lclsSystm3: String = ""
)

/** detailCommon2 응답 아이템 — 콘텐츠 타입과 무관하게 공통으로 오는 상세 정보 */
data class DetailCommonItem(
    val contentid: String = "",
    val title: String = "",
    val addr1: String = "",
    val addr2: String = "",
    val overview: String = "",
    val tel: String = "",
    val homepage: String = "",
    val firstimage: String = "",
    val mapx: String = "",
    val mapy: String = ""
)

/** detailImage2 응답 아이템 — 콘텐츠 하나에 딸린 사진 갤러리 한 장 */
data class DetailImageItem(
    val contentid: String = "",
    val originimgurl: String = "",
    val imgname: String = "",
    val smallimageurl: String = ""
)

data class BarrierFreeItem(
    val contentid: String = "",
    val parking: String = "",
    val publictransport: String = "",
    val route: String = "",
    val wheelchair: String = "",
    val exit: String = "",
    val elevator: String = "",
    val restroom: String = "",
    val stroller: String = "",
    val lactationroom: String = "",
    val babysparechair: String = ""
)

data class DurunubiCourseItem(
    val crsIdx: String = "",
    val crsKorNm: String = "",
    /** 코스 총 거리(km) */
    val crsDstnc: String = "",
    /** 코스 총 소요시간(분) */
    val crsTotlRqrmHour: String = "",
    /** 난이도: 1=쉬움(완만), 2=보통, 3=힘듦(경사 있음) */
    val crsLevel: String = "",
    val crsCycle: String = "",
    val crsSummary: String = "",
    /** "부산 영도구"처럼 축약된 시/도 + 시/군/구 */
    val sigun: String = "",
    val gpxpath: String = ""
)
