package com.example.a220997_aqil_sirnelson_project2.ui.weather

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") lat: Double,
        @Query("longitude") lng: Double,
        @Query("current") currentFields: String = "apparent_temperature,is_day,wind_speed_10m,wind_direction_10m,rain,showers,weather_code"
    ): WeatherResponse
}