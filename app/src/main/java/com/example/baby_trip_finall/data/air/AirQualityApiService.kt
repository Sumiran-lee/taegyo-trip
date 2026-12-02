package com.example.baby_trip_finall.data.air

import com.example.baby_trip_finall.data.tour.TourApiResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface AirQualityApiService {

    /** 시도별 실시간 측정정보 조회. [sidoName]은 "서울", "경기"처럼 짧은 시/도 이름이어야 한다 */
    @GET("https://apis.data.go.kr/B552584/ArpltnInforInqireSvc/getCtprvnRltmMesureDnsty")
    suspend fun getCtprvnRltmMesureDnsty(
        @Query("serviceKey") serviceKey: String,
        @Query("sidoName") sidoName: String,
        @Query("numOfRows") numOfRows: Int,
        @Query("pageNo") pageNo: Int,
        @Query("ver") ver: String,
        @Query("returnType") returnType: String
    ): TourApiResponse
}
