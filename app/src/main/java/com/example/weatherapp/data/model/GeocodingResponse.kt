package com.example.weatherapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data class untuk mapping response API Geocoding.
 */
data class GeocodingResponse(
    @SerializedName("results")
    val results: List<GeocodingResult>?
)

data class GeocodingResult(
    @SerializedName("name")
    val name: String,
    @SerializedName("latitude")
    val latitude: Double,
    @SerializedName("longitude")
    val longitude: Double,
    @SerializedName("admin1")
    val admin1: String?,
    @SerializedName("country")
    val country: String?
)
