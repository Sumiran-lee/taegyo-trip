package com.example.baby_trip_finall.data.hospital

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

private object HospitalCacheStore {
    private const val PREFS_NAME = "hospital_cache"
    private val gson = Gson()

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun <T> get(context: Context, key: String, type: java.lang.reflect.Type): T? {
        val raw = prefs(context).getString(key, null) ?: return null
        return runCatching { gson.fromJson<T>(raw, type) }.getOrNull()
    }

    fun put(context: Context, key: String, value: Any) {
        runCatching {
            prefs(context).edit().putString(key, gson.toJson(value)).apply()
        }
    }
}

/** [HospitalDetail] 캐시 한 줄 — [fetchedAtMillis]로 얼마나 오래됐는지 판단한다 */
private data class HospitalDetailCacheEntry(
    val departments: List<String>,
    val hasEmergencyRoom: Boolean,
    val weeklyHours: Map<Int, List<String>>,
    val info: String?,
    val fetchedAtMillis: Long
)

/** [DeliveryCapacity] 캐시 한 줄 — "실시간" 값이라 훨씬 짧은 TTL로 쓴다 */
private data class DeliveryCapacityCacheEntry(
    val normalDelivery: Boolean?,
    val highRiskDelivery: Boolean?,
    val fetchedAtMillis: Long
)

private val hospitalDetailType = object : TypeToken<HospitalDetailCacheEntry>() {}.type
private val deliveryCapacityType = object : TypeToken<DeliveryCapacityCacheEntry>() {}.type

internal fun getCachedHospitalDetail(context: Context, hpid: String): Pair<HospitalDetail, Long>? {
    val entry = HospitalCacheStore.get<HospitalDetailCacheEntry>(context, "detail_$hpid", hospitalDetailType) ?: return null
    val weeklyHours = entry.weeklyHours.mapNotNull { (day, pair) ->
        if (pair.size == 2) day to (pair[0] to pair[1]) else null
    }.toMap()
    val detail = HospitalDetail(
        hpid = hpid,
        departments = entry.departments.toSet(),
        hasEmergencyRoom = entry.hasEmergencyRoom,
        weeklyHours = weeklyHours,
        info = entry.info
    )
    return detail to entry.fetchedAtMillis
}

internal fun putCachedHospitalDetail(context: Context, detail: HospitalDetail, fetchedAtMillis: Long) {
    val entry = HospitalDetailCacheEntry(
        departments = detail.departments.toList(),
        hasEmergencyRoom = detail.hasEmergencyRoom,
        weeklyHours = detail.weeklyHours.mapValues { (_, v) -> listOf(v.first, v.second) },
        info = detail.info,
        fetchedAtMillis = fetchedAtMillis
    )
    HospitalCacheStore.put(context, "detail_${detail.hpid}", entry)
}

internal fun getCachedDeliveryCapacity(context: Context, hpid: String): Pair<DeliveryCapacity, Long>? {
    val entry = HospitalCacheStore.get<DeliveryCapacityCacheEntry>(context, "delivery_$hpid", deliveryCapacityType) ?: return null
    return DeliveryCapacity(entry.normalDelivery, entry.highRiskDelivery) to entry.fetchedAtMillis
}

internal fun putCachedDeliveryCapacity(context: Context, hpid: String, capacity: DeliveryCapacity, fetchedAtMillis: Long) {
    val entry = DeliveryCapacityCacheEntry(capacity.normalDelivery, capacity.highRiskDelivery, fetchedAtMillis)
    HospitalCacheStore.put(context, "delivery_$hpid", entry)
}
