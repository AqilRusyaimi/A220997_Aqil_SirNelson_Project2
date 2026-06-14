package com.example.a220997_aqil_sirnelson_project2.ui.weather

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    @SerializedName("current") val currentConditions: CurrentWeatherData
)

data class CurrentWeatherData(
    val time: String,
    @SerializedName("apparent_temperature") val apparentTemperature: Double,
    @SerializedName("is_day") val isDay: Int,
    val rain: Double,
    val showers: Double,
    @SerializedName("wind_speed_10m") val windSpeed: Double,
    @SerializedName("wind_direction_10m") val windDirection: Int,
    @SerializedName("weather_code") val weatherCode: Int
)