package com.proofclick.android

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.proofclick.shared.AppRoot
import com.proofclick.shared.createDependencies
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.proofclick.android.triggers.GeofenceReminderWorker
import com.proofclick.android.triggers.PrivacyPurgeWorker
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    private val predictiveBackCallback = OnBackInvokedCallback {
        moveTaskToBack(false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createDependencies(this)
        enableEdgeToEdge()
        scheduleDailyPurge()
        scheduleGeofenceReminder()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                predictiveBackCallback
            )
        }

        setContent {
            AndroidPermissionGate(
                permissions = buildList {
                    add(Manifest.permission.CAMERA)
                    add(Manifest.permission.ACCESS_FINE_LOCATION)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        add(Manifest.permission.NEARBY_WIFI_DEVICES)
                    }
                }
            ) {
                AppRoot()
            }
        }
    }

    override fun onDestroy() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            onBackInvokedDispatcher.unregisterOnBackInvokedCallback(predictiveBackCallback)
        }
        super.onDestroy()
    }

    private fun scheduleDailyPurge() {
        val request = PeriodicWorkRequestBuilder<PrivacyPurgeWorker>(24, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "proofclick_daily_purge",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    private fun scheduleGeofenceReminder() {
        val request = PeriodicWorkRequestBuilder<GeofenceReminderWorker>(15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "proofclick_geofence_reminder",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}
