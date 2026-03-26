package com.proofclick.shared

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
actual fun PermissionRationaleDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Понятно")
            }
        },
        title = { Text("Геоданные и Nearby Wi-Fi") },
        text = {
            Text(
                "ProofClick использует геоданные и Nearby Wi-Fi только для определения домашнего SSID " +
                    "и напоминаний при выходе из дома. Данные никуда не передаются."
            )
        }
    )
}
