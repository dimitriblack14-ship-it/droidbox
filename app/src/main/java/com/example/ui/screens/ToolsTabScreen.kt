package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GpsPreset
import com.example.data.HardwareState
import com.example.data.LogEntry
import com.example.data.LogLevel
import com.example.data.NetworkMode
import com.example.data.VirtualSnapshotEntity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LogDebugColor
import com.example.ui.theme.LogErrorColor
import com.example.ui.theme.LogInfoColor
import com.example.ui.theme.LogVerboseColor
import com.example.ui.theme.LogWarnColor
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SpaceGroteskFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ToolsTabScreen(
    hardware: HardwareState,
    snapshots: List<VirtualSnapshotEntity>,
    logs: List<LogEntry>,
    logFilterLevel: LogLevel?,
    logSearchQuery: String,
    workbenchDarkTheme: Boolean,
    onToggleWorkbenchTheme: () -> Unit,
    onBatteryChange: (Int) -> Unit,
    onToggleCharging: () -> Unit,
    onVolumeDelta: (Int) -> Unit,
    onNetworkMode: (NetworkMode) -> Unit,
    onToggleAirplane: () -> Unit,
    onGpsPreset: (GpsPreset) -> Unit,
    onToggleRotate: () -> Unit,
    onToggleDevFps: () -> Unit,
    onToggleDevGrid: () -> Unit,
    onSaveSnapshot: (String) -> Unit,
    onRestoreSnapshot: (VirtualSnapshotEntity) -> Unit,
    onDeleteSnapshot: (VirtualSnapshotEntity) -> Unit,
    onLogFilterChange: (LogLevel?) -> Unit,
    onLogSearchChange: (String) -> Unit,
    onClearLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sections = remember { listOf("Hardware", "Snapshots", "Logcat") }
    var selectedSection by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Laboratório e Debug",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            sections.forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = selectedSection == idx,
                    onClick = { selectedSection = idx },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = sections.size),
                    modifier = Modifier.testTag("tools_tab_${label.lowercase()}")
                ) {
                    Text(label, fontFamily = SpaceGroteskFontFamily, fontSize = 12.sp)
                }
            }
        }

        when (selectedSection) {
            0 -> HardwareControlsSection(
                hardware = hardware,
                workbenchDarkTheme = workbenchDarkTheme,
                onToggleWorkbenchTheme = onToggleWorkbenchTheme,
                onBatteryChange = onBatteryChange,
                onToggleCharging = onToggleCharging,
                onVolumeDelta = onVolumeDelta,
                onNetworkMode = onNetworkMode,
                onToggleAirplane = onToggleAirplane,
                onGpsPreset = onGpsPreset,
                onToggleRotate = onToggleRotate,
                onToggleDevFps = onToggleDevFps,
                onToggleDevGrid = onToggleDevGrid
            )
            1 -> SnapshotsSection(
                snapshots = snapshots,
                onSaveSnapshot = onSaveSnapshot,
                onRestoreSnapshot = onRestoreSnapshot,
                onDeleteSnapshot = onDeleteSnapshot
            )
            2 -> LogcatSection(
                logs = logs,
                filterLevel = logFilterLevel,
                searchQuery = logSearchQuery,
                onFilterChange = onLogFilterChange,
                onSearchChange = onLogSearchChange,
                onClearLogs = onClearLogs
            )
        }
    }
}

