package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ApkInspectionResult
import com.example.data.BootState
import com.example.data.HardwareState
import com.example.data.TelemetrySample
import com.example.data.TerminalLine
import com.example.data.VfsNode
import com.example.data.VirtualAppId
import com.example.data.VirtualDeviceEntity
import com.example.data.VirtualNoteEntity
import com.example.data.WallpaperOption
import com.example.ui.components.DeveloperGridOverlay
import com.example.ui.components.DeviceFrame
import com.example.ui.components.QuickSettingsOverlay
import com.example.ui.components.VirtualBootScreen
import com.example.ui.components.VirtualNavBar
import com.example.ui.components.VirtualPowerOffScreen
import com.example.ui.components.VirtualStatusBar
import com.example.ui.components.VolumeHudOverlay
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.virtualapps.VirtualApkInspectorApp
import com.example.ui.virtualapps.VirtualCalculatorApp
import com.example.ui.virtualapps.VirtualClockApp
import com.example.ui.virtualapps.VirtualFilesApp
import com.example.ui.virtualapps.VirtualLauncher
import com.example.ui.virtualapps.VirtualMonitorApp
import com.example.ui.virtualapps.VirtualNotesApp
import com.example.ui.virtualapps.VirtualPaintApp
import com.example.ui.virtualapps.VirtualRecentsOverlay
import com.example.ui.virtualapps.VirtualSettingsApp
import com.example.ui.virtualapps.VirtualSnakeApp
import com.example.ui.virtualapps.VirtualStoreApp
import com.example.ui.virtualapps.VirtualTerminalApp

