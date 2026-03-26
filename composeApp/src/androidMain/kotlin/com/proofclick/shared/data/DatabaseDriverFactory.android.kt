package com.proofclick.shared.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.proofclick.db.ProofClickDatabase
import com.proofclick.shared.AndroidPlatformContext

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(
            schema = ProofClickDatabase.Schema,
            context = AndroidPlatformContext.appContext,
            name = "proofclick.db"
        )
    }
}
