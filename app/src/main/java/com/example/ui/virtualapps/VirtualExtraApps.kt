package com.example.ui.virtualapps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ApkInspectionResult
import com.example.data.TelemetrySample
import com.example.data.VirtualAppId
import com.example.data.VirtualDeviceEntity
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun VirtualSnakeApp(
    highScore: Int,
    onScoreUpdate: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val gridSize = 12
    var snake by remember { mutableStateOf(listOf(5 to 5, 4 to 5, 3 to 5)) }
    var dir by remember { mutableStateOf(1 to 0) }
    var food by remember { mutableStateOf(8 to 7) }
    var score by remember { mutableIntStateOf(0) }
    var gameOver by remember { mutableStateOf(false) }

    fun spawnFood(body: List<Pair<Int, Int>>): Pair<Int, Int> {
        repeat(40) {
            val pt = Random.nextInt(gridSize) to Random.nextInt(gridSize)
            if (pt !in body) return pt
        }
        return 0 to 0
    }

    fun reset() {
        snake = listOf(5 to 5, 4 to 5, 3 to 5)
        dir = 1 to 0
        food = spawnFood(snake)
        score = 0
        gameOver = false
    }

    LaunchedEffect(gameOver) {
        while (!gameOver) {
            delay(210)
            val head = snake.first()
            val next = ((head.first + dir.first + gridSize) % gridSize) to
                ((head.second + dir.second + gridSize) % gridSize)
            if (next in snake) {
                gameOver = true
                onScoreUpdate(score)
            } else {
                val ate = next == food
                val updated = listOf(next) + if (ate) snake else snake.dropLast(1)
                snake = updated
                if (ate) {
                    score += 10
                    onScoreUpdate(score)
                    food = spawnFood(updated)
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0F14))
            .padding(top = 34.dp, start = 10.dp, end = 10.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ARCADE", color = MintPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = SpaceGroteskFontFamily)
            Text("PTS $score  •  REC $highScore", color = CyanSecondary, fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF101922))
                .border(1.dp, MintPrimary.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                val cell = size.width / gridSize
                // Draw subtle food
                drawCircle(
                    color = CoralError,
                    radius = cell * 0.36f,
                    center = Offset((food.first + 0.5f) * cell, (food.second + 0.5f) * cell)
                )
                // Draw snake segments
                snake.forEachIndexed { idx, (gx, gy) ->
                    drawRoundRect(
                        color = if (idx == 0) MintPrimary else MintPrimary.copy(alpha = 0.65f),
                        topLeft = Offset(gx * cell + 1.5f, gy * cell + 1.5f),
                        size = Size(cell - 3f, cell - 3f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
            if (gameOver) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.8f))
                        .padding(14.dp)
                ) {
                    Text("Fim de jogo!", color = CoralError, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = { reset() },
                        colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = Color(0xFF042111))
                    ) {
                        Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(16.dp))
                        Text("Jogar de novo", fontSize = 11.sp, modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }
        }

        // Compact D-pad
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Surface(
                onClick = { if (dir.second != 1) dir = 0 to -1 },
                shape = CircleShape,
                color = Color(0xFF1A2532)
            ) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.ArrowUpward, "Cima", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(26.dp)) {
                Surface(
                    onClick = { if (dir.first != 1) dir = -1 to 0 },
                    shape = CircleShape,
                    color = Color(0xFF1A2532)
                ) {
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Esquerda", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
                Surface(
                    onClick = { if (dir.first != -1) dir = 1 to 0 },
                    shape = CircleShape,
                    color = Color(0xFF1A2532)
                ) {
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, "Direita", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Surface(
                onClick = { if (dir.second != -1) dir = 0 to 1 },
                shape = CircleShape,
                color = Color(0xFF1A2532)
            ) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.ArrowDownward, "Baixo", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun VirtualMonitorApp(
    device: VirtualDeviceEntity,
    samples: List<TelemetrySample>,
    openAppsCount: Int,
    modifier: Modifier = Modifier
) {
    val latest = samples.lastOrNull() ?: TelemetrySample(18f, 30f, 60f)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A1016))
            .padding(top = 34.dp, start = 12.dp, end = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Monitor de Performance",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = SpaceGroteskFontFamily
            )
            Text(
                text = "${device.name} · ${device.ramGb} GB RAM · ${device.cpuAbi}",
                color = Color(0xFF8DA2B8),
                fontSize = 10.sp,
                fontFamily = JetBrainsMonoFontFamily
            )
        }
        item {
            MetricChartCard(
                title = "CPU Virtual",
                valueText = "${latest.cpuPercent.toInt()}%",
                color = MintPrimary,
                values = samples.map { it.cpuPercent / 100f }
            )
        }
        item {
            MetricChartCard(
                title = "Memória RAM ($openAppsCount apps)",
                valueText = "${latest.ramPercent.toInt()}%",
                color = CyanSecondary,
                values = samples.map { it.ramPercent / 100f }
            )
        }
        item {
            MetricChartCard(
                title = "Taxa de Quadros (SurfaceFlinger)",
                valueText = "${latest.fps.toInt()} FPS",
                color = AmberTertiary,
                values = samples.map { (it.fps / 65f).coerceIn(0f, 1f) }
            )
        }
    }
}

@Composable
private fun MetricChartCard(
    title: String,
    valueText: String,
    color: Color,
    values: List<Float>
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF141D28),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, color = Color(0xFFB5C5D6), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                Text(valueText, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily)
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (values.size < 2) return@Canvas
                val path = Path()
                val fillPath = Path()
                val stepX = size.width / (values.size - 1)
                values.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = size.height - (v.coerceIn(0.02f, 0.98f) * size.height)
                    if (idx == 0) {
                        path.moveTo(x, y)
                        fillPath.moveTo(x, size.height)
                        fillPath.lineTo(x, y)
                    } else {
                        path.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }
                fillPath.lineTo(size.width, size.height)
                fillPath.close()
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.28f), Color.Transparent))
                )
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

