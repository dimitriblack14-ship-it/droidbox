package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MainTab
import com.example.ui.screens.DevicesTabScreen
import com.example.ui.screens.EmulatorTabScreen
import com.example.ui.screens.ToolsTabScreen
import com.example.ui.theme.DroidBoxTheme
import com.example.viewmodel.EmulatorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: EmulatorViewModel = viewModel()
            val darkTheme by vm.workbenchDarkTheme.collectAsStateWithLifecycle()

            DroidBoxTheme(darkTheme = darkTheme) {
                DroidBoxApp(vm = vm)
            }
        }
    }
}

@Composable
private fun DroidBoxApp(vm: EmulatorViewModel) {
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val devices by vm.devices.collectAsStateWithLifecycle()
    val activeDeviceId by vm.activeDeviceId.collectAsStateWithLifecycle()
    val bootState by vm.bootState.collectAsStateWithLifecycle()
    val bootStageText by vm.bootStageText.collectAsStateWithLifecycle()
    val bootProgress by vm.bootProgress.collectAsStateWithLifecycle()
    val currentApp by vm.currentApp.collectAsStateWithLifecycle()
    val recentApps by vm.recentApps.collectAsStateWithLifecycle()
    val showRecents by vm.showRecents.collectAsStateWithLifecycle()
    val quickSettingsOpen by vm.quickSettingsOpen.collectAsStateWithLifecycle()
    val hardware by vm.hardware.collectAsStateWithLifecycle()
    val vfs by vm.vfs.collectAsStateWithLifecycle()
    val terminalCwd by vm.terminalCwd.collectAsStateWithLifecycle()
    val terminalLines by vm.terminalLines.collectAsStateWithLifecycle()
    val notes by vm.activeNotes.collectAsStateWithLifecycle()
    val snapshots by vm.activeSnapshots.collectAsStateWithLifecycle()
    val logs by vm.logs.collectAsStateWithLifecycle()
    val logFilterLevel by vm.logFilterLevel.collectAsStateWithLifecycle()
    val logSearchQuery by vm.logSearchQuery.collectAsStateWithLifecycle()
    val telemetry by vm.telemetry.collectAsStateWithLifecycle()
    val apkResult by vm.apkResult.collectAsStateWithLifecycle()
    val apkLoading by vm.apkLoading.collectAsStateWithLifecycle()
    val apkError by vm.apkError.collectAsStateWithLifecycle()
    val snakeHighScore by vm.snakeHighScore.collectAsStateWithLifecycle()
    val statusBanner by vm.statusBanner.collectAsStateWithLifecycle()
    val workbenchDarkTheme by vm.workbenchDarkTheme.collectAsStateWithLifecycle()

    val activeDevice = devices.firstOrNull { it.id == activeDeviceId } ?: devices.firstOrNull()

    // Safe read-only APK/ZIP document picker (zero storage permissions, no DCL)
    val apkPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) vm.inspectApkUri(uri)
    }

    // Intercept system back cleanly to navigate inside the virtual OS or return to Emulator tab
    BackHandler(
        enabled = selectedTab != MainTab.EMULATOR ||
            quickSettingsOpen || showRecents || currentApp != null
    ) {
        if (selectedTab != MainTab.EMULATOR) {
            vm.selectTab(MainTab.EMULATOR)
        } else {
            vm.pressBack()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                when (selectedTab) {
                    MainTab.EMULATOR -> EmulatorTabScreen(
                        device = activeDevice,
                        bootState = bootState,
                        bootStageText = bootStageText,
                        bootProgress = bootProgress,
                        currentApp = currentApp,
                        recentApps = recentApps,
                        showRecents = showRecents,
                        quickSettingsOpen = quickSettingsOpen,
                        hardware = hardware,
                        vfs = vfs,
                        terminalCwd = terminalCwd,
                        terminalLines = terminalLines,
                        notes = notes,
                        telemetry = telemetry,
                        apkResult = apkResult,
                        apkLoading = apkLoading,
                        apkError = apkError,
                        snakeHighScore = snakeHighScore,
                        statusBanner = statusBanner,
                        onSwitchDeviceClick = { vm.selectTab(MainTab.DEVICES) },
                        onTogglePower = vm::togglePower,
                        onReboot = vm::rebootDevice,
                        onRotate = vm::toggleRotation,
                        onScreenshot = vm::captureScreenshot,
                        onSaveSnapshot = { vm.saveSnapshot() },
                        onVolumeUp = { vm.adjustVolume(+1) },
                        onVolumeDown = { vm.adjustVolume(-1) },
                        onOpenApp = vm::openApp,
                        onPressBack = { vm.pressBack() },
                        onPressHome = vm::pressHome,
                        onToggleRecents = vm::toggleRecents,
                        onCloseRecentApp = vm::closeRecentApp,
                        onClearAllRecents = vm::clearAllRecents,
                        onToggleQuickSettings = vm::toggleQuickSettings,
                        onToggleWifi = vm::toggleWifi,
                        onToggleBluetooth = vm::toggleBluetooth,
                        onToggleAirplane = vm::toggleAirplaneMode,
                        onToggleTorch = vm::toggleTorch,
                        onToggleVmTheme = vm::toggleVmTheme,
                        onBrightnessChange = vm::setBrightness,
                        onRunShellCommand = vm::runShellCommand,
                        onCreateVfsFolder = vm::createVfsFolder,
                        onSaveVfsFile = vm::createOrUpdateVfsFile,
                        onDeleteVfsNode = vm::deleteVfsNode,
                        onSaveNote = vm::saveNote,
                        onDeleteNote = vm::deleteNote,
                        onSelectWallpaper = vm::updateActiveWallpaper,
                        onToggleDevFps = vm::toggleDevFps,
                        onToggleDevGrid = vm::toggleDevGrid,
                        onPickApk = {
                            apkPickerLauncher.launch(
                                arrayOf(
                                    "application/vnd.android.package-archive",
                                    "application/zip",
                                    "application/octet-stream"
                                )
                            )
                        },
                        onClearApk = vm::clearApkResult,
                        onToggleExtraApp = vm::setExtraAppInstalled,
                        onSnakeScore = vm::reportSnakeScore,
                        modifier = Modifier.weight(1f)
                    )

                    MainTab.DEVICES -> DevicesTabScreen(
                        devices = devices,
                        activeDeviceId = activeDeviceId,
                        onBootDevice = vm::bootDevice,
                        onDeleteDevice = vm::deleteDevice,
                        onCreateDevice = vm::createDevice,
                        modifier = Modifier.weight(1f)
                    )

                    MainTab.TOOLS -> ToolsTabScreen(
                        hardware = hardware,
                        snapshots = snapshots,
                        logs = logs,
                        logFilterLevel = logFilterLevel,
                        logSearchQuery = logSearchQuery,
                        workbenchDarkTheme = workbenchDarkTheme,
                        onToggleWorkbenchTheme = vm::toggleWorkbenchTheme,
                        onBatteryChange = vm::setBatteryLevel,
                        onToggleCharging = vm::toggleCharging,
                        onVolumeDelta = vm::adjustVolume,
                        onNetworkMode = vm::setNetworkMode,
                        onToggleAirplane = vm::toggleAirplaneMode,
                        onGpsPreset = vm::setGpsPreset,
                        onToggleRotate = vm::toggleRotation,
                        onToggleDevFps = vm::toggleDevFps,
                        onToggleDevGrid = vm::toggleDevGrid,
                        onSaveSnapshot = vm::saveSnapshot,
                        onRestoreSnapshot = vm::restoreSnapshot,
                        onDeleteSnapshot = vm::deleteSnapshot,
                        onLogFilterChange = vm::setLogFilterLevel,
                        onLogSearchChange = vm::setLogSearchQuery,
                        onClearLogs = vm::clearLogs,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.EMULATOR -> if (selected) Icons.Filled.PhoneAndroid else Icons.Outlined.PhoneAndroid
    MainTab.DEVICES -> if (selected) Icons.Filled.Devices else Icons.Outlined.Devices
    MainTab.TOOLS -> if (selected) Icons.Filled.Build else Icons.Outlined.Build
}
