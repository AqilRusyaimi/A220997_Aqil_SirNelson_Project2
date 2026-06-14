package com.example.a220997_aqil_sirnelson_project2.ui.weather

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class WeatherGpsViewModel : ViewModel() {

    private val _uiState = mutableStateOf<WeatherUiState>(WeatherUiState.Idle)
    val uiState: State<WeatherUiState> = _uiState

    // Build Retrofit network client configuration
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val weatherApi = retrofit.create(OpenMeteoApi::class.java)

    @SuppressLint("MissingPermission")
    fun fetchWeatherAtCurrentGpsLocation(context: Context) {
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading("Locking GPS satellite tracking signal...")

            try {
                // 1. Fetch GPS coordinates from hardware device
                val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                val locationRequest = CurrentLocationRequest.Builder()
                    .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                    .build()

                val deviceLocation = fusedLocationClient.getCurrentLocation(locationRequest, null).await()

                if (deviceLocation != null) {
                    val lat = deviceLocation.latitude
                    val lng = deviceLocation.longitude

                    _uiState.value = WeatherUiState.Loading("GPS locked! Pulling regional Open-Meteo atmospheric metrics...")

                    // 2. Pass GPS variables straight into the API service interface
                    val weatherData = weatherApi.getCurrentWeather(lat = lat, lng = lng)

                    _uiState.value = WeatherUiState.Success(weatherData)
                } else {
                    _uiState.value = WeatherUiState.Error("GPS sensor timed out. Please verify your phone location features are turned ON.")
                }

            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error("An error occurred: ${e.localizedMessage}")
            }
        }
    }
}

// Sealed class design representation patterns handling reactive state updates safely
sealed class WeatherUiState {
    object Idle : WeatherUiState()
    data class Loading(val message: String) : WeatherUiState()
    data class Success(val data: WeatherResponse) : WeatherUiState()
    data class Error(val errorMessage: String) : WeatherUiState()
}