package com.agriscan.app.data.weather

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class WeatherRepository {
    private val TAG = "WeatherRepository"
    
    // Primary: OpenWeatherMap API (requires API key)
    // Fallback: Open-Meteo API (free, no API key required)
    private val OPENWEATHER_API_KEY = "c5ad9bc04ff615b2f6b18d72cd2bde52"
    private val OPENWEATHER_BASE_URL = "https://api.openweathermap.org/data/2.5"
    private val OPENMETEO_BASE_URL = "https://api.open-meteo.com/v1/forecast"
    
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
                isLenient = true
            })
        }
        install(Logging) {
            level = LogLevel.INFO
        }
    }
    
    suspend fun getWeatherByLocation(lat: Double, lon: Double): Result<WeatherResponse> {
        // Try OpenWeatherMap first (if API key is valid)
        if (OPENWEATHER_API_KEY != "demo_key_replace_me" && OPENWEATHER_API_KEY.isNotEmpty()) {
            try {
                Log.d(TAG, "Attempting OpenWeatherMap API: lat=$lat, lon=$lon")
                
                val response = client.get("$OPENWEATHER_BASE_URL/weather") {
                    url {
                        parameters.append("lat", lat.toString())
                        parameters.append("lon", lon.toString())
                        parameters.append("appid", OPENWEATHER_API_KEY)
                        parameters.append("units", "metric")
                    }
                }
                
                if (response.status.value in 200..299) {
                    val weatherData = response.body<WeatherResponse>()
                    Log.d(TAG, "✅ OpenWeatherMap success: ${weatherData.name}, ${weatherData.main.temp}°C")
                    return Result.success(weatherData)
                } else {
                    Log.w(TAG, "OpenWeatherMap returned status: ${response.status.value}")
                }
            } catch (e: Exception) {
                Log.w(TAG, "OpenWeatherMap failed: ${e.message}, trying fallback...")
            }
        } else {
            Log.d(TAG, "OpenWeatherMap API key not configured, using Open-Meteo")
        }
        
        // Fallback to Open-Meteo (free, no API key required)
        try {
            Log.d(TAG, "Fetching from Open-Meteo API: lat=$lat, lon=$lon")
            
            val meteoResponse = client.get(OPENMETEO_BASE_URL) {
                url {
                    parameters.append("latitude", lat.toString())
                    parameters.append("longitude", lon.toString())
                    parameters.append("current", "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m,wind_direction_10m,cloud_cover")
                    parameters.append("timezone", "auto")
                }
            }
            
            if (meteoResponse.status.value in 200..299) {
                val meteoData = meteoResponse.body<OpenMeteoResponse>()
                val weatherData = convertMeteoToWeatherResponse(meteoData, lat, lon)
                Log.d(TAG, "✅ Open-Meteo success: ${weatherData.name}, ${weatherData.main.temp}°C")
                return Result.success(weatherData)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Open-Meteo also failed: ${e.message}")
        }
        
        // Last resort: return fallback data
        Log.w(TAG, "All weather APIs failed, using fallback data")
        return Result.success(createFallbackWeather(lat, lon))
    }
    
    suspend fun getWeatherByCity(cityName: String): Result<WeatherResponse> {
        // For city-based lookup, we'll use a geocoding approach
        // For now, use default coordinates for major cities or fallback to London
        val cityCoordinates = when (cityName.lowercase()) {
            "london" -> Pair(51.5074, -0.1278)
            "new york", "nyc" -> Pair(40.7128, -74.0060)
            "tokyo" -> Pair(35.6762, 139.6503)
            "paris" -> Pair(48.8566, 2.3522)
            "berlin" -> Pair(52.5200, 13.4050)
            "moscow" -> Pair(55.7558, 37.6173)
            "cairo" -> Pair(30.0444, 31.2357)
            "sydney" -> Pair(-33.8688, 151.2093)
            "mumbai" -> Pair(19.0760, 72.8777)
            "beijing" -> Pair(39.9042, 116.4074)
            else -> Pair(51.5074, -0.1278) // Default to London
        }
        
        return getWeatherByLocation(cityCoordinates.first, cityCoordinates.second)
    }
    
    private fun convertMeteoToWeatherResponse(
        meteoData: OpenMeteoResponse,
        lat: Double,
        lon: Double
    ): WeatherResponse {
        val current = meteoData.current
        
        // Convert Open-Meteo weather code to OpenWeatherMap format
        // Open-Meteo uses WMO weather codes (0-99)
        val weatherCode = current.weather_code
        val weatherInfo = convertWmoCodeToWeather(weatherCode)
        
        return WeatherResponse(
            coord = Coordinates(lat, lon),
            weather = listOf(Weather(weatherInfo.first, weatherInfo.second, weatherInfo.third, weatherInfo.fourth)),
            main = Main(
                temp = current.temperature_2m,
                feels_like = current.temperature_2m, // Open-Meteo doesn't provide feels_like
                temp_min = current.temperature_2m - 2.0, // Estimate
                temp_max = current.temperature_2m + 2.0, // Estimate
                pressure = 1013, // Open-Meteo doesn't provide pressure in free tier
                humidity = current.relative_humidity_2m
            ),
            wind = Wind(
                speed = current.wind_speed_10m,
                deg = current.wind_direction_10m
            ),
            clouds = Clouds(all = current.cloud_cover),
            name = meteoData.timezone.replace("_", " "),
            dt = System.currentTimeMillis() / 1000
        )
    }
    
    private fun convertWmoCodeToWeather(code: Int): Quadruple<Int, String, String, String> {
        // WMO Weather Code conversion to OpenWeatherMap format
        return when (code) {
            0 -> Quadruple(800, "Clear", "clear sky", "01d")
            in 1..3 -> Quadruple(801, "Clouds", "few clouds", "02d")
            in 45..48 -> Quadruple(741, "Fog", "fog", "50d")
            in 51..55 -> Quadruple(300, "Drizzle", "light drizzle", "09d")
            in 56..57 -> Quadruple(611, "Snow", "sleet", "13d")
            in 61..65 -> Quadruple(500, "Rain", "light rain", "10d")
            in 66..67 -> Quadruple(622, "Snow", "heavy snow", "13d")
            in 71..77 -> Quadruple(600, "Snow", "snow", "13d")
            in 80..82 -> Quadruple(501, "Rain", "moderate rain", "10d")
            in 85..86 -> Quadruple(601, "Snow", "snow", "13d")
            95, 96, 99 -> Quadruple(200, "Thunderstorm", "thunderstorm", "11d")
            else -> Quadruple(800, "Clear", "clear sky", "01d")
        }
    }
    
    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
    
    private fun createFallbackWeather(lat: Double, lon: Double): WeatherResponse {
        // Create fallback weather data when API is not available
        return WeatherResponse(
            coord = Coordinates(lat, lon),
            weather = listOf(Weather(800, "Clear", "clear sky", "01d")),
            main = Main(
                temp = 20.0,
                feels_like = 19.5,
                temp_min = 18.0,
                temp_max = 22.0,
                pressure = 1013,
                humidity = 65
            ),
            wind = Wind(speed = 10.0, deg = 180),
            clouds = Clouds(all = 10),
            name = "Current Location",
            dt = System.currentTimeMillis() / 1000
        )
    }
}

