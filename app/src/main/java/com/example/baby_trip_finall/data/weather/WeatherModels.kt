package com.example.baby_trip_finall.data.weather

import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tan

/** 기상청 하늘상태(SKY)/강수형태(PTY) 코드를 하나로 합친, 화면에 보여줄 하늘 상태 */
enum class SkyCondition(val emoji: String, val label: String) {
    CLEAR("☀️", "맑음"),
    PARTLY_CLOUDY("⛅", "구름 조금"),
    CLOUDY("☁️", "흐림"),
    RAIN("🌧️", "비"),
    RAIN_SNOW("🌨️", "비/눈"),
    SNOW("❄️", "눈"),
    SHOWER("🌦️", "소나기")
}

/** 오늘 날씨 한 장 요약 — 히어로 영역의 날씨 배지/문구에 그대로 쓴다 */
data class WeatherSnapshot(
    val tempC: Int?,
    val sky: SkyCondition?,
    /** 지금 당장(또는 오늘 안에) 비/눈이 올 걸로 보이면 true */
    val needsUmbrella: Boolean,
    /** 우산 안내에 곁들일 시간대 문구(예: "오후에") */
    val rainTimeHint: String?
)

/** 위경도 → 기상청 격자 좌표(nx, ny) 변환(Lambert Conformal Conic) */
object KmaGridConverter {
    private const val RE = 6371.00877 // 지구 반경(km)
    private const val GRID = 5.0 // 격자 간격(km)
    private const val SLAT1 = 30.0 // 표준위도1
    private const val SLAT2 = 60.0 // 표준위도2
    private const val OLON = 126.0
    private const val OLAT = 38.0
    private const val XO = 43 // 기준점 X좌표
    private const val YO = 136 // 기준점 Y좌표

    data class Grid(val nx: Int, val ny: Int)

    fun toGrid(lat: Double, lon: Double): Grid {
        val degRad = Math.PI / 180.0
        val re = RE / GRID
        val slat1 = SLAT1 * degRad
        val slat2 = SLAT2 * degRad
        val olon = OLON * degRad
        val olat = OLAT * degRad

        val sn = ln(Math.cos(slat1) / Math.cos(slat2)) /
            ln(tan(Math.PI * 0.25 + slat2 * 0.5) / tan(Math.PI * 0.25 + slat1 * 0.5))
        val sf = tan(Math.PI * 0.25 + slat1 * 0.5).pow(sn) * Math.cos(slat1) / sn
        val ro = re * sf / tan(Math.PI * 0.25 + olat * 0.5).pow(sn)

        val ra = re * sf / tan(Math.PI * 0.25 + lat * degRad * 0.5).pow(sn)
        var theta = lon * degRad - olon
        if (theta > Math.PI) theta -= 2.0 * Math.PI
        if (theta < -Math.PI) theta += 2.0 * Math.PI
        theta *= sn

        val x = floor(ra * sin(theta) + XO + 0.5).toInt()
        val y = floor(ro - ra * Math.cos(theta) + YO + 0.5).toInt()
        return Grid(x, y)
    }
}
