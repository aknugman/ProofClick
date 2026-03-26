package com.proofclick.shared.presentation

import com.proofclick.shared.domain.ChecklistItem
import com.proofclick.shared.domain.ProofSession

data class ProofClickState(
    val isBusy: Boolean = false,
    val permissionRationaleOpen: Boolean = false,
    val checklist: List<ChecklistItem> = emptyList(),
    val checklistDraft: String = "",
    val selectedLat: Double = 0.0,
    val selectedLng: Double = 0.0,
    val latestSession: ProofSession? = null,
    val activeSessionId: String? = null,
    val manualModeActive: Boolean = false,
    val manualCheckedIds: Set<String> = emptySet(),
    val captureIndex: Int = 0,
    val snack: String? = null
)