@Composable
private fun HardwareControlsSection(
    hardware: HardwareState,
    workbenchDarkTheme: Boolean,
    onToggleWorkbenchTheme: () -> Unit,
    onBatteryChange: (Int) -> Unit,
    onToggleCharging: () -> Unit,
    onVolumeDelta: (Int) -> Unit,
    onNetworkMode: (NetworkMode) -> Unit,
    onToggleAirplane: () -> Unit,
    onGpsPreset: (GpsPreset) -> Unit,
    onToggleRotate: () -> Unit,
    onToggleDevFps: () -> Unit,
    onToggleDevGrid: () -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // Battery & Volume
        item {
            ToolCard(title = "Energia e Áudio", icon = Icons.Filled.BatteryChargingFull) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Bateria virtual: ${hardware.batteryLevel}%", style = MaterialTheme.typography.bodyMedium)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Carregando", style = MaterialTheme.typography.bodySmall)
                        Switch(checked = hardware.isCharging, onCheckedChange = { onToggleCharging() })
                    }
                }
                Slider(
                    value = hardware.batteryLevel.toFloat(),
                    onValueChange = { onBatteryChange(it.toInt()) },
                    valueRange = 0f..100f
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.VolumeUp, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.secondary)
                        Text("Volume: ${hardware.volumeLevel}/15", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onVolumeDelta(-1) }) { Text("- Vol") }
                        OutlinedButton(onClick = { onVolumeDelta(+1) }) { Text("+ Vol") }
                    }
                }
            }
        }

        // Network & GPS
        item {
            ToolCard(title = "Rede e Localização Virtual", icon = Icons.Filled.LocationOn) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NetworkMode.entries.forEach { mode ->
                        FilterChip(
                            selected = hardware.networkMode == mode && !hardware.airplaneMode,
                            onClick = { onNetworkMode(mode) },
                            label = { Text(mode.label, fontSize = 11.sp) }
                        )
                    }
                    FilterChip(
                        selected = hardware.airplaneMode,
                        onClick = onToggleAirplane,
                        label = { Text("Avião", fontSize = 11.sp) }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("GPS simulado:", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GpsPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = hardware.gpsPreset == preset,
                            onClick = { onGpsPreset(preset) },
                            label = { Text(preset.city, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        // Developer & Workbench Options
        item {
            ToolCard(title = "Opções de Desenvolvedor e Lab", icon = Icons.Filled.Tune) {
                ToggleLine("Orientação paisagem", hardware.isLandscape, onToggleRotate)
                ToggleLine("Mostrar contador de FPS", hardware.showDevFps, onToggleDevFps)
                ToggleLine("Grade de alinhamento (layout)", hardware.showDevGrid, onToggleDevGrid)
                ToggleLine("Tema escuro da bancada", workbenchDarkTheme, onToggleWorkbenchTheme)
            }
        }

        // Safe sandbox transparency card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Sandbox seguro local",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "O DroidBox executa um ambiente Android virtualizado localmente para testes, shell ADB e inspeção somente-leitura de arquivos APK — sem executar código externo ou exigir root.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SnapshotsSection(
    snapshots: List<VirtualSnapshotEntity>,
    onSaveSnapshot: (String) -> Unit,
    onRestoreSnapshot: (VirtualSnapshotEntity) -> Unit,
    onDeleteSnapshot: (VirtualSnapshotEntity) -> Unit
) {
    var label by remember { mutableStateOf("") }
    val dateFmt = remember { SimpleDateFormat("dd/MM HH:mm", Locale.US) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Nome do snapshot") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    onSaveSnapshot(label)
                    label = ""
                },
                modifier = Modifier.testTag("save_snapshot_button")
            ) {
                Icon(Icons.Filled.BookmarkAdd, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(4.dp))
                Text("Salvar")
            }
        }

        if (snapshots.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Nenhum snapshot salvo para este dispositivo virtual. Salve o estado atual de bateria, rede, GPS, orientação e tema para restaurar quando quiser.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(18.dp)
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(snapshots, key = { it.id }) { snap ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(snap.label, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${dateFmt.format(Date(snap.createdAt))} · Bat ${snap.batteryLevel}% · ${if (snap.isLandscape) "Paisagem" else "Retrato"} · ${snap.openAppsCount} apps",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onRestoreSnapshot(snap) }) {
                                    Icon(Icons.Filled.Restore, "Restaurar snapshot", tint = MintPrimary)
                                }
                                IconButton(onClick = { onDeleteSnapshot(snap) }) {
                                    Icon(Icons.Filled.Delete, "Excluir snapshot", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogcatSection(
    logs: List<LogEntry>,
    filterLevel: LogLevel?,
    searchQuery: String,
    onFilterChange: (LogLevel?) -> Unit,
    onSearchChange: (String) -> Unit,
    onClearLogs: () -> Unit
) {
    val filtered = remember(logs, filterLevel, searchQuery) {
        logs.filter { entry ->
            val matchLevel = filterLevel == null || entry.level.ordinal >= filterLevel.ordinal
            val matchText = searchQuery.isBlank() ||
                entry.tag.contains(searchQuery, ignoreCase = true) ||
                entry.message.contains(searchQuery, ignoreCase = true)
            matchLevel && matchText
        }.asReversed()
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Filtrar tag ou mensagem...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClearLogs, modifier = Modifier.testTag("clear_logs_button")) {
                Icon(Icons.Filled.DeleteSweep, "Limpar logs", tint = MaterialTheme.colorScheme.error)
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = filterLevel == null,
                onClick = { onFilterChange(null) },
                label = { Text("Todos", fontSize = 11.sp) }
            )
            LogLevel.entries.forEach { level ->
                FilterChip(
                    selected = filterLevel == level,
                    onClick = { onFilterChange(level) },
                    label = { Text(level.tag, fontSize = 11.sp, fontFamily = JetBrainsMonoFontFamily) }
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF070C11),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
        ) {
            if (filtered.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Sem registros correspondentes", color = LogVerboseColor, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filtered, key = { it.id }) { entry ->
                        val color = when (entry.level) {
                            LogLevel.VERBOSE -> LogVerboseColor
                            LogLevel.DEBUG -> LogDebugColor
                            LogLevel.INFO -> LogInfoColor
                            LogLevel.WARN -> LogWarnColor
                            LogLevel.ERROR -> LogErrorColor
                        }
                        Text(
                            text = "${entry.timestamp.take(8)} ${entry.level.tag}/${entry.tag}: ${entry.message}",
                            color = color,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            fontFamily = JetBrainsMonoFontFamily
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            content()
        }
    }
}

@Composable
private fun ToggleLine(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}
