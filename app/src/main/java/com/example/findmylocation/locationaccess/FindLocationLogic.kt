package com.example.findmylocation.locationaccess

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.SystemClock
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import com.example.findmylocation.repository.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume

private const val MAX_CACHE_AGE_MS = 10_000L      // 10 seconds
private const val MAX_CACHE_ACCURACY_METERS = 15f // 15 meters

class FindLocationLogic(
    private val context: Context
) {

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)

    suspend fun getCurrentLocation(forceFresh: Boolean = false): LocationResult =
        suspendCancellableCoroutine { cont ->

            // 1. Permission check (MANDATORY)
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                cont.resumeIfActive(LocationResult.PermissionDenied)
                return@suspendCancellableCoroutine
            }

            // 2. Location enabled check (MANDATORY)
            val locationManager =
                context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

            if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) &&
                !locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            ) {
                cont.resumeIfActive(LocationResult.LocationDisabled)
                return@suspendCancellableCoroutine
            }

            // 3. Skip cache when user explicitly taps Refresh
            if (forceFresh) {
                requestFreshLocation(cont)
                return@suspendCancellableCoroutine
            }

            // 4. Cached location first, only if fresh and accurate
            fusedLocationClient.lastLocation
                .addOnSuccessListener { cached ->
                    if (!cont.isActive) return@addOnSuccessListener
                    val ageMs = cached?.let {
                        (SystemClock.elapsedRealtimeNanos() - it.elapsedRealtimeNanos) / 1_000_000
                    }
                    val isFresh = ageMs != null && ageMs < MAX_CACHE_AGE_MS
                    val isAccurate = cached != null && cached.accuracy <= MAX_CACHE_ACCURACY_METERS

                    if (cached != null && isFresh && isAccurate) {
                        reverseGeocode(cached, cont)
                    } else {
                        requestFreshLocation(cont)
                    }
                }
                .addOnFailureListener {
                    if (!cont.isActive) return@addOnFailureListener
                    requestFreshLocation(cont)
                }
        }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    private fun requestFreshLocation(
        cont: CancellableContinuation<LocationResult>
    ) {
        val token = CancellationTokenSource()
        cont.invokeOnCancellation { token.cancel() }

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            token.token
        ).addOnSuccessListener { location ->
            if (!cont.isActive) return@addOnSuccessListener
            if (location != null) {
                reverseGeocode(location, cont)
            } else {
                cont.resumeIfActive(LocationResult.Error("Location unavailable"))
            }
        }.addOnFailureListener {
            cont.resumeIfActive(LocationResult.Error("Location request failed"))
        }
    }

    private fun reverseGeocode(
        location: Location,
        cont: CancellableContinuation<LocationResult>
    ) {
        val offlineFallback = LocationResult.OfflineCoordinates(
            latitude = location.latitude,
            longitude = location.longitude,
            accuracyMeters = if (location.hasAccuracy()) location.accuracy else null
        )

        if (!context.hasInternetConnection()) {
            cont.resumeIfActive(offlineFallback)
            return
        }

        val geocoder = Geocoder(context, Locale.getDefault())

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(
                    location.latitude,
                    location.longitude,
                    5
                ) { addresses ->
                    val best = addresses.pickBestAddress()
                    val details = best?.toUserLocationDetails(location)
                    cont.resumeIfActive(
                        details?.let { LocationResult.Success(it) } ?: offlineFallback
                    )
                }
            } else {
                @Suppress("DEPRECATION")
                val addresses =
                    geocoder.getFromLocation(location.latitude, location.longitude, 5)
                val best = addresses?.pickBestAddress()
                val details = best?.toUserLocationDetails(location)
                cont.resumeIfActive(
                    details?.let { LocationResult.Success(it) } ?: offlineFallback
                )
            }
        } catch (e: Exception) {
            cont.resumeIfActive(offlineFallback)
        }
    }

    private fun List<Address>.pickBestAddress(): Address? =
        firstOrNull { !it.subThoroughfare.isNullOrBlank() } ?: firstOrNull()

    private fun Address.toUserLocationDetails(location: Location): UserLocationDetails {
        val street = listOfNotNull(
            subThoroughfare,
            thoroughfare
        ).joinToString(" ")

        return UserLocationDetails(
            continent = getContinentFromCountry(countryCode),
            country = countryName.orEmpty(),
            state = adminArea.orEmpty(),
            city = locality.orEmpty(),
            street = thoroughfare.orEmpty(),
            fullStreet = street,
            zip = postalCode.orEmpty(),
            latitude = location.latitude,
            longitude = location.longitude,
            accuracyMeters = if (location.hasAccuracy()) location.accuracy else null
        )
    }

    private fun getContinentFromCountry(code: String?): String =
        when (code) {
            "US", "CA", "MX" -> "North America"
            "BR", "AR", "CL" -> "South America"
            "FR", "DE", "IT", "GB", "ES", "NL" -> "Europe"
            "CN", "JP", "IN", "KR", "SG" -> "Asia"
            "AU", "NZ" -> "Oceania"
            "ZA", "EG", "NG", "KE" -> "Africa"
            else -> "Unknown"
        }

    private fun CancellableContinuation<LocationResult>.resumeIfActive(result: LocationResult) {
        if (isActive) {
            resume(result)
        }
    }

    private fun Context.hasInternetConnection(): Boolean {
        val connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

data class UserLocationDetails(
    val continent: String,
    val country: String,
    val state: String,
    val city: String,
    val street: String,
    val fullStreet: String,
    val zip: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val accuracyMeters: Float? = null
)
