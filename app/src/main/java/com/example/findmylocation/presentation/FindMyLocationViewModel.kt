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

    private val addressCache = LastAddressCache(context)
    private var loadJob: Job? = null

    fun loadLocation(forceFresh: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = LocationUiState.Loading

            val startedAt = SystemClock.elapsedRealtime()
            val result = locationRepository.getCurrentLocation(forceFresh = forceFresh)

            // keep the spinner up for at least 600 ms so it doesn't flash
            val elapsed = SystemClock.elapsedRealtime() - startedAt
            if (elapsed < 600) delay((600 - elapsed).milliseconds)

            _uiState.value = when (result) {
                is LocationResult.Success -> {
                    addressCache.save(result.details)
                    LocationUiState.Success(result.details)
                }
                is LocationResult.OfflineCoordinates -> {
                    val cached = addressCache.load()
                    LocationUiState.Offline(
                        latitude = result.latitude,
                        longitude = result.longitude,
                        accuracyMeters = result.accuracyMeters,
                        lastKnownAddress = cached?.details,
                        lastKnownTimestampMillis = cached?.savedAtMillis
                    )
                }
                is LocationResult.PermissionDenied -> LocationUiState.PermissionRequired
                is LocationResult.LocationDisabled -> LocationUiState.LocationDisabled
                is LocationResult.NoInternet -> LocationUiState.NoInternet
                is LocationResult.Error -> LocationUiState.Error(result.message)
            }
        }
        Log.d("LocFlow", "loadLocation called (forceFresh=$forceFresh)")
    }
}

private data class CachedAddress(
    val details: UserLocationDetails,
    val savedAtMillis: Long
)

private class LastAddressCache(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun save(details: UserLocationDetails) {
        prefs.edit()
            .putString(KEY_CONTINENT, details.continent)
            .putString(KEY_COUNTRY, details.country)
            .putString(KEY_STATE, details.state)
            .putString(KEY_CITY, details.city)
            .putString(KEY_STREET, details.street)
            .putString(KEY_FULL_STREET, details.fullStreet)
            .putString(KEY_ZIP, details.zip)
            .putString(KEY_LAT, details.latitude.toString())
            .putString(KEY_LNG, details.longitude.toString())
            .putBoolean(KEY_HAS_ACCURACY, details.accuracyMeters != null)
            .apply {
                if (details.accuracyMeters != null) {
                    putFloat(KEY_ACCURACY, details.accuracyMeters)
                } else {
                    remove(KEY_ACCURACY)
                }
            }
            .putLong(KEY_SAVED_AT, System.currentTimeMillis())
            .apply()
    }

    fun load(): CachedAddress? {
        val savedAt = prefs.getLong(KEY_SAVED_AT, 0L)
        if (savedAt == 0L) return null
        val details = UserLocationDetails(
            continent = prefs.getString(KEY_CONTINENT, "").orEmpty(),
            country = prefs.getString(KEY_COUNTRY, "").orEmpty(),
            state = prefs.getString(KEY_STATE, "").orEmpty(),
            city = prefs.getString(KEY_CITY, "").orEmpty(),
            street = prefs.getString(KEY_STREET, "").orEmpty(),
            fullStreet = prefs.getString(KEY_FULL_STREET, "").orEmpty(),
            zip = prefs.getString(KEY_ZIP, "").orEmpty(),
            latitude = prefs.getString(KEY_LAT, null)?.toDoubleOrNull() ?: 0.0,
            longitude = prefs.getString(KEY_LNG, null)?.toDoubleOrNull() ?: 0.0,
            accuracyMeters = if (prefs.getBoolean(KEY_HAS_ACCURACY, false)) {
                prefs.getFloat(KEY_ACCURACY, 0f)
            } else {
                null
            }
        )
        return CachedAddress(details = details, savedAtMillis = savedAt)
    }

    companion object {
        private const val PREFS_NAME = "last_address_cache"
        private const val KEY_CONTINENT = "continent"
        private const val KEY_COUNTRY = "country"
        private const val KEY_STATE = "state"
        private const val KEY_CITY = "city"
        private const val KEY_STREET = "street"
        private const val KEY_FULL_STREET = "full_street"
        private const val KEY_ZIP = "zip"
        private const val KEY_LAT = "lat"
        private const val KEY_LNG = "lng"
        private const val KEY_HAS_ACCURACY = "has_accuracy"
        private const val KEY_ACCURACY = "accuracy"
        private const val KEY_SAVED_AT = "saved_at"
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
    data class Offline(
        val latitude: Double,
        val longitude: Double,
        val accuracyMeters: Float?,
        val lastKnownAddress: UserLocationDetails?,
        val lastKnownTimestampMillis: Long?
    ) : LocationUiState()
    data class Success(val data: UserLocationDetails) : LocationUiState()
    data class Error(val message: String = "Something went wrong") : LocationUiState()
}
