package com.example.baby_trip_finall.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.CardBackgroundGray
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray

/** 서비스에서 쓰는 공공데이터 출처를 한곳에 모아 텍스트로 표기하는 화면 — "MY" 탭에서 진입한다 */
private data class DataSourceEntry(val org: String, val desc: String)

private val DATA_SOURCES = listOf(
    DataSourceEntry("한국관광공사", "관광지·음식점·카페·숙소·문화시설·쇼핑 정보, 웰니스관광 정보, 무장애 관광정보"),
    DataSourceEntry("국립중앙의료원", "전국 응급의료기관 정보(분만 가능 여부 포함)"),
    DataSourceEntry("행정안전부", "전국 공중화장실 표준데이터"),
    DataSourceEntry("소상공인시장진흥공단", "상가(상권) 정보 — 마트·약국 위치"),
    DataSourceEntry("한국문화정보원", "공연전시정보(전시회)"),
    DataSourceEntry("도로교통공단", "자전거사고다발지역 정보"),
    DataSourceEntry("기상청", "단기예보 정보"),
    DataSourceEntry("한국환경공단", "대기오염정보(미세먼지)"),
    DataSourceEntry("한국사회보장정보원", "중앙부처·지자체 복지서비스 정보(복지로)")
)

@Composable
fun DataSourceScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CardBackgroundGray)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로가기", tint = TextDark)
            }
            Text(text = "데이터 출처", style = AppTextStyles.sectionTitle, fontWeight = FontWeight.Bold, color = TextDark)
        }

        Text(
            text = "태교트립은 아래 공공기관의 오픈API를 활용해 서비스를 제공하고 있습니다.",
            style = AppTextStyles.bodySmall,
            color = TextGray,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
        ) {
            items(DATA_SOURCES) { entry ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(androidx.compose.ui.graphics.Color.White)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "출처: ©${entry.org}",
                        style = AppTextStyles.body,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = entry.desc, style = AppTextStyles.bodySmall, color = TextGray)
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
