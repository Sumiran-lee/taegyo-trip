package com.example.baby_trip_finall.ui.screen.home

data class PregnancyWeekInfo(
    val weekRange: IntRange,
    /** 상단 요약 카드용: "OO주차, [stageName]예요"에 들어가는 시기명 (예: "안정기") */
    val stageName: String,
    /** 상단 요약 카드용: 여행 관련 짧은 설명 한두 줄 */
    val travelSummary: String,
    /** 상단 요약 카드용: "장거리 가능", "비행기 OK" 같은 여행 조건 뱃지들 */
    val travelBadges: List<String>,
    /** "이 시기 이런 여행 추천해요" 카드 내용 */
    val travelRecommendation: String,
    /** "아기는 지금" 카드 내용 (상세) */
    val babyDevelopment: String,
    /** "아기는 지금" 미니카드용 한 줄 크기 비유 (예: "자몽만한 크기예요") */
    val babySizeCompare: String,
    /** "엄마 몸은 지금" 카드 내용 (상세) */
    val momChange: String,
    /** "엄마 몸은 지금" 미니카드용 한 줄 요약 (예: "태동이 느껴져요") */
    val momSymptomShort: String,
    val weeklyTip: String,
    /** "보호자 팁" 카드 — 아빠는 이렇게 해주세요 */
    val dadToDo: String,
    /** "보호자 팁" 카드 — 엄마는 이렇게 해주세요 */
    val momToDo: String
)

/** 아직 문구가 채워지지 않은 구간용 빈 정보 */
private fun emptyWeekInfo(range: IntRange) = PregnancyWeekInfo(
    weekRange = range,
    stageName = "",
    travelSummary = "",
    travelBadges = emptyList(),
    travelRecommendation = "",
    babyDevelopment = "",
    babySizeCompare = "",
    momChange = "",
    momSymptomShort = "",
    weeklyTip = "",
    dadToDo = "",
    momToDo = ""
)