@Composable
fun EmulatorTabScreen(
    device: VirtualDeviceEntity?,
    bootState: BootState,
    bootStageText: String,
    bootProgress: Float,
    currentApp: VirtualAppId?,
    recentApps: List<VirtualAppId>,
    showRecents: Boolean,
    quickSettingsOpen: Boolean,
    hardware: HardwareState,
    vfs: Map<String, VfsNode>,
    terminalCwd: String,
    terminalLines: List<TerminalLine>,
    notes: List<VirtualNoteEntity>,
    telemetry: List<TelemetrySample>,
    apkResult: ApkInspectionResult?,
    apkLoading: Boolean,
    apkError: String?,
    snakeHighScore: Int,
    statusBanner: String?,
    onSwitchDeviceClick: () -> Unit,
    onTogglePower: () -> Unit,
    onReboot: () -> Unit,
    onRotate: () -> Unit,
    onScreenshot: () -> Unit,
    onSaveSnapshot: () -> Unit,
    onVolumeUp: () -> Unit,
    onVolumeDown: () -> Unit,
    onOpenApp: (VirtualAppId) -> Unit,
    onPressBack: () -> Unit,
    onPressHome: () -> Unit,
    onToggleRecents: () -> Unit,
    onCloseRecentApp: (VirtualAppId) -> Unit,
    onClearAllRecents: () -> Unit,
    onToggleQuickSettings: () -> Unit,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleAirplane: () -> Unit,
    onToggleTorch: () -> Unit,
    onToggleVmTheme: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onRunShellCommand: (String) -> Unit,
    onCreateVfsFolder: (String, String) -> Unit,
    onSaveVfsFile: (String, String, String) -> Unit,
    onDeleteVfsNode: (String) -> Unit,
    onSaveNote: (String, String, VirtualNoteEntity?) -> Unit,
    onDeleteNote: (VirtualNoteEntity) -> Unit,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onToggleDevFps: () -> Unit,
    onToggleDevGrid: () -> Unit,
    onPickApk: () -> Unit,
    onClearApk: () -> Unit,
    onToggleExtraApp: (VirtualAppId, Boolean) -> Unit,
    onSnakeScore: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (device == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Carregando máquinas virtuais...", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    val latestTelemetry = telemetry.lastOrNull()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        val isWide = maxWidth >= 720.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top workbench header bar
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onSwitchDeviceClick)
                            .padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    when (bootState) {
                                        BootState.RUNNING -> MintPrimary
                                        BootState.BOOTING -> Color(0xFFFFB703)
                                        BootState.OFF -> Color(0xFFFF5C72)
                                    }
                                )
                        )
                        Column {
                            Text(
                                text = device.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Android ${device.androidVersion} · API ${device.apiLevel} · ${device.ramGb} GB",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (hardware.showDevFps && bootState == BootState.RUNNING) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${latestTelemetry?.fps?.toInt() ?: 60} FPS",
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontSize = 10.sp,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onSwitchDeviceClick,
                            modifier = Modifier.testTag("switch_device_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwapHoriz,
                                contentDescription = "Trocar dispositivo virtual",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Main stage (Device Frame + Optional Side Panel on Expanded screens)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(end = if (!hardware.isLandscape) 12.dp else 0.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DeviceFrame(
                        formFactor = device.formFactorEnum(),
                        isLandscape = hardware.isLandscape,
                        isPoweredOn = bootState != BootState.OFF,
                        onPowerClick = onTogglePower,
                        onVolumeUpClick = onVolumeUp,
                        onVolumeDownClick = onVolumeDown
                    ) {
                        val isLightApp = currentApp in listOf(
                            VirtualAppId.FILES,
                            VirtualAppId.CALCULATOR,
                            VirtualAppId.NOTES,
                            VirtualAppId.CLOCK,
                            VirtualAppId.SETTINGS
                        ) && !hardware.vmDarkTheme

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(hardware.brightness)
                        ) {
                            when (bootState) {
                                BootState.OFF -> VirtualPowerOffScreen(
                                    deviceName = device.name,
                                    onPowerOn = onTogglePower
                                )
                                BootState.BOOTING -> VirtualBootScreen(
                                    device = device,
                                    stageText = bootStageText,
                                    progress = bootProgress
                                )
                                BootState.RUNNING -> {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                            when (currentApp) {
                                                null -> VirtualLauncher(
                                                    device = device,
                                                    hardware = hardware,
                                                    latestTelemetry = latestTelemetry,
                                                    onOpenApp = onOpenApp,
                                                    onOpenQuickSearch = { onOpenApp(VirtualAppId.TERMINAL) }
                                                )
                                                VirtualAppId.TERMINAL -> VirtualTerminalApp(
                                                    cwd = terminalCwd,
                                                    lines = terminalLines,
                                                    onRunCommand = onRunShellCommand
                                                )
                                                VirtualAppId.FILES -> VirtualFilesApp(
                                                    darkMode = hardware.vmDarkTheme,
                                                    vfs = vfs,
                                                    onCreateFolder = onCreateVfsFolder,
                                                    onSaveFile = onSaveVfsFile,
                                                    onDeleteNode = onDeleteVfsNode
                                                )
                                                VirtualAppId.CALCULATOR -> VirtualCalculatorApp(
                                                    darkMode = hardware.vmDarkTheme
                                                )
                                                VirtualAppId.NOTES -> VirtualNotesApp(
                                                    darkMode = hardware.vmDarkTheme,
                                                    notes = notes,
                                                    onSaveNote = onSaveNote,
                                                    onDeleteNote = onDeleteNote
                                                )
                                                VirtualAppId.CLOCK -> VirtualClockApp(
                                                    darkMode = hardware.vmDarkTheme
                                                )
                                                VirtualAppId.SETTINGS -> VirtualSettingsApp(
                                                    device = device,
                                                    hardware = hardware,
                                                    onToggleVmTheme = onToggleVmTheme,
                                                    onSelectWallpaper = onSelectWallpaper,
                                                    onToggleDevFps = onToggleDevFps,
                                                    onToggleDevGrid = onToggleDevGrid,
                                                    onToggleRotate = onRotate
                                                )
                                                VirtualAppId.SNAKE -> VirtualSnakeApp(
                                                    highScore = snakeHighScore,
                                                    onScoreUpdate = onSnakeScore
                                                )
                                                VirtualAppId.MONITOR -> VirtualMonitorApp(
                                                    device = device,
                                                    samples = telemetry,
                                                    openAppsCount = recentApps.size
                                                )
                                                VirtualAppId.APK_INSPECTOR -> VirtualApkInspectorApp(
                                                    result = apkResult,
                                                    loading = apkLoading,
                                                    error = apkError,
                                                    onPickApk = onPickApk,
                                                    onClear = onClearApk
                                                )
                                                VirtualAppId.STORE -> VirtualStoreApp(
                                                    device = device,
                                                    onToggleApp = onToggleExtraApp,
                                                    onOpenApp = onOpenApp
                                                )
                                                VirtualAppId.PAINT -> VirtualPaintApp()
                                            }

                                            // Status bar always sits cleanly on top
                                            VirtualStatusBar(
                                                hardware = hardware,
                                                darkContent = isLightApp && !quickSettingsOpen && !showRecents,
                                                onClick = onToggleQuickSettings,
                                                modifier = Modifier.align(Alignment.TopCenter)
                                            )

                                            // Optional Developer Layout Grid Overlay
                                            if (hardware.showDevGrid) {
                                                DeveloperGridOverlay()
                                            }

                                            // Quick Settings Shade
                                            QuickSettingsOverlay(
                                                visible = quickSettingsOpen,
                                                hardware = hardware,
                                                onToggleWifi = onToggleWifi,
                                                onToggleBluetooth = onToggleBluetooth,
                                                onToggleAirplane = onToggleAirplane,
                                                onToggleTorch = onToggleTorch,
                                                onToggleRotate = onRotate,
                                                onToggleVmTheme = onToggleVmTheme,
                                                onBrightnessChange = onBrightnessChange,
                                                onDismiss = onToggleQuickSettings
                                            )

                                            // Recent Apps Switcher
                                            if (showRecents) {
                                                VirtualRecentsOverlay(
                                                    recentApps = recentApps,
                                                    onSelectApp = onOpenApp,
                                                    onCloseApp = onCloseRecentApp,
                                                    onClearAll = onClearAllRecents,
                                                    onDismiss = onToggleRecents
                                                )
                                            }

                                            // Hardware Volume HUD Overlay
                                            VolumeHudOverlay(
                                                volumeLevel = hardware.volumeLevel,
                                                hudTimestamp = hardware.volumeHudTimestamp,
                                                modifier = Modifier
                                                    .align(Alignment.CenterEnd)
                                                    .padding(end = 8.dp)
                                            )
                                        }

                                        // Bottom virtual 3-button nav bar
                                        VirtualNavBar(
                                            darkContent = isLightApp && !quickSettingsOpen && !showRecents,
                                            onBack = onPressBack,
                                            onHome = onPressHome,
                                            onRecents = onToggleRecents
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Transient status toast banner inside workbench
                    androidx.compose.animation.AnimatedVisibility(
                        visible = statusBanner != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            tonalElevation = 8.dp
                        ) {
                            Text(
                                text = statusBanner ?: "",
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Side Telemetry Inspector on Wide / Tablet screens
                if (isWide) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .width(248.dp)
                            .fillMaxHeight()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Smartphone, null, tint = MintPrimary)
                                Text(
                                    text = "Painel da VM",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            SideSpecRow("Status", when (bootState) {
                                BootState.RUNNING -> "Executando"
                                BootState.BOOTING -> "Iniciando..."
                                BootState.OFF -> "Desligado"
                            })
                            SideSpecRow("CPU Virtual", "${latestTelemetry?.cpuPercent?.toInt() ?: 0}%")
                            SideSpecRow("RAM", "${latestTelemetry?.ramPercent?.toInt() ?: 0}% de ${device.ramGb} GB")
                            SideSpecRow("Bateria", "${hardware.batteryLevel}% ${if (hardware.isCharging) "⚡" else ""}")
                            SideSpecRow("Rede", if (hardware.airplaneMode) "Modo avião" else hardware.networkMode.label)
                            SideSpecRow("GPS", hardware.gpsPreset.city)
                            SideSpecRow("Apps abertos", "${recentApps.size}")
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "Sandbox local: não executa APKs externos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Bottom Hardware Quick Dock
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HardwareActionItem(
                        icon = Icons.Filled.PowerSettingsNew,
                        label = if (bootState == BootState.OFF) "Ligar" else "Desligar",
                        tint = if (bootState == BootState.OFF) MintPrimary else Color(0xFFFF5C72),
                        testTag = "hw_power_button",
                        onClick = onTogglePower
                    )
                    HardwareActionItem(
                        icon = Icons.Filled.Refresh,
                        label = "Reiniciar",
                        tint = MaterialTheme.colorScheme.onSurface,
                        testTag = "hw_reboot_button",
                        onClick = onReboot
                    )
                    HardwareActionItem(
                        icon = Icons.Filled.ScreenRotation,
                        label = "Girar",
                        tint = if (hardware.isLandscape) CyanSecondary else MaterialTheme.colorScheme.onSurface,
                        testTag = "hw_rotate_button",
                        onClick = onRotate
                    )
                    HardwareActionItem(
                        icon = Icons.Filled.CameraAlt,
                        label = "Captura",
                        tint = MaterialTheme.colorScheme.onSurface,
                        testTag = "hw_screenshot_button",
                        onClick = onScreenshot
                    )
                    HardwareActionItem(
                        icon = Icons.Filled.BookmarkAdd,
                        label = "Snapshot",
                        tint = Color(0xFFFFB703),
                        testTag = "hw_snapshot_button",
                        onClick = onSaveSnapshot
                    )
                }
            }
        }
    }
}

@Composable
private fun HardwareActionItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun SideSpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
