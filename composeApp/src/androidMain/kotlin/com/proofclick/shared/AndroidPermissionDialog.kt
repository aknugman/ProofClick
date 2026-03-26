package com.proofclick.shared

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.proofclick.shared.presentation.AppLanguage

@Composable
actual fun PermissionRationaleDialog(language: AppLanguage, onDismiss: () -> Unit) {
    val title = if (language == AppLanguage.RU) {
        "Геоданные и Nearby Wi-Fi"
    } else {
        "Location and Nearby Wi-Fi"
    }
    val body = if (language == AppLanguage.RU) {
        "ProofClick использует геоданные и Nearby Wi-Fi только для определения домашнего SSID и напоминаний при выходе из дома. Данные никуда не передаются."
    } else {
        "ProofClick uses location and Nearby Wi-Fi only to detect your home SSID and trigger leave-home reminders. Data is not shared."
    }
    val action = if (language == AppLanguage.RU) "Понятно" else "OK"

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
