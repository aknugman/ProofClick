package com.proofclick.shared

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.proofclick.shared.presentation.AppLanguage

@Composable
actual fun PermissionRationaleDialog(language: AppLanguage, onDismiss: () -> Unit) {
    val title = if (language == AppLanguage.RU) {
        "Геоданные и доступ к Wi-Fi"
    } else {
        "Location and Wi-Fi Access"
    }
    val body = if (language == AppLanguage.RU) {
        "Геоданные используются только для определения домашнего Wi-Fi и геозоны для автонапоминаний."
    } else {
        "Location is used only to detect home Wi-Fi and geofence reminders."
    }
    val action = if (language == AppLanguage.RU) "ОК" else "OK"

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(action)
            }
        },
        title = { Text(title) },
        text = { Text(body) }
    )
}
