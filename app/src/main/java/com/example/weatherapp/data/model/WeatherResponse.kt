package com.example.weatherapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data class untuk mapping response API cuaca harian dan per jam.
 */
data class WeatherResponse(
    @SerializedName("daily")
    val daily: DailyWeather,
    @SerializedName("hourly")
    val hourly: HourlyWeather? = null
)

/**
 * Data class untuk mapping objek 'daily' dari JSON response.
 */
data class DailyWeather(
    @SerializedName("time")
    val time: List<String>,
    @SerializedName("temperature_2m_max")
    val temperatureMax: List<Double>,
    @SerializedName("temperature_2m_min")
    val temperatureMin: List<Double>,
    @SerializedName("precipitation_sum")
    val precipitationSum: List<Double>,
    @SerializedName("precipitation_probability_max")
    val precipitationProbabilityMax: List<Int>
)

/**
 * Data class untuk mapping objek 'hourly' dari JSON response.
 */
data class HourlyWeather(
    @SerializedName("time")
    val time: List<String>,
    @SerializedName("temperature_2m")
    val temperature2m: List<Double>
)

/**
 * Data class UI-friendly hasil transformasi dari array paralel menjadi per hari.
 */
data class DayForecast(
    val date: String,
    val tempMax: Double,
    val tempMin: Double,
    val precipitationSum: Double,
    val precipitationProbability: Int,
    val hourlyData: List<HourForecast> = emptyList()
)

data class HourForecast(
    val time: String,
    val temperature: Double
)
