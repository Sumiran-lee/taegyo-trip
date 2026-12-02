package com.example.baby_trip_finall.data.tour

import com.google.gson.Gson
import com.google.gson.JsonObject

private val gson = Gson()

/** [TourApiResponse]의 body.items에서 실제 아이템 리스트를 안전하게 꺼낸다 */
internal inline fun <reified T> extractItems(response: TourApiResponse): List<T> {
    val items = response.response.body.items ?: return emptyList()
    if (items.isJsonNull || items.isJsonPrimitive) return emptyList()

    val itemElement = items.asJsonObject.get("item") ?: return emptyList()
    return when {
        itemElement.isJsonArray -> itemElement.asJsonArray.map { gson.fromJson(it, T::class.java) }
        itemElement.isJsonObject -> listOf(gson.fromJson(itemElement, T::class.java))
        else -> emptyList()
    }
}

internal fun extractRawItems(response: TourApiResponse): List<JsonObject> {
    val items = response.response.body.items ?: return emptyList()
    if (items.isJsonNull || items.isJsonPrimitive) return emptyList()

    val itemElement = items.asJsonObject.get("item") ?: return emptyList()
    return when {
        itemElement.isJsonArray -> itemElement.asJsonArray.map { it.asJsonObject }
        itemElement.isJsonObject -> listOf(itemElement.asJsonObject)
        else -> emptyList()
    }
}

/** [JsonObject]에서 문자열 필드를 안전하게 꺼낸다 */
internal fun JsonObject.stringField(key: String): String =
    get(key)?.takeIf { !it.isJsonNull }?.asString ?: ""
