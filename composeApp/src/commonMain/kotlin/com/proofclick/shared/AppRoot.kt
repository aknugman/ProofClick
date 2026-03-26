package com.proofclick.shared

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Settings
import com.proofclick.shared.presentation.AppLanguage
import com.proofclick.shared.presentation.ProofClickIntent
import com.proofclick.shared.presentation.ProofClickStore
import com.proofclick.shared.domain.GeoPoint
import com.proofclick.shared.domain.HomeDefinition
import com.proofclick.shared.domain.ProofPhoto
import com.proofclick.shared.ui.PlatformPhotoPreview

private enum class MainTab {
    HOME,
    HISTORY,
    AUTOMATION,
    SETTINGS
}

private data class UiText(
    val appName: String,
    val appSubtitle: String,
    val houseStatus: String,
    val safe: String,
    val startCheck: String,
    val setup1: String,
    val defineHome: String,
    val wifiSsid: String,
    val coordinates: String,
    val yourChecklist: String,
    val recommended: String,
    val setupHelp: String,
    val whyGeo: String,
    val saveHome: String,
    val newItem: String,
    val addItem: String,
    val cameraStep: String,
    val tapCapture: String,
    val manualConfirmation: String,
    val confirmFinish: String,
    val proofHistory: String,
    val proofDetail: String,
    val automationTriggers: String,
    val triggerWifiLoss: String,
    val autoDelete24h: String,
    val geofenceReminder: String,
    val securityData: String,
    val authDisabled: String,
    val clearLocalData: String,
    val settings: String,
    val myHome: String,
    val myChecklist: String,
    val language: String,
    val historyStorage: String,
    val emptyHistory: String,
    val homeTab: String,
    val historyTab: String,
    val automationTab: String,
    val settingsTab: String,
    val enabled: String,
    val disabled: String,
    val noActiveItem: String,
    val checklistsFromSetup: String,
    val onboardingTitle: String,
    val onboardingBody: String,
    val getStarted: String,
    val todayProof: String,
    val itemOf: String
)

