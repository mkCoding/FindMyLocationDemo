package com.example.findmylocation.presentation

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.findmylocation.locationaccess.UserLocationDetails
import com.example.findmylocation.repository.LocationRepository
import com.example.findmylocation.repository.LocationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class FindMyLocationViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow<LocationUiState>(LocationUiState.Loading)
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun loadLocation() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = LocationUiState.Loading

            val startedAt = SystemClock.elapsedRealtime()

            // Check internet connection first
            if (!context.isNetworkAvailable()) {
                val elapsed = SystemClock.elapsedRealtime() - startedAt
                if (elapsed < 500) delay((500 - elapsed).milliseconds)
                _uiState.value = LocationUiState.NoInternet
                return@launch
            }

            val result = locationRepository.getCurrentLocation()

            // keep the spinner up for at least 600 ms so it doesn't flash
            val elapsed = SystemClock.elapsedRealtime() - startedAt
            if (elapsed < 600) delay((600 - elapsed).milliseconds)

            _uiState.value = when (result) {
                is LocationResult.Success -> LocationUiState.Success(result.details)
                is LocationResult.PermissionDenied -> LocationUiState.PermissionRequired
                is LocationResult.LocationDisabled -> LocationUiState.LocationDisabled
                is LocationResult.NoInternet -> LocationUiState.NoInternet
                is LocationResult.Error -> LocationUiState.Error(result.message)
            }
        }
        Log.d("LocFlow", "loadLocation called", Throwable())
    }
}

fun Context.isNetworkAvailable(): Boolean {
    val connectivityManager =
        getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

sealed class LocationUiState {
    object Loading : LocationUiState()
    object PermissionRequired : LocationUiState()
    object LocationDisabled : LocationUiState()
    object NoInternet : LocationUiState()
    data class Success(val data: UserLocationDetails) : LocationUiState()
    data class Error(val message: String = "Something went wrong") : LocationUiState()
}
