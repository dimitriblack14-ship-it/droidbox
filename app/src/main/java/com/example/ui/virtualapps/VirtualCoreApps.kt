package com.example.ui.virtualapps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.HardwareState
import com.example.data.VirtualDeviceEntity
import com.example.data.VirtualNoteEntity
import com.example.data.WallpaperOption
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.delay
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VirtualCalculatorApp(
    darkMode: Boolean,
    modifier: Modifier = Modifier
) {
    var display by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetOnNext by remember { mutableStateOf(false) }

    val fmt = remember { DecimalFormat("0.######") }
    val bg = if (darkMode) Color(0xFF0E1319) else Color(0xFFF3F6FA)
    val fg = if (darkMode) Color.White else Color(0xFF101820)
    val numBg = if (darkMode) Color(0xFF1B2530) else Color.White
    val opBg = Color(0xFF0E3822)

    fun evaluate(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "-" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }

    fun onKey(key: String) {
        when (key) {
            "C" -> {
                display = "0"
                firstOperand = null
                pendingOp = null
                resetOnNext = false
            }
            "⌫" -> {
                display = if (display.length > 1) display.dropLast(1) else "0"
            }
            "+", "-", "×", "÷" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                if (firstOperand != null && pendingOp != null && !resetOnNext) {
                    val res = evaluate(firstOperand!!, cur, pendingOp!!)
                    firstOperand = res
                    display = if (res.isNaN()) "Erro" else fmt.format(res)
                } else {
                    firstOperand = cur
                }
                pendingOp = key
                resetOnNext = true
            }
            "=" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                if (firstOperand != null && pendingOp != null) {
                    val res = evaluate(firstOperand!!, cur, pendingOp!!)
                    display = if (res.isNaN()) "Erro" else fmt.format(res)
                    firstOperand = null
                    pendingOp = null
                    resetOnNext = true
                }
            }
            "." -> {
                if (resetOnNext) {
                    display = "0."
                    resetOnNext = false
                } else if (!display.contains(".")) {
                    display += "."
                }
            }
            else -> {
                if (resetOnNext || display == "0" || display == "Erro") {
                    display = key
                    resetOnNext = false
                } else if (display.length < 12) {
                    display += key
                }
            }
        }
    }

    val rows = listOf(
        listOf("C", "⌫", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "=")
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .padding(top = 34.dp, start = 10.dp, end = 10.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            if (pendingOp != null && firstOperand != null) {
                Text(
                    text = "${fmt.format(firstOperand!!)} $pendingOp",
                    color = MintPrimary,
                    fontSize = 13.sp,
                    fontFamily = JetBrainsMonoFontFamily
                )
            }
            Text(
                text = display,
                color = fg,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = SpaceGroteskFontFamily,
                maxLines = 1,
                textAlign = TextAlign.End
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { key ->
                        val isOp = key in listOf("+", "-", "×", "÷")
                        val isEq = key == "="
                        val isClear = key == "C" || key == "⌫"
                        val weight = if (key == "0" || key == "C") 2f else 1f
                        val buttonColor = when {
                            isEq -> MintPrimary
                            isOp -> opBg
                            isClear -> Color(0xFF283546)
                            else -> numBg
                        }
                        val labelColor = when {
                            isEq -> Color(0xFF042111)
                            isOp -> MintPrimary
                            isClear -> CyanSecondary
                            else -> fg
                        }
                        Surface(
                            onClick = { onKey(key) },
                            shape = RoundedCornerShape(14.dp),
                            color = buttonColor,
                            modifier = Modifier
                                .weight(weight)
                                .aspectRatio(if (weight > 1f) 2.2f else 1.1f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = key,
                                    color = labelColor,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = SpaceGroteskFontFamily
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VirtualNotesApp(
    darkMode: Boolean,
    notes: List<VirtualNoteEntity>,
    onSaveNote: (title: String, body: String, existing: VirtualNoteEntity?) -> Unit,
    onDeleteNote: (VirtualNoteEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var editing by remember { mutableStateOf<VirtualNoteEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    val bg = if (darkMode) Color(0xFF0E131A) else Color(0xFFF4F7FA)
    val cardBg = if (darkMode) Color(0xFF17212D) else Color.White
    val fg = if (darkMode) Color.White else Color(0xFF111820)
    val sub = if (darkMode) Color(0xFF94A6BB) else Color(0xFF56677B)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .padding(top = 30.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (darkMode) Color(0xFF121A24) else Color(0xFFE7EEF5))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Notas (${notes.size})",
                color = fg,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = SpaceGroteskFontFamily
            )
            IconButton(onClick = {
                editing = null
                title = ""
                body = ""
                showEditor = true
            }) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Nova nota",
                    tint = MintPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (notes.isEmpty()) {
                item {
                    Text(
                        text = "Nenhuma nota salva neste dispositivo virtual.",
                        color = sub,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            items(notes, key = { it.id }) { note ->
                Surface(
                    onClick = {
                        editing = note
                        title = note.title
                        body = note.body
                        showEditor = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = note.title,
                                color = fg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = note.body,
                                color = sub,
                                fontSize = 10.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onDeleteNote(note) }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Excluir nota",
                                tint = Color(0xFFFF5C72),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(if (editing == null) "Nova nota" else "Editar nota") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        singleLine = true,
                        label = { Text("Título") }
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        minLines = 3,
                        label = { Text("Texto") }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveNote(title, body, editing)
                    showEditor = false
                }) { Text("Salvar", color = MintPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun VirtualClockApp(
    darkMode: Boolean,
    modifier: Modifier = Modifier
) {
    var running by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var nowClock by remember { mutableStateOf(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())) }

    LaunchedEffect(Unit) {
        while (true) {
            nowClock = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            delay(500)
        }
    }
    LaunchedEffect(running) {
        if (running) {
            while (running) {
                delay(100)
                elapsedMs += 100
            }
        }
    }

    val bg = if (darkMode) Color(0xFF0C1118) else Color(0xFFF3F6FA)
    val fg = if (darkMode) Color.White else Color(0xFF101820)
    val sub = if (darkMode) Color(0xFF8EA1B8) else Color(0xFF56677B)

    val mins = (elapsedMs / 60000) % 60
    val secs = (elapsedMs / 1000) % 60
    val tenths = (elapsedMs / 100) % 10

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .padding(top = 38.dp, start = 16.dp, end = 16.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("HORA DO SISTEMA", color = sub, fontSize = 9.sp, letterSpacing = 1.5.sp)
            Text(
                text = nowClock,
                color = CyanSecondary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetBrainsMonoFontFamily
            )
        }

        Box(
            modifier = Modifier
                .size(144.dp)
                .clip(CircleShape)
                .border(3.dp, if (running) MintPrimary else Color(0xFF283444), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("CRONÔMETRO", color = sub, fontSize = 8.sp, letterSpacing = 1.sp)
                Text(
                    text = String.format(Locale.US, "%02d:%02d.%d", mins, secs, tenths),
                    color = fg,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMonoFontFamily
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { running = !running },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MintPrimary,
                    contentColor = Color(0xFF042111)
                )
            ) {
                Icon(
                    imageVector = if (running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (running) "Pausar" else "Iniciar",
                    modifier = Modifier.size(16.dp)
                )
                Text(if (running) "Pausar" else "Iniciar", fontSize = 11.sp, modifier = Modifier.padding(start = 4.dp))
            }
            OutlinedButton(onClick = {
                running = false
                elapsedMs = 0L
            }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Zerar", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun VirtualSettingsApp(
    device: VirtualDeviceEntity,
    hardware: HardwareState,
    onToggleVmTheme: () -> Unit,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onToggleDevFps: () -> Unit,
    onToggleDevGrid: () -> Unit,
    onToggleRotate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (hardware.vmDarkTheme) Color(0xFF0E141C) else Color(0xFFF3F6FA)
    val cardBg = if (hardware.vmDarkTheme) Color(0xFF17212E) else Color.White
    val fg = if (hardware.vmDarkTheme) Color.White else Color(0xFF101820)
    val sub = if (hardware.vmDarkTheme) Color(0xFF8EA1B8) else Color(0xFF56677B)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .padding(top = 34.dp, start = 12.dp, end = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Ajustes do Sistema",
                color = fg,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = SpaceGroteskFontFamily
            )
        }

        // Wallpaper Picker
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = cardBg, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Palette, null, tint = MintPrimary, modifier = Modifier.size(16.dp))
                        Text("Papel de parede", color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WallpaperOption.entries.forEach { option ->
                            val selected = device.wallpaperId == option.id
                            val previewPainter = if (LocalInspectionMode.current) painterResource(option.drawableRes) else null
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = if (selected) 2.dp else 0.75.dp,
                                        color = if (selected) MintPrimary else Color.Gray.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onSelectWallpaper(option) }
                            ) {
                                AsyncImage(
                                    model = option.drawableRes,
                                    contentDescription = option.label,
                                    placeholder = previewPainter,
                                    error = previewPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(MintPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Check, null, tint = Color(0xFF042111), modifier = Modifier.size(11.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Toggles
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = cardBg, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SettingsToggleRow("Tema escuro da VM", hardware.vmDarkTheme, fg, onToggleVmTheme)
                    SettingsToggleRow("Rotação paisagem", hardware.isLandscape, fg, onToggleRotate)
                    SettingsToggleRow("Mostrar FPS (Dev)", hardware.showDevFps, fg, onToggleDevFps)
                    SettingsToggleRow("Grade de layout (Dev)", hardware.showDevGrid, fg, onToggleDevGrid)
                }
            }
        }

        // About Device
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = cardBg, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Info, null, tint = CyanSecondary, modifier = Modifier.size(16.dp))
                        Text("Sobre o telefone virtual", color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    AboutRow("Modelo", device.name, fg, sub)
                    AboutRow("Android", "${device.androidVersion} (API ${device.apiLevel})", fg, sub)
                    AboutRow("Memória RAM", "${device.ramGb} GB", fg, sub)
                    AboutRow("Armazenamento", "${device.storageGb} GB", fg, sub)
                    AboutRow("Tela", "${device.resolution} · ${device.dpi} dpi", fg, sub)
                    AboutRow("Arquitetura", device.cpuAbi, fg, sub)
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    checked: Boolean,
    textColor: Color,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, color = textColor, fontSize = 11.sp)
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}

@Composable
private fun AboutRow(label: String, value: String, fg: Color, sub: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = sub, fontSize = 10.sp)
        Text(value, color = fg, fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily)
    }
}