private fun uiText(language: AppLanguage): UiText {
    return if (language == AppLanguage.RU) {
        UiText(
            appName = "PROOFCLICK",
            appSubtitle = "Документируйте безопасность дома быстро и просто",
            houseStatus = "СОСТОЯНИЕ ДОМА",
            safe = "SAFE",
            startCheck = "НОВАЯ ПРОВЕРКА",
            setup1 = "Шаг 1",
            defineHome = "Определите дом",
            wifiSsid = "Домашний SSID",
            coordinates = "Координаты",
            yourChecklist = "Ваш чеклист",
            recommended = "Рекомендовано",
            setupHelp = "Настройте дом, Wi-Fi и рабочий список проверок.",
            whyGeo = "Зачем геоданные",
            saveHome = "Сохранить дом",
            newItem = "Новый пункт",
            addItem = "Добавить",
            cameraStep = "Камера",
            tapCapture = "Снять текущий пункт",
            manualConfirmation = "Ручное подтверждение",
            confirmFinish = "Подтвердить и завершить",
            proofHistory = "История доказательств",
            proofDetail = "Детали доказательства",
            automationTriggers = "Автотриггеры",
            triggerWifiLoss = "Триггер при потере Wi-Fi",
            autoDelete24h = "Автоудаление через 24ч",
            geofenceReminder = "Напоминание геозоны",
            securityData = "Безопасность и данные",
            authDisabled = "Авторизация отключена: 1 устройство = 1 пользователь",
            clearLocalData = "Очистить локальные данные",
            settings = "Настройки",
            myHome = "Мой дом",
            myChecklist = "Мой чеклист",
            language = "Язык",
            historyStorage = "История и хранилище",
            emptyHistory = "Пока нет сохраненных фото",
            homeTab = "Дом",
            historyTab = "История",
            automationTab = "Авто",
            settingsTab = "Профиль",
            enabled = "ВКЛ",
            disabled = "ВЫКЛ",
            noActiveItem = "Нет активного пункта",
            checklistsFromSetup = "Список из шага настройки",
            onboardingTitle = "Забудьте о тревоге.",
            onboardingBody = "Документируйте безопасность дома за секунды.",
            getStarted = "НАЧАТЬ",
            todayProof = "Сегодня",
            itemOf = "Пункт"
        )
    } else {
        UiText(
            appName = "PROOFCLICK",
            appSubtitle = "Document home safety quickly and simply",
            houseStatus = "HOUSE STATUS",
            safe = "SAFE",
            startCheck = "NEW CHECK",
            setup1 = "Setup 1",
            defineHome = "Define Home",
            wifiSsid = "Wi-Fi SSID",
            coordinates = "Coordinates",
            yourChecklist = "Your Checklist",
            recommended = "Recommended",
            setupHelp = "Configure home, Wi-Fi and your proof checklist.",
            whyGeo = "Why location",
            saveHome = "Save home",
            newItem = "New item",
            addItem = "Add item",
            cameraStep = "Camera Step",
            tapCapture = "Capture current item",
            manualConfirmation = "Manual Confirmation",
            confirmFinish = "Confirm and finish",
            proofHistory = "Proof History",
            proofDetail = "Proof Detail",
            automationTriggers = "Automation Triggers",
            triggerWifiLoss = "Trigger on Wi-Fi loss",
            autoDelete24h = "Auto-delete after 24h",
            geofenceReminder = "Geofence reminder",
            securityData = "Security & Data",
            authDisabled = "Authentication disabled: 1 device = 1 user",
            clearLocalData = "Clear local data",
            settings = "Settings",
            myHome = "My Home",
            myChecklist = "My Checklist",
            language = "Language",
            historyStorage = "History & storage",
            emptyHistory = "No saved photos yet",
            homeTab = "Home",
            historyTab = "History",
            automationTab = "Auto",
            settingsTab = "Settings",
            enabled = "ON",
            disabled = "OFF",
            noActiveItem = "No active item",
            checklistsFromSetup = "Checklist from setup",
            onboardingTitle = "Forget the anxiety.",
            onboardingBody = "Document your home safety in seconds.",
            getStarted = "GET STARTED",
            todayProof = "Today",
            itemOf = "Item"
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AppRoot() {
    val store = rememberStore()
    val state by store.state.collectAsState()
    var tab by remember { mutableStateOf(MainTab.HOME) }
    var selectedPhoto by remember { mutableStateOf<ProofPhoto?>(null) }
    val snackState = remember { SnackbarHostState() }
    val text = uiText(state.language)

    LaunchedEffect(state.snack) {
        state.snack?.let {
            snackState.showSnackbar(it)
            store.onIntent(ProofClickIntent.ConsumeSnack)
        }
    }

    if (!state.languageSelected) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFF40D97A),
                secondary = androidx.compose.ui.graphics.Color(0xFF7CE0A5),
                tertiary = androidx.compose.ui.graphics.Color(0xFF9AD9FF),
                background = androidx.compose.ui.graphics.Color(0xFF10171C),
                surface = androidx.compose.ui.graphics.Color(0xFF182229),
                surfaceContainer = androidx.compose.ui.graphics.Color(0xFF202D36),
                onPrimary = androidx.compose.ui.graphics.Color(0xFF0A1510),
                onBackground = androidx.compose.ui.graphics.Color(0xFFE9F0F4),
                onSurface = androidx.compose.ui.graphics.Color(0xFFE9F0F4)
            )
        ) {
            LanguageSelectionScreen(
                onPickRussian = {
                    store.onIntent(ProofClickIntent.SetLanguage(AppLanguage.RU))
                },
                onPickEnglish = {
                    store.onIntent(ProofClickIntent.SetLanguage(AppLanguage.EN))
                }
            )
        }
        return
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFF40D97A),
            secondary = androidx.compose.ui.graphics.Color(0xFF7CE0A5),
            tertiary = androidx.compose.ui.graphics.Color(0xFF9AD9FF),
            background = androidx.compose.ui.graphics.Color(0xFF10171C),
            surface = androidx.compose.ui.graphics.Color(0xFF182229),
            surfaceContainer = androidx.compose.ui.graphics.Color(0xFF202D36),
            onPrimary = androidx.compose.ui.graphics.Color(0xFF0A1510),
            onBackground = androidx.compose.ui.graphics.Color(0xFFE9F0F4),
            onSurface = androidx.compose.ui.graphics.Color(0xFFE9F0F4)
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackState) },
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                                Text(text.appName, fontWeight = FontWeight.Bold)
                                Text(
                                    text.appSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = tab == MainTab.HOME,
                            onClick = { tab = MainTab.HOME },
                            icon = { Icon(Icons.Rounded.Home, contentDescription = text.homeTab) },
                            label = { Text(text.homeTab) }
                        )
                        NavigationBarItem(
                            selected = tab == MainTab.HISTORY,
                            onClick = { tab = MainTab.HISTORY },
                            icon = { Icon(Icons.Rounded.History, contentDescription = text.historyTab) },
                            label = { Text(text.historyTab) }
                        )
                        NavigationBarItem(
                            selected = tab == MainTab.AUTOMATION,
                            onClick = { tab = MainTab.AUTOMATION },
                            icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = text.automationTab) },
                            label = { Text(text.automationTab) }
                        )
                        NavigationBarItem(
                            selected = tab == MainTab.SETTINGS,
                            onClick = { tab = MainTab.SETTINGS },
                            icon = { Icon(Icons.Rounded.Settings, contentDescription = text.settingsTab) },
                            label = { Text(text.settingsTab) }
                        )
                    }
                }
            ) { padding ->
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "tabTransition"
                ) { currentTab ->
                    when {
                        selectedPhoto != null -> ProofDetailScreen(
                            modifier = Modifier.padding(padding),
                            photo = selectedPhoto!!,
                            text = text,
                            onBack = { selectedPhoto = null }
                        )
                        else -> when (currentTab) {
                            MainTab.HOME -> HomeScreen(Modifier.padding(padding), store, text)
                            MainTab.HISTORY -> HistoryScreen(
                                modifier = Modifier.padding(padding),
                                state = state,
                                text = text,
                                onOpenPhoto = { selectedPhoto = it }
                            )
                            MainTab.AUTOMATION -> AutomationScreen(
                                Modifier.padding(padding),
                                store = store,
                                text = text,
                                language = state.language
                            )
                            MainTab.SETTINGS -> SettingsScreen(
                                Modifier.padding(padding),
                                store = store,
                                state = state,
                                text = text
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageSelectionScreen(
    onPickRussian: () -> Unit,
    onPickEnglish: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("PROOFCLICK", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Text("Выберите язык / Choose language", style = MaterialTheme.typography.titleMedium)
                Button(
                    onClick = onPickRussian,
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 56.dp)
                ) {
                    Text("Русский")
                }
                OutlinedButton(
                    onClick = onPickEnglish,
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 56.dp)
                ) {
                    Text("English")
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier,
    store: ProofClickStore,
    text: UiText
) {
    val state by store.state.collectAsState()
    val isAllFixed = state.latestSession?.status == com.proofclick.shared.domain.SessionStatus.SAFE && state.activeSessionId == null
    val isNotFixed = !isAllFixed
    val enabledItems = state.checklist.filter { it.enabled }
    val activeItem = enabledItems.getOrNull(state.captureIndex)
    val ctaPulse by rememberInfiniteTransition(label = "ctaPulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ctaScale"
    )
    val progressLabel = if (enabledItems.isEmpty()) {
        "${text.itemOf} 0/0"
    } else {
        "${text.itemOf} ${state.captureIndex + 1}/${enabledItems.size}"
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text.houseStatus, style = MaterialTheme.typography.labelLarge)
                    Text(text.safe, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                    Text(
                        state.latestSession?.photos?.lastOrNull()?.overlayText ?: text.emptyHistory,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatusBadge(
                            icon = Icons.Rounded.CheckCircle,
                            label = if (text.homeTab == "Дом") "Все зафиксировано / Дома" else "All fixed / Home",
                            active = isAllFixed,
                            activeColor = androidx.compose.ui.graphics.Color(0xFF39C96B)
                        )
                        StatusBadge(
                            icon = Icons.Rounded.WarningAmber,
                            label = if (text.homeTab == "Дом") "Не зафиксировано" else "Not fixed",
                            active = isNotFixed,
                            activeColor = androidx.compose.ui.graphics.Color(0xFFFF9800)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = { }, label = { Text(text.todayProof) })
                        AssistChip(onClick = { }, label = { Text(progressLabel) })
                    }
                    Button(
                        onClick = { store.onIntent(ProofClickIntent.StartCameraFlow) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .sizeIn(minHeight = 56.dp)
                            .graphicsLayer {
                                scaleX = ctaPulse
                                scaleY = ctaPulse
                            },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(text.startCheck)
                    }
                }
            }
        }

        item {
            SetupCard(
                text = text,
                checklist = state.checklist,
                checklistDraft = state.checklistDraft,
                homeDefinition = state.homeDefinition,
                currentSsid = state.currentSsid,
                currentGeoPoint = state.currentGeoPoint,
                onRationale = { store.onIntent(ProofClickIntent.ShowPermissionRationale) },
                onSaveHome = { store.onIntent(ProofClickIntent.SaveHomeDefinition) },
                onDraftChange = { store.onIntent(ProofClickIntent.UpdateChecklistDraft(it)) },
                onAddDraftItem = { store.onIntent(ProofClickIntent.AddChecklistDraftItem) },
                onToggleChecklistEnabled = { store.onIntent(ProofClickIntent.ToggleChecklistEnabled(it)) }
            )
        }

        item {
            SessionCard(
                text = text,
                checklist = state.checklist,
                manualModeActive = state.manualModeActive,
                manualCheckedIds = state.manualCheckedIds,
                activeItem = activeItem?.name,
                latestPhoto = state.latestSession?.photos?.lastOrNull(),
                isBusy = state.isBusy,
                onCapture = { store.onIntent(ProofClickIntent.CaptureCurrentItem) },
                onStartManual = { store.onIntent(ProofClickIntent.StartManualFlow) },
                onToggleManualItem = { store.onIntent(ProofClickIntent.ToggleManualItem(it)) },
                onCompleteManual = { store.onIntent(ProofClickIntent.FinishManualFlow) }
            )
        }
    }

    if (state.permissionRationaleOpen) {
        PermissionRationaleDialog(
            language = state.language,
            onDismiss = { store.onIntent(ProofClickIntent.DismissPermissionRationale) }
        )
    }
}

@Composable
private fun StatusBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    activeColor: androidx.compose.ui.graphics.Color
) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SetupCard(
    text: UiText,
    checklist: List<com.proofclick.shared.domain.ChecklistItem>,
    checklistDraft: String,
    homeDefinition: HomeDefinition,
    currentSsid: String?,
    currentGeoPoint: GeoPoint?,
    onRationale: () -> Unit,
    onSaveHome: () -> Unit,
    onDraftChange: (String) -> Unit,
    onAddDraftItem: () -> Unit,
    onToggleChecklistEnabled: (String) -> Unit
) {
    var setupStep by remember { mutableStateOf(1) }
    var compactMode by remember { mutableStateOf(homeDefinition.homeSsid != null && checklist.isNotEmpty()) }
    val currentWifiLabel = currentSsid ?: homeDefinition.homeSsid ?: if (text.homeTab == "Дом") "Не определено" else "Unavailable"
    val currentCoordinatesLabel = formatGeoPoint(currentGeoPoint, homeDefinition)

    if (compactMode) {
        Card {
            SettingsRow(
                title = if (text.homeTab == "Дом") "Текущие настройки дома и списка" else "Current home and checklist settings",
                subtitle = "$currentWifiLabel • ${checklist.count { it.enabled }} ${if (text.homeTab == "Дом") "активных" else "active"}",
                onClick = {
                    compactMode = false
                    setupStep = 1
                }
            )
        }
        return
    }

    Card {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("${text.setup1} / 2", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)

            if (setupStep == 1) {
                Text("${text.setup1}: ${text.defineHome}", style = MaterialTheme.typography.titleMedium)
                Text(text.setupHelp)

                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text.wifiSsid)
                        Text(currentWifiLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text.coordinates)
                        Text(currentCoordinatesLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onRationale, modifier = Modifier.weight(1f).sizeIn(minHeight = 56.dp)) {
                        Text(text.whyGeo)
                    }
                    Button(onClick = onSaveHome, modifier = Modifier.weight(1f).sizeIn(minHeight = 56.dp)) { Text(text.saveHome) }
                }

                Button(
                    onClick = { setupStep = 2 },
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 56.dp)
                ) {
                    Text(if (text.homeTab == "Дом") "Далее" else "Next")
                }
            } else {
                Text("2 / 2: ${text.yourChecklist}", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = checklistDraft,
                    onValueChange = onDraftChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text.newItem) }
                )
                Button(onClick = onAddDraftItem, modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 56.dp)) {
                    Text(text.addItem)
                }
                checklist.forEach { item ->
                    Button(
                        onClick = { onToggleChecklistEnabled(item.id) },
                        modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 56.dp),
                        colors = if (item.enabled) {
                            androidx.compose.material3.ButtonDefaults.buttonColors()
                        } else {
                            androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    ) {
                        Text(if (item.enabled) "${item.name} • ${text.enabled}" else "${item.name} • ${text.disabled}")
                    }
                }
                OutlinedButton(
                    onClick = { setupStep = 1 },
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 56.dp)
                ) {
                    Text(if (text.homeTab == "Дом") "Назад" else "Back")
                }
                Button(
                    onClick = { compactMode = true },
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 56.dp)
                ) {
                    Text(if (text.homeTab == "Дом") "Готово" else "Done")
                }
            }
        }
    }
}

