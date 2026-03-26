package com.proofclick.shared

import com.proofclick.shared.data.DatabaseDriverFactory
import com.proofclick.shared.data.SessionRepository
import com.proofclick.shared.domain.CameraInitializer
import com.proofclick.shared.domain.HapticFeedbackDriver
import com.proofclick.shared.domain.LocationProvider
import com.proofclick.shared.domain.SsidProvider
import com.proofclick.shared.presentation.ProofClickStore

class ProofClickDependencies(
    val store: ProofClickStore
)

expect fun createDependencies(): ProofClickDependencies

fun buildDependencies(
    driverFactory: DatabaseDriverFactory,
    ssidProvider: SsidProvider,
    locationProvider: LocationProvider,
    cameraInitializer: CameraInitializer,
    hapticFeedbackDriver: HapticFeedbackDriver
): ProofClickDependencies {
    val repository = SessionRepository(driverFactory)
    return ProofClickDependencies(
        store = ProofClickStore(
            repository = repository,
            ssidProvider = ssidProvider,
            locationProvider = locationProvider,
            camera = cameraInitializer,
            haptic = hapticFeedbackDriver
        )
    )
}
