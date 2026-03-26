package com.proofclick.shared.domain

import android.Manifest
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.VibrationEffect
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.proofclick.shared.AndroidPlatformContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import java.io.File
import kotlin.coroutines.resume

actual class SsidProvider {
    actual suspend fun currentSsid(): String? = withContext(Dispatchers.IO) {
        val appContext = AndroidPlatformContext.appContext
        if (
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION) !=
                android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            return@withContext null
        }
        val wifi = appContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        wifi.connectionInfo?.ssid?.replace("\"", "")
    }
}

actual class LocationProvider {
    actual suspend fun currentGeoPoint(): GeoPoint? = withContext(Dispatchers.IO) {
        val location = bestEffortLocation(AndroidPlatformContext.appContext) ?: return@withContext null
        GeoPoint(location.latitude, location.longitude)
    }
}

actual class CameraInitializer {
    private var imageCapture: ImageCapture? = null

    actual fun isAvailable(): Boolean {
        val activity = AndroidPlatformContext.hostActivity ?: return false
        return activity.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_CAMERA_ANY)
    }

    actual suspend fun capture(itemName: String): CaptureOutcome {
        val activity = AndroidPlatformContext.hostActivity ?: return CaptureOutcome.CameraUnavailable
        val appContext = AndroidPlatformContext.appContext
        val granted =
            ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        if (!granted) return CaptureOutcome.PermissionDenied

        val captureUseCase = ensureCaptureUseCase(activity) ?: return CaptureOutcome.CameraUnavailable
        val now = Clock.System.now().toString()
        val folder = File(appContext.cacheDir, "proofclick").also { it.mkdirs() }
        val safeItem = itemName.lowercase().replace("[^a-zа-я0-9_-]".toRegex(), "_")
        val target = File(folder, "${safeItem}_${now.replace(':', '-')}.jpg")

        val saved = suspendCancellableCoroutine<Boolean> { continuation ->
            val outputOptions = ImageCapture.OutputFileOptions.Builder(target).build()
            captureUseCase.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(activity),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        if (continuation.isActive) continuation.resume(true)
                    }

                    override fun onError(exception: ImageCaptureException) {
                        if (continuation.isActive) continuation.resume(false)
                    }
                }
            )
        }
        if (!saved) return CaptureOutcome.CaptureFailed

        val location = bestEffortLocation(activity)
        return CaptureOutcome.Success(
            CaptureResult(
                localPath = target.absolutePath,
                latitude = location?.latitude,
                longitude = location?.longitude,
                timestampIso = now
            )
        )
    }

    actual suspend fun purgeLocalFiles(paths: List<String>) {
        withContext(Dispatchers.IO) {
            paths.forEach { path ->
                runCatching { File(path).delete() }
            }
        }
    }

    private suspend fun ensureCaptureUseCase(activity: androidx.activity.ComponentActivity): ImageCapture? {
        imageCapture?.let { return it }
        return withContext(Dispatchers.Main) {
            suspendCancellableCoroutine<ImageCapture?> { continuation ->
                val providerFuture = ProcessCameraProvider.getInstance(activity)
                providerFuture.addListener(
                    {
                        val provider = runCatching { providerFuture.get() }.getOrNull()
                        if (provider == null) {
                            if (continuation.isActive) continuation.resume(null)
                            return@addListener
                        }
                        val capture =
                            ImageCapture.Builder()
                                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                .build()
                        val bound =
                            runCatching {
                                provider.unbindAll()
                                provider.bindToLifecycle(activity, CameraSelector.DEFAULT_BACK_CAMERA, capture)
                            }.isSuccess
                        if (continuation.isActive) {
                            if (bound) {
                                imageCapture = capture
                                continuation.resume(capture)
                            } else {
                                imageCapture = null  // invalidate stale cache on bind failure
                                continuation.resume(null)
                            }
                        }
                    },
                    ContextCompat.getMainExecutor(activity)
                )
            }
        }
    }
}

private fun bestEffortLocation(context: Context): Location? {
    val fineGranted =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
    val coarseGranted =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
    if (!fineGranted && !coarseGranted) return null

    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val gps = runCatching { locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull()
    val network = runCatching { locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }.getOrNull()
    return listOfNotNull(gps, network).maxByOrNull { it.time }
}

actual class HapticFeedbackDriver {
    actual fun confirmTick() {
        val vibrator = ContextCompat.getSystemService(AndroidPlatformContext.appContext, android.os.Vibrator::class.java)
        vibrator?.vibrate(VibrationEffect.createOneShot(30, 40))
    }
}
