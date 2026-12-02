package com.example.baby_trip_finall.ui.theme

import androidx.compose.material3.Typography

/** 기본 Material3 Typography의 각 스타일에 KongiFontFamily만 입힌 버전 */
val AppTypography = Typography().let { base ->
    Typography(
        displayLarge = base.displayLarge.copy(fontFamily = KongiFontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = KongiFontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = KongiFontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = KongiFontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = KongiFontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = KongiFontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = KongiFontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = KongiFontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = KongiFontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = KongiFontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = KongiFontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = KongiFontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = KongiFontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = KongiFontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = KongiFontFamily)
    )
}