@Composable
private fun SessionCard(
    text: UiText,
    checklist: List<com.proofclick.shared.domain.ChecklistItem>,
    manualModeActive: Boolean,
    manualCheckedIds: Set<String>,
    activeItem: String?,
    latestPhoto: ProofPhoto?,
    isBusy: Boolean,
    onCapture: () -> Unit,
    onStartManual: () -> Unit,
    onToggleManualItem: (String) -> Unit,
    onCompleteManual: () -> Unit
) {
    Card {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .sizeIn(minHeight = 420.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text.cameraStep, style = MaterialTheme.typography.titleMedium)
            Text(activeItem?.let { "${text.tapCapture}: $it" } ?: text.noActiveItem)

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text.tapCapture, style = MaterialTheme.typography.labelLarge)
                    Text(
                        activeItem ?: text.noActiveItem,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (text.homeTab == "Дом") {
                            "Живой видоискатель пока не реализован. После съемки ниже появится последний сохраненный кадр."
                        } else {
                            "Live viewfinder is not available yet. The last saved photo will appear below after capture."
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            latestPhoto?.let { photo ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (text.homeTab == "Дом") "Последний сохраненный кадр" else "Last saved shot",
                            style = MaterialTheme.typography.labelLarge
                        )
                        PlatformPhotoPreview(
                            localPath = photo.localPath,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(MaterialTheme.shapes.medium)
                        )
                        Text(photo.overlayText, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Button(
                onClick = onCapture,
                enabled = activeItem != null && !isBusy,
                modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 56.dp)
            ) {
                Text(
                    if (isBusy) {
                        if (text.homeTab == "Дом") "Сохраняем..." else "Saving..."
                    } else {
                        text.tapCapture
                    }
                )
            }

            Text(text.manualConfirmation, style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onStartManual, modifier = Modifier.weight(1f).sizeIn(minHeight = 56.dp)) { Text(text.manualConfirmation) }
                Button(onClick = onCompleteManual, modifier = Modifier.weight(1f).sizeIn(minHeight = 56.dp)) { Text(text.confirmFinish) }
            }
            if (manualModeActive) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
    }
}

