package com.example.weatherapp.data.api

import com.example.weatherapp.data.model.GeocodingResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interface Retrofit untuk mendefinisikan endpoint API Geocoding.
 */
interface GeocodingApiService {
    @GET("v1/search")
    suspend fun searchCity(
        @Query("name") name: String,
        @Query("count") count: Int = 1,
        @Query("language") language: String = "id"
    ): GeocodingResponse
}
