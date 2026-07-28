package com.example.weatherapp.ui.state

import com.example.weatherapp.data.model.DayForecast

/**
 * Sealed class untuk merepresentasikan state UI pada halaman cuaca.
 */
sealed class WeatherUiState {
    object Loading : WeatherUiState()
    data class Success(
        val cityName: String,
        val forecasts: List<DayForecast>,
        val isRefreshing: Boolean = false
    ) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}
