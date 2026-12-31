package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.R

enum class MainTab(val label: String) {
    EMULATOR("Emulador"),
    DEVICES("Dispositivos"),
    TOOLS("Ferramentas")
}

enum class BootState {
    OFF,
    BOOTING,
    RUNNING
}

enum class DeviceFormFactor(val label: String) {
    PHONE("Smartphone"),
    TABLET("Tablet"),
    RETRO("Compacto")
}

enum class NetworkMode(val label: String, val badge: String) {
    WIFI("Wi-Fi 6E", "Wi-Fi"),
    FIVE_G("5G", "5G"),
    FOUR_G("LTE", "4G"),
    OFFLINE("Sem rede", "OFF")
}

enum class WallpaperOption(
    val id: String,
    val label: String,
    val drawableRes: Int
) {
    AURORA("aurora", "Aurora", R.drawable.img_wallpaper_aurora_1798740985215),
    DUSK("dusk", "Crepúsculo", R.drawable.img_wallpaper_dusk_1798740998697),
    CYBER("cyber", "Topográfico", R.drawable.img_wallpaper_cyber_1798740985502);

    companion object {
        fun fromId(id: String): WallpaperOption = entries.firstOrNull { it.id == id } ?: AURORA
    }
}

enum class GpsPreset(
    val id: String,
    val city: String,
    val latitude: Double,
    val longitude: Double
) {
    SAO_PAULO("sp", "São Paulo, BR", -23.5505, -46.6333),
    RIO("rj", "Rio de Janeiro, BR", -22.9068, -43.1729),
    LISBOA("lis", "Lisboa, PT", 38.7223, -9.1393),
    TOKYO("tyo", "Tóquio, JP", 35.6762, 139.6503),
    NEW_YORK("nyc", "Nova York, US", 40.7128, -74.0060)
}

enum class VirtualAppId(
    val packageName: String,
    val label: String,
    val isCore: Boolean,
    val inDock: Boolean = false
) {
    TERMINAL("com.droidbox.shell", "Terminal", true, inDock = true),
    FILES("com.droidbox.files", "Arquivos", true, inDock = true),
    SETTINGS("com.droidbox.settings", "Ajustes", true, inDock = true),
    STORE("com.droidbox.store", "Loja", true, inDock = true),
    CALCULATOR("com.droidbox.calc", "Calc", true),
    NOTES("com.droidbox.notes", "Notas", true),
    CLOCK("com.droidbox.clock", "Relógio", true),
    APK_INSPECTOR("com.droidbox.apkinspector", "APK Lab", true),
    SNAKE("com.droidbox.arcade", "Arcade", false),
    MONITOR("com.droidbox.perfmon", "Monitor", false),
    PAINT("com.droidbox.sketch", "Quadro", false);

    companion object {
        fun fromPackageOrName(raw: String): VirtualAppId? {
            val cleaned = raw.trim().lowercase()
            return entries.firstOrNull {
                it.packageName.lowercase() == cleaned ||
                    it.name.lowercase() == cleaned ||
                    it.label.lowercase() == cleaned
            }
        }
    }
}

enum class LogLevel(val tag: String) {
    VERBOSE("V"),
    DEBUG("D"),
    INFO("I"),
    WARN("W"),
    ERROR("E")
}

data class LogEntry(
    val id: Long,
    val timestamp: String,
    val level: LogLevel,
    val tag: String,
    val message: String
)

data class TerminalLine(
    val id: Long,
    val text: String,
    val isCommand: Boolean = false,
    val isError: Boolean = false
)

data class VfsNode(
    val path: String,
    val isDirectory: Boolean,
    val content: String = "",
    val sizeBytes: Long = content.toByteArray().size.toLong(),
    val modifiedAt: Long = System.currentTimeMillis()
)

data class HardwareState(
    val batteryLevel: Int = 84,
    val isCharging: Boolean = true,
    val volumeLevel: Int = 9,
    val networkMode: NetworkMode = NetworkMode.WIFI,
    val airplaneMode: Boolean = false,
    val wifiEnabled: Boolean = true,
    val bluetoothEnabled: Boolean = true,
    val torchEnabled: Boolean = false,
    val isLandscape: Boolean = false,
    val brightness: Float = 0.85f,
    val gpsPreset: GpsPreset = GpsPreset.SAO_PAULO,
    val vmDarkTheme: Boolean = true,
    val showDevFps: Boolean = true,
    val showDevGrid: Boolean = false,
    val volumeHudTimestamp: Long = 0L
)

data class TelemetrySample(
    val cpuPercent: Float,
    val ramPercent: Float,
    val fps: Float
)

data class ApkInspectionResult(
    val fileName: String,
    val fileSizeBytes: Long,
    val totalEntries: Int,
    val hasManifest: Boolean,
    val hasResourcesArsc: Boolean,
    val dexCount: Int,
    val nativeAbis: List<String>,
    val isSigned: Boolean,
    val sampleEntries: List<String>
)

@Entity(tableName = "virtual_devices")
data class VirtualDeviceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val model: String,
    val formFactor: String,
    val androidVersion: String,
    val apiLevel: Int,
    val ramGb: Int,
    val storageGb: Int,
    val resolution: String,
    val dpi: Int,
    val wallpaperId: String,
    val installedExtrasCsv: String = "SNAKE,MONITOR,PAINT",
    val cpuAbi: String = "arm64-v8a",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun formFactorEnum(): DeviceFormFactor =
        DeviceFormFactor.entries.firstOrNull { it.name == formFactor } ?: DeviceFormFactor.PHONE

    fun wallpaperEnum(): WallpaperOption = WallpaperOption.fromId(wallpaperId)

    fun installedExtras(): Set<VirtualAppId> = installedExtrasCsv
        .split(",")
        .mapNotNull { token -> VirtualAppId.entries.firstOrNull { it.name == token.trim() } }
        .toSet()
}

@Entity(tableName = "virtual_notes")
data class VirtualNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: Long,
    val title: String,
    val body: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "virtual_snapshots")
data class VirtualSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: Long,
    val label: String,
    val batteryLevel: Int,
    val isCharging: Boolean,
    val networkMode: String,
    val airplaneMode: Boolean,
    val isLandscape: Boolean,
    val vmDarkTheme: Boolean,
    val wallpaperId: String,
    val gpsId: String,
    val openAppsCount: Int,
    val createdAt: Long = System.currentTimeMillis()
)
