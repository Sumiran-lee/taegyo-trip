package com.example.baby_trip_finall.data.tour

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private class RetryOn429Interceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        var response = chain.proceed(request)
        var attempt = 0
        while (response.code == 429 && attempt < 3) {
            response.close()
            attempt++
            Thread.sleep(400L * attempt)
            response = chain.proceed(request)
        }
        return response
    }
}

/** TourAPI(KorService2) Retrofit 인스턴스를 앱 전체에서 하나만 만들어 쓴다 */
object TourApiClient {
    private const val BASE_URL = "https://apis.data.go.kr/B551011/KorService2/"

    val service: TourApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val httpClient = OkHttpClient.Builder()
            .addInterceptor(RetryOn429Interceptor())
            .addInterceptor(logging)
            .build()
        httpClient.dispatcher.maxRequestsPerHost = 5

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TourApiService::class.java)
    }
}
