package com.example.baby_trip_finall.ui.screen.home

import android.content.Context
import com.example.baby_trip_finall.R
import com.google.gson.JsonObject
import com.google.gson.JsonParser

/** 하단 카드의 "여행 가이드" 탭 — 시기 이름/서브 문구/조건 뱃지 */
data class TravelGuideTab(
    val phaseLabel: String,
    val subMessage: String,
    val badges: List<String>
)

/** 하단 카드의 "영양·철분" 탭 — 추천 음식/설명/태그, 입덧 있을 때 팁(없는 시기는 null) */
data class NutritionTab(
    val title: String,
    val description: String,
    val foodTags: List<String>,
    val nauseaTip: String?
)

/** 하단 카드의 "몸 돌보기" 탭 — 컨디션 관리 제목/설명 */
data class ConditionCareTab(
    val title: String,
    val description: String
)

data class PregnancyStage(
    val stageId: Int,
    val weekRange: IntRange,
    val title: String,
    val heroMessages: Map<DayPeriod, String>,
    val travelGuideTab: TravelGuideTab,
    val nutritionTab: NutritionTab,
    val conditionCareTab: ConditionCareTab
)

/** 태교트립 주차별 콘텐츠(taegyotrip_stages.json)를 파싱해서 제공한다 */
object PregnancyStageRepository {
    @Volatile
    private var cached: List<PregnancyStage>? = null

    fun loadStages(context: Context): List<PregnancyStage> {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val json = context.resources.openRawResource(R.raw.taegyotrip_stages)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val root = JsonParser.parseString(json).asJsonObject
            val stages = root.getAsJsonArray("stages").map { it.asJsonObject.toStage() }
            cached = stages
            return stages
        }
    }

    /** 현재 임신 주차(week)가 속한 구간의 데이터를 찾는다 */
    fun stageForWeek(context: Context, week: Int): PregnancyStage? =
        loadStages(context).firstOrNull { week in it.weekRange }

    private fun JsonObject.toStage(): PregnancyStage {
        val (start, end) = get("weekRange").asString.split("-").map { it.trim().toInt() }
        val heroObj = getAsJsonObject("heroMessages")
        val heroMap = DayPeriod.entries.associateWith { period -> heroObj.get(period.jsonKey).asString }

        val guideObj = getAsJsonObject("travelGuideTab")
        val travelGuide = TravelGuideTab(
            phaseLabel = guideObj.get("phaseLabel")?.takeIf { !it.isJsonNull }?.asString.orEmpty(),
            subMessage = guideObj.get("subMessage")?.takeIf { !it.isJsonNull }?.asString.orEmpty(),
            badges = guideObj.getAsJsonArray("badges")?.map { it.asString }.orEmpty()
        )

        val nutritionObj = getAsJsonObject("nutritionTab")
        val nutrition = NutritionTab(
            title = nutritionObj.get("title").asString,
            description = nutritionObj.get("description").asString,
            foodTags = nutritionObj.getAsJsonArray("foodTags")?.map { it.asString }.orEmpty(),
            nauseaTip = nutritionObj.get("nauseaTip")?.takeIf { !it.isJsonNull }?.asString
        )

        val careObj = getAsJsonObject("conditionCareTab")
        val care = ConditionCareTab(
            title = careObj.get("title").asString,
            description = careObj.get("description").asString
        )

        return PregnancyStage(
            stageId = get("stageId").asInt,
            weekRange = start..end,
            title = get("title").asString,
            heroMessages = heroMap,
            travelGuideTab = travelGuide,
            nutritionTab = nutrition,
            conditionCareTab = care
        )
    }
}

/** [DayPeriod] ↔ JSON heroMessages 키 매핑 */
private val DayPeriod.jsonKey: String
    get() = name.lowercase()
