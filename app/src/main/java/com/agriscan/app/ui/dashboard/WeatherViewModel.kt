package com.agriscan.app.ui.dashboard

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agriscan.app.data.weather.WeatherRepository
import com.agriscan.app.data.weather.WeatherResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import com.agriscan.app.R

data class WeatherUiState(
    val location: String = "",
    val temperature: String = "--",
    val date: String = "",
    val weatherIcon: String = "",
    val weatherDescription: String = "",
    val weatherCondition: String = "", // e.g., "Clear", "Rain", "Clouds"
    val windSpeed: Double = 0.0,
    val cloudCoverage: Int = 0,
    val sprayingConditionRes: Int = R.string.analyzing,
    val sprayingColor: Long = 0xFF94A3B8, // Default gray
    val sprayingReasonRes: Int = R.string.analyzing,
    val sprayingReasonArgs: List<Any> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class WeatherViewModel : ViewModel() {
    private val weatherRepository = WeatherRepository()
    
    private val _weatherState = MutableStateFlow(WeatherUiState())
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()
    
    fun fetchWeather(location: Location?) {
        if (location == null) {
            // Fallback to a default city if location is not available
            fetchWeatherByCity("London")
            return
        }
        
        viewModelScope.launch {
            _weatherState.value = _weatherState.value.copy(isLoading = true, error = null)
            
            val result = weatherRepository.getWeatherByLocation(
                location.latitude,
                location.longitude
            )
            
            result.fold(
                onSuccess = { weatherData ->
                    val sprayingData = calculateSprayingCondition(
                        weatherData.weather.firstOrNull()?.main ?: "",
                        weatherData.weather.firstOrNull()?.id ?: 800,
                        weatherData.wind?.speed ?: 0.0,
                        weatherData.clouds?.all ?: 0
                    )
                    
                    _weatherState.value = WeatherUiState(
                        location = weatherData.name,
                        temperature = "${weatherData.main.temp.toInt()}°C",
                        date = formatDate(weatherData.dt),
                        weatherIcon = weatherData.weather.firstOrNull()?.icon ?: "",
                        weatherDescription = weatherData.weather.firstOrNull()?.description ?: "",
                        weatherCondition = weatherData.weather.firstOrNull()?.main ?: "",
                        windSpeed = weatherData.wind?.speed ?: 0.0,
                        cloudCoverage = weatherData.clouds?.all ?: 0,
                        sprayingConditionRes = sprayingData.conditionRes,
                        sprayingColor = sprayingData.color,
                        sprayingReasonRes = sprayingData.reasonRes,
                        sprayingReasonArgs = sprayingData.reasonArgs,
                        isLoading = false
                    )
                },
                onFailure = { error ->
                    _weatherState.value = _weatherState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to fetch weather"
                    )
                    // Try fallback to city name
                    fetchWeatherByCity("London")
                }
            )
        }
    }
    
    fun fetchWeatherByCity(cityName: String) {
        viewModelScope.launch {
            _weatherState.value = _weatherState.value.copy(isLoading = true, error = null)
            
            val result = weatherRepository.getWeatherByCity(cityName)
            
            result.fold(
                onSuccess = { weatherData ->
                    val sprayingData = calculateSprayingCondition(
                        weatherData.weather.firstOrNull()?.main ?: "",
                        weatherData.weather.firstOrNull()?.id ?: 800,
                        weatherData.wind?.speed ?: 0.0,
                        weatherData.clouds?.all ?: 0
                    )
                    
                    _weatherState.value = WeatherUiState(
                        location = weatherData.name,
                        temperature = "${weatherData.main.temp.toInt()}°C",
                        date = formatDate(weatherData.dt),
                        weatherIcon = weatherData.weather.firstOrNull()?.icon ?: "",
                        weatherDescription = weatherData.weather.firstOrNull()?.description ?: "",
                        weatherCondition = weatherData.weather.firstOrNull()?.main ?: "",
                        windSpeed = weatherData.wind?.speed ?: 0.0,
                        cloudCoverage = weatherData.clouds?.all ?: 0,
                        sprayingConditionRes = sprayingData.conditionRes,
                        sprayingColor = sprayingData.color,
                        sprayingReasonRes = sprayingData.reasonRes,
                        sprayingReasonArgs = sprayingData.reasonArgs,
                        isLoading = false
                    )
                },
                onFailure = { error ->
                    _weatherState.value = _weatherState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to fetch weather"
                    )
                }
            )
        }
    }
    
    private fun formatDate(timestamp: Long): String {
        val sdf = java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp * 1000))
    }
    
    private fun calculateSprayingCondition(
        weatherMain: String,
        weatherId: Int,
        windSpeed: Double,
        cloudCoverage: Int
    ): SprayingData {
        // Weather ID ranges:
        // 200-299: Thunderstorm
        // 300-399: Drizzle
        // 500-599: Rain
        // 600-699: Snow
        // 700-799: Atmosphere (fog, mist, etc.)
        // 800: Clear
        // 801-804: Clouds
        
        return when {
            // Unfavorable conditions
            weatherId in 200..299 -> SprayingData(
                R.string.condition_unfavorable,
                0xFFEF4444,
                R.string.reason_thunderstorm
            )
            weatherId in 500..599 -> SprayingData(
                R.string.condition_unfavorable,
                0xFFEF4444,
                R.string.reason_rain
            )
            weatherId in 600..699 -> SprayingData(
                R.string.condition_unfavorable,
                0xFFEF4444,
                R.string.reason_snow
            )
            windSpeed > 25 -> SprayingData(
                R.string.condition_unfavorable,
                0xFFEF4444,
                R.string.reason_high_wind,
                listOf(windSpeed.toInt())
            )
            
            // Favorable conditions
            weatherId == 800 && windSpeed < 15 -> SprayingData(
                R.string.condition_favorable,
                0xFF10B981,
                R.string.reason_clear_sky
            )
            weatherId in 801..802 && windSpeed < 15 && cloudCoverage < 30 -> SprayingData(
                R.string.condition_favorable,
                0xFF10B981,
                R.string.reason_good_conditions
            )
            
            // Moderate conditions
            weatherId in 300..399 -> SprayingData(
                R.string.condition_moderate,
                0xFFF59E0B,
                R.string.reason_drizzle
            )
            weatherId in 700..799 -> SprayingData(
                R.string.condition_moderate,
                0xFFF59E0B,
                R.string.reason_mist
            )
            windSpeed in 15.0..25.0 -> SprayingData(
                R.string.condition_moderate,
                0xFFF59E0B,
                R.string.reason_moderate_wind,
                listOf(windSpeed.toInt())
            )
            cloudCoverage > 70 -> SprayingData(
                R.string.condition_moderate,
                0xFFF59E0B,
                R.string.reason_heavy_clouds
            )
            
            // Default moderate
            else -> SprayingData(
                R.string.condition_moderate,
                0xFFF59E0B,
                R.string.reason_check_local
            )
        }
    }
}

data class SprayingData(
    val conditionRes: Int,
    val color: Long,
    val reasonRes: Int,
    val reasonArgs: List<Any> = emptyList()
)

