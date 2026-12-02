package com.example.baby_trip_finall.ui.screen.home

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.baby_trip_finall.data.hospital.HospitalMarker
import com.example.baby_trip_finall.data.mart.MartCategory
import com.example.baby_trip_finall.data.mart.MartSpot
import com.example.baby_trip_finall.data.traffic.BicycleAccidentZone
import com.example.baby_trip_finall.data.tour.FavoritePlace
import com.example.baby_trip_finall.data.tour.RestroomMapMarker
import com.example.baby_trip_finall.data.tour.TourPlace
import com.kakao.vectormap.KakaoMap
import com.kakao.vectormap.KakaoMapReadyCallback
import com.kakao.vectormap.LatLng
import com.kakao.vectormap.MapLifeCycleCallback
import com.kakao.vectormap.MapView
import com.kakao.vectormap.camera.CameraAnimation
import com.kakao.vectormap.camera.CameraUpdateFactory
import com.kakao.vectormap.label.Label
import com.kakao.vectormap.label.LabelOptions
import com.kakao.vectormap.label.LabelStyle
import com.kakao.vectormap.label.LabelStyles
import com.kakao.vectormap.label.LabelTextBuilder
import com.kakao.vectormap.label.LabelTextStyle
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow

private class TouchTrackingFrameLayout(context: android.content.Context) : android.widget.FrameLayout(context) {
    var onTouchStateChanged: ((Boolean) -> Unit)? = null
    override fun dispatchTouchEvent(ev: android.view.MotionEvent): Boolean {
        when (ev.actionMasked) {
            android.view.MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                onTouchStateChanged?.invoke(true)
            }
            android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> onTouchStateChanged?.invoke(false)
        }
        return super.dispatchTouchEvent(ev)
    }
}

/** 카메라 이동에 주는 애니메이션 길이(ms) */
private const val CAMERA_ANIMATION_MS = 220

private const val BICYCLE_ZONE_ICON_ZOOM_LEVEL = 15

/** 줌 레벨(zoomLevel)에서 화면 1픽셀이 실제로 몇 미터인지(위도에 따라 다름) */
internal fun metersPerPixel(latitude: Double, zoomLevel: Int): Double =
    156543.03392 * cos(latitude * PI / 180.0) / 2.0.pow(zoomLevel)

private data class MarkerCluster(val places: List<TourPlace>, val centerLat: Double, val centerLon: Double)

/** places를 현재 줌 레벨 기준으로 화면상 대략 60px 반경 안에 있는 것들끼리 묶는다 */
private fun clusterTourPlaces(places: List<TourPlace>, zoomLevel: Int): List<MarkerCluster> {
    val withCoords = places.mapNotNull { place ->
        val lat = place.latitude
        val lon = place.longitude
        if (lat == null || lon == null) null else Triple(place, lat, lon)
    }
    if (withCoords.isEmpty()) return emptyList()

    val refLat = withCoords.first().second
    val clusterRadiusMeters = metersPerPixel(refLat, zoomLevel) * 60.0
    val cellSizeDegLat = (clusterRadiusMeters / 111_000.0).coerceAtLeast(1e-7)
    val lonScale = cos(refLat * PI / 180.0).coerceAtLeast(0.15)
    val cellSizeDegLon = (clusterRadiusMeters / (111_000.0 * lonScale)).coerceAtLeast(1e-7)

    val buckets = LinkedHashMap<Pair<Int, Int>, MutableList<Triple<TourPlace, Double, Double>>>()
    withCoords.forEach { item ->
        val key = floor(item.second / cellSizeDegLat).toInt() to floor(item.third / cellSizeDegLon).toInt()
        buckets.getOrPut(key) { mutableListOf() }.add(item)
    }
    return buckets.values.map { group ->
        MarkerCluster(
            places = group.map { it.first },
            centerLat = group.map { it.second }.average(),
            centerLon = group.map { it.third }.average()
        )
    }
}

private data class LocationCluster<T>(val items: List<T>, val centerLat: Double, val centerLon: Double)

