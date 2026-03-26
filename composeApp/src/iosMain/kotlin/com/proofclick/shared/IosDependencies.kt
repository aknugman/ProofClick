package com.proofclick.shared

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.proofclick.db.ProofClickDatabase
import com.proofclick.shared.data.DatabaseDriverFactory
import com.proofclick.shared.domain.CameraInitializer
import com.proofclick.shared.domain.CaptureOutcome
import com.proofclick.shared.domain.CaptureResult
import com.proofclick.shared.domain.GeoPoint
import com.proofclick.shared.domain.HapticFeedbackDriver
import com.proofclick.shared.domain.LocationProvider
import com.proofclick.shared.domain.SsidProvider
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.datetime.Clock
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVCaptureDeviceInput
import platform.AVFoundation.AVCaptureDevicePositionBack
import platform.AVFoundation.AVCaptureDeviceTypeBuiltInWideAngleCamera
import platform.AVFoundation.AVCaptureMediaTypeVideo
import platform.AVFoundation.AVCapturePhoto
import platform.AVFoundation.AVCapturePhotoCaptureDelegateProtocol
import platform.AVFoundation.AVCapturePhotoOutput
import platform.AVFoundation.AVCapturePhotoSettings
import platform.AVFoundation.AVCaptureSession
import platform.AVFoundation.AVMediaTypeVideo
import platform.CoreLocation.CLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.CLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.CLAuthorizationStatusNotDetermined
import platform.CoreLocation.CLLocationCoordinate2D
import platform.CoreLocation.CLLocationManager
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import platform.darwin.NSObject
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyleMedium
import kotlin.coroutines.resume

actual fun createDependencies(): ProofClickDependencies = buildDependencies(
    driverFactory = DatabaseDriverFactory(),
    ssidProvider = SsidProvider(),
    locationProvider = LocationProvider(),
    cameraInitializer = CameraInitializer(),
    hapticFeedbackDriver = HapticFeedbackDriver()
)

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver = NativeSqliteDriver(ProofClickDatabase.Schema, "proofclick.db")
}

actual class SsidProvider {
    actual suspend fun currentSsid(): String? = "IOS_HOME_SSID"
}

actual class LocationProvider {
    actual suspend fun currentGeoPoint(): GeoPoint? {
        val location = currentLocationBestEffort() ?: return null
        return GeoPoint(location.latitude, location.longitude)
    }
}

actual class CameraInitializer {
    private var activeDelegate: AVCapturePhotoCaptureDelegateProtocol? = null

    actual fun isAvailable(): Boolean =
        AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo) != null

    @OptIn(ExperimentalForeignApi::class)
    actual suspend fun capture(itemName: String): CaptureOutcome {
        val camera = AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo)
            ?: return CaptureOutcome.CameraUnavailable
        val authorized = ensureCameraAuthorization()
        if (!authorized) return CaptureOutcome.PermissionDenied

        val session = AVCaptureSession()
        val input = memScoped {
            val err = alloc<ObjCObjectVar<platform.Foundation.NSError?>>()
            AVCaptureDeviceInput.deviceInputWithDevice(camera, err.ptr) as? AVCaptureDeviceInput
        } ?: return CaptureOutcome.CameraUnavailable
        val output = AVCapturePhotoOutput()

        if (!session.canAddInput(input) || !session.canAddOutput(output)) return CaptureOutcome.CameraUnavailable
        session.addInput(input)
        session.addOutput(output)
        session.startRunning()

        val now = Clock.System.now().toString()
        val safeItem = itemName.replace("[^A-Za-zА-Яа-я0-9_-]".toRegex(), "_")
        val path = NSTemporaryDirectory() + "proofclick_${safeItem}_${NSUUID().UUIDString}.jpg"

        val saved = suspendCancellableCoroutine<Boolean> { continuation ->
            val delegate = object : NSObject(), AVCapturePhotoCaptureDelegateProtocol {
                override fun photoOutput(
                    output: AVCapturePhotoOutput,
                    didFinishProcessingPhoto: AVCapturePhoto,
                    error: platform.Foundation.NSError?
                ) {
                    if (error != null) {
                        activeDelegate = null
                        if (continuation.isActive) continuation.resume(false)
                        return
                    }
                    val data = didFinishProcessingPhoto.fileDataRepresentation()
                    val ok = data?.writeToFile(path, atomically = true) == true
                    activeDelegate = null
                    if (continuation.isActive) continuation.resume(ok)
                }
            }

            activeDelegate = delegate
            continuation.invokeOnCancellation { activeDelegate = null }
            val settings = AVCapturePhotoSettings.photoSettings()
            output.capturePhotoWithSettings(settings, delegate)
        }

        session.stopRunning()
        if (!saved) return CaptureOutcome.CaptureFailed
        val location = currentLocationBestEffort()

        return CaptureOutcome.Success(
            CaptureResult(
                localPath = path,
                latitude = location?.latitude,
                longitude = location?.longitude,
                timestampIso = now
            )
        )
    }

    actual suspend fun purgeLocalFiles(paths: List<String>) {
        val manager = NSFileManager.defaultManager
        paths.forEach { path ->
            if (path.startsWith("ios://")) return@forEach
            manager.removeItemAtPath(path, null)
        }
    }
}

private fun currentLocationBestEffort(): CLLocationCoordinate2D? {
    val manager = CLLocationManager()
    when (CLLocationManager.authorizationStatus()) {
        CLAuthorizationStatusNotDetermined -> manager.requestWhenInUseAuthorization()
        CLAuthorizationStatusAuthorizedAlways,
        CLAuthorizationStatusAuthorizedWhenInUse -> {}
        else -> return null
    }

    return manager.location?.coordinate
}

private suspend fun ensureCameraAuthorization(): Boolean = suspendCancellableCoroutine { continuation ->
    val status = AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)
    when (status.toInt()) {
        3 -> {
            if (continuation.isActive) continuation.resume(true)
        }
        0 -> {
            AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { granted ->
                if (continuation.isActive) continuation.resume(granted)
            }
        }
        else -> {
            if (continuation.isActive) continuation.resume(false)
        }
    }
}

actual class HapticFeedbackDriver {
    actual fun confirmTick() {
        UIImpactFeedbackGenerator(UIImpactFeedbackStyleMedium).impactOccurred()
    }
}
