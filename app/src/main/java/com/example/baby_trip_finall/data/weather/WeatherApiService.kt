package com.example.baby_trip_finall.data.weather

import com.example.baby_trip_finall.data.tour.TourApiResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    /** 초단기실황 — 지금 이 순간의 실측 기온(T1H)·강수형태(PTY) 등 */
    @GET("https://apis.data.go.kr/1360000/VilageFcstInfoService_2.0/getUltraSrtNcst")
    suspend fun getUltraSrtNcst(
        @Query("serviceKey") serviceKey: String,
        @Query("numOfRows") numOfRows: Int,
        @Query("pageNo") pageNo: Int,
        @Query("base_date") baseDate: String,
        @Query("base_time") baseTime: String,
        @Query("nx") nx: Int,
        @Query("ny") ny: Int,
        @Query("dataType") dataType: String
    ): TourApiResponse

    /** 동네예보 — 하늘상태(SKY)·강수확률(POP)·강수형태(PTY)를 최대 3일치, 시간 단위로 준다 */
    @GET("https://apis.data.go.kr/1360000/VilageFcstInfoService_2.0/getVilageFcst")
    suspend fun getVilageFcst(
        @Query("serviceKey") serviceKey: String,
        @Query("numOfRows") numOfRows: Int,
        @Query("pageNo") pageNo: Int,
        @Query("base_date") baseDate: String,
        @Query("base_time") baseTime: String,
        @Query("nx") nx: Int,
        @Query("ny") ny: Int,
        @Query("dataType") dataType: String
    ): TourApiResponse
}
