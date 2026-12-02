package com.example.baby_trip_finall.data.tour

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.baby_trip_finall.auth.CurrentUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.gson.Gson

/** "저장" 탭에 다시 불러오지 않고 바로 보여줄 수 있게, 하트를 누른 시점의 정보를 그대로 들고 있다 */
data class FavoritePlace(
    val id: String,
    val contentTypeId: String,
    val title: String,
    val address: String,
    val imageUrl: String?,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val sourceType: String? = null
)

/** "저장"(즐겨찾기) 기능 */
object FavoritesStore {
    private val gson = Gson()
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    private var cache: List<FavoritePlace> by mutableStateOf(emptyList())
    private var listener: ListenerRegistration? = null
    private var listeningUid: String? = null

    private fun collection(uid: String) = firestore.collection("users").document(uid).collection("savedPlaces")

    /** 로그인한 계정에 맞는 리스너가 아직 안 걸려있으면 새로 건다 */
    private fun ensureSynced(context: Context) {
        val uid = CurrentUser.uid(context) ?: return
        if (listeningUid == uid) return
        listener?.remove()
        cache = emptyList()
        listeningUid = uid
        val ref = collection(uid)
        listener = ref.addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                cache = snapshot.documents.mapNotNull { it.data?.toFavoritePlace() }
            }
        }
    }

    fun getAll(context: Context): List<FavoritePlace> {
        ensureSynced(context)
        return cache
    }

    fun isFavorite(context: Context, id: String): Boolean {
        ensureSynced(context)
        return cache.any { it.id == id }
    }

    /** 저장 상태를 뒤집고, 뒤집은 뒤의 상태(true=저장됨)를 돌려준다 */
    fun toggle(context: Context, place: FavoritePlace): Boolean {
        val uid = CurrentUser.uid(context) ?: return false
        ensureSynced(context)
        val alreadySaved = cache.any { it.id == place.id }
        cache = if (alreadySaved) cache.filterNot { it.id == place.id } else cache + place
        val docRef = collection(uid).document(place.id)
        if (alreadySaved) docRef.delete() else docRef.set(place.toFirestoreMap())
        return !alreadySaved
    }

    private fun FavoritePlace.toFirestoreMap(): Map<String, Any?> {
        @Suppress("UNCHECKED_CAST")
        return gson.fromJson(gson.toJson(this), Map::class.java) as Map<String, Any?>
    }

    private fun Map<String, Any?>.toFavoritePlace(): FavoritePlace? = runCatching {
        gson.fromJson(gson.toJson(this), FavoritePlace::class.java)
    }.getOrNull()
}

data class MapFocusRequest(
    val id: String,
    val contentTypeId: String,
    val title: String,
    val address: String,
    val imageUrl: String?,
    val latitude: Double,
    val longitude: Double,
    val token: Int
)

object MapFocusHolder {
    var pending: MapFocusRequest? by mutableStateOf(null)
    // "저장" 탭에서 넘어온 거면 지도 탭의 뒤로가기가 평소처럼 홈이 아니라 다시 "저장" 탭으로 돌아가야 한다
    var cameFromSaved: Boolean = false
    private var tokenSeq = 0
    fun request(
        id: String,
        contentTypeId: String,
        title: String,
        address: String,
        imageUrl: String?,
        latitude: Double,
        longitude: Double,
        fromSaved: Boolean = false
    ) {
        tokenSeq++
        pending = MapFocusRequest(id, contentTypeId, title, address, imageUrl, latitude, longitude, tokenSeq)
        cameFromSaved = fromSaved
    }
}
