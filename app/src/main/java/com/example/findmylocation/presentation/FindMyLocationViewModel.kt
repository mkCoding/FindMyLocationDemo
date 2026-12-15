package com.example.findmylocation.presentation

import android.Manifest
import android.content.Context
import android.location.Geocoder
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.location.Location
import android.os.SystemClock
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.findmylocation.locationaccess.FindLocationLogic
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
import kotlinx.coroutines.time.delay
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class FindMyLocationViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow<LocationUiState>(LocationUiState.Loading)
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()


    fun loadLocation() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = LocationUiState.Loading

            val startedAt = SystemClock.elapsedRealtime()
            val result = locationRepository.getCurrentLocation()

            // keep the spinner up for at least 600 ms so it doesn't flash
            val elapsed = SystemClock.elapsedRealtime() - startedAt
            if (elapsed < 600) delay((600 - elapsed).milliseconds)

            _uiState.value = when (result) {
                is LocationResult.Success -> LocationUiState.Success(result.details)
                is LocationResult.PermissionDenied -> LocationUiState.PermissionRequired
                is LocationResult.LocationDisabled -> LocationUiState.LocationDisabled
                is LocationResult.Error -> LocationUiState.Error(result.message)
            }
        }
        Log.d("LocFlow", "loadLocation called", Throwable())   // the stack trace shows who called it
    }
}
private var loadJob: Job? = null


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
    data class Success(val data: UserLocationDetails) : LocationUiState()
    data class Error(val message: String = "Something went wrong") : LocationUiState()
}


