package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VirtualDeviceDao {
    @Query("SELECT * FROM virtual_devices ORDER BY createdAt ASC")
    fun observeDevices(): Flow<List<VirtualDeviceEntity>>

    @Query("SELECT COUNT(*) FROM virtual_devices")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(device: VirtualDeviceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(devices: List<VirtualDeviceEntity>)

    @Update
    suspend fun update(device: VirtualDeviceEntity)

    @Delete
    suspend fun delete(device: VirtualDeviceEntity)
}

@Dao
interface VirtualNoteDao {
    @Query("SELECT * FROM virtual_notes WHERE deviceId = :deviceId ORDER BY updatedAt DESC")
    fun observeNotes(deviceId: Long): Flow<List<VirtualNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: VirtualNoteEntity): Long

    @Update
    suspend fun update(note: VirtualNoteEntity)

    @Delete
    suspend fun delete(note: VirtualNoteEntity)
}

@Dao
interface VirtualSnapshotDao {
    @Query("SELECT * FROM virtual_snapshots WHERE deviceId = :deviceId ORDER BY createdAt DESC")
    fun observeSnapshots(deviceId: Long): Flow<List<VirtualSnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(snapshot: VirtualSnapshotEntity): Long

    @Delete
    suspend fun delete(snapshot: VirtualSnapshotEntity)
}

@Database(
    entities = [
        VirtualDeviceEntity::class,
        VirtualNoteEntity::class,
        VirtualSnapshotEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DroidBoxDatabase : RoomDatabase() {
    abstract fun deviceDao(): VirtualDeviceDao
    abstract fun noteDao(): VirtualNoteDao
    abstract fun snapshotDao(): VirtualSnapshotDao

    companion object {
        @Volatile
        private var INSTANCE: DroidBoxDatabase? = null

        fun getInstance(context: Context): DroidBoxDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DroidBoxDatabase::class.java,
                    "droidbox_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
