package com.example.baby_trip_finall.ui.theme

import androidx.compose.ui.unit.dp

/** 공통 여백/간격 스케일. 화면마다 제각각이던 padding/Spacer 값을 이 스케일로 통일해서 쓴다 */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val huge = 40.dp
}

/** 카드/버튼/시트 모서리 둥글기 스케일 */
object Radius {
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val pill = 999.dp
}

/** 그림자(elevation) 스케일 */
object Elevation {
    val none = 0.dp
    val low = 2.dp
    val medium = 4.dp
    val high = 8.dp
}
