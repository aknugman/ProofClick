package com.proofclick.android.triggers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class PrivacyPurgeWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        PrivacyPurger.purge(applicationContext)
        return Result.success()
    }
}
