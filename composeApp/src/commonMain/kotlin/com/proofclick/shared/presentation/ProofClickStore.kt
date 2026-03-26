package com.proofclick.shared.presentation

import com.proofclick.shared.data.SessionRepository
import com.proofclick.shared.domain.CameraInitializer
import com.proofclick.shared.domain.CaptureOutcome
import com.proofclick.shared.domain.ChecklistItem
import com.proofclick.shared.domain.GeoPoint
import com.proofclick.shared.domain.HapticFeedbackDriver
import com.proofclick.shared.domain.HomeDefinition
import com.proofclick.shared.domain.LocationProvider
import com.proofclick.shared.domain.SessionMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlin.math.round

class ProofClickStore(
    private val repository: SessionRepository,
    private val ssidProvider: com.proofclick.shared.domain.SsidProvider,
    private val locationProvider: LocationProvider,
    private val camera: CameraInitializer,
    private val haptic: HapticFeedbackDriver
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val _state = MutableStateFlow(ProofClickState())
    val state: StateFlow<ProofClickState> = _state.asStateFlow()
    private val manualChecks = mutableSetOf<String>()

    init {
        repository.seedDefaults()
        val home = repository.home()
        val savedLanguage = repository.loadLanguageCode()
            ?.let { code -> runCatching { AppLanguage.valueOf(code) }.getOrNull() }
        _state.value = _state.value.copy(
            language = savedLanguage ?: _state.value.language,
            languageSelected = savedLanguage != null,
            checklist = repository.checklist(),
            latestSession = repository.latestSession(),
            homeDefinition = home,
            selectedLat = home.latitude ?: 0.0,
            selectedLng = home.longitude ?: 0.0
        )
        refreshHomeSignals()
    }

    fun onIntent(intent: ProofClickIntent) {
        when (intent) {
            is ProofClickIntent.SetLanguage -> {
                repository.saveLanguageCode(intent.language.name)
                _state.value = _state.value.copy(language = intent.language, languageSelected = true)
            }
            ProofClickIntent.ShowPermissionRationale -> _state.value = _state.value.copy(permissionRationaleOpen = true)
            ProofClickIntent.DismissPermissionRationale -> _state.value = _state.value.copy(permissionRationaleOpen = false)
            ProofClickIntent.SaveHomeDefinition -> saveHome()
            is ProofClickIntent.UpdateMapPin -> {
                _state.value = _state.value.copy(selectedLat = intent.latitude, selectedLng = intent.longitude)
            }
            ProofClickIntent.StartCameraFlow -> startCameraFlow()
            ProofClickIntent.CaptureCurrentItem -> captureCurrentItem()
            ProofClickIntent.StartManualFlow -> startManualFlow()
            is ProofClickIntent.ToggleManualItem -> toggleManual(intent.itemId)
            ProofClickIntent.FinishManualFlow -> finishManual()
            is ProofClickIntent.UpdateChecklistDraft -> {
                _state.value = _state.value.copy(checklistDraft = intent.value)
            }
            ProofClickIntent.AddChecklistDraftItem -> addChecklistDraftItem()
            is ProofClickIntent.ToggleChecklistEnabled -> toggleChecklistEnabled(intent.itemId)
            ProofClickIntent.PurgeForPrivacy -> purgeNow()
            ProofClickIntent.ConsumeSnack -> _state.value = _state.value.copy(snack = null)
        }
    }

    private fun enabledChecklist(): List<ChecklistItem> = _state.value.checklist.filter { it.enabled }

    private fun text(en: String, ru: String): String {
        return if (_state.value.language == AppLanguage.RU) ru else en
    }

    private fun refreshHomeSignals() {
        scope.launch {
            val ssid = ssidProvider.currentSsid()
            val geoPoint = locationProvider.currentGeoPoint()
            _state.value = _state.value.copy(
                currentSsid = ssid,
                currentGeoPoint = geoPoint,
                selectedLat = geoPoint?.latitude ?: _state.value.selectedLat,
                selectedLng = geoPoint?.longitude ?: _state.value.selectedLng
            )
        }
    }

    private fun saveHome() {
        scope.launch {
            val ssid = ssidProvider.currentSsid()
            val geoPoint = locationProvider.currentGeoPoint()
            val home = HomeDefinition(
                homeSsid = ssid,
                latitude = geoPoint?.latitude ?: _state.value.selectedLat,
                longitude = geoPoint?.longitude ?: _state.value.selectedLng,
                radiusMeters = 100
            )
            repository.saveHome(
                home
            )
            _state.value = _state.value.copy(
                homeDefinition = home,
                currentSsid = ssid,
                currentGeoPoint = geoPoint,
                selectedLat = home.latitude ?: _state.value.selectedLat,
                selectedLng = home.longitude ?: _state.value.selectedLng,
                snack = text(
                    en = "Home saved (SSID + geofence)",
                    ru = "Дом сохранен (SSID + геозона)"
                )
            )
        }
    }

    private fun startCameraFlow() {
        val current = _state.value
        val enabledItems = enabledChecklist()
        if (enabledItems.isEmpty()) {
            _state.value = current.copy(
                snack = text(
                    en = "Add at least one active checklist item",
                    ru = "Добавьте хотя бы один активный пункт чеклиста"
                )
            )
            return
        }
        if (!camera.isAvailable()) {
            _state.value = current.copy(
                snack = text(
                    en = "Camera is unavailable on this device",
                    ru = "Камера недоступна на этом устройстве"
                )
            )
            return
        }
        val sessionId = repository.begin(SessionMode.CAMERA, current.selectedLat, current.selectedLng)
        _state.value = current.copy(
            activeSessionId = sessionId,
            captureIndex = 0,
            manualModeActive = false,
            latestSession = repository.latestSession(),
            snack = text(
                en = "New check started",
                ru = "Новая проверка начата"
            )
        )
    }

    private fun captureCurrentItem() {
        val current = _state.value
        val id = current.activeSessionId ?: return
        val enabledItems = current.checklist.filter { it.enabled }
        val item = enabledItems.getOrNull(current.captureIndex) ?: return
        scope.launch {
            _state.value = current.copy(isBusy = true)
            val shot = camera.capture(item.name)
            when (shot) {
                is CaptureOutcome.Success -> {
                    val result = shot.result
                    val overlay = formatOverlay(result.timestampIso, result.latitude, result.longitude)
                    repository.addPhoto(id, item.name, result.localPath, overlay)
                    val latestSession = repository.latestSession()
                    val next = current.captureIndex + 1
                    if (next >= enabledItems.size) {
                        repository.signSafe(id, manual = false)
                        _state.value = _state.value.copy(
                            isBusy = false,
                            captureIndex = 0,
                            activeSessionId = null,
                            latestSession = repository.latestSession(),
                            snack = text(
                                en = "SAFE. Proof session completed",
                                ru = "SAFE. Сессия подтверждения завершена"
                            )
                        )
                    } else {
                        _state.value = _state.value.copy(
                            isBusy = false,
                            captureIndex = next,
                            latestSession = latestSession,
                            snack = text(
                                en = "Photo saved for ${item.name}",
                                ru = "Фото сохранено для пункта: ${item.name}"
                            )
                        )
                    }
                }
                CaptureOutcome.PermissionDenied -> {
                    _state.value = _state.value.copy(
                        isBusy = false,
                        snack = text(
                            en = "Camera permission denied",
                            ru = "Доступ к камере не предоставлен"
                        )
                    )
                }
                CaptureOutcome.CameraUnavailable -> {
                    _state.value = _state.value.copy(
                        isBusy = false,
                        snack = text(
                            en = "Camera is unavailable on this device",
                            ru = "Камера недоступна на этом устройстве"
                        )
                    )
                }
                CaptureOutcome.CaptureFailed -> {
                    _state.value = _state.value.copy(
                        isBusy = false,
                        snack = text(
                            en = "Capture failed: try again",
                            ru = "Съемка не удалась: попробуйте снова"
                        )
                    )
                }
            }
        }
    }

    private fun startManualFlow() {
        manualChecks.clear()
        val current = _state.value
        val enabledItems = enabledChecklist()
        if (enabledItems.isEmpty()) {
            _state.value = current.copy(
                snack = text(
                    en = "Add at least one active checklist item",
                    ru = "Добавьте хотя бы один активный пункт чеклиста"
                )
            )
            return
        }
        val sessionId = repository.begin(SessionMode.MANUAL, current.selectedLat, current.selectedLng)
        _state.value = current.copy(
            activeSessionId = sessionId,
            manualModeActive = true,
            manualCheckedIds = emptySet(),
            snack = text(en = "Manual confirmation mode", ru = "Режим ручного подтверждения")
        )
    }

    private fun toggleManual(itemId: String) {
        if (!manualChecks.add(itemId)) {
            manualChecks.remove(itemId)
        } else {
            haptic.confirmTick()
        }
        val total = enabledChecklist().size
        _state.value = _state.value.copy(
            manualCheckedIds = manualChecks.toSet(),
            snack = text(
                en = "Checked: ${manualChecks.size}/$total",
                ru = "Отмечено: ${manualChecks.size}/$total"
            )
        )
    }

    private fun finishManual() {
        val state = _state.value
        val id = state.activeSessionId ?: return
        val total = state.checklist.count { it.enabled }
        if (manualChecks.size != total) {
            _state.value = state.copy(
                snack = text(en = "Mark all items first", ru = "Сначала отметьте все пункты")
            )
            return
        }
        repository.signSafe(id, manual = true)
        _state.value = state.copy(
            activeSessionId = null,
            manualModeActive = false,
            manualCheckedIds = emptySet(),
            latestSession = repository.latestSession(),
            snack = text(en = "SAFE. Confirmed manually", ru = "SAFE. Подтверждено вручную")
        )
    }

    private fun addChecklistDraftItem() {
        val state = _state.value
        val title = state.checklistDraft.trim()
        if (title.isEmpty()) {
            _state.value = state.copy(
                snack = text(en = "Enter item title", ru = "Введите название пункта")
            )
            return
        }

        val next = state.checklist + ChecklistItem(
            id = "custom_${Clock.System.now().toEpochMilliseconds()}",
            name = title,
            enabled = true
        )
        repository.saveChecklist(next)
        _state.value = state.copy(
            checklist = next,
            checklistDraft = "",
            snack = text(en = "Item added", ru = "Пункт добавлен")
        )
    }

    private fun toggleChecklistEnabled(itemId: String) {
        val state = _state.value
        val next = state.checklist.map {
            if (it.id == itemId) it.copy(enabled = !it.enabled) else it
        }
        repository.saveChecklist(next)
        manualChecks.retainAll(next.filter { it.enabled }.map { it.id }.toSet())
        _state.value = state.copy(
            checklist = next,
            manualCheckedIds = manualChecks.toSet(),
            snack = text(en = "Checklist updated", ru = "Чеклист обновлен")
        )
    }

    private fun formatOverlay(timestampIso: String, latitude: Double?, longitude: Double?): String {
        val dateTime = timestampIso.replace("T", " ").substringBefore(".")
        val lat = latitude?.let { round(it * 1_000_000.0) / 1_000_000.0 }?.toString() ?: "n/a"
        val lng = longitude?.let { round(it * 1_000_000.0) / 1_000_000.0 }?.toString() ?: "n/a"
        return if (_state.value.language == AppLanguage.RU) {
            "$dateTime | ГЕО: $lat,$lng"
        } else {
            "$dateTime | GPS: $lat,$lng"
        }
    }

    private fun purgeNow() {
        scope.launch {
            val paths = repository.purgeOlderThan(24)
            camera.purgeLocalFiles(paths)
            _state.value = _state.value.copy(
                snack = text(
                    en = "Private data cleanup complete",
                    ru = "Очистка приватных данных завершена"
                )
            )
        }
    }
}
