package com.proofclick.android.triggers

import android.content.Context
import java.io.File

object PrivacyPurger {
    fun purge(context: Context) {
        val dir = File(context.cacheDir, "proofclick")
        if (!dir.exists()) return
        dir.listFiles()?.forEach { file ->
            runCatching { file.delete() }
        }
    }
}