@Composable
fun VirtualApkInspectorApp(
    result: ApkInspectionResult?,
    loading: Boolean,
    error: String?,
    onPickApk: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0C1219))
            .padding(top = 34.dp, start = 12.dp, end = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Security, null, tint = CyanSecondary, modifier = Modifier.size(18.dp))
                Text("APK Lab (Somente leitura)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = SpaceGroteskFontFamily)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Analisa estrutura real de arquivos .apk/.zip com segurança — sem executar código dinâmico.",
                color = Color(0xFF8EA1B8),
                fontSize = 10.sp
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPickApk,
                    colors = ButtonDefaults.buttonColors(containerColor = CyanSecondary, contentColor = Color(0xFF00212D)),
                    modifier = Modifier.testTag("pick_apk_button")
                ) {
                    Icon(Icons.Filled.FolderOpen, null, modifier = Modifier.size(16.dp))
                    Text("Escolher APK", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 6.dp))
                }
                if (result != null) {
                    OutlinedButton(onClick = onClear) {
                        Text("Limpar", fontSize = 11.sp)
                    }
                }
            }
        }
        if (loading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CyanSecondary, modifier = Modifier.size(28.dp))
                }
            }
        }
        if (error != null) {
            item {
                Surface(shape = RoundedCornerShape(12.dp), color = CoralError.copy(alpha = 0.16f), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, null, tint = CoralError, modifier = Modifier.size(16.dp))
                        Text(error, color = CoralError, fontSize = 10.sp)
                    }
                }
            }
        }
        if (result != null) {
            item {
                Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFF15202C), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(result.fileName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        InspectorRow("Tamanho", "${(result.fileSizeBytes / 1024).coerceAtLeast(1)} KB")
                        InspectorRow("Entradas ZIP", "${result.totalEntries}")
                        InspectorRow("AndroidManifest.xml", if (result.hasManifest) "Presente" else "Ausente")
                        InspectorRow("resources.arsc", if (result.hasResourcesArsc) "Presente" else "Ausente")
                        InspectorRow("Arquivos .dex", "${result.dexCount}")
                        InspectorRow("Assinado (META-INF)", if (result.isSigned) "Sim" else "Não")
                        InspectorRow("ABIs nativas", if (result.nativeAbis.isEmpty()) "Nenhuma" else result.nativeAbis.joinToString(", "))
                    }
                }
            }
            item {
                Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFF111923), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Primeiras entradas:", color = MintPrimary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        result.sampleEntries.forEach { entry ->
                            Text("• $entry", color = Color(0xFFB6C6D8), fontSize = 9.sp, fontFamily = JetBrainsMonoFontFamily, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InspectorRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color(0xFF8EA1B8), fontSize = 10.sp)
        Text(value, color = MintPrimary, fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun VirtualStoreApp(
    device: VirtualDeviceEntity,
    onToggleApp: (VirtualAppId, Boolean) -> Unit,
    onOpenApp: (VirtualAppId) -> Unit,
    modifier: Modifier = Modifier
) {
    val installed = device.installedExtras()
    val extras = remember { VirtualAppId.entries.filter { !it.isCore } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0C131A))
            .padding(top = 34.dp, start = 12.dp, end = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Loja DroidBox", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = SpaceGroteskFontFamily)
            Text("Instale ou remova utilitários virtuais nesta VM", color = Color(0xFF8EA1B8), fontSize = 10.sp)
        }
        items(extras, key = { it.name }) { app ->
            val isInstalled = app in installed
            val visual = appVisualFor(app)
            val desc = when (app) {
                VirtualAppId.SNAKE -> "Jogo clássico da cobrinha com placar."
                VirtualAppId.MONITOR -> "Gráficos de CPU, RAM e FPS em tempo real."
                VirtualAppId.PAINT -> "Quadro livre para testar gestos e toque."
                else -> "Módulo virtual"
            }
            Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFF15202B), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(visual.bgStart, visual.bgEnd))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(visual.icon, null, tint = visual.iconTint, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(desc, color = Color(0xFF8EA1B8), fontSize = 10.sp)
                    }
                    if (isInstalled) {
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Button(
                                onClick = { onOpenApp(app) },
                                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = Color(0xFF042111))
                            ) { Text("Abrir", fontSize = 10.sp) }
                            OutlinedButton(
                                onClick = { onToggleApp(app, false) }
                            ) { Text("Remover", fontSize = 9.sp, color = CoralError) }
                        }
                    } else {
                        Button(
                            onClick = { onToggleApp(app, true) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanSecondary, contentColor = Color(0xFF00212D))
                        ) {
                            Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(14.dp))
                            Text("Instalar", fontSize = 10.sp, modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VirtualPaintApp(modifier: Modifier = Modifier) {
    val strokes = remember { mutableStateListOf<Pair<Color, List<Offset>>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var activeColor by remember { mutableStateOf(MintPrimary) }
    val palette = listOf(MintPrimary, CyanSecondary, AmberTertiary, CoralError, Color.White)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B1117))
            .padding(top = 30.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131C26))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                palette.forEach { color ->
                    Surface(
                        onClick = { activeColor = color },
                        shape = CircleShape,
                        color = Color.Transparent,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (activeColor == color) 2.5.dp else 0.dp,
                                        color = Color.White,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            }
            IconButton(onClick = {
                strokes.clear()
                currentStroke = emptyList()
            }) {
                Icon(Icons.Filled.Delete, "Limpar quadro", tint = CoralError, modifier = Modifier.size(18.dp))
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0E151E))
                .pointerInput(activeColor) {
                    detectDragGestures(
                        onDragStart = { offset -> currentStroke = listOf(offset) },
                        onDrag = { change, _ ->
                            change.consume()
                            currentStroke = currentStroke + change.position
                        },
                        onDragEnd = {
                            if (currentStroke.size > 1) {
                                strokes.add(activeColor to currentStroke)
                            }
                            currentStroke = emptyList()
                        }
                    )
                }
        ) {
            strokes.forEach { (color, pts) ->
                if (pts.size > 1) {
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        pts.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(path, color = color, style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
            if (currentStroke.size > 1) {
                val path = Path().apply {
                    moveTo(currentStroke.first().x, currentStroke.first().y)
                    currentStroke.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(path, color = activeColor, style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
}
