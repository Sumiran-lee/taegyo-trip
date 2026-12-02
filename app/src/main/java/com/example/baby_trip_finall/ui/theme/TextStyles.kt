package com.example.baby_trip_finall.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object AppTextStyles {
    val display = TextStyle(fontFamily = KongiFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 38.sp, letterSpacing = (-0.4).sp)
    val screenTitle = TextStyle(fontFamily = KongiFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp, letterSpacing = (-0.3).sp)
    val sectionTitle = TextStyle(fontFamily = KongiFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 26.sp, letterSpacing = (-0.2).sp)
    val cardTitle = TextStyle(fontFamily = KongiFontFamily, fontWeight = FontWeight.SemiBold,  fontSize = 16.sp, lineHeight = 23.sp, letterSpacing = (-0.1).sp)
    val bodyLarge = TextStyle(fontFamily = KongiFontFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp)
    val body = TextStyle(fontFamily = KongiFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp)
    val bodySmall = TextStyle(fontFamily = KongiFontFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp)
    val caption = TextStyle(fontFamily = KongiFontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.1.sp)
    val label = TextStyle(fontFamily = KongiFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = 0.2.sp)
    val button = TextStyle(fontFamily = KongiFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp)
}
