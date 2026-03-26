package com.proofclick.shared

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.proofclick.db.ProofClickDatabase
import com.proofclick.shared.data.DatabaseDriverFactory
import com.proofclick.shared.domain.CameraInitializer
import com.proofclick.shared.domain.CaptureResult
import com.proofclick.shared.domain.HapticFeedbackDriver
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
    cameraInitializer = CameraInitializer(),
    hapticFeedbackDriver = HapticFeedbackDriver()
)

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver = NativeSqliteDriver(ProofClickDatabase.Schema, "proofclick.db")
}

actual class SsidProvider {
    actual suspend fun currentSsid(): String? = "IOS_HOME_SSID"
}

actual class CameraInitializer {
    actual fun isAvailable(): Boolean =
        AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo) != null

    @OptIn(ExperimentalForeignApi::class)
    actual suspend fun capture(itemName: String): CaptureResult? {
        val camera = AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo) ?: return null
        val authorized = ensureCameraAuthorization()
        if (!authorized) return null

        val session = AVCaptureSession()
        val input = memScoped {
            val err = alloc<ObjCObjectVar<platform.Foundation.NSError?>>()
            AVCaptureDeviceInput.deviceInputWithDevice(camera, err.ptr) as? AVCaptureDeviceInput
        } ?: return null
        val output = AVCapturePhotoOutput()

        if (!session.canAddInput(input) || !session.canAddOutput(output)) return null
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
                        if (continuation.isActive) continuation.resume(false)
                        return
                    }
                    val data = didFinishProcessingPhoto.fileDataRepresentation()
                    val ok = data?.writeToFile(path, atomically = true) == true
                    if (continuation.isActive) continuation.resume(ok)
                }
            }

            val settings = AVCapturePhotoSettings.photoSettings()
            output.capturePhotoWithSettings(settings, delegate)
        }

        session.stopRunning()
        if (!saved) return null
        val location = currentLocationBestEffort()

        return CaptureResult(
            localPath = path,
            latitude = location?.latitude,
            longitude = location?.longitude,
            timestampIso = now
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