private fun <T> clusterByLocation(items: List<T>, zoomLevel: Int, latOf: (T) -> Double, lonOf: (T) -> Double): List<LocationCluster<T>> {
    if (items.isEmpty()) return emptyList()

    val refLat = latOf(items.first())
    val clusterRadiusMeters = metersPerPixel(refLat, zoomLevel) * 60.0
    val cellSizeDegLat = (clusterRadiusMeters / 111_000.0).coerceAtLeast(1e-7)
    val lonScale = cos(refLat * PI / 180.0).coerceAtLeast(0.15)
    val cellSizeDegLon = (clusterRadiusMeters / (111_000.0 * lonScale)).coerceAtLeast(1e-7)

    val buckets = LinkedHashMap<Pair<Int, Int>, MutableList<T>>()
    items.forEach { item ->
        val lat = latOf(item)
        val lon = lonOf(item)
        val key = floor(lat / cellSizeDegLat).toInt() to floor(lon / cellSizeDegLon).toInt()
        buckets.getOrPut(key) { mutableListOf() }.add(item)
    }
    return buckets.values.map { group ->
        LocationCluster(
            items = group,
            centerLat = group.map(latOf).average(),
            centerLon = group.map(lonOf).average()
        )
    }
}

data class MapFitBoundsRequest(val points: List<Pair<Double, Double>>, val requestId: Int)

/** 전시회 지도 마커 하나 */
data class ExhibitionMapMarker(
    val id: String,
    val institution: String,
    val latitude: Double,
    val longitude: Double,
    val exhibitions: List<com.example.baby_trip_finall.data.culture.Exhibition>
)

data class MapRecenterZoomRequest(val latitude: Double, val longitude: Double, val zoomLevel: Int, val requestId: Int)

/** [Bitmap]을 마커 스타일로 쓸 때 항상 이걸로 감싼다 */
private fun iconStyle(bitmap: Bitmap): LabelStyles =
    LabelStyles.from(LabelStyle.from(bitmap).setApplyDpScale(false))

private fun iconStyleWithText(bitmap: Bitmap, textStyle: LabelTextStyle): LabelStyles =
    LabelStyles.from(LabelStyle.from(bitmap).setApplyDpScale(false).setTextStyles(textStyle))

