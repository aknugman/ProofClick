package com.proofclick.shared.presentation

sealed interface ProofClickIntent {
    data class SetLanguage(val language: AppLanguage) : ProofClickIntent
    data object ShowPermissionRationale : ProofClickIntent
    data object DismissPermissionRationale : ProofClickIntent
    data object SaveHomeDefinition : ProofClickIntent
    data class UpdateMapPin(val latitude: Double, val longitude: Double) : ProofClickIntent
    data object StartCameraFlow : ProofClickIntent
    data object CaptureCurrentItem : ProofClickIntent
    data object StartManualFlow : ProofClickIntent
    data class ToggleManualItem(val itemId: String) : ProofClickIntent
    data object FinishManualFlow : ProofClickIntent
    data class UpdateChecklistDraft(val value: String) : ProofClickIntent
    data object AddChecklistDraftItem : ProofClickIntent
    data class ToggleChecklistEnabled(val itemId: String) : ProofClickIntent
    data object PurgeForPrivacy : ProofClickIntent
    data object ConsumeSnack : ProofClickIntent
}
