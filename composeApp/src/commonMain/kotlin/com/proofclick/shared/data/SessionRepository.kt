package com.proofclick.shared.data

import com.proofclick.db.ProofClickDatabase
import com.proofclick.shared.domain.ChecklistItem
import com.proofclick.shared.domain.HomeDefinition
import com.proofclick.shared.domain.ProofPhoto
import com.proofclick.shared.domain.ProofSession
import com.proofclick.shared.domain.SessionMode
import com.proofclick.shared.domain.SessionStatus
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlin.time.Duration.Companion.hours
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class SessionRepository(driverFactory: DatabaseDriverFactory) {
    private val db = ProofClickDatabase(driverFactory.createDriver())
    private val queries = db.proofClickDatabaseQueries

    fun seedDefaults() {
        if (queries.selectChecklist().executeAsList().isNotEmpty()) return
        val now = Clock.System.now().toString()
        listOf("Плита", "Утюг", "Дверь", "Окна").forEachIndexed { index, label ->
            queries.upsertChecklist(
                id = "default_$index",
                name = label,
                enabled = 1,
                created_at = now
            )
        }
    }

    fun checklist(): List<ChecklistItem> =
        queries.selectChecklist().executeAsList().map {
            ChecklistItem(it.id, it.name, it.enabled == 1L)
        }

    fun saveChecklist(items: List<ChecklistItem>) {
        val now = Clock.System.now().toString()
        items.forEach {
            queries.upsertChecklist(it.id, it.name, if (it.enabled) 1 else 0, now)
        }
    }

    fun saveHome(home: HomeDefinition) {
        queries.upsertHomeConfig(
            home_ssid = home.homeSsid,
            latitude = home.latitude,
            longitude = home.longitude,
            radius_m = home.radiusMeters.toLong(),
            updated_at = Clock.System.now().toString()
        )
    }

    fun home(): HomeDefinition {
        val record = queries.selectHomeConfig().executeAsOneOrNull() ?: return HomeDefinition()
        return HomeDefinition(
            homeSsid = record.home_ssid,
            latitude = record.latitude,
            longitude = record.longitude,
            radiusMeters = record.radius_m.toInt()
        )
    }

    fun saveLanguageCode(languageCode: String) {
        queries.upsertAppSettings(
            language_code = languageCode,
            updated_at = Clock.System.now().toString()
        )
    }

    fun loadLanguageCode(): String? {
        return queries.selectAppSettings().executeAsOneOrNull()?.language_code
    }

    @OptIn(ExperimentalUuidApi::class)
    fun begin(mode: SessionMode, latitude: Double?, longitude: Double?): String {
        val id = Uuid.random().toString()
        queries.insertSession(
            id = id,
            mode = mode.name,
            status = SessionStatus.PENDING.name,
            created_at = Clock.System.now().toString(),
            signed_at = null,
            latitude = latitude,
            longitude = longitude,
            confirmed_manually = 0
        )
        return id
    }

    @OptIn(ExperimentalUuidApi::class)
    fun addPhoto(sessionId: String, itemName: String, localPath: String, overlay: String) {
        val id = Uuid.random().toString()
        queries.insertPhoto(
            id = id,
            session_id = sessionId,
            item_name = itemName,
            local_path = localPath,
            created_at = Clock.System.now().toString(),
            overlay_text = overlay
        )
    }

    fun signSafe(sessionId: String, manual: Boolean) {
        queries.updateSessionStatus(
            status = SessionStatus.SAFE.name,
            signed_at = Clock.System.now().toString(),
            confirmed_manually = if (manual) 1 else 0,
            id = sessionId
        )
    }

    fun latestSession(): ProofSession? {
        val session = queries.selectLatestSession().executeAsOneOrNull() ?: return null
        val photos = queries.selectPhotosBySession(session.id).executeAsList().map {
            ProofPhoto(
                id = it.id,
                itemName = it.item_name,
                localPath = it.local_path,
                overlayText = it.overlay_text,
                createdAt = Instant.parse(it.created_at)
            )
        }

        return ProofSession(
            id = session.id,
            mode = SessionMode.valueOf(session.mode),
            status = SessionStatus.valueOf(session.status),
            createdAt = Instant.parse(session.created_at),
            signedAt = session.signed_at?.let(Instant::parse),
            latitude = session.latitude,
            longitude = session.longitude,
            confirmedManually = session.confirmed_manually == 1L,
            photos = photos
        )
    }

    fun purgeOlderThan(hours: Int): List<String> {
        val before = Clock.System.now() - hours.hours
        val latest = latestSession()
        val paths = latest?.photos?.map { it.localPath }.orEmpty()
        queries.deleteOldSessions(before.toString())
        queries.deleteAllPhotos()
        return paths
    }
}
