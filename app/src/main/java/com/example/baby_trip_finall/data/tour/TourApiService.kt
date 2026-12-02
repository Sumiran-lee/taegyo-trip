package com.example.baby_trip_finall.data.tour

import retrofit2.http.GET
import retrofit2.http.Query

interface TourApiService {

    /** areaCode 없이 호출하면 시/도 목록을, areaCode를 넘기면 그 안의 시/군/구 목록을 돌려준다 */
    @GET("areaCode2")
    suspend fun getAreaCodes(
        @Query("serviceKey") serviceKey: String,
        @Query("areaCode") areaCode: String?,
        @Query("numOfRows") numOfRows: Int,
        @Query("pageNo") pageNo: Int,
        @Query("MobileOS") mobileOs: String,
        @Query("MobileApp") mobileApp: String,
        @Query("_type") type: String
    ): TourApiResponse

    /** 지역(시/도 + 시/군/구) + 콘텐츠 타입 기준으로 관광지/음식점/숙박 등의 목록을 조회한다 */
    @GET("areaBasedList2")
    suspend fun getAreaBasedList(
        @Query("serviceKey") serviceKey: String,
        @Query("areaCode") areaCode: String?,
        @Query("sigunguCode") sigunguCode: String?,
        @Query("contentTypeId") contentTypeId: Int,
        @Query("lclsSystm1") lclsSystm1: String? = null,
        @Query("lclsSystm2") lclsSystm2: String? = null,
        @Query("lclsSystm3") lclsSystm3: String? = null,
        @Query("arrange") arrange: String,
        @Query("numOfRows") numOfRows: Int,
        @Query("pageNo") pageNo: Int,
        @Query("MobileOS") mobileOs: String,
        @Query("MobileApp") mobileApp: String,
        @Query("_type") type: String
    ): TourApiResponse

    /** 키워드로 전국(또는 특정 지역)을 검색한다 */
    @GET("searchKeyword2")
    suspend fun searchKeyword(
        @Query("serviceKey") serviceKey: String,
        @Query("keyword") keyword: String,
        @Query("areaCode") areaCode: String?,
        @Query("sigunguCode") sigunguCode: String?,
        @Query("arrange") arrange: String,
        @Query("numOfRows") numOfRows: Int,
        @Query("pageNo") pageNo: Int,
        @Query("MobileOS") mobileOs: String,
        @Query("MobileApp") mobileApp: String,
        @Query("_type") type: String
    ): TourApiResponse

    @GET("locationBasedList2")
    suspend fun getLocationBasedList(
        @Query("serviceKey") serviceKey: String,
        @Query("mapX") mapX: Double,
        @Query("mapY") mapY: Double,
        @Query("radius") radius: Int,
        @Query("contentTypeId") contentTypeId: Int,
        @Query("cat1") cat1: String? = null,
        @Query("cat2") cat2: String? = null,
        @Query("cat3") cat3: String? = null,
        /** [getAreaBasedList]의 lclsSystm1~3와 같은 신분류체계 필터 */
        @Query("lclsSystm1") lclsSystm1: String? = null,
        @Query("lclsSystm2") lclsSystm2: String? = null,
        @Query("lclsSystm3") lclsSystm3: String? = null,
        @Query("arrange") arrange: String,
        @Query("numOfRows") numOfRows: Int,
        @Query("pageNo") pageNo: Int,
        @Query("MobileOS") mobileOs: String,
        @Query("MobileApp") mobileApp: String,
        @Query("_type") type: String
    ): TourApiResponse

    /** 콘텐츠 공통 상세 정보를 조회한다 */
    @GET("detailCommon2")
    suspend fun getDetailCommon(
        @Query("serviceKey") serviceKey: String,
        @Query("contentId") contentId: String,
        @Query("MobileOS") mobileOs: String,
        @Query("MobileApp") mobileApp: String,
        @Query("_type") type: String
    ): TourApiResponse

    /** 콘텐츠 하나에 딸린 사진 여러 장(갤러리)을 조회한다 */
    @GET("detailImage2")
    suspend fun getDetailImages(
        @Query("serviceKey") serviceKey: String,
        @Query("contentId") contentId: String,
        @Query("imageYN") imageYN: String,
        @Query("numOfRows") numOfRows: Int,
        @Query("pageNo") pageNo: Int,
        @Query("MobileOS") mobileOs: String,
        @Query("MobileApp") mobileApp: String,
        @Query("_type") type: String
    ): TourApiResponse

    /** 콘텐츠 타입별 상세 소개 정보를 조회한다 */
    @GET("detailIntro2")
    suspend fun getDetailIntro(
        @Query("serviceKey") serviceKey: String,
        @Query("contentId") contentId: String,
        @Query("contentTypeId") contentTypeId: String,
        @Query("MobileOS") mobileOs: String,
        @Query("MobileApp") mobileApp: String,
        @Query("_type") type: String
    ): TourApiResponse

    /** 무장애여행 상세정보를 조회한다 */
    @GET("https://apis.data.go.kr/B551011/KorWithService2/detailWithTour2")
    suspend fun getDetailWithTour(
        @Query("serviceKey") serviceKey: String,
        @Query("contentId") contentId: String,
        @Query("numOfRows") numOfRows: Int,
        @Query("pageNo") pageNo: Int,
        @Query("MobileOS") mobileOs: String,
        @Query("MobileApp") mobileApp: String,
        @Query("_type") type: String
    ): TourApiResponse

    /** 두루누비(걷기여행길) 코스 목록 — 거리·소요시간·난이도(1~3)·지역이 담겨있다 */
    @GET("https://apis.data.go.kr/B551011/Durunubi/courseList")
    suspend fun getDurunubiCourses(
        @Query("serviceKey") serviceKey: String,
        @Query("numOfRows") numOfRows: Int,
        @Query("pageNo") pageNo: Int,
        @Query("MobileOS") mobileOs: String,
        @Query("MobileApp") mobileApp: String,
        @Query("_type") type: String
    ): TourApiResponse

    /** 웰니스관광 정보(요가원·스파·명상센터 등) */
    @GET("https://apis.data.go.kr/B551011/WellnessTursmService/areaBasedList")
    suspend fun getWellnessAreaBasedList(
        @Query("serviceKey") serviceKey: String,
        @Query("numOfRows") numOfRows: Int,
        @Query("pageNo") pageNo: Int,
        @Query("MobileOS") mobileOs: String,
        @Query("MobileApp") mobileApp: String,
        @Query("_type") type: String,
        @Query("langDivCd") langDivCd: String
    ): TourApiResponse

    @GET("https://apis.data.go.kr/1741000/public_restroom_info_v2/info_v2")
    suspend fun getRestrooms(
        @Query("serviceKey") serviceKey: String,
        @Query("cond[LCTN_ROAD_NM_ADDR::LIKE]") roadAddressLike: String,
        @Query("numOfRows") numOfRows: Int,
        @Query("pageNo") pageNo: Int,
        @Query("returnType") returnType: String
    ): TourApiResponse
}