@Composable
fun KakaoMapView(
    latitude: Double,
    longitude: Double,
    modifier: Modifier = Modifier,
    places: List<TourPlace> = emptyList(),
    onPlaceClick: (TourPlace) -> Unit = {},
    /** 장소 id별 (색깔, 이모지) — 카테고리를 여러 개 동시에 선택했을 때 장소마다 다른 마커를 쓰기 위함 */
    placeStyles: Map<String, Pair<String, String>> = emptyMap(),
    defaultPlaceStyle: Pair<String, String> = "#3A9E6F" to "📍",
    hospitals: List<HospitalMarker> = emptyList(),
    onHospitalClick: (HospitalMarker) -> Unit = {},
    restrooms: List<RestroomMapMarker> = emptyList(),
    onRestroomClick: (RestroomMapMarker) -> Unit = {},
    /** "저장(하트)" 한 장소들 — 좌표가 있는 것만 지도에 찍힌다 */
    favorites: List<FavoritePlace> = emptyList(),
    onFavoriteClick: (FavoritePlace) -> Unit = {},
    /** 전시회 — 화장실처럼 좌표가 없어서 기관명을 지오코딩한 좌표를 쓴다 */
    exhibitions: List<ExhibitionMapMarker> = emptyList(),
    onExhibitionClick: (ExhibitionMapMarker) -> Unit = {},
    /** 자전거 사고 다발 구역 — 마커가 아니라 그 지점 중심의 반투명 원으로 그린다 */
    bicycleZones: List<BicycleAccidentZone> = emptyList(),
    onBicycleZoneClick: (BicycleAccidentZone) -> Unit = {},
    /** 마트(슈퍼마켓)/편의점 — 입덧 등으로 급하게 뭔가 사야 할 때 근처 것만 걸어갈 만한 반경으로 보여준다 */
    martSpots: List<MartSpot> = emptyList(),
    onMartClick: (MartSpot) -> Unit = {},
    onPlaceClusterClick: (String, List<TourPlace>) -> Unit = { _, _ -> },
    onHospitalClusterClick: (String, List<HospitalMarker>) -> Unit = { _, _ -> },
    onRestroomClusterClick: (String, List<RestroomMapMarker>) -> Unit = { _, _ -> },
    onMartClusterClick: (String, List<MartSpot>) -> Unit = { _, _ -> },
    /** 마커도 클러스터도 아닌 지도 빈 곳을 탭했을 때 — 지금 선택된 걸 취소하는 데 쓴다 */
    onMapBackgroundClick: () -> Unit = {},
    selectedMarkerId: String? = null,
    /** 실제 GPS로 구한 "내 현위치" — 지역/검색 중심(포커스 마커)과는 별개로, 파란 점으로 표시한다 */
    myLocation: Pair<Double, Double>? = null,
    fitBoundsRequest: MapFitBoundsRequest? = null,
    recenterZoomRequest: MapRecenterZoomRequest? = null,
    onCameraMovedByUser: (Double, Double) -> Unit = { _, _ -> },
    /** 카메라가 멈출 때마다 현재 줌 레벨을 알려준다 */
    onZoomLevelChanged: (Int) -> Unit = {},
    onCameraIdle: (Double, Double, Int) -> Unit = { _, _, _ -> },
    /** 사용자가 손가락으로 지도를 누르고 있는 동안(드래그/핀치 시작~끝) true */
    onDragStateChanged: (Boolean) -> Unit = {},
    onError: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember { MapView(context) }

    var kakaoMap by remember { mutableStateOf<KakaoMap?>(null) }
    var placeLabels by remember { mutableStateOf<List<Label>>(emptyList()) }
    var hospitalLabels by remember { mutableStateOf<List<Label>>(emptyList()) }
    var restroomLabels by remember { mutableStateOf<List<Label>>(emptyList()) }
    var favoriteLabels by remember { mutableStateOf<List<Label>>(emptyList()) }
    var exhibitionLabels by remember { mutableStateOf<List<Label>>(emptyList()) }
    var bicycleZoneLabels by remember { mutableStateOf<List<Label>>(emptyList()) }
    var martLabels by remember { mutableStateOf<List<Label>>(emptyList()) }
    var focusLabel by remember { mutableStateOf<Label?>(null) }
    var myLocationLabel by remember { mutableStateOf<Label?>(null) }
    var zoomLevel by remember { mutableStateOf(15) }

    var isUserTouching by remember { mutableStateOf(false) }
    var dragSettleExpected by remember { mutableStateOf(false) }

    var locationPulse by remember { mutableStateOf(false) }
    LaunchedEffect(myLocation != null) {
        if (myLocation == null) return@LaunchedEffect
        while (true) {
            delay(700)
            locationPulse = !locationPulse
        }
    }

    var bicycleZonePulse by remember { mutableStateOf(false) }
    LaunchedEffect(bicycleZones.isNotEmpty()) {
        if (bicycleZones.isEmpty()) return@LaunchedEffect
        while (true) {
            delay(600)
            bicycleZonePulse = !bicycleZonePulse
        }
    }
    val nameTextStyle = remember { LabelTextStyle.from(28, Color.parseColor("#333333")) }
    val clusterTextStyle = remember { LabelTextStyle.from(24, Color.parseColor("#333333")) }

    val currentOnCameraMovedByUser by rememberUpdatedState(onCameraMovedByUser)
    val currentOnZoomLevelChanged by rememberUpdatedState(onZoomLevelChanged)
    val currentOnDragStateChanged by rememberUpdatedState(onDragStateChanged)
    val currentOnCameraIdle by rememberUpdatedState(onCameraIdle)

    // 태그 하나로 여러 레이어를 구분해야 해서 접두어를 붙인다
    val currentPlacesById by rememberUpdatedState(places.associateBy { it.id })
    val currentHospitalsById by rememberUpdatedState(hospitals.associateBy { it.id })
    val currentRestroomsById by rememberUpdatedState(restrooms.associateBy { it.id })
    val currentFavoritesById by rememberUpdatedState(favorites.associateBy { it.id })
    val currentExhibitionsById by rememberUpdatedState(exhibitions.associateBy { it.id })
    val currentOnExhibitionClick by rememberUpdatedState(onExhibitionClick)
    val currentBicycleZonesById by rememberUpdatedState(bicycleZones.associateBy { it.id })
    val currentMartsById by rememberUpdatedState(martSpots.associateBy { it.id })
    val currentOnPlaceClick by rememberUpdatedState(onPlaceClick)
    val currentOnHospitalClick by rememberUpdatedState(onHospitalClick)
    val currentOnRestroomClick by rememberUpdatedState(onRestroomClick)
    val currentOnFavoriteClick by rememberUpdatedState(onFavoriteClick)
    val currentOnBicycleZoneClick by rememberUpdatedState(onBicycleZoneClick)
    val currentOnMartClick by rememberUpdatedState(onMartClick)
    val currentOnPlaceClusterClick by rememberUpdatedState(onPlaceClusterClick)
    val currentOnHospitalClusterClick by rememberUpdatedState(onHospitalClusterClick)
    val currentOnRestroomClusterClick by rememberUpdatedState(onRestroomClusterClick)
    val currentOnMartClusterClick by rememberUpdatedState(onMartClusterClick)
    val currentOnMapBackgroundClick by rememberUpdatedState(onMapBackgroundClick)
    // 클러스터 배지를 탭했을 때 "그 안에 뭐가 묶여있었는지" 돌려주기 위해 태그별 원본 항목 목록을 들고 있는다
    var clusterItemsByTag by remember { mutableStateOf<Map<String, List<TourPlace>>>(emptyMap()) }
    var hospitalClusterItemsByTag by remember { mutableStateOf<Map<String, List<HospitalMarker>>>(emptyMap()) }
    var restroomClusterItemsByTag by remember { mutableStateOf<Map<String, List<RestroomMapMarker>>>(emptyMap()) }
    var martClusterItemsByTag by remember { mutableStateOf<Map<String, List<MartSpot>>>(emptyMap()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.resume()
                Lifecycle.Event.ON_PAUSE -> mapView.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { viewContext ->
            mapView.start(
                object : MapLifeCycleCallback() {
                    override fun onMapDestroy() {}
                    override fun onMapError(error: Exception) {
                        onError(error.message ?: "지도를 불러오지 못했어요")
                    }
                },
                object : KakaoMapReadyCallback() {
                    override fun onMapReady(map: KakaoMap) {
                        map.setOnLabelClickListener { movedMap, _, label ->
                            when (val tag = label.tag as? String) {
                                null -> Unit
                                else -> when {
                                    tag.startsWith("place:") ->
                                        currentPlacesById[tag.removePrefix("place:")]?.let(currentOnPlaceClick)
                                    tag.startsWith("hosp:") ->
                                        currentHospitalsById[tag.removePrefix("hosp:")]?.let(currentOnHospitalClick)
                                    tag.startsWith("wc:") ->
                                        currentRestroomsById[tag.removePrefix("wc:")]?.let(currentOnRestroomClick)
                                    tag.startsWith("fav:") ->
                                        currentFavoritesById[tag.removePrefix("fav:")]?.let(currentOnFavoriteClick)
                                    tag.startsWith("bike:") ->
                                        currentBicycleZonesById[tag.removePrefix("bike:")]?.let(currentOnBicycleZoneClick)
                                    tag.startsWith("mart:") ->
                                        currentMartsById[tag.removePrefix("mart:")]?.let(currentOnMartClick)
                                    tag.startsWith("exh:") ->
                                        currentExhibitionsById[tag.removePrefix("exh:")]?.let(currentOnExhibitionClick)
                                    tag.startsWith("cluster:") ->
                                        clusterItemsByTag[tag]?.let { currentOnPlaceClusterClick(tag, it) }
                                    tag.startsWith("hospcluster:") ->
                                        hospitalClusterItemsByTag[tag]?.let { currentOnHospitalClusterClick(tag, it) }
                                    tag.startsWith("wccluster:") ->
                                        restroomClusterItemsByTag[tag]?.let { currentOnRestroomClusterClick(tag, it) }
                                    tag.startsWith("martcluster:") ->
                                        martClusterItemsByTag[tag]?.let { currentOnMartClusterClick(tag, it) }
                                }
                            }
                            true
                        }
                        // 마커도 클러스터도 아닌 지도 빈 곳을 탭하면 지금 선택된 걸 취소한다
                        map.setOnMapClickListener { _, _, _, _ ->
                            currentOnMapBackgroundClick()
                        }
                        map.setOnCameraMoveStartListener { _, _ ->
                            if (isUserTouching) dragSettleExpected = true
                        }
                        map.setOnCameraMoveEndListener { movedMap, _, _ ->
                            val pos = movedMap.cameraPosition
                            if (pos != null) {
                                zoomLevel = pos.zoomLevel
                                currentOnZoomLevelChanged(pos.zoomLevel)
                                currentOnCameraIdle(pos.position.latitude, pos.position.longitude, pos.zoomLevel)
                            }
                            if (dragSettleExpected && !isUserTouching) {
                                dragSettleExpected = false
                                if (pos != null) currentOnCameraMovedByUser(pos.position.latitude, pos.position.longitude)
                            }
                        }
                        map.cameraPosition?.let {
                            currentOnZoomLevelChanged(it.zoomLevel)
                            currentOnCameraIdle(it.position.latitude, it.position.longitude, it.zoomLevel)
                        }
                        kakaoMap = map
                    }
                }
            )
            TouchTrackingFrameLayout(viewContext).apply {
                addView(
                    mapView,
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT
                )
                // 손가락이 눌리고 떼지는 순간을 그대로 "드래그 중" 상태로 쓴다
                onTouchStateChanged = { touching ->
                    isUserTouching = touching
                    currentOnDragStateChanged(touching)
                }
            }
        }
    )

    LaunchedEffect(latitude, longitude, kakaoMap) {
        val map = kakaoMap ?: return@LaunchedEffect
        val position = LatLng.from(latitude, longitude)
        map.moveCamera(CameraUpdateFactory.newCenterPosition(position), CameraAnimation.from(CAMERA_ANIMATION_MS))

        val layer = map.labelManager?.layer ?: return@LaunchedEffect
        focusLabel?.let { layer.remove(it) }
        focusLabel = layer.addLabel(LabelOptions.from(position))
    }

    LaunchedEffect(fitBoundsRequest, kakaoMap) {
        val map = kakaoMap ?: return@LaunchedEffect
        val request = fitBoundsRequest ?: return@LaunchedEffect
        val points = request.points.map { (lat, lon) -> LatLng.from(lat, lon) }
        if (points.isEmpty()) return@LaunchedEffect
        val update = if (points.size == 1) {
            CameraUpdateFactory.newCenterPosition(points.first())
        } else {
            CameraUpdateFactory.fitMapPoints(points.toTypedArray(), 200, 16)
        }
        map.moveCamera(update, CameraAnimation.from(CAMERA_ANIMATION_MS))
    }

    // "내 위치로 이동" 버튼 전용 — 줌 아웃된 상태로 눌러도 그 지점으로 확대하면서 이동한다
    LaunchedEffect(recenterZoomRequest, kakaoMap) {
        val map = kakaoMap ?: return@LaunchedEffect
        val request = recenterZoomRequest ?: return@LaunchedEffect
        map.moveCamera(
            CameraUpdateFactory.newCenterPosition(LatLng.from(request.latitude, request.longitude), request.zoomLevel),
            CameraAnimation.from(CAMERA_ANIMATION_MS)
        )
    }

    // 내 현위치(GPS) 파란 점
    LaunchedEffect(myLocation, locationPulse, kakaoMap) {
        val layer = kakaoMap?.labelManager?.layer ?: return@LaunchedEffect
        myLocationLabel?.let { layer.remove(it) }
        myLocationLabel = myLocation?.let { (lat, lon) ->
            layer.addLabel(
                LabelOptions.from(LatLng.from(lat, lon))
                    .setClickable(false)
                    .setStyles(iconStyle(MapMarkerBitmaps.getLocationDot(pulse = locationPulse)))
            )
        }
    }

    LaunchedEffect(places, placeStyles, defaultPlaceStyle, zoomLevel, selectedMarkerId, kakaoMap) {
        val layer = kakaoMap?.labelManager?.layer ?: return@LaunchedEffect
        if (placeLabels.isNotEmpty()) {
            layer.remove(*placeLabels.toTypedArray())
        }
        val clusters = clusterTourPlaces(places, zoomLevel)
        val newClusterItems = mutableMapOf<String, List<TourPlace>>()
        val options = clusters.mapIndexedNotNull { index, cluster ->
            if (cluster.places.size == 1) {
                val place = cluster.places.first()
                val lat = place.latitude ?: return@mapIndexedNotNull null
                val lon = place.longitude ?: return@mapIndexedNotNull null
                val (colorHex, emoji) = placeStyles[place.id] ?: defaultPlaceStyle
                val isSelected = place.id == selectedMarkerId
                val bitmap = MapMarkerBitmaps.get(context, colorHex, emoji, isSelected)
                val styles = if (place.title.isNotBlank()) {
                    iconStyleWithText(bitmap, nameTextStyle)
                } else {
                    iconStyle(bitmap)
                }
                LabelOptions.from(LatLng.from(lat, lon))
                    .setTag("place:${place.id}")
                    .setClickable(true)
                    .setStyles(styles)
                    .let { opt -> if (place.title.isNotBlank()) opt.setTexts(LabelTextBuilder().setTexts(place.title)) else opt }
            } else {
                val tag = "cluster:$index"
                newClusterItems[tag] = cluster.places
                val clusterColorHex = (placeStyles[cluster.places.first().id] ?: defaultPlaceStyle).first
                val bitmap = MapMarkerBitmaps.getCluster(cluster.places.size, selected = tag == selectedMarkerId, colorHex = clusterColorHex)
                LabelOptions.from(LatLng.from(cluster.centerLat, cluster.centerLon))
                    .setTag(tag)
                    .setClickable(true)
                    .setStyles(iconStyleWithText(bitmap, clusterTextStyle))
                    .setTexts(LabelTextBuilder().setTexts("여러개의 장소"))
            }
        }
        clusterItemsByTag = newClusterItems
        placeLabels = if (options.isNotEmpty()) layer.addLabels(options).toList() else emptyList()
    }

    // 병원 레이어 — "🏥 병원" 토글을 켰을 때만 hospitals가 채워져서 여기서 마커를 찍는다
    LaunchedEffect(hospitals, selectedMarkerId, zoomLevel, kakaoMap) {
        val layer = kakaoMap?.labelManager?.layer ?: return@LaunchedEffect
        if (hospitalLabels.isNotEmpty()) {
            layer.remove(*hospitalLabels.toTypedArray())
        }
        val clusters = clusterByLocation(hospitals, zoomLevel, { it.latitude }, { it.longitude })
        val newClusterItems = mutableMapOf<String, List<HospitalMarker>>()
        val options = clusters.mapIndexed { index, cluster ->
            if (cluster.items.size == 1) {
                val hospital = cluster.items.first()
                val bitmap = MapMarkerBitmaps.get(context, "#E5484D", "🏥", hospital.id == selectedMarkerId)
                LabelOptions.from(LatLng.from(hospital.latitude, hospital.longitude))
                    .setTag("hosp:${hospital.id}")
                    .setClickable(true)
                    .setStyles(iconStyle(bitmap))
            } else {
                val tag = "hospcluster:$index"
                newClusterItems[tag] = cluster.items
                val bitmap = MapMarkerBitmaps.getCluster(cluster.items.size, selected = tag == selectedMarkerId, colorHex = "#E5484D")
                LabelOptions.from(LatLng.from(cluster.centerLat, cluster.centerLon))
                    .setTag(tag)
                    .setClickable(true)
                    .setStyles(iconStyleWithText(bitmap, clusterTextStyle))
                    .setTexts(LabelTextBuilder().setTexts("여러 병원"))
            }
        }
        hospitalClusterItemsByTag = newClusterItems
        hospitalLabels = if (options.isNotEmpty()) layer.addLabels(options).toList() else emptyList()
    }

    // 화장실 레이어 — "🚻 화장실" 토글 켰을 때. 병원과 동일하게 겹치면 숫자 클러스터로 묶는다
    LaunchedEffect(restrooms, selectedMarkerId, zoomLevel, kakaoMap) {
        val layer = kakaoMap?.labelManager?.layer ?: return@LaunchedEffect
        if (restroomLabels.isNotEmpty()) {
            layer.remove(*restroomLabels.toTypedArray())
        }
        val clusters = clusterByLocation(restrooms, zoomLevel, { it.latitude }, { it.longitude })
        val newClusterItems = mutableMapOf<String, List<RestroomMapMarker>>()
        val options = clusters.mapIndexed { index, cluster ->
            if (cluster.items.size == 1) {
                val restroom = cluster.items.first()
                val bitmap = MapMarkerBitmaps.get(context, "#3AA0D9", "🚻", restroom.id == selectedMarkerId)
                LabelOptions.from(LatLng.from(restroom.latitude, restroom.longitude))
                    .setTag("wc:${restroom.id}")
                    .setClickable(true)
                    .setStyles(iconStyle(bitmap))
            } else {
                val tag = "wccluster:$index"
                newClusterItems[tag] = cluster.items
                val selected = cluster.items.any { it.id == selectedMarkerId }
                val bitmap = MapMarkerBitmaps.getCluster(cluster.items.size, selected = selected, colorHex = "#3AA0D9")
                LabelOptions.from(LatLng.from(cluster.centerLat, cluster.centerLon))
                    .setTag(tag)
                    .setClickable(true)
                    .setStyles(iconStyleWithText(bitmap, clusterTextStyle))
                    .setTexts(LabelTextBuilder().setTexts("여러 화장실"))
            }
        }
        restroomClusterItemsByTag = newClusterItems
        restroomLabels = if (options.isNotEmpty()) layer.addLabels(options).toList() else emptyList()
    }

    // 즐겨찾기("저장") 레이어 — 좌표가 있는 것만 찍힌다
    LaunchedEffect(favorites, selectedMarkerId, kakaoMap) {
        val layer = kakaoMap?.labelManager?.layer ?: return@LaunchedEffect
        if (favoriteLabels.isNotEmpty()) {
            layer.remove(*favoriteLabels.toTypedArray())
        }
        val options = favorites.mapNotNull { favorite ->
            val lat = favorite.latitude ?: return@mapNotNull null
            val lon = favorite.longitude ?: return@mapNotNull null
            val bitmap = MapMarkerBitmaps.get(context, "#FF4D6D", "❤️", favorite.id == selectedMarkerId)
            LabelOptions.from(LatLng.from(lat, lon))
                .setTag("fav:${favorite.id}")
                .setClickable(true)
                .setStyles(iconStyle(bitmap))
        }
        favoriteLabels = if (options.isNotEmpty()) layer.addLabels(options).toList() else emptyList()
    }

    // 전시회 레이어 — 기관 단위로 이미 묶여서 오기 때문에 화장실/병원처럼 따로 클러스터링할 필요가 없다
    LaunchedEffect(exhibitions, selectedMarkerId, kakaoMap) {
        val layer = kakaoMap?.labelManager?.layer ?: return@LaunchedEffect
        if (exhibitionLabels.isNotEmpty()) {
            layer.remove(*exhibitionLabels.toTypedArray())
        }
        val options = exhibitions.map { marker ->
            val bitmap = MapMarkerBitmaps.get(context, "#8B5CF6", "🖼️", marker.id == selectedMarkerId)
            LabelOptions.from(LatLng.from(marker.latitude, marker.longitude))
                .setTag("exh:${marker.id}")
                .setClickable(true)
                .setStyles(iconStyle(bitmap))
        }
        exhibitionLabels = if (options.isNotEmpty()) layer.addLabels(options).toList() else emptyList()
    }

    LaunchedEffect(bicycleZones, zoomLevel, selectedMarkerId, bicycleZonePulse, kakaoMap) {
        val map = kakaoMap ?: return@LaunchedEffect
        val layer = map.labelManager?.layer ?: return@LaunchedEffect
        if (bicycleZoneLabels.isNotEmpty()) {
            layer.remove(*bicycleZoneLabels.toTypedArray())
        }
        val showAsIcon = zoomLevel >= BICYCLE_ZONE_ICON_ZOOM_LEVEL
        val options = bicycleZones.map { zone ->
            val radiusPx = (120.0 / metersPerPixel(zone.latitude, zoomLevel)).toInt().coerceIn(22, 200)
            val bitmap = if (showAsIcon) {
                // 아이콘 모드에서도 원 반경(radiusPx)은 실제 반경(120m)을 줌에 맞게 그대로 키운다
                MapMarkerBitmaps.getPulsingWarningZone(
                    radiusPx = radiusPx.coerceAtLeast(34),
                    iconSizePx = 32,
                    pulse = bicycleZonePulse,
                    selected = zone.id == selectedMarkerId
                )
            } else {
                MapMarkerBitmaps.getTranslucentCircle(radiusPx)
            }
            LabelOptions.from(LatLng.from(zone.latitude, zone.longitude))
                .setTag("bike:${zone.id}")
                .setClickable(true)
                .setStyles(iconStyle(bitmap))
        }
        bicycleZoneLabels = if (options.isNotEmpty()) layer.addLabels(options).toList() else emptyList()
    }

    LaunchedEffect(martSpots, selectedMarkerId, zoomLevel, kakaoMap) {
        val layer = kakaoMap?.labelManager?.layer ?: return@LaunchedEffect
        if (martLabels.isNotEmpty()) {
            layer.remove(*martLabels.toTypedArray())
        }
        val clusters = clusterByLocation(martSpots, zoomLevel, { it.latitude }, { it.longitude })
        val newClusterItems = mutableMapOf<String, List<MartSpot>>()
        val options = clusters.mapIndexed { index, cluster ->
            if (cluster.items.size == 1) {
                val spot = cluster.items.first()
                val (colorHex, emoji) = when (spot.category) {
                    MartCategory.SUPERMARKET -> "#EC407A" to "🛒"
                    MartCategory.CONVENIENCE -> "#34C759" to "🏪"
                    MartCategory.PRODUCE -> "#8BC34A" to "🍎"
                    MartCategory.MARKET -> "#EC407A" to "🏬"
                    MartCategory.PHARMACY -> "#00A86B" to "💊"
                }
                val bitmap = MapMarkerBitmaps.get(context, colorHex, emoji, spot.id == selectedMarkerId)
                LabelOptions.from(LatLng.from(spot.latitude, spot.longitude))
                    .setTag("mart:${spot.id}")
                    .setClickable(true)
                    .setStyles(iconStyle(bitmap))
            } else {
                val tag = "martcluster:$index"
                newClusterItems[tag] = cluster.items
                val bitmap = MapMarkerBitmaps.getCluster(cluster.items.size, selected = tag == selectedMarkerId, colorHex = "#EC407A")
                LabelOptions.from(LatLng.from(cluster.centerLat, cluster.centerLon))
                    .setTag(tag)
                    .setClickable(true)
                    .setStyles(iconStyleWithText(bitmap, clusterTextStyle))
                    .setTexts(LabelTextBuilder().setTexts("여러 마트/편의점"))
            }
        }
        martClusterItemsByTag = newClusterItems
        martLabels = if (options.isNotEmpty()) layer.addLabels(options).toList() else emptyList()
    }
}
