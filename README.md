# 태교트립

엄마가 편해야 태교도 편하다. 임신 주수와 그날의 컨디션에 맞춰 갈 만한 곳과 필요한 정보를 찾아주는 임산부 여행 앱입니다.

**[원스토어에서 받기](https://m.onestore.co.kr/v2/ko-kr/app/0001009320)** · [APK 다운로드 (Releases)](https://github.com/Sumiran-lee/taegyo-trip/releases/latest) · Android 7.0 이상

<p align="center">
  <img src="screenshots/01.png" width="100%">
  <img src="screenshots/02.png" width="100%">
  <img src="screenshots/03.png" width="100%">
  <img src="screenshots/04.png" width="100%">
  <img src="screenshots/05.png" width="100%">
</p>

## 주요 기능

- **주수·날씨 맞춤 홈** — 주차별 여행·영양·몸 관리 가이드, 기상청 예보와 미세먼지 실시간 조회
- **안심지도** — 분만 가능 응급실, 화장실·마트·약국, 자전거 사고 다발 구역을 카카오맵 위에 표시
- **임신·출산 지원 혜택** — 중앙부처·지자체 혜택을 지역별로 모아보고 신청 방법과 연락처까지 확인
- **무장애 정보** — 유모차·엘리베이터·주차 등 영유아 동반 여행 정보
- **콩알이 추천** — 오늘 컨디션과 이동 거리를 고르면 시기에 맞는 여행지와 근처 병원·편의시설을 함께 추천

## 사용한 공공데이터

| 데이터 | 출처 |
|---|---|
| 관광지·숙소·음식점, 웰니스관광, 걷기여행 코스, 무장애 여행 | 한국관광공사 TourAPI |
| 응급실·병원, 약국 | 국립중앙의료원 |
| 마트·편의점·시장 | 소상공인시장진흥공단 상가정보 |
| 공중화장실 | 행정안전부 |
| 자전거 사고 다발 구역 | 도로교통공단 |
| 전시 정보 | 문화공공데이터광장 (KCISA) |
| 복지 서비스 | 한국사회보장정보원 |
| 날씨 | 기상청 단기예보 |
| 미세먼지 | 한국환경공단 에어코리아 |

## 기술 스택

- Kotlin, Jetpack Compose (Material 3), Navigation Compose
- Retrofit, OkHttp, Coroutines, Coil
- Firebase Authentication, Cloud Firestore
- Kakao Map SDK, Kakao Local API

## 실행하기

API 키와 Firebase 설정 파일은 저장소에 포함되어 있지 않습니다.

1. Firebase 프로젝트의 `google-services.json`을 `app/`에 넣습니다.
2. 프로젝트 루트의 `local.properties`에 키를 추가합니다.

```properties
tour.api.key=
exhibition.api.key=
welfare.api.key=
kakao.rest.api.key=
kakao.native.app.key=
```

3. Android Studio에서 열어 실행합니다. (Android 7.0 이상)
