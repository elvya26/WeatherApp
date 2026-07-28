package com.example.weatherapp.data.repository

import com.example.weatherapp.data.api.RetrofitInstance
import com.example.weatherapp.data.model.DayForecast
import com.example.weatherapp.data.model.GeocodingResult
import com.example.weatherapp.data.model.HourForecast

/**
 * Repository untuk mengambil data cuaca dari API dan melakukan transformasi data.
 */
class WeatherRepository {
    private val api = RetrofitInstance.api
    private val geocodingApi = RetrofitInstance.geocodingApi

    /**
     * Mencari koordinat kota berdasarkan nama.
     */
    suspend fun searchCity(name: String): GeocodingResult? {
        val response = geocodingApi.searchCity(name)
        return response.results?.firstOrNull()
    }

    /**
     * Mengambil ramalan cuaca dan mengubahnya menjadi format yang ramah UI.
     */
    suspend fun getWeatherForecast(lat: Double, lon: Double): List<DayForecast> {
        val response = api.getForecast(latitude = lat, longitude = lon)
        val daily = response.daily
        val hourly = response.hourly

        // Transformasi dari parallel arrays ke list of DayForecast
        return daily.time.mapIndexed { index, time ->
            val dateStr = time
            val dayHourlyData = hourly?.let { h ->
                h.time.mapIndexedNotNull { hIndex, hTime ->
                    if (hTime.startsWith(dateStr)) {
                        HourForecast(
                            time = hTime,
                            temperature = h.temperature2m[hIndex]
                        )
                    } else null
                }
            } ?: emptyList()

            DayForecast(
                date = dateStr,
                tempMax = daily.temperatureMax[index],
                tempMin = daily.temperatureMin[index],
                precipitationSum = daily.precipitationSum[index],
                precipitationProbability = daily.precipitationProbabilityMax[index],
                hourlyData = dayHourlyData
            )
        }
    }
}
