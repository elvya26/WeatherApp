package com.example.weatherapp.ui.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherapp.data.model.DayForecast
import com.example.weatherapp.data.model.HourForecast
import com.example.weatherapp.ui.state.WeatherUiState
import com.example.weatherapp.ui.viewmodel.WeatherViewModel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*

/**
 * Composable utama untuk menampilkan layar prakiraan cuaca.
 */
@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeatherScreen(viewModel: WeatherViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            val cityName = (uiState as? WeatherUiState.Success)?.cityName ?: "Prakiraan Cuaca"
            WeatherHeader(
                cityName = cityName,
                onSearch = { viewModel.searchAndFetchWeather(it) }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is WeatherUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is WeatherUiState.Success -> {
                    val pullRefreshState = rememberPullToRefreshState()
                    
                    PullToRefreshBox(
                        isRefreshing = state.isRefreshing,
                        onRefresh = { viewModel.fetchWeather(isRefresh = true) },
                        state = pullRefreshState,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        WeatherList(forecasts = state.forecasts)
                    }
                }
                is WeatherUiState.Error -> {
                    ErrorMessage(message = state.message) { viewModel.fetchWeather() }
                }
            }
        }
    }
}

/**
 * Bagian Header dengan gradasi biru langit, informasi lokasi, dan input pencarian.
 */
@Composable
fun WeatherHeader(cityName: String, onSearch: (String) -> Unit) {
    val skyBlueGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF2196F3), Color(0xFF64B5F6))
    )
    var searchQuery by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(skyBlueGradient)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Prakiraan Cuaca",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        
        // Input Pencarian
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Cari Kota...", color = Color.White.copy(alpha = 0.7f)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.White) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color.White,
                unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                cursorColor = Color.White
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                if (searchQuery.isNotBlank()) {
                    onSearch(searchQuery)
                    focusManager.clearFocus()
                }
            }),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = cityName,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * List untuk menampilkan kartu ramalan cuaca.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeatherList(forecasts: List<DayForecast>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(forecasts) { forecast ->
            WeatherCard(forecast)
        }
    }
}

/**
 * Kartu per hari yang menampilkan detail cuaca.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeatherCard(forecast: DayForecast) {
    val date = LocalDate.parse(forecast.date)
    val localeId = Locale("id", "ID")
    val dayName = date.dayOfWeek.getDisplayName(TextStyle.FULL, localeId)
    val formattedDate = "${date.dayOfMonth} ${date.month.getDisplayName(TextStyle.SHORT, localeId)} ${date.year}"
    
    var isExpanded by remember { mutableStateOf(false) }

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = dayName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(text = formattedDate, color = Color.Gray, fontSize = 14.sp)
                }
                
                val weatherIcon = when {
                    forecast.precipitationSum > 5.0 -> Icons.Default.Thunderstorm
                    forecast.precipitationSum < 1.0 -> Icons.Default.WbSunny
                    else -> Icons.Default.Cloud
                }
                Icon(
                    imageVector = weatherIcon,
                    contentDescription = null,
                    tint = if (forecast.precipitationSum < 1.0) Color(0xFFFFB300) else Color(0xFF1976D2),
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFF0F0F0))
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Thermostat, contentDescription = null, tint = Color.Red, modifier = Modifier.size(20.dp))
                    Text(text = "${forecast.tempMax}°", fontWeight = FontWeight.SemiBold, color = Color.Red)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.Thermostat, contentDescription = null, tint = Color.Blue, modifier = Modifier.size(20.dp))
                    Text(text = "${forecast.tempMin}°", fontWeight = FontWeight.SemiBold, color = Color.Blue)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color(0xFF2196F3), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "${forecast.precipitationSum} mm", fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Umbrella, contentDescription = null, tint = Color(0xFF673AB7), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Probabilitas Hujan: ${forecast.precipitationProbability}%", fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { forecast.precipitationProbability / 100f },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = Color(0xFF673AB7),
                trackColor = Color(0xFFEDE7F6),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )

            // Hourly Data Section
            AnimatedVisibility(visible = isExpanded) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Prakiraan Per Jam", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(forecast.hourlyData) { hour ->
                            HourlyItem(hour)
                        }
                    }
                }
            }
            
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.Gray
                )
            }
        }
    }
}

/**
 * Item kecil untuk menampilkan suhu per jam.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HourlyItem(hour: HourForecast) {
    val time = LocalDateTime.parse(hour.time, DateTimeFormatter.ISO_DATE_TIME)
    val formattedTime = time.format(DateTimeFormatter.ofPattern("HH:mm"))

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Text(text = formattedTime, fontSize = 12.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(4.dp))
        Icon(Icons.Default.WbCloudy, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color(0xFF1976D2))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "${hour.temperature}°", fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

/**
 * Tampilan pesan error jika pengambilan data gagal.
 */
@Composable
fun ErrorMessage(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Error, contentDescription = null, tint = Color.Red, modifier = Modifier.size(48.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = message, color = Color.Red, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text(text = "Coba Lagi")
        }
    }
}
