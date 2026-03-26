package com.proofclick.android

import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

@Composable
fun AndroidPermissionGate(
    permissions: List<String>,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    var hasRequested by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        hasRequested = true
    }

    val granted = permissions.all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    if (!granted && !hasRequested) {
        AlertDialog(
            onDismissRequest = { hasRequested = true },
            title = { Text("Зачем ProofClick геоданные и Nearby Wi-Fi") },
            text = {
                Text(
                    "Камера нужна, чтобы быстро сделать подтверждающие фото по чеклисту. " +
                    "Разрешения нужны только для определения домашнего Wi-Fi SSID " +
                        "и автоматических напоминаний, когда вы выходите из дома."
                )
            },
            confirmButton = {
                TextButton(onClick = { launcher.launch(permissions.toTypedArray()) }) {
                    Text("Продолжить")
                }
            },
            dismissButton = {
                TextButton(onClick = { hasRequested = true }) {
                    Text("Позже")
                }
            }
        )
    }

    if (granted) {
        content()
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Для работы камеры нужны разрешения")
            Button(
                onClick = {
                    hasRequested = true
                    launcher.launch(permissions.toTypedArray())
                },
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Text("Выдать разрешения")
            }
        }
    }
}
