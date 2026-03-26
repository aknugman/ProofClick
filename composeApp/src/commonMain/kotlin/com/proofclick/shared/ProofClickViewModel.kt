package com.proofclick.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
fun rememberStore(): com.proofclick.shared.presentation.ProofClickStore {
    val deps = remember { createDependencies() }
    return deps.store
}