val PREGNANCY_WEEK_INFO_LIST = listOf(
    PregnancyWeekInfo(
        weekRange = 1..6,
        stageName = "초기 착상기",
        travelSummary = "아직은 조심스러운 시기예요. 무리한 이동보다는 집 근처에서 편히 쉬는 걸 추천해요.",
        travelBadges = listOf("장거리 자제", "안정 필요"),
        travelRecommendation = "장거리 여행보다는 가까운 곳에서의 짧은 산책이나 카페 나들이 정도가 좋아요. " +
            "몸 상태를 살피며 무리하지 않는 게 가장 중요해요.",
        babyDevelopment = "아기의 심장이 뛰기 시작하고, 신경관과 주요 장기의 기본 틀이 만들어지고 있어요. " +
            "아직 콩알만큼 작지만 가장 빠르게 성장하는 시기예요.",
        babySizeCompare = "콩알만한 크기예요",
        momChange = "입덧이나 피로감을 느끼기 시작할 수 있어요. 호르몬 변화로 감정 기복이 심해질 수 있으니 " +
            "무리하지 말고 충분히 쉬어주세요.",
        momSymptomShort = "입덧이 시작돼요",
        weeklyTip = "엽산 섭취를 꾸준히 챙기고, 카페인과 술은 피해주세요. 임신을 확인했다면 첫 산부인과 방문 " +
            "일정을 잡아보세요.",
        dadToDo = "아내가 입덧과 피로로 예민할 수 있는 시기예요. 집안일을 먼저 나서서 맡아주고, 냄새에 " +
            "민감할 수 있으니 향이 강한 음식이나 향수는 잠시 피해주세요.",
        momToDo = "아직 몸에 큰 변화가 없어도 이미 많은 것이 시작된 시기예요. 남편이 병원 진료 일정을 " +
            "같이 챙기고, 입덧으로 힘들어할 때 먼저 다가가 물어봐 주세요."
    ),
    emptyWeekInfo(7..8),
    emptyWeekInfo(9..12),
    PregnancyWeekInfo(
        weekRange = 13..15,
        stageName = "안정기 진입",
        travelSummary = "여행 최적기! 단 2시간마다 스트레칭, 수분 섭취 잊지 마세요.",
        travelBadges = listOf("장거리 가능", "비행기 OK", "수분 필수"),
        travelRecommendation = "스트레스 해소 및 유대감 형성을 위한 부부 여행을 계획해보기 좋은 시기예요. " +
            "짧은 국내 여행이나 온천, 자연 속 힐링 여행을 추천해요.",
        babyDevelopment = "아기의 생식기가 발달해 성별을 구분할 수 있게 되고, 손가락 지문도 생기기 시작해요. " +
            "초음파로 작은 움직임이 보일 수 있어요.",
        babySizeCompare = "복숭아만한 크기예요",
        momChange = "입덧이 서서히 줄어들고 안정기에 접어들어요. 배가 조금씩 나오기 시작하면서 헐렁한 옷이 " +
            "편해질 수 있어요.",
        momSymptomShort = "배가 볼록해져요",
        weeklyTip = "안정기에 들어선 만큼 가벼운 산책이나 짧은 태교 여행을 계획해보기 좋은 시기예요. " +
            "장거리 이동 전엔 담당의와 미리 상담하세요.",
        dadToDo = "입덧이 줄어드는 시기니 함께 가벼운 산책이나 짧은 여행을 계획해보세요. 태명을 같이 " +
            "불러주고 배에 손을 얹어 아기와 교감하는 시간을 가져보는 것도 좋아요.",
        momToDo = "안정기에 접어들었다고 방심하지 말고, 아내가 무리하지 않도록 무거운 짐은 대신 들어주세요. " +
            "초음파 사진을 같이 보며 아기 이야기를 나눠보세요."
    ),
    emptyWeekInfo(16..18),
    emptyWeekInfo(19..21),
    emptyWeekInfo(22..24),
    emptyWeekInfo(25..27),
    PregnancyWeekInfo(
        weekRange = 28..40,
        stageName = "출산 준비기",
        travelSummary = "장거리 이동은 피하고, 병원과 가까운 곳에서 안전하게 지내세요.",
        travelBadges = listOf("장거리 자제", "비행기 비권장", "무리 금지"),
        travelRecommendation = "먼 곳으로의 여행보다는 집 근처에서 짧게 몸을 움직이는 정도가 좋아요. " +
            "이동이 필요하다면 반드시 담당의와 먼저 상담하세요.",
        babyDevelopment = "아기가 눈을 떴다 감았다 하고 폐 기능이 점점 성숙해지고 있어요. 체중이 빠르게 늘면서 " +
            "태동도 더 활발하게 느껴져요.",
        babySizeCompare = "수박만한 크기예요",
        momChange = "배가 많이 커지면서 허리 통증이나 잦은 소변 등이 나타날 수 있어요. 몸이 무거워지니 " +
            "무리한 움직임은 피해주세요.",
        momSymptomShort = "태동이 활발해요",
        weeklyTip = "출산 가방을 미리 챙겨두고 출산 예정 병원까지의 동선을 확인해두세요. 태동 횟수도 " +
            "틈틈이 체크해보세요.",
        dadToDo = "출산 가방 챙기기와 병원 가는 길을 미리 점검해두세요. 배가 많이 커진 아내를 위해 " +
            "양말 신기, 발 마사지처럼 혼자 하기 힘든 일들을 도와주세요.",
        momToDo = "출산이 가까워질수록 예민해질 수 있어요. 진통 신호나 응급 상황에 바로 대응할 수 있게 " +
            "병원 연락처와 이동 수단을 항상 확인해두고, 아내 곁을 최대한 지켜주세요."
    )
)

/** 해당 주차가 속한 구간의 정보를 찾는다 */
fun findPregnancyWeekInfo(week: Int): PregnancyWeekInfo? =
    PREGNANCY_WEEK_INFO_LIST.find { week in it.weekRange }

/** 주차를 이미지 파일 번호(1~9)로 바꾼다 */
fun imageStageForWeek(week: Int): Int = when (week) {
    in 1..6 -> 1
    in 7..8 -> 2
    in 9..12 -> 3
    in 13..15 -> 4
    in 16..18 -> 5
    in 19..21 -> 6
    in 22..24 -> 7
    in 25..27 -> 8
    else -> 9
}
