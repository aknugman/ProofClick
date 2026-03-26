package com.proofclick.shared

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.proofclick.shared.presentation.ProofClickIntent
import com.proofclick.shared.presentation.ProofClickStore
import com.proofclick.shared.ui.PlatformPhotoPreview

@Composable
fun AppRoot() {
    val store = rememberStore()
    val state by store.state.collectAsState()
    val snackState = remember { SnackbarHostState() }

    LaunchedEffect(state.snack) {
        state.snack?.let {
            snackState.showSnackbar(it)
            store.onIntent(ProofClickIntent.ConsumeSnack)
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackState) }
            ) { padding ->
                DashboardScreen(
                    modifier = Modifier.padding(padding),
                    store = store
                )
            }
        }
    }
}

@Composable
private fun DashboardScreen(modifier: Modifier, store: ProofClickStore) {
    val state by store.state.collectAsState()
    val item = state.checklist.getOrNull(state.captureIndex)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("ProofClick", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Text("Темная тема по умолчанию и спокойный 10-секундный ритуал.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        item {
            SetupCard(
                checklist = state.checklist,
                checklistDraft = state.checklistDraft,
                onRationale = { store.onIntent(ProofClickIntent.ShowPermissionRationale) },
                onSaveHome = { store.onIntent(ProofClickIntent.SaveHomeDefinition) },
                onDraftChange = { store.onIntent(ProofClickIntent.UpdateChecklistDraft(it)) },
                onAddDraftItem = { store.onIntent(ProofClickIntent.AddChecklistDraftItem) },
                onToggleChecklistEnabled = { store.onIntent(ProofClickIntent.ToggleChecklistEnabled(it)) }
            )
        }

        item {
            SessionCard(
                checklist = state.checklist,
                manualModeActive = state.manualModeActive,
                manualCheckedIds = state.manualCheckedIds,
                activeItem = item?.name,
                onStartCamera = { store.onIntent(ProofClickIntent.StartCameraFlow) },
                onCapture = { store.onIntent(ProofClickIntent.CaptureCurrentItem) },
                onStartManual = { store.onIntent(ProofClickIntent.StartManualFlow) },
                onToggleManualItem = { store.onIntent(ProofClickIntent.ToggleManualItem(it)) },
                onCompleteManual = { store.onIntent(ProofClickIntent.FinishManualFlow) }
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AssistChip(onClick = { store.onIntent(ProofClickIntent.PurgeForPrivacy) }, label = { Text("Очистить фото") })
                AssistChip(onClick = { }, label = { Text("Predictive Back включен") })
            }
        }

        item {
            Text("Последняя сессия", style = MaterialTheme.typography.titleMedium)
        }

        items(state.latestSession?.photos.orEmpty()) { photo ->
            Card {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(photo.itemName, style = MaterialTheme.typography.titleMedium)
                    Box {
                        PlatformPhotoPreview(
                            localPath = photo.localPath,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(MaterialTheme.shapes.medium)
                        )
                        Card(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                            )
                        ) {
                            Text(
                                text = photo.overlayText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Text(photo.localPath, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Card {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Статус безопасности", style = MaterialTheme.typography.titleMedium)
                    Text(state.latestSession?.status?.name ?: "Сессий пока нет")
                    Text("Системные панели учитываются через WindowInsets")
                    Text("Напоминания Android работают через receiver и worker")
                }
            }
        }
    }

    if (state.permissionRationaleOpen) {
        PermissionRationaleDialog(onDismiss = { store.onIntent(ProofClickIntent.DismissPermissionRationale) })
    }
}

@Composable
private fun SetupCard(
    checklist: List<com.proofclick.shared.domain.ChecklistItem>,
    checklistDraft: String,
    onRationale: () -> Unit,
    onSaveHome: () -> Unit,
    onDraftChange: (String) -> Unit,
    onAddDraftItem: () -> Unit,
    onToggleChecklistEnabled: (String) -> Unit
) {
    Card {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Начальная настройка", style = MaterialTheme.typography.titleMedium)
            Text("Сохраните домашний Wi-Fi SSID и точку домашней геозоны.")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onRationale, modifier = Modifier.sizeIn(minHeight = 60.dp)) { Text("Зачем геоданные?") }
                Button(onClick = onSaveHome, modifier = Modifier.sizeIn(minHeight = 60.dp)) { Text("Сохранить дом") }
            }
            OutlinedTextField(
                value = checklistDraft,
                onValueChange = onDraftChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Новый пункт чеклиста") }
            )
            Button(onClick = onAddDraftItem, modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 60.dp)) {
                Text("Добавить пункт")
            }
            Text("Активные пункты")
            checklist.forEach { item ->
                Button(
                    onClick = { onToggleChecklistEnabled(item.id) },
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 60.dp),
                    colors = if (item.enabled) {
                        androidx.compose.material3.ButtonDefaults.buttonColors()
                    } else {
                        androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                ) {
                    Text(if (item.enabled) "${item.name} • ВКЛ" else "${item.name} • ВЫКЛ")
                }
            }
        }
    }
}

@Composable
private fun SessionCard(
    checklist: List<com.proofclick.shared.domain.ChecklistItem>,
    manualModeActive: Boolean,
    manualCheckedIds: Set<String>,
    activeItem: String?,
    onStartCamera: () -> Unit,
    onCapture: () -> Unit,
    onStartManual: () -> Unit,
    onToggleManualItem: (String) -> Unit,
    onCompleteManual: () -> Unit
) {
    Card {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("10-секундный режим", style = MaterialTheme.typography.titleMedium)
            Text(activeItem?.let { "Снимите сейчас: $it" } ?: "Нет активного пункта")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onStartCamera, modifier = Modifier.sizeIn(minHeight = 60.dp)) { Text("Режим камеры") }
                Button(onClick = onCapture, modifier = Modifier.sizeIn(minHeight = 60.dp)) { Text("Снять") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onStartManual, modifier = Modifier.sizeIn(minHeight = 60.dp)) { Text("Ручной режим") }
                Button(onClick = onCompleteManual, modifier = Modifier.sizeIn(minHeight = 60.dp)) { Text("Подтвердить вручную") }
            }
            if (manualModeActive) {
                checklist.filter { it.enabled }.forEach { item ->
                    val checked = manualCheckedIds.contains(item.id)
                    Button(
                        onClick = { onToggleManualItem(item.id) },
                        modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 60.dp),
                        colors = if (checked) {
                            androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        } else {
                            androidx.compose.material3.ButtonDefaults.buttonColors()
                        }
                    ) {
                        Text(if (checked) "✓ ${item.name}" else item.name)
                    }
                }
            }
        }
    }
}

@Composable
expect fun PermissionRationaleDialog(onDismiss: () -> Unit)
