package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HardwareState
import com.example.data.NetworkMode
import com.example.data.VirtualDeviceEntity
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VirtualStatusBar(
    hardware: HardwareState,
    onClick: () -> Unit,
    darkContent: Boolean,
    modifier: Modifier = Modifier
) {
    var clock by remember { mutableStateOf(currentTimeShort()) }
    LaunchedEffect(Unit) {
        while (true) {
            clock = currentTimeShort()
            delay(15_000)
        }
    }

    val fg = if (darkContent) Color(0xFF101820) else Color.White

    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("virtual_status_bar")
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = clock,
                color = fg,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = SpaceGroteskFontFamily
            )
            if (hardware.torchEnabled) {
                Icon(
                    imageVector = Icons.Filled.FlashlightOn,
                    contentDescription = "Lanterna ativa",
                    tint = Color(0xFFFFB703),
                    modifier = Modifier.size(11.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (hardware.airplaneMode) {
                Icon(
                    imageVector = Icons.Filled.AirplanemodeActive,
                    contentDescription = "Modo avião",
                    tint = fg,
                    modifier = Modifier.size(12.dp)
                )
            } else {
                when (hardware.networkMode) {
                    NetworkMode.WIFI -> Icon(
                        imageVector = if (hardware.wifiEnabled) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                        contentDescription = "Wi-Fi",
                        tint = fg,
                        modifier = Modifier.size(12.dp)
                    )
                    NetworkMode.FIVE_G, NetworkMode.FOUR_G -> {
                        Text(
                            text = hardware.networkMode.badge,
                            color = fg,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Filled.SignalCellularAlt,
                            contentDescription = "Sinal móvel",
                            tint = fg,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    NetworkMode.OFFLINE -> Icon(
                        imageVector = Icons.Filled.WifiOff,
                        contentDescription = "Offline",
                        tint = Color(0xFFFF5C72),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            val batteryIcon = when {
                hardware.isCharging -> Icons.Filled.BatteryChargingFull
                hardware.batteryLevel <= 15 -> Icons.Filled.BatteryAlert
                hardware.batteryLevel >= 90 -> Icons.Filled.BatteryFull
                else -> Icons.Filled.BatteryStd
            }
            val batteryTint = when {
                hardware.isCharging -> MintPrimary
                hardware.batteryLevel <= 15 -> Color(0xFFFF5C72)
                else -> fg
            }
            Icon(
                imageVector = batteryIcon,
                contentDescription = "Bateria virtual",
                tint = batteryTint,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "${hardware.batteryLevel}%",
                color = fg,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = JetBrainsMonoFontFamily
            )
        }
    }
}

@Composable
fun VirtualNavBar(
    darkContent: Boolean,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onRecents: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconColor = if (darkContent) Color(0xFF1A222D) else Color.White.copy(alpha = 0.92f)
    val barBg = if (darkContent) Color(0xFFEAF0F5).copy(alpha = 0.92f) else Color(0xFF0A0F15).copy(alpha = 0.88f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(barBg)
            .padding(horizontal = 24.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("virtual_nav_back")
                .semantics { contentDescription = "Botão voltar virtual" }
                .clip(CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(19.dp)
            )
        }
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("virtual_nav_home")
                .semantics { contentDescription = "Botão início virtual" }
                .clip(CircleShape)
                .clickable(onClick = onHome),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("virtual_nav_recents")
                .semantics { contentDescription = "Botão apps recentes virtual" }
                .clip(CircleShape)
                .clickable(onClick = onRecents),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CropSquare,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun QuickSettingsOverlay(
    visible: Boolean,
    hardware: HardwareState,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleAirplane: () -> Unit,
    onToggleTorch: () -> Unit,
    onToggleRotate: () -> Unit,
    onToggleVmTheme: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A0F16).copy(alpha = 0.88f))
                .clickable(onClick = onDismiss)
                .padding(top = 34.dp, start = 12.dp, end = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF151E28),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {}
                    .padding(bottom = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Configurações rápidas",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = SpaceGroteskFontFamily
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickTile(
                            label = "Wi-Fi",
                            icon = if (hardware.wifiEnabled) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                            active = hardware.wifiEnabled && !hardware.airplaneMode,
                            onClick = onToggleWifi,
                            modifier = Modifier.weight(1f)
                        )
                        QuickTile(
                            label = "Bluetooth",
                            icon = Icons.Filled.Bluetooth,
                            active = hardware.bluetoothEnabled && !hardware.airplaneMode,
                            onClick = onToggleBluetooth,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickTile(
                            label = "Avião",
                            icon = Icons.Filled.AirplanemodeActive,
                            active = hardware.airplaneMode,
                            onClick = onToggleAirplane,
                            modifier = Modifier.weight(1f)
                        )
                        QuickTile(
                            label = "Lanterna",
                            icon = Icons.Filled.FlashlightOn,
                            active = hardware.torchEnabled,
                            onClick = onToggleTorch,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickTile(
                            label = if (hardware.isLandscape) "Paisagem" else "Retrato",
                            icon = Icons.Filled.ScreenRotation,
                            active = hardware.isLandscape,
                            onClick = onToggleRotate,
                            modifier = Modifier.weight(1f)
                        )
                        QuickTile(
                            label = if (hardware.vmDarkTheme) "Escuro" else "Claro",
                            icon = if (hardware.vmDarkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            active = hardware.vmDarkTheme,
                            onClick = onToggleVmTheme,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BrightnessHigh,
                            contentDescription = "Brilho virtual",
                            tint = MintPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Slider(
                            value = hardware.brightness,
                            onValueChange = onBrightnessChange,
                            valueRange = 0.35f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = MintPrimary,
                                activeTrackColor = MintPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (active) MintPrimary else Color(0xFF222E3D),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color(0xFF042111) else Color(0xFFCBD6E2),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                color = if (active) Color(0xFF042111) else Color(0xFFCBD6E2),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun VirtualBootScreen(
    device: VirtualDeviceEntity,
    stageText: String,
    progress: Float
) {
    val pulse by rememberInfiniteTransition(label = "bootPulse").animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF05080C), Color(0xFF0C1814), Color(0xFF05080C))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 26.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .alpha(pulse)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MintPrimary.copy(alpha = 0.16f))
                    .border(1.5.dp, MintPrimary, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Memory,
                    contentDescription = "Inicializando VM",
                    tint = MintPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "DROIDBOX OS",
                color = Color.White,
                fontSize = 19.sp,
                letterSpacing = 2.5.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = SpaceGroteskFontFamily
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${device.name} • Android ${device.androidVersion} (API ${device.apiLevel})",
                color = CyanSecondary,
                fontSize = 10.sp,
                fontFamily = JetBrainsMonoFontFamily
            )
            Spacer(modifier = Modifier.height(22.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = MintPrimary,
                trackColor = Color(0xFF1D2835),
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(5.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stageText,
                color = Color(0xFF9FB0C4),
                fontSize = 10.sp,
                fontFamily = JetBrainsMonoFontFamily
            )
        }
    }
}

@Composable
fun VirtualPowerOffScreen(
    deviceName: String,
    onPowerOn: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF05070A)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(20.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.PowerSettingsNew,
                contentDescription = "Dispositivo desligado",
                tint = Color(0xFF475569),
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = "$deviceName desligado",
                color = Color(0xFF8FA0B5),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = SpaceGroteskFontFamily
            )
            Button(
                onClick = onPowerOn,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MintPrimary,
                    contentColor = Color(0xFF042111)
                ),
                modifier = Modifier.testTag("virtual_power_on_button")
            ) {
                Text("Ligar dispositivo", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun VolumeHudOverlay(
    volumeLevel: Int,
    hudTimestamp: Long,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(hudTimestamp) {
        if (hudTimestamp > 0L) {
            visible = true
            delay(1400)
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF101822).copy(alpha = 0.92f),
            tonalElevation = 8.dp
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Volume virtual",
                    tint = MintPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(68.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2B3748)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((68f * (volumeLevel / 15f)).dp)
                            .clip(CircleShape)
                            .background(MintPrimary)
                    )
                }
                Text(
                    text = "$volumeLevel",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontFamily = JetBrainsMonoFontFamily
                )
            }
        }
    }
}

@Composable
fun DeveloperGridOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val step = 28.dp.toPx()
        var x = 0f
        while (x < size.width) {
            drawLine(
                color = CyanSecondary.copy(alpha = 0.16f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 0.7f
            )
            x += step
        }
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = CyanSecondary.copy(alpha = 0.16f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 0.7f
            )
            y += step
        }
    }
}

private fun currentTimeShort(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
