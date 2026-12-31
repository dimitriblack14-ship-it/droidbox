package com.example.ui.virtualapps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.HardwareState
import com.example.data.TelemetrySample
import com.example.data.VirtualAppId
import com.example.data.VirtualDeviceEntity
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SpaceGroteskFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppVisual(
    val icon: ImageVector,
    val bgStart: Color,
    val bgEnd: Color,
    val iconTint: Color = Color.White
)

fun appVisualFor(app: VirtualAppId): AppVisual = when (app) {
    VirtualAppId.TERMINAL -> AppVisual(Icons.Filled.Terminal, Color(0xFF0E291B), Color(0xFF1F6E43), MintPrimary)
    VirtualAppId.FILES -> AppVisual(Icons.Filled.Folder, Color(0xFF0E4D92), Color(0xFF2882D8))
    VirtualAppId.SETTINGS -> AppVisual(Icons.Filled.Settings, Color(0xFF334155), Color(0xFF64748B))
    VirtualAppId.STORE -> AppVisual(Icons.Filled.Storefront, Color(0xFF0D7A5F), Color(0xFF3DDC84))
    VirtualAppId.CALCULATOR -> AppVisual(Icons.Filled.Calculate, Color(0xFF9E5A00), Color(0xFFFFB703))
    VirtualAppId.NOTES -> AppVisual(Icons.Filled.Description, Color(0xFFB45309), Color(0xFFF59E0B))
    VirtualAppId.CLOCK -> AppVisual(Icons.Filled.Schedule, Color(0xFF312E81), Color(0xFF6366F1))
    VirtualAppId.APK_INSPECTOR -> AppVisual(Icons.Filled.VerifiedUser, Color(0xFF0C4A6E), Color(0xFF38BDF8))
    VirtualAppId.SNAKE -> AppVisual(Icons.Filled.SportsEsports, Color(0xFF831843), Color(0xFFF43F5E))
    VirtualAppId.MONITOR -> AppVisual(Icons.Filled.Speed, Color(0xFF0F3443), Color(0xFF4CC9F0))
    VirtualAppId.PAINT -> AppVisual(Icons.Filled.Brush, Color(0xFF581C87), Color(0xFFA855F7))
}

@Composable
fun VirtualLauncher(
    device: VirtualDeviceEntity,
    hardware: HardwareState,
    latestTelemetry: TelemetrySample?,
    onOpenApp: (VirtualAppId) -> Unit,
    onOpenQuickSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wallpaper = device.wallpaperEnum()
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(wallpaper.drawableRes)
    } else null

    val installedExtras = device.installedExtras()
    val gridApps = VirtualAppId.entries.filter {
        !it.inDock && (it.isCore || it in installedExtras)
    }
    val dockApps = VirtualAppId.entries.filter { it.inDock }
    val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    val dateText = SimpleDateFormat("EEE, d 'de' MMM", Locale("pt", "BR")).format(Date())

    Box(modifier = modifier.fillMaxSize()) {
        // Wallpaper loaded asynchronously via Coil
        AsyncImage(
            model = wallpaper.drawableRes,
            contentDescription = "Papel de parede ${wallpaper.label}",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle scrim for crisp icon/text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.28f),
                            Color.Black.copy(alpha = 0.12f),
                            Color.Black.copy(alpha = 0.45f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 34.dp, bottom = 6.dp, start = 12.dp, end = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Clock + Live Telemetry Widget
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = timeText,
                    color = Color.White,
                    fontSize = if (hardware.isLandscape) 26.sp else 38.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = SpaceGroteskFontFamily
                )
                Text(
                    text = dateText.replaceFirstChar { it.uppercase() },
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.36f))
                        .border(0.6.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = hardware.gpsPreset.city.substringBefore(","),
                        color = MintPrimary,
                        fontSize = 9.sp,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "CPU ${latestTelemetry?.cpuPercent?.toInt() ?: 18}%",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 9.sp,
                        fontFamily = JetBrainsMonoFontFamily
                    )
                    Text(
                        text = "API ${device.apiLevel}",
                        color = CyanSecondary,
                        fontSize = 9.sp,
                        fontFamily = JetBrainsMonoFontFamily
                    )
                }
            }

            // App Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (hardware.isLandscape) 5 else 4),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(gridApps, key = { it.name }) { app ->
                    VirtualAppIconTile(
                        app = app,
                        showLabel = true,
                        onClick = { onOpenApp(app) }
                    )
                }
            }

            // Search Pill + Dock
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!hardware.isLandscape) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                            .border(0.6.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            .clickable(onClick = onOpenQuickSearch)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Abrir Terminal",
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "DroidBox Shell · digite comandos",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 10.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Terminal,
                            contentDescription = null,
                            tint = MintPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Bottom Dock
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.42f))
                        .border(0.6.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
                        .padding(vertical = 7.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockApps.forEach { app ->
                        VirtualAppIconTile(
                            app = app,
                            showLabel = false,
                            onClick = { onOpenApp(app) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualAppIconTile(
    app: VirtualAppId,
    showLabel: Boolean,
    onClick: () -> Unit
) {
    val visual = appVisualFor(app)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .testTag("virtual_app_${app.name.lowercase()}")
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp, horizontal = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(Brush.linearGradient(listOf(visual.bgStart, visual.bgEnd)))
                .border(0.75.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = visual.icon,
                contentDescription = app.label,
                tint = visual.iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = app.label,
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun VirtualRecentsOverlay(
    recentApps: List<VirtualAppId>,
    onSelectApp: (VirtualAppId) -> Unit,
    onCloseApp: (VirtualAppId) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0F15).copy(alpha = 0.90f))
            .clickable(onClick = onDismiss)
            .padding(top = 38.dp, start = 14.dp, end = 14.dp, bottom = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Apps recentes (${recentApps.size})",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = SpaceGroteskFontFamily
                )
                if (recentApps.isNotEmpty()) {
                    Button(
                        onClick = onClearAll,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF253243),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Limpar", fontSize = 10.sp)
                    }
                }
            }

            if (recentApps.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum app em execução no momento",
                        color = Color(0xFF8EA0B5),
                        fontSize = 12.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(recentApps, key = { it.name }) { app ->
                        val visual = appVisualFor(app)
                        Surface(
                            onClick = { onSelectApp(app) },
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF161F2A),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Brush.linearGradient(listOf(visual.bgStart, visual.bgEnd))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = visual.icon,
                                            contentDescription = app.label,
                                            tint = visual.iconTint,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = app.label,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = app.packageName,
                                            color = Color(0xFF89A0B8),
                                            fontSize = 9.sp,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(onClick = { onCloseApp(app) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Fechar ${app.label}",
                                        tint = Color(0xFF9FB0C4),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
