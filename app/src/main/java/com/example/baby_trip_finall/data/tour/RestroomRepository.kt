package com.example.baby_trip_finall.data.tour

import com.example.baby_trip_finall.BuildConfig

/** 지도 마커용 — Restroom은 좌표가 없어서, 주소를 지오코딩(Geocoder)해서 얻은 좌표를 더한 것 */
data class RestroomMapMarker(
    val id: String,
    val name: String,
    val address: String,
    val tel: String?,
    val latitude: Double,
    val longitude: Double
)

/** 화면에 보여줄 수 있게 다듬은 공중화장실 정보. 좌표는 없고 주소만 있다 */
data class Restroom(
    val name: String,
    val address: String,
    val openHours: String,
    val tel: String?,
    val hasDiaperChangingStation: Boolean,
    val diaperChangingLocation: String?,
    val hasEmergencyBell: Boolean,
    val hasAccessibleToilet: Boolean,
    val managingOrg: String?
)

object RestroomRepository {
    suspend fun getRestrooms(regionText: String): Result<List<Restroom>> {
        return try {
            val response = TourApiClient.service.getRestrooms(
                serviceKey = BuildConfig.TOUR_API_KEY,
                roadAddressLike = regionText,
                numOfRows = 50,
                pageNo = 1,
                returnType = "json"
            )
            val restrooms = extractRawItems(response)
                .map { it.toRestroom() }
                .filter { it.name.isNotBlank() }
            Result.success(restrooms)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun com.google.gson.JsonObject.toRestroom() = Restroom(
        name = stringField("RSTRM_NM"),
        address = stringField("LCTN_ROAD_NM_ADDR").ifBlank { stringField("LCTN_LOTNO_ADDR") },
        openHours = listOf(stringField("OPN_HR"), stringField("OPN_HR_DTL"))
            .filter { it.isNotBlank() }
            .joinToString(" "),
        tel = stringField("TELNO").takeIf { it.isNotBlank() },
        hasDiaperChangingStation = stringField("DIAP_EXCHCON_EN") == "Y",
        diaperChangingLocation = stringField("DIAP_EXCHCON_PLC").takeIf { it.isNotBlank() },
        hasEmergencyBell = stringField("EMRGNCBLL_INSTL_YN") == "Y",
        hasAccessibleToilet = (stringField("MALE_FRDBL_TOILT_CNT").toIntOrNull() ?: 0) > 0 ||
            (stringField("FEMALE_FRDBL_TOILT_CNT").toIntOrNull() ?: 0) > 0,
        managingOrg = stringField("MNG_INST_NM").takeIf { it.isNotBlank() }
    )
}
