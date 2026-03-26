package com.proofclick.shared

import android.content.Context
import androidx.activity.ComponentActivity
import com.proofclick.shared.data.DatabaseDriverFactory
import com.proofclick.shared.domain.CameraInitializer
import com.proofclick.shared.domain.HapticFeedbackDriver
import com.proofclick.shared.domain.LocationProvider
import com.proofclick.shared.domain.SsidProvider
import java.util.concurrent.atomic.AtomicReference

internal object AndroidPlatformContext {
    private val appRef = AtomicReference<Context?>()
    private val activityRef = AtomicReference<ComponentActivity?>()

    val appContext: Context
        get() = checkNotNull(appRef.get()) { "Call createDependencies(context) first." }

    val hostActivity: ComponentActivity?
        get() = activityRef.get()

    fun update(context: Context) {
        appRef.set(context.applicationContext)
        (context as? ComponentActivity)?.let(activityRef::set)
    }
}

fun createDependencies(context: Context): ProofClickDependencies {
    AndroidPlatformContext.update(context)
    return createDependencies()
}

actual fun createDependencies(): ProofClickDependencies {
    return buildDependencies(
        driverFactory = DatabaseDriverFactory(),
        ssidProvider = SsidProvider(),
        locationProvider = LocationProvider(),
        cameraInitializer = CameraInitializer(),
        hapticFeedbackDriver = HapticFeedbackDriver()
    )
}
