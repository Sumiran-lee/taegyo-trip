package com.example.baby_trip_finall.data.air

import android.content.Context
import com.example.baby_trip_finall.R
import com.google.gson.JsonObject
import com.google.gson.JsonParser

enum class AirQualityLevel(val grade: Int, val jsonKey: String) {
    GOOD(1, "good"),
    MODERATE(2, "moderate"),
    BAD(3, "bad"),
    VERY_BAD(4, "veryBad");

    companion object {
        fun fromGrade(grade: Int): AirQualityLevel? = entries.firstOrNull { it.grade == grade }
    }
}

/** 대기질 등급별 "오늘의 브리핑" 문구 템플릿 */
data class AirQualityBriefingEntry(
    val level: AirQualityLevel,
    val label: String,
    val briefingText: String,
    val activityGuide: String,
    val iconTint: String
) {
    /** briefingText 안의 "{지역명}"을 실제 지역명으로 치환해서 돌려준다 */
    fun textFor(regionName: String): String = briefingText.replace("{지역명}", regionName)
}

/** air_quality_briefing.json(등급별 브리핑 문구 템플릿)을 읽어온다 */
object AirQualityBriefingRepository {
    @Volatile
    private var cached: Map<AirQualityLevel, AirQualityBriefingEntry>? = null

    fun loadBriefings(context: Context): Map<AirQualityLevel, AirQualityBriefingEntry> {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val json = context.resources.openRawResource(R.raw.air_quality_briefing)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val root = JsonParser.parseString(json).asJsonObject
            val levelsArray = root.getAsJsonObject("airQualityBriefing").getAsJsonArray("levels")
            val map = levelsArray.associate { element ->
                val obj = element.asJsonObject
                val key = obj.get("level").asString
                val level = AirQualityLevel.entries.first { it.jsonKey == key }
                level to obj.toBriefingEntry(level)
            }
            cached = map
            return map
        }
    }

    fun briefingFor(context: Context, level: AirQualityLevel): AirQualityBriefingEntry? =
        loadBriefings(context)[level]

    private fun JsonObject.toBriefingEntry(level: AirQualityLevel) = AirQualityBriefingEntry(
        level = level,
        label = get("label").asString,
        briefingText = get("briefingText").asString,
        activityGuide = get("activityGuide").asString,
        iconTint = get("iconTint").asString
    )
}
