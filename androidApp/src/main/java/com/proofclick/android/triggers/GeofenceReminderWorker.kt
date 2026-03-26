package com.proofclick.android.triggers

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.proofclick.android.notifications.AndroidProofNotifier
import com.proofclick.shared.createDependencies
import com.proofclick.shared.data.DatabaseDriverFactory
import com.proofclick.shared.data.SessionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeofenceReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        createDependencies(applicationContext)

        val repo = SessionRepository(DatabaseDriverFactory())
        val home = repo.home()
        val homeLat = home.latitude ?: return@withContext Result.success()
        val homeLng = home.longitude ?: return@withContext Result.success()

        val latest = repo.latestSession()
        if (latest != null) {
            return@withContext Result.success()
        }

        val current = lastKnownLocation(applicationContext) ?: return@withContext Result.success()
        val distanceMeters = FloatArray(1)
        Location.distanceBetween(
            homeLat,
            homeLng,
            current.latitude,
            current.longitude,
            distanceMeters
        )

        if (distanceMeters[0] > home.radiusMeters) {
            AndroidProofNotifier(applicationContext).notifyLeavingHome(
                "Вы уже далеко от дома. Не забудьте сделать ProofClick."
            )
        }

        Result.success()
    }

    @SuppressLint("MissingPermission")
    private fun lastKnownLocation(context: Context): Location? {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (!fine && !coarse) return null

        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val gps = runCatching { manager.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull()
        val network = runCatching { manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }.getOrNull()

        return listOfNotNull(gps, network).maxByOrNull { it.time }
    }
}
