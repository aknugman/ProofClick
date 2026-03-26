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
                Text("ОК")
            }
        },
        title = { Text("Геоданные и доступ к Wi-Fi") },
        text = {
            Text(
                "Геоданные используются только для определения домашнего Wi-Fi и геозоны для автонапоминаний."
            )
        }
    )
}
