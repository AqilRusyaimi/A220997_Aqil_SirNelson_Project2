package com.example.a220997_aqil_sirnelson_project2.ui.weather

import android.Manifest
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun OpenMeteoGpsScreen(viewModel: WeatherGpsViewModel = viewModel()) {
    val context = LocalContext.current
    val state = viewModel.uiState.value

    val locationPermissionState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
//        Text(
//            text = "MYJalan Hazard Weather Logger",
//            style = MaterialTheme.typography.headlineMedium
//        )

        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (locationPermissionState.allPermissionsGranted) {
                    when (state) {
                        is WeatherUiState.Idle -> {
                            Text("Tap the button below to parse climate statistics at your location.")
                        }
                        is WeatherUiState.Loading -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(text = state.message, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        is WeatherUiState.Success -> {
                            val weather = state.data.currentConditions
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("📍 LOGGED POSITION DATA:", style = MaterialTheme.typography.titleMedium)
                                Text("Latitude: ${state.data.latitude}°", style = MaterialTheme.typography.bodyMedium)
                                Text("Longitude: ${state.data.longitude}°", style = MaterialTheme.typography.bodyMedium)
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                Text("🌡️ Apparent Temp: ${weather.apparentTemperature}°C", style = MaterialTheme.typography.bodyLarge)
                                Text("💨 Wind Velocity: ${weather.windSpeed} km/h", style = MaterialTheme.typography.bodyLarge)
                                Text("🌧️ Core Rain Accumulation: ${weather.rain} mm", style = MaterialTheme.typography.bodyLarge)
                                Text("🚿 Localized Showers: ${weather.showers} mm", style = MaterialTheme.typography.bodyLarge)

                                val roadConditionText = if (weather.rain > 0.0 || weather.showers > 0.0) {
                                    "⚠️ WET CONDITIONS DETECTED"
                                } else {
                                    "✅ DRY CONDITIONS"
                                }
                                Text(
                                    text = roadConditionText,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (weather.rain > 0.0) Color(0xFFE57373) else Color(0xFF81C784)
                                )
                            }
                        }
                        is WeatherUiState.Error -> {
                            Text(text = state.errorMessage, color = MaterialTheme.colorScheme.error)
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val textToShow = if (locationPermissionState.shouldShowRationale) {
                            "The location is important for this app. Please grant the permission."
                        } else {
                            "Location permission required to fetch weather data."
                        }
                        Text(textToShow)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { locationPermissionState.launchMultiplePermissionRequest() }) {
                            Text("Request Permissions")
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                if (locationPermissionState.allPermissionsGranted) {
                    viewModel.fetchWeatherAtCurrentGpsLocation(context)
                } else {
                    locationPermissionState.launchMultiplePermissionRequest()
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            enabled = state !is WeatherUiState.Loading
        ) {
            Text("Sync GPS & Fetch Weather Profile")
        }
    }
}
