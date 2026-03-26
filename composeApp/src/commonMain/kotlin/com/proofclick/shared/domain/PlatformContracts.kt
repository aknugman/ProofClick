package com.proofclick.shared.domain

expect class SsidProvider {
    suspend fun currentSsid(): String?
}

expect class LocationProvider {
    suspend fun currentGeoPoint(): GeoPoint?
}

expect class CameraInitializer {
    fun isAvailable(): Boolean
    suspend fun capture(itemName: String): CaptureOutcome
    suspend fun purgeLocalFiles(paths: List<String>)
}

expect class HapticFeedbackDriver {
    fun confirmTick()
}
