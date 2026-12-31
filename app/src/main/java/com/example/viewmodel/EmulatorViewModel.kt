package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ApkInspectionResult
import com.example.data.BootState
import com.example.data.DeviceFormFactor
import com.example.data.DroidBoxDatabase
import com.example.data.DroidBoxRepository
import com.example.data.GpsPreset
import com.example.data.HardwareState
import com.example.data.LogEntry
import com.example.data.LogLevel
import com.example.data.MainTab
import com.example.data.NetworkMode
import com.example.data.TelemetrySample
import com.example.data.TerminalLine
import com.example.data.VfsNode
import com.example.data.VirtualAppId
import com.example.data.VirtualDeviceEntity
import com.example.data.VirtualNoteEntity
import com.example.data.VirtualSnapshotEntity
import com.example.data.WallpaperOption
import com.example.engine.ApkInspector
import com.example.engine.VirtualShellEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class EmulatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DroidBoxRepository
    private var logCounter = 1L
    private var termCounter = 1L
    private var bootJob: Job? = null
    private var bootStartedAt = System.currentTimeMillis()
    private val timeFmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    init {
        val db = DroidBoxDatabase.getInstance(application)
        repository = DroidBoxRepository(db.deviceDao(), db.noteDao(), db.snapshotDao())
        viewModelScope.launch {
            repository.seedDefaultsIfEmpty()
        }
        startTelemetryLoop()
    }

    val devices: StateFlow<List<VirtualDeviceEntity>> = repository.devices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTab = MutableStateFlow(MainTab.EMULATOR)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _workbenchDarkTheme = MutableStateFlow(true)
    val workbenchDarkTheme: StateFlow<Boolean> = _workbenchDarkTheme.asStateFlow()

    private val _activeDeviceId = MutableStateFlow<Long?>(null)
    val activeDeviceId: StateFlow<Long?> = _activeDeviceId.asStateFlow()

    val activeNotes: StateFlow<List<VirtualNoteEntity>> = _activeDeviceId
        .flatMapLatest { id -> if (id != null) repository.observeNotes(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeSnapshots: StateFlow<List<VirtualSnapshotEntity>> = _activeDeviceId
        .flatMapLatest { id -> if (id != null) repository.observeSnapshots(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _bootState = MutableStateFlow(BootState.BOOTING)
    val bootState: StateFlow<BootState> = _bootState.asStateFlow()

    private val _bootStageText = MutableStateFlow("Inicializando bootloader...")
    val bootStageText: StateFlow<String> = _bootStageText.asStateFlow()

    private val _bootProgress = MutableStateFlow(0.1f)
    val bootProgress: StateFlow<Float> = _bootProgress.asStateFlow()

    private val _currentApp = MutableStateFlow<VirtualAppId?>(null)
    val currentApp: StateFlow<VirtualAppId?> = _currentApp.asStateFlow()

    private val _recentApps = MutableStateFlow<List<VirtualAppId>>(emptyList())
    val recentApps: StateFlow<List<VirtualAppId>> = _recentApps.asStateFlow()

    private val _showRecents = MutableStateFlow(false)
    val showRecents: StateFlow<Boolean> = _showRecents.asStateFlow()

    private val _quickSettingsOpen = MutableStateFlow(false)
    val quickSettingsOpen: StateFlow<Boolean> = _quickSettingsOpen.asStateFlow()

    private val _hardware = MutableStateFlow(HardwareState())
    val hardware: StateFlow<HardwareState> = _hardware.asStateFlow()

    private val _vfs = MutableStateFlow<Map<String, VfsNode>>(emptyMap())
    val vfs: StateFlow<Map<String, VfsNode>> = _vfs.asStateFlow()

    private val _terminalCwd = MutableStateFlow("/sdcard")
    val terminalCwd: StateFlow<String> = _terminalCwd.asStateFlow()

    private val _terminalLines = MutableStateFlow<List<TerminalLine>>(emptyList())
    val terminalLines: StateFlow<List<TerminalLine>> = _terminalLines.asStateFlow()

    private val _logs = MutableStateFlow<List<LogEntry>>(emptyList())
    val logs: StateFlow<List<LogEntry>> = _logs.asStateFlow()

    private val _logFilterLevel = MutableStateFlow<LogLevel?>(null)
    val logFilterLevel: StateFlow<LogLevel?> = _logFilterLevel.asStateFlow()

    private val _logSearchQuery = MutableStateFlow("")
    val logSearchQuery: StateFlow<String> = _logSearchQuery.asStateFlow()

    private val _telemetry = MutableStateFlow<List<TelemetrySample>>(
        List(24) { TelemetrySample(cpuPercent = 18f, ramPercent = 31f, fps = 60f) }
    )
    val telemetry: StateFlow<List<TelemetrySample>> = _telemetry.asStateFlow()

    private val _apkResult = MutableStateFlow<ApkInspectionResult?>(null)
    val apkResult: StateFlow<ApkInspectionResult?> = _apkResult.asStateFlow()

    private val _apkLoading = MutableStateFlow(false)
    val apkLoading: StateFlow<Boolean> = _apkLoading.asStateFlow()

    private val _apkError = MutableStateFlow<String?>(null)
    val apkError: StateFlow<String?> = _apkError.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _snakeHighScore = MutableStateFlow(0)
    val snakeHighScore: StateFlow<Int> = _snakeHighScore.asStateFlow()

    private val _screenshotsCount = MutableStateFlow(0)
    val screenshotsCount: StateFlow<Int> = _screenshotsCount.asStateFlow()

    init {
        viewModelScope.launch {
            devices.collect { list ->
                if (_activeDeviceId.value == null && list.isNotEmpty()) {
                    bootDevice(list.first())
                } else if (_activeDeviceId.value != null && list.none { it.id == _activeDeviceId.value } && list.isNotEmpty()) {
                    bootDevice(list.first())
                }
            }
        }
    }

    fun activeDevice(): VirtualDeviceEntity? {
        val id = _activeDeviceId.value ?: return devices.value.firstOrNull()
        return devices.value.firstOrNull { it.id == id } ?: devices.value.firstOrNull()
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun toggleWorkbenchTheme() {
        _workbenchDarkTheme.update { !it }
    }

    fun bootDevice(device: VirtualDeviceEntity) {
        bootJob?.cancel()
        _activeDeviceId.value = device.id
        _selectedTab.value = MainTab.EMULATOR
        _currentApp.value = null
        _showRecents.value = false
        _quickSettingsOpen.value = false
        _recentApps.value = emptyList()
        _vfs.value = VirtualShellEngine.defaultVfs(device)
        _terminalCwd.value = "/sdcard"
        _terminalLines.value = listOf(
            TerminalLine(termCounter++, "DroidBox ADB Shell · ${device.name} (Android ${device.androidVersion} / API ${device.apiLevel})"),
            TerminalLine(termCounter++, "Ambiente sandbox local ativo. Digite 'help' para comandos.")
        )
        bootStartedAt = System.currentTimeMillis()
        _bootState.value = BootState.BOOTING
        _bootProgress.value = 0.08f
        _bootStageText.value = "Carregando kernel virtual (${device.cpuAbi})..."

        addLog(LogLevel.INFO, "DroidBoxVM", "Iniciando AVD '${device.name}' API ${device.apiLevel} (${device.ramGb} GB RAM)")

        bootJob = viewModelScope.launch {
            val stages = listOf(
                0.24f to "Montando partições /system e /sdcard...",
                0.48f to "Inicializando Zygote e ART runtime...",
                0.72f to "Subindo SurfaceFlinger (${device.resolution})...",
                0.91f to "Carregando SystemUI e Launcher virtual...",
                1.00f to "Pronto!"
            )
            for ((progress, text) in stages) {
                delay(280)
                _bootProgress.value = progress
                _bootStageText.value = text
                addLog(LogLevel.DEBUG, "BootProgress", "$text (${(progress * 100).toInt()}%)")
            }
            delay(180)
            _bootState.value = BootState.RUNNING
            addLog(LogLevel.INFO, "ActivityManager", "Sistema pronto em ${System.currentTimeMillis() - bootStartedAt}ms")
        }
    }

    fun togglePower() {
        val device = activeDevice() ?: return
        when (_bootState.value) {
            BootState.OFF -> bootDevice(device)
            BootState.BOOTING, BootState.RUNNING -> {
                bootJob?.cancel()
                _bootState.value = BootState.OFF
                _currentApp.value = null
                _showRecents.value = false
                _quickSettingsOpen.value = false
                addLog(LogLevel.WARN, "PowerManager", "Dispositivo virtual desligado pelo usuário")
                emitBanner("Dispositivo desligado")
            }
        }
    }

    fun rebootDevice() {
        val device = activeDevice() ?: return
        addLog(LogLevel.WARN, "PowerManager", "Reiniciando '${device.name}'...")
        bootDevice(device)
        emitBanner("Reiniciando ${device.name}")
    }

    fun openApp(app: VirtualAppId) {
        if (_bootState.value != BootState.RUNNING) return
        _showRecents.value = false
        _quickSettingsOpen.value = false
        _currentApp.value = app
        _recentApps.update { list -> (listOf(app) + list.filter { it != app }).take(6) }
        addLog(LogLevel.INFO, "ActivityTaskMgr", "START u0 {pkg=${app.packageName}}")
    }

    fun pressHome() {
        if (_bootState.value != BootState.RUNNING) return
        _quickSettingsOpen.value = false
        _showRecents.value = false
        _currentApp.value = null
        addLog(LogLevel.DEBUG, "Launcher", "Retorno à tela inicial")
    }

    fun pressBack(): Boolean {
        if (_bootState.value != BootState.RUNNING) return false
        return when {
            _quickSettingsOpen.value -> {
                _quickSettingsOpen.value = false
                true
            }
            _showRecents.value -> {
                _showRecents.value = false
                true
            }
            _currentApp.value != null -> {
                val closed = _currentApp.value
                _currentApp.value = null
                addLog(LogLevel.DEBUG, "ActivityTaskMgr", "BACK fechando ${closed?.packageName}")
                true
            }
            else -> false
        }
    }

    fun toggleRecents() {
        if (_bootState.value != BootState.RUNNING) return
        _quickSettingsOpen.value = false
        _showRecents.update { !it }
    }

    fun closeRecentApp(app: VirtualAppId) {
        _recentApps.update { it.filter { item -> item != app } }
        if (_currentApp.value == app) _currentApp.value = null
        addLog(LogLevel.DEBUG, "ActivityManager", "Encerrado processo ${app.packageName}")
    }

    fun clearAllRecents() {
        _recentApps.value = emptyList()
        _currentApp.value = null
        _showRecents.value = false
        addLog(LogLevel.INFO, "ActivityManager", "Todos os apps recentes foram encerrados")
    }

    fun toggleQuickSettings() {
        if (_bootState.value != BootState.RUNNING) return
        _quickSettingsOpen.update { !it }
    }

    fun runShellCommand(input: String) {
        val device = activeDevice() ?: return
        val cwd = _terminalCwd.value
        _terminalLines.update { it + TerminalLine(termCounter++, "${cwd} $ $input", isCommand = true) }
        addLog(LogLevel.DEBUG, "AdbShell", "$ $input")

        val result = VirtualShellEngine.execute(
            rawCommand = input,
            cwd = cwd,
            vfs = _vfs.value,
            device = device,
            hardware = _hardware.value,
            openApps = _recentApps.value,
            recentLogs = _logs.value,
            uptimeSeconds = (System.currentTimeMillis() - bootStartedAt) / 1000L
        )

        if (result.clearScreen) {
            _terminalLines.value = emptyList()
            return
        }
        result.newCwd?.let { _terminalCwd.value = it }
        result.updatedVfs?.let { _vfs.value = it }
        if (result.output.isNotBlank()) {
            _terminalLines.update {
                (it + TerminalLine(termCounter++, result.output, isError = result.isError)).takeLast(180)
            }
        }
        result.launchApp?.let { openApp(it) }
        result.toggleExtraApp?.let { (app, install) ->
            setExtraAppInstalled(app, install)
        }
        if (result.requestScreenshot) captureScreenshot()
        if (result.requestReboot) rebootDevice()
    }

    fun createVfsFolder(parentPath: String, name: String) {
        val clean = name.trim().replace("/", "")
        if (clean.isEmpty()) return
        val full = VirtualShellEngine.normalizePath(parentPath, clean)
        if (_vfs.value.containsKey(full)) {
            emitBanner("Já existe: $clean")
            return
        }
        _vfs.update { it + (full to VfsNode(full, isDirectory = true)) }
        addLog(LogLevel.INFO, "VirtualFS", "Pasta criada: $full")
    }

    fun createOrUpdateVfsFile(parentPath: String, name: String, content: String) {
        val clean = name.trim().replace("/", "")
        if (clean.isEmpty()) return
        val full = VirtualShellEngine.normalizePath(parentPath, clean)
        _vfs.update { it + (full to VfsNode(full, isDirectory = false, content = content)) }
        addLog(LogLevel.INFO, "VirtualFS", "Arquivo salvo: $full")
    }

    fun deleteVfsNode(path: String) {
        if (path in setOf("/", "/sdcard", "/system", "/data")) {
            emitBanner("Diretório protegido")
            return
        }
        _vfs.update { current ->
            val prefix = "$path/"
            current.filterKeys { it != path && !it.startsWith(prefix) }
        }
        addLog(LogLevel.WARN, "VirtualFS", "Removido: $path")
    }

    // Hardware Controls
    fun adjustVolume(delta: Int) {
        _hardware.update {
            it.copy(
                volumeLevel = (it.volumeLevel + delta).coerceIn(0, 15),
                volumeHudTimestamp = System.currentTimeMillis()
            )
        }
        addLog(LogLevel.VERBOSE, "AudioService", "Volume virtual: ${_hardware.value.volumeLevel}/15")
    }

    fun toggleRotation() {
        _hardware.update { it.copy(isLandscape = !it.isLandscape) }
        addLog(LogLevel.INFO, "WindowManager", "Orientação: ${if (_hardware.value.isLandscape) "Paisagem" else "Retrato"}")
    }

    fun setBatteryLevel(level: Int) {
        _hardware.update { it.copy(batteryLevel = level.coerceIn(0, 100)) }
        if (level <= 15) {
            addLog(LogLevel.WARN, "BatteryService", "Bateria virtual baixa: $level%")
        }
    }

    fun toggleCharging() {
        _hardware.update { it.copy(isCharging = !it.isCharging) }
        addLog(LogLevel.INFO, "BatteryService", "Carregador virtual: ${if (_hardware.value.isCharging) "CONECTADO" else "DESCONECTADO"}")
    }

    fun setNetworkMode(mode: NetworkMode) {
        _hardware.update {
            it.copy(
                networkMode = mode,
                airplaneMode = mode == NetworkMode.OFFLINE && it.airplaneMode
            )
        }
        addLog(LogLevel.INFO, "ConnectivitySvc", "Rede virtual alterada para ${mode.label}")
    }

    fun toggleAirplaneMode() {
        _hardware.update { it.copy(airplaneMode = !it.airplaneMode) }
        addLog(LogLevel.INFO, "Telephony", "Modo avião: ${if (_hardware.value.airplaneMode) "ATIVO" else "INATIVO"}")
    }

    fun toggleWifi() {
        _hardware.update { it.copy(wifiEnabled = !it.wifiEnabled) }
    }

    fun toggleBluetooth() {
        _hardware.update { it.copy(bluetoothEnabled = !it.bluetoothEnabled) }
    }

    fun toggleTorch() {
        _hardware.update { it.copy(torchEnabled = !it.torchEnabled) }
    }

    fun setBrightness(value: Float) {
        _hardware.update { it.copy(brightness = value.coerceIn(0.35f, 1.0f)) }
    }

    fun setGpsPreset(preset: GpsPreset) {
        _hardware.update { it.copy(gpsPreset = preset) }
        addLog(LogLevel.INFO, "LocationManager", "GPS mock -> ${preset.city} (${preset.latitude}, ${preset.longitude})")
        emitBanner("GPS: ${preset.city}")
    }

    fun toggleVmTheme() {
        _hardware.update { it.copy(vmDarkTheme = !it.vmDarkTheme) }
        addLog(LogLevel.DEBUG, "UiModeManager", "Tema da VM: ${if (_hardware.value.vmDarkTheme) "Escuro" else "Claro"}")
    }

    fun toggleDevFps() {
        _hardware.update { it.copy(showDevFps = !it.showDevFps) }
    }

    fun toggleDevGrid() {
        _hardware.update { it.copy(showDevGrid = !it.showDevGrid) }
    }

    fun captureScreenshot() {
        val device = activeDevice() ?: return
        _screenshotsCount.update { it + 1 }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val path = "/sdcard/Pictures/screenshot_$stamp.png"
        val info = "DroidBox Virtual Framebuffer\nDispositivo: ${device.name}\nResolução: ${device.resolution}\nData: $stamp"
        _vfs.update { it + (path to VfsNode(path, isDirectory = false, content = info)) }
        addLog(LogLevel.INFO, "SurfaceFlinger", "Captura salva em $path")
        emitBanner("Captura salva em /sdcard/Pictures")
    }

    // Device Management (Room)
    fun createDevice(
        name: String,
        formFactor: DeviceFormFactor,
        androidVersion: String,
        apiLevel: Int,
        ramGb: Int,
        storageGb: Int,
        wallpaper: WallpaperOption
    ) {
        val resolution = when (formFactor) {
            DeviceFormFactor.PHONE -> "1280 × 2856"
            DeviceFormFactor.TABLET -> "1848 × 2960"
            DeviceFormFactor.RETRO -> "1080 × 1920"
        }
        val dpi = when (formFactor) {
            DeviceFormFactor.PHONE -> 480
            DeviceFormFactor.TABLET -> 320
            DeviceFormFactor.RETRO -> 420
        }
        val modelSlug = name.lowercase().replace(Regex("[^a-z0-9]+"), "").ifEmpty { "custom" }
        val newDevice = VirtualDeviceEntity(
            name = name.trim().ifEmpty { "DroidBox Custom" },
            model = "droidbox/$modelSlug",
            formFactor = formFactor.name,
            androidVersion = androidVersion,
            apiLevel = apiLevel,
            ramGb = ramGb,
            storageGb = storageGb,
            resolution = resolution,
            dpi = dpi,
            wallpaperId = wallpaper.id,
            installedExtrasCsv = "SNAKE,MONITOR,PAINT",
            cpuAbi = if (apiLevel <= 25) "armeabi-v7a" else "arm64-v8a"
        )
        viewModelScope.launch {
            val id = repository.saveDevice(newDevice)
            addLog(LogLevel.INFO, "AvdManager", "Criado dispositivo '${newDevice.name}' (API $apiLevel)")
            emitBanner("Dispositivo criado!")
            bootDevice(newDevice.copy(id = id))
        }
    }

    fun deleteDevice(device: VirtualDeviceEntity) {
        if (devices.value.size <= 1) {
            emitBanner("Mantenha ao menos 1 dispositivo virtual")
            return
        }
        viewModelScope.launch {
            repository.deleteDevice(device)
            addLog(LogLevel.WARN, "AvdManager", "Dispositivo removido: ${device.name}")
            emitBanner("${device.name} removido")
        }
    }

    fun updateActiveWallpaper(option: WallpaperOption) {
        val device = activeDevice() ?: return
        viewModelScope.launch {
            repository.updateDevice(device.copy(wallpaperId = option.id))
            addLog(LogLevel.DEBUG, "WallpaperMgr", "Papel de parede alterado para ${option.label}")
        }
    }

    fun setExtraAppInstalled(app: VirtualAppId, installed: Boolean) {
        val device = activeDevice() ?: return
        if (app.isCore) return
        val current = device.installedExtras().toMutableSet()
        if (installed) current.add(app) else current.remove(app)
        val csv = current.joinToString(",") { it.name }
        viewModelScope.launch {
            repository.updateDevice(device.copy(installedExtrasCsv = csv))
            if (!installed && _currentApp.value == app) _currentApp.value = null
            addLog(LogLevel.INFO, "PackageManager", "${app.label}: ${if (installed) "instalado" else "removido"}")
            emitBanner("${app.label} ${if (installed) "instalado" else "desinstalado"}")
        }
    }

    // Virtual Notes (Room)
    fun saveNote(title: String, body: String, existing: VirtualNoteEntity? = null) {
        val deviceId = _activeDeviceId.value ?: return
        viewModelScope.launch {
            if (existing == null) {
                repository.saveNote(
                    VirtualNoteEntity(
                        deviceId = deviceId,
                        title = title.trim().ifEmpty { "Nota sem título" },
                        body = body.trim()
                    )
                )
            } else {
                repository.updateNote(
                    existing.copy(
                        title = title.trim().ifEmpty { "Nota sem título" },
                        body = body.trim(),
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
            addLog(LogLevel.DEBUG, "VirtualNotes", "Nota salva na VM #$deviceId")
        }
    }

    fun deleteNote(note: VirtualNoteEntity) {
        viewModelScope.launch { repository.deleteNote(note) }
    }

    // Snapshots (Room)
    fun saveSnapshot(customLabel: String = "") {
        val device = activeDevice() ?: return
        val hw = _hardware.value
        val label = customLabel.trim().ifEmpty {
            "Snapshot ${SimpleDateFormat("HH:mm", Locale.US).format(Date())}"
        }
        viewModelScope.launch {
            repository.saveSnapshot(
                VirtualSnapshotEntity(
                    deviceId = device.id,
                    label = label,
                    batteryLevel = hw.batteryLevel,
                    isCharging = hw.isCharging,
                    networkMode = hw.networkMode.name,
                    airplaneMode = hw.airplaneMode,
                    isLandscape = hw.isLandscape,
                    vmDarkTheme = hw.vmDarkTheme,
                    wallpaperId = device.wallpaperId,
                    gpsId = hw.gpsPreset.id,
                    openAppsCount = _recentApps.value.size
                )
            )
            addLog(LogLevel.INFO, "SnapshotSvc", "Snapshot '$label' salvo para ${device.name}")
            emitBanner("Snapshot salvo: $label")
        }
    }

    fun restoreSnapshot(snapshot: VirtualSnapshotEntity) {
        val device = activeDevice() ?: return
        val netMode = NetworkMode.entries.firstOrNull { it.name == snapshot.networkMode } ?: NetworkMode.WIFI
        val gps = GpsPreset.entries.firstOrNull { it.id == snapshot.gpsId } ?: GpsPreset.SAO_PAULO
        _hardware.update {
            it.copy(
                batteryLevel = snapshot.batteryLevel,
                isCharging = snapshot.isCharging,
                networkMode = netMode,
                airplaneMode = snapshot.airplaneMode,
                isLandscape = snapshot.isLandscape,
                vmDarkTheme = snapshot.vmDarkTheme,
                gpsPreset = gps
            )
        }
        viewModelScope.launch {
            repository.updateDevice(device.copy(wallpaperId = snapshot.wallpaperId))
        }
        if (_bootState.value == BootState.OFF) {
            _bootState.value = BootState.RUNNING
        }
        addLog(LogLevel.INFO, "SnapshotSvc", "Snapshot '${snapshot.label}' restaurado!")
        emitBanner("Restaurado: ${snapshot.label}")
        _selectedTab.value = MainTab.EMULATOR
    }

    fun deleteSnapshot(snapshot: VirtualSnapshotEntity) {
        viewModelScope.launch { repository.deleteSnapshot(snapshot) }
    }

    // Safe APK Inspection (no DCL!)
    fun inspectApkUri(uri: Uri) {
        viewModelScope.launch {
            _apkLoading.value = true
            _apkError.value = null
            addLog(LogLevel.INFO, "ApkInspector", "Inspecionando metadados ZIP/APK (somente leitura)...")
            val result = ApkInspector.inspect(getApplication(), uri)
            _apkLoading.value = false
            result.onSuccess { info ->
                _apkResult.value = info
                addLog(
                    LogLevel.INFO,
                    "ApkInspector",
                    "${info.fileName}: ${info.totalEntries} entradas, ${info.dexCount} DEX, assinado=${info.isSigned}"
                )
            }.onFailure { err ->
                _apkError.value = err.message ?: "Arquivo inválido ou não é um pacote APK/ZIP."
                addLog(LogLevel.ERROR, "ApkInspector", "Falha ao inspecionar: ${_apkError.value}")
            }
        }
    }

    fun clearApkResult() {
        _apkResult.value = null
        _apkError.value = null
    }

    // Snake Score
    fun reportSnakeScore(score: Int) {
        if (score > _snakeHighScore.value) {
            _snakeHighScore.value = score
            addLog(LogLevel.INFO, "VirtualArcade", "Novo recorde no Arcade: $score pts")
        }
    }

    // Logs
    fun setLogFilterLevel(level: LogLevel?) {
        _logFilterLevel.value = level
    }

    fun setLogSearchQuery(query: String) {
        _logSearchQuery.value = query
    }

    fun clearLogs() {
        _logs.value = emptyList()
    }

    private fun addLog(level: LogLevel, tag: String, message: String) {
        val entry = LogEntry(
            id = logCounter++,
            timestamp = timeFmt.format(Date()),
            level = level,
            tag = tag,
            message = message
        )
        _logs.update { (it + entry).takeLast(140) }
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    private fun emitBanner(message: String) {
        _statusBanner.value = message
        viewModelScope.launch {
            delay(2400)
            if (_statusBanner.value == message) {
                _statusBanner.value = null
            }
        }
    }

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            while (true) {
                delay(1200)
                if (_bootState.value == BootState.RUNNING) {
                    val appLoad = _recentApps.value.size * 7f + (if (_currentApp.value == VirtualAppId.SNAKE) 14f else 0f)
                    val cpu = (14f + appLoad + Random.nextFloat() * 14f).coerceIn(6f, 94f)
                    val ram = (26f + _recentApps.value.size * 6.5f + Random.nextFloat() * 4f).coerceIn(18f, 92f)
                    val fps = (60f - (if (cpu > 75f) Random.nextFloat() * 9f else Random.nextFloat() * 1.5f)).coerceIn(42f, 60f)
                    _telemetry.update { (it + TelemetrySample(cpu, ram, fps)).takeLast(28) }
                } else if (_bootState.value == BootState.OFF) {
                    _telemetry.update { (it + TelemetrySample(0f, 0f, 0f)).takeLast(28) }
                }
            }
        }
    }
}
