package com.example.findmylocation.repository

import android.content.Context
import com.example.findmylocation.locationaccess.FindLocationLogic
import com.example.findmylocation.locationaccess.UserLocationDetails
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class LocationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : LocationRepository {

    private val logic = FindLocationLogic(context)

    override suspend fun getCurrentLocation(forceFresh: Boolean): LocationResult =
        withTimeoutOrNull(10_000L.milliseconds) {
            logic.getCurrentLocation(forceFresh = forceFresh)
        } ?: LocationResult.Error("Location request timed out")
}

sealed class LocationResult {
    data class Success(val details: UserLocationDetails) : LocationResult()
    data class OfflineCoordinates(
        val latitude: Double,
        val longitude: Double,
        val accuracyMeters: Float?
    ) : LocationResult()
    data class Error(val message: String) : LocationResult()
    object PermissionDenied : LocationResult()
    object LocationDisabled : LocationResult()
    object NoInternet : LocationResult()
}
