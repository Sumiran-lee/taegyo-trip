package com.example.baby_trip_finall.data.location

import com.example.baby_trip_finall.BuildConfig
import com.google.gson.JsonObject
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

data class KakaoRegion(val province: String, val city: String?)

private interface KakaoLocalApiService {
    @GET("v2/local/geo/coord2regioncode.json")
    suspend fun coord2RegionCode(
        @Header("Authorization") authorization: String,
        @Query("x") lon: Double,
        @Query("y") lat: Double
    ): JsonObject
}

private object KakaoLocalApiClient {
    val service: KakaoLocalApiService by lazy {
        val logging = okhttp3.logging.HttpLoggingInterceptor().apply {
            level = okhttp3.logging.HttpLoggingInterceptor.Level.BASIC
        }
        val httpClient = okhttp3.OkHttpClient.Builder()
            .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
        retrofit2.Retrofit.Builder()
            .baseUrl("https://dapi.kakao.com/")
            .client(httpClient)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
            .create(KakaoLocalApiService::class.java)
    }
}

object KakaoLocalRepository {
    suspend fun reverseGeocode(lat: Double, lon: Double): Result<KakaoRegion> {
        return try {
            val response = KakaoLocalApiClient.service.coord2RegionCode(
                authorization = "KakaoAK ${BuildConfig.KAKAO_REST_API_KEY}",
                lon = lon,
                lat = lat
            )
            val documents = response.getAsJsonArray("documents")
            val first = documents?.firstOrNull()?.asJsonObject
                ?: return Result.failure(IllegalStateException("좌표에 해당하는 행정구역이 없음"))
            val province = first.get("region_1depth_name")?.asString?.takeIf { it.isNotBlank() }
                ?: return Result.failure(IllegalStateException("region_1depth_name 없음"))
            val city = first.get("region_2depth_name")?.asString?.takeIf { it.isNotBlank() }
            Result.success(KakaoRegion(province = province, city = city))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
