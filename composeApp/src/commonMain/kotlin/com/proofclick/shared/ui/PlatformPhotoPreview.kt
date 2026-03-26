package com.proofclick.shared.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun PlatformPhotoPreview(
    localPath: String,
    modifier: Modifier = Modifier
)
