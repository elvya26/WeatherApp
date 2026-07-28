package com.example.weatherapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.ui.state.WeatherUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel untuk mengelola state UI dan interaksi data pada halaman cuaca.
 */
class WeatherViewModel : ViewModel() {
    private val repository = WeatherRepository()

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState

    private var currentLat = -7.9797
    private var currentLon = 112.6304
    private var currentCityName = "Malang, Jawa Timur"

    init {
        fetchWeather()
    }

    /**
     * Mengambil data cuaca berdasarkan lokasi saat ini.
     */
    fun fetchWeather(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (!isRefresh) {
                _uiState.value = WeatherUiState.Loading
            } else {
                val currentState = _uiState.value
                if (currentState is WeatherUiState.Success) {
                    _uiState.value = currentState.copy(isRefreshing = true)
                }
            }

            try {
                val forecasts = repository.getWeatherForecast(currentLat, currentLon)
                _uiState.value = WeatherUiState.Success(currentCityName, forecasts)
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error(e.localizedMessage ?: "Terjadi kesalahan yang tidak diketahui")
            }
        }
    }

    /**
     * Mencari kota dan mengambil cuacanya.
     */
    fun searchAndFetchWeather(cityName: String) {
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            try {
                val city = repository.searchCity(cityName)
                if (city != null) {
                    currentLat = city.latitude
                    currentLon = city.longitude
                    currentCityName = "${city.name}${city.admin1?.let { ", $it" } ?: ""}"
                    fetchWeather()
                } else {
                    _uiState.value = WeatherUiState.Error("Kota '$cityName' tidak ditemukan")
                }
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error(e.localizedMessage ?: "Gagal mencari kota")
            }
        }
    }
}
