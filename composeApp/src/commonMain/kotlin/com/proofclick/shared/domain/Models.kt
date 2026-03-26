package com.proofclick.shared.domain

import kotlinx.datetime.Instant

enum class SessionMode {
    CAMERA,
    MANUAL
}

enum class SessionStatus {
    PENDING,
    SAFE
}

data class ChecklistItem(
    val id: String,
    val name: String,
    val enabled: Boolean = true
)

data class HomeDefinition(
    val homeSsid: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val radiusMeters: Int = 100
)

data class GeoPoint(
    val latitude: Double,
    val longitude: Double
)

data class ProofPhoto(
    val id: String,
    val itemName: String,
    val localPath: String,
    val overlayText: String,
    val createdAt: Instant
)

data class ProofSession(
    val id: String,
    val mode: SessionMode,
    val status: SessionStatus,
    val createdAt: Instant,
    val signedAt: Instant? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val confirmedManually: Boolean = false,
    val photos: List<ProofPhoto> = emptyList()
)

data class CaptureResult(
    val localPath: String,
    val latitude: Double?,
    val longitude: Double?,
    val timestampIso: String
)

sealed interface CaptureOutcome {
    data class Success(val result: CaptureResult) : CaptureOutcome
    data object PermissionDenied : CaptureOutcome
    data object CameraUnavailable : CaptureOutcome
    data object CaptureFailed : CaptureOutcome
}
