package com.example.baby_trip_finall.data.tour

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.baby_trip_finall.auth.CurrentUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.gson.Gson
import java.util.UUID

object DraftCourseHolder {
    var current: SavedCourse? by mutableStateOf(null)
}

/** 저장한 코스 안에 들어가는 TourAPI 장소 하나 */
data class SavedCoursePlace(
    val title: String,
    val address: String,
    val imageUrl: String?,
    val latitude: Double?,
    val longitude: Double?,
    val contentId: String,
    val contentTypeId: String
)

/** 지도 탭 "저장한 코스 보기"에서 마커로 찍기 위해 [TourPlace]로 되돌린다 */
fun SavedCoursePlace.toTourPlace(): TourPlace = TourPlace(
    id = contentId,
    contentTypeId = contentTypeId,
    title = title,
    address = address,
    imageUrl = imageUrl,
    tel = null,
    latitude = latitude,
    longitude = longitude,
    subCategory = null
)

/** [TourPlace] → [SavedCoursePlace] */
fun TourPlace.toSavedCoursePlace() = SavedCoursePlace(
    title = title, address = address, imageUrl = imageUrl,
    latitude = latitude, longitude = longitude, contentId = id, contentTypeId = contentTypeId
)

fun DraftCourseHolder.addPlace(place: TourPlace, category: TourCategory) {
    val course = current ?: return
    val saved = place.toSavedCoursePlace()
    current = when (category) {
        TourCategory.FOOD -> if (course.food.any { it.contentId == saved.contentId }) course else course.copy(food = course.food + saved)
        TourCategory.CAFE -> if (course.cafes.any { it.contentId == saved.contentId }) course else course.copy(cafes = course.cafes + saved)
        TourCategory.STAY -> if (course.stays.any { it.contentId == saved.contentId }) course else course.copy(stays = course.stays + saved)
        else -> if (course.moreAttractions.any { it.contentId == saved.contentId }) course else course.copy(moreAttractions = course.moreAttractions + saved)
    }
}

/** 이미 이 여행(draft)에 들어있는 장소인지 — 카드에 "추가됨"으로 보여줄지 판단용 */
fun DraftCourseHolder.contains(placeId: String): Boolean {
    val course = current ?: return false
    return course.destination.contentId == placeId ||
        course.moreAttractions.any { it.contentId == placeId } ||
        course.stays.any { it.contentId == placeId } ||
        course.cafes.any { it.contentId == placeId } ||
        course.food.any { it.contentId == placeId }
}

data class SavedCourseRestroom(val name: String, val address: String, val latitude: Double? = null, val longitude: Double? = null)

/** 저장한 코스 안의 편의점/과일가게 하나(입덧 심함일 때만 채워진다) */
data class SavedCourseMart(val name: String, val address: String, val isProduce: Boolean, val latitude: Double? = null, val longitude: Double? = null)

/** 참고용으로 같이 보여주는 두루누비 걷기 코스 하나 */
data class SavedCourseWalkingCourse(val name: String, val distanceKm: Double?, val durationMinutes: Int?, val level: Int?)

/** 이동 중간에 쉬어가면 좋은 지점 — 화장실/카페가 근처에 있으면 채워진다 */
data class SavedCourseRestStop(
    val restroomName: String?,
    val restroomLatitude: Double? = null,
    val restroomLongitude: Double? = null,
    val cafeName: String?,
    val cafeLatitude: Double? = null,
    val cafeLongitude: Double? = null
)

/** 콩알이 채팅 추천 결과 화면에서 "이 코스 저장하기"로 저장한 코스 하나 */
data class SavedCourse(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val savedAt: Long = System.currentTimeMillis(),
    val destination: SavedCoursePlace,
    val moreAttractions: List<SavedCoursePlace> = emptyList(),
    val stays: List<SavedCoursePlace> = emptyList(),
    val cafes: List<SavedCoursePlace> = emptyList(),
    val food: List<SavedCoursePlace> = emptyList(),
    val restrooms: List<SavedCourseRestroom> = emptyList(),
    val convenienceStores: List<SavedCourseMart> = emptyList(),
    val hospitalName: String?,
    val hospitalAddress: String?,
    val hospitalTel: String?,
    val hospitalLatitude: Double? = null,
    val hospitalLongitude: Double? = null,
    /** null=모름(정보미제공), true/false=지금 분만 가능한지 */
    val hospitalCanDeliver: Boolean?,
    /** 목적지 근처에 사고 다발 구역이 있었으면 그 지점 설명(+좌표), 없었으면 null */
    val dangerZoneNote: String?,
    val dangerZoneLatitude: Double? = null,
    val dangerZoneLongitude: Double? = null,
    val dangerZoneOccurrenceCount: Int? = null,
    /** 목적지 근처 약국 하나(있으면) */
    val pharmacyName: String? = null,
    val pharmacyAddress: String? = null,
    val pharmacyLatitude: Double? = null,
    val pharmacyLongitude: Double? = null,
    /** "가볍게 걷고 싶어요"를 고르고 두루누비에 이 지역 걷기 코스가 있으면 참고용으로 같이 담아둔다 */
    val walkingCourses: List<SavedCourseWalkingCourse> = emptyList(),
    val restStop: SavedCourseRestStop? = null
)

/** "이 코스 저장하기" 기능 */
object SavedCourseStore {
    private val gson = Gson()
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    private var cache: List<SavedCourse> by mutableStateOf(emptyList())
    private var listener: ListenerRegistration? = null
    private var listeningUid: String? = null

    private fun collection(uid: String) = firestore.collection("users").document(uid).collection("savedCourses")

    private fun ensureSynced(context: Context) {
        val uid = CurrentUser.uid(context) ?: return
        if (listeningUid == uid) return
        listener?.remove()
        cache = emptyList()
        listeningUid = uid
        val ref = collection(uid)
        listener = ref.addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                cache = snapshot.documents.mapNotNull { it.data?.toSavedCourse() }
            }
        }
    }

    fun getAll(context: Context): List<SavedCourse> {
        ensureSynced(context)
        return cache.sortedByDescending { it.savedAt }
    }

    fun get(context: Context, id: String): SavedCourse? = getAll(context).firstOrNull { it.id == id }

    fun save(context: Context, course: SavedCourse) {
        val uid = CurrentUser.uid(context) ?: return
        ensureSynced(context)
        cache = cache.filterNot { it.id == course.id } + course
        collection(uid).document(course.id).set(course.toFirestoreMap())
    }

    fun remove(context: Context, id: String) {
        val uid = CurrentUser.uid(context) ?: return
        ensureSynced(context)
        cache = cache.filterNot { it.id == id }
        collection(uid).document(id).delete()
    }

    private fun SavedCourse.toFirestoreMap(): Map<String, Any?> {
        @Suppress("UNCHECKED_CAST")
        return gson.fromJson(gson.toJson(this), Map::class.java) as Map<String, Any?>
    }

    private fun Map<String, Any?>.toSavedCourse(): SavedCourse? = runCatching {
        gson.fromJson(gson.toJson(this), SavedCourse::class.java)
    }.getOrNull()
}
