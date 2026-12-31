package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.TabletMac
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.DeviceFormFactor
import com.example.data.VirtualDeviceEntity
import com.example.data.WallpaperOption
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun DevicesTabScreen(
    devices: List<VirtualDeviceEntity>,
    activeDeviceId: Long?,
    onBootDevice: (VirtualDeviceEntity) -> Unit,
    onDeleteDevice: (VirtualDeviceEntity) -> Unit,
    onCreateDevice: (
        name: String,
        formFactor: DeviceFormFactor,
        androidVersion: String,
        apiLevel: Int,
        ramGb: Int,
        storageGb: Int,
        wallpaper: WallpaperOption
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Dispositivos Virtuais (AVDs)",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Gerencie instâncias Android configuráveis salvas neste aparelho.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(devices, key = { it.id }) { device ->
                val isActive = device.id == activeDeviceId
                val wallpaper = device.wallpaperEnum()
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(wallpaper.drawableRes)
                } else null

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = if (isActive) 6.dp else 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isActive) 1.5.dp else 1.dp,
                            color = if (isActive) MintPrimary else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .testTag("device_card_${device.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mini wallpaper device preview
                        Box(
                            modifier = Modifier
                                .width(54.dp)
                                .height(82.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.5.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                        ) {
                            AsyncImage(
                                model = wallpaper.drawableRes,
                                contentDescription = device.name,
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Icon(
                                imageVector = if (device.formFactorEnum() == DeviceFormFactor.TABLET) {
                                    Icons.Filled.TabletMac
                                } else {
                                    Icons.Filled.Smartphone
                                },
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(20.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = device.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isActive) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "ATIVO",
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Android ${device.androidVersion} (API ${device.apiLevel}) · ${device.cpuAbi}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )

                            Text(
                                text = "${device.ramGb} GB RAM · ${device.storageGb} GB · ${device.resolution}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { onBootDevice(device) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary,
                                        contentColor = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("boot_device_${device.id}")
                                ) {
                                    Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isActive) "Abrir" else "Iniciar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                if (devices.size > 1) {
                                    IconButton(
                                        onClick = { onDeleteDevice(device) },
                                        modifier = Modifier.testTag("delete_device_${device.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Remover ${device.name}",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("fab_create_device")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Criar novo dispositivo virtual")
        }
    }

    if (showCreateDialog) {
        CreateDeviceDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, form, ver, api, ram, storage, wallpaper ->
                onCreateDevice(name, form, ver, api, ram, storage, wallpaper)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreateDeviceDialog(
    onDismiss: () -> Unit,
    onCreate: (String, DeviceFormFactor, String, Int, Int, Int, WallpaperOption) -> Unit
) {
    var name by remember { mutableStateOf("Galaxy S25 Virtual") }
    var formFactor by remember { mutableStateOf(DeviceFormFactor.PHONE) }
    val androidOptions = remember {
        listOf(
            "16" to 36,
            "15" to 35,
            "14" to 34,
            "13" to 33,
            "11" to 30,
            "7.1.2" to 25
        )
    }
    var selectedAndroidIdx by remember { mutableIntStateOf(0) }
    val ramOptions = remember { listOf(4, 8, 12, 16) }
    var ramGb by remember { mutableIntStateOf(8) }
    val storageOptions = remember { listOf(64, 128, 256, 512) }
    var storageGb by remember { mutableIntStateOf(128) }
    var wallpaper by remember { mutableStateOf(WallpaperOption.AURORA) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Novo Dispositivo Virtual",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do dispositivo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_device_name_input")
                )

                Text("Formato", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DeviceFormFactor.entries.forEach { item ->
                        FilterChip(
                            selected = formFactor == item,
                            onClick = { formFactor = item },
                            label = { Text(item.label, fontSize = 11.sp) }
                        )
                    }
                }

                Text("Versão do Android", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    androidOptions.forEachIndexed { idx, (ver, api) ->
                        FilterChip(
                            selected = selectedAndroidIdx == idx,
                            onClick = { selectedAndroidIdx = idx },
                            label = { Text("$ver (API $api)", fontSize = 11.sp) }
                        )
                    }
                }

                Text("Memória RAM", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ramOptions.forEach { ram ->
                        FilterChip(
                            selected = ramGb == ram,
                            onClick = { ramGb = ram },
                            label = { Text("${ram}GB", fontSize = 11.sp) }
                        )
                    }
                }

                Text("Armazenamento", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    storageOptions.forEach { gb ->
                        FilterChip(
                            selected = storageGb == gb,
                            onClick = { storageGb = gb },
                            label = { Text("${gb}GB", fontSize = 11.sp) }
                        )
                    }
                }

                Text("Papel de parede", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WallpaperOption.entries.forEach { opt ->
                        FilterChip(
                            selected = wallpaper == opt,
                            onClick = { wallpaper = opt },
                            label = { Text(opt.label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val (ver, api) = androidOptions[selectedAndroidIdx]
                    onCreate(name, formFactor, ver, api, ramGb, storageGb, wallpaper)
                },
                modifier = Modifier.testTag("confirm_create_device_button")
            ) {
                Text("Criar e iniciar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
