package com.agriscan.app.data.weather

import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    val coord: Coordinates,
    val weather: List<Weather>,
    val main: Main,
    val wind: Wind? = null,
    val clouds: Clouds? = null,
    val name: String,
    val dt: Long
)

@Serializable
data class Coordinates(
    val lat: Double,
    val lon: Double
)

@Serializable
data class Weather(
    val id: Int,
    val main: String,
    val description: String,
    val icon: String
)

@Serializable
data class Main(
    val temp: Double,
    val feels_like: Double,
    val temp_min: Double,
    val temp_max: Double,
    val pressure: Int,
    val humidity: Int
)

@Serializable
data class Wind(
    val speed: Double,
    val deg: Int? = null
)

@Serializable
data class Clouds(
    val all: Int // Cloud coverage percentage
)

