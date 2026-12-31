package com.example.data

import kotlinx.coroutines.flow.Flow

class DroidBoxRepository(
    private val deviceDao: VirtualDeviceDao,
    private val noteDao: VirtualNoteDao,
    private val snapshotDao: VirtualSnapshotDao
) {
    val devices: Flow<List<VirtualDeviceEntity>> = deviceDao.observeDevices()

    fun observeNotes(deviceId: Long): Flow<List<VirtualNoteEntity>> =
        noteDao.observeNotes(deviceId)

    fun observeSnapshots(deviceId: Long): Flow<List<VirtualSnapshotEntity>> =
        snapshotDao.observeSnapshots(deviceId)

    suspend fun seedDefaultsIfEmpty() {
        if (deviceDao.count() > 0) return
        val defaults = listOf(
            VirtualDeviceEntity(
                name = "Pixel 9 Pro",
                model = "google/komodo",
                formFactor = DeviceFormFactor.PHONE.name,
                androidVersion = "16",
                apiLevel = 36,
                ramGb = 12,
                storageGb = 256,
                resolution = "1280 × 2856",
                dpi = 480,
                wallpaperId = WallpaperOption.AURORA.id,
                installedExtrasCsv = "SNAKE,MONITOR,PAINT",
                cpuAbi = "arm64-v8a"
            ),
            VirtualDeviceEntity(
                name = "Galaxy Tab S10",
                model = "samsung/gts10u",
                formFactor = DeviceFormFactor.TABLET.name,
                androidVersion = "15",
                apiLevel = 35,
                ramGb = 16,
                storageGb = 512,
                resolution = "1848 × 2960",
                dpi = 320,
                wallpaperId = WallpaperOption.CYBER.id,
                installedExtrasCsv = "MONITOR,PAINT",
                cpuAbi = "arm64-v8a"
            ),
            VirtualDeviceEntity(
                name = "Moto Edge 50",
                model = "motorola/eqe",
                formFactor = DeviceFormFactor.PHONE.name,
                androidVersion = "14",
                apiLevel = 34,
                ramGb = 8,
                storageGb = 128,
                resolution = "1220 × 2712",
                dpi = 440,
                wallpaperId = WallpaperOption.DUSK.id,
                installedExtrasCsv = "SNAKE,MONITOR",
                cpuAbi = "arm64-v8a"
            ),
            VirtualDeviceEntity(
                name = "Pixel Retro",
                model = "google/sailfish",
                formFactor = DeviceFormFactor.RETRO.name,
                androidVersion = "7.1.2",
                apiLevel = 25,
                ramGb = 4,
                storageGb = 32,
                resolution = "1080 × 1920",
                dpi = 420,
                wallpaperId = WallpaperOption.DUSK.id,
                installedExtrasCsv = "SNAKE",
                cpuAbi = "armeabi-v7a"
            )
        )
        deviceDao.insertAll(defaults)

        // Seed a helpful welcome note on the primary virtual device
        noteDao.insert(
            VirtualNoteEntity(
                deviceId = 1L,
                title = "Bem-vindo ao DroidBox",
                body = "Use o Terminal ADB para explorar o sistema de arquivos /sdcard, ou toque em APK Lab para inspecionar pacotes .apk com segurança."
            )
        )
    }

    suspend fun saveDevice(device: VirtualDeviceEntity): Long = deviceDao.insert(device)

    suspend fun updateDevice(device: VirtualDeviceEntity) = deviceDao.update(device)

    suspend fun deleteDevice(device: VirtualDeviceEntity) = deviceDao.delete(device)

    suspend fun saveNote(note: VirtualNoteEntity): Long = noteDao.insert(note)

    suspend fun updateNote(note: VirtualNoteEntity) = noteDao.update(note)

    suspend fun deleteNote(note: VirtualNoteEntity) = noteDao.delete(note)

    suspend fun saveSnapshot(snapshot: VirtualSnapshotEntity): Long = snapshotDao.insert(snapshot)

    suspend fun deleteSnapshot(snapshot: VirtualSnapshotEntity) = snapshotDao.delete(snapshot)
}
