package com.example.findmylocation.repository


interface LocationRepository {

    suspend fun getCurrentLocation(forceFresh: Boolean = false): LocationResult
}