@Composable
private fun HistoryScreen(
    modifier: Modifier,
    state: com.proofclick.shared.presentation.ProofClickState,
    text: UiText,
    onOpenPhoto: (ProofPhoto) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val photos = state.latestSession?.photos.orEmpty()

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text.proofHistory, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = { }, label = { Text("${photos.size} photos") })
                    AssistChip(onClick = { }, label = { Text(text.safe) })
                }
            }
        }

        if (photos.isEmpty()) {
            item {
                Card {
                    Text(
                        text.emptyHistory,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(photos) { photo ->
                Card(modifier = Modifier.clickable { onOpenPhoto(photo) }) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${text.proofDetail}: ${photo.itemName}", style = MaterialTheme.typography.titleMedium)
                        PlatformPhotoPreview(
                            localPath = photo.localPath,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(MaterialTheme.shapes.medium)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = { }, label = { Text(text.safe) })
                            AssistChip(onClick = { }, label = { Text(photo.overlayText.substringBefore("|")) })
                        }
                        Text(photo.overlayText, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProofDetailScreen(
    modifier: Modifier,
    photo: ProofPhoto,
    text: UiText,
    onBack: () -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onBack) { Text("←") }
                Text(text.proofDetail, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            }
        }
        item {
            Card {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(photo.itemName, style = MaterialTheme.typography.titleLarge)
                    PlatformPhotoPreview(
                        localPath = photo.localPath,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(MaterialTheme.shapes.large)
                    )
                    Text(photo.overlayText, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(photo.localPath, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun AutomationScreen(
    modifier: Modifier,
    store: ProofClickStore,
    text: UiText,
    language: AppLanguage
) {
    var wifiTrigger by remember { mutableStateOf(true) }
    var autoDelete by remember { mutableStateOf(true) }
    var geofence by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text.automationTriggers, style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = { }, label = { Text(text.recommended) })
                        AssistChip(onClick = { }, label = { Text(if (wifiTrigger && autoDelete && geofence) text.enabled else text.disabled) })
                    }
                    AutomationSwitch(text.triggerWifiLoss, wifiTrigger) { wifiTrigger = it }
                    AutomationSwitch(text.autoDelete24h, autoDelete) { autoDelete = it }
                    AutomationSwitch(text.geofenceReminder, geofence) { geofence = it }
                }
            }
        }

        item {
            Card {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text.securityData, style = MaterialTheme.typography.titleLarge)
                    Text(text.authDisabled, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        if (language == AppLanguage.RU) "Face/Touch ID: отключено" else "Face/Touch ID: disabled",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { store.onIntent(ProofClickIntent.PurgeForPrivacy) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = androidx.compose.ui.graphics.Color(0xFFB24040),
                            contentColor = androidx.compose.ui.graphics.Color.White
                        )
                    ) {
                        Text(text.clearLocalData)
                    }
                    Text(
                        text.historyStorage,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AutomationSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsScreen(
    modifier: Modifier,
    store: ProofClickStore,
    state: com.proofclick.shared.presentation.ProofClickState,
    text: UiText
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text.settings, style = MaterialTheme.typography.titleLarge)
                    Text(text.language)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { store.onIntent(ProofClickIntent.SetLanguage(AppLanguage.EN)) },
                            modifier = Modifier.width(120.dp),
                            colors = if (state.language == AppLanguage.EN) {
                                ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                            } else {
                                ButtonDefaults.outlinedButtonColors()
                            }
                        ) {
                            Text("English")
                        }
                        OutlinedButton(
                            onClick = { store.onIntent(ProofClickIntent.SetLanguage(AppLanguage.RU)) },
                            modifier = Modifier.width(120.dp),
                            colors = if (state.language == AppLanguage.RU) {
                                ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                            } else {
                                ButtonDefaults.outlinedButtonColors()
                            }
                        ) {
                            Text("Русский")
                        }
                    }
                }
            }
        }

        item {
            Card {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsRow(
                        title = text.myHome,
                        subtitle = "${text.coordinates}: ${state.selectedLat}, ${state.selectedLng}"
                    )
                    SettingsRow(
                        title = text.myChecklist,
                        subtitle = "${state.checklist.count { it.enabled }} ${text.enabled}"
                    )
                    SettingsRow(
                        title = text.historyStorage,
                        subtitle = state.latestSession?.status?.name ?: text.emptyHistory
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(title: String, subtitle: String, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(">", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun formatGeoPoint(currentGeoPoint: GeoPoint?, homeDefinition: HomeDefinition): String {
    val latitude = currentGeoPoint?.latitude ?: homeDefinition.latitude
    val longitude = currentGeoPoint?.longitude ?: homeDefinition.longitude
    if (latitude == null || longitude == null) return "-"
    return "${"%.5f".format(latitude)}, ${"%.5f".format(longitude)}"
}

@Composable
expect fun PermissionRationaleDialog(language: AppLanguage, onDismiss: () -> Unit)
