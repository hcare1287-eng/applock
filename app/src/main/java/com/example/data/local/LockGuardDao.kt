package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LockedAppDao {
  @Query("SELECT * FROM locked_apps ORDER BY sortOrder ASC")
  fun observeApps(): Flow<List<LockedAppEntity>>

  @Query("SELECT COUNT(*) FROM locked_apps")
  suspend fun getAppCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(apps: List<LockedAppEntity>)

  @Query("UPDATE locked_apps SET isLocked = :isLocked WHERE packageName = :packageName")
  suspend fun updateLockState(packageName: String, isLocked: Boolean)
}

@Dao
interface IntruderLogDao {
  @Query("SELECT * FROM intruder_logs ORDER BY timestamp DESC")
  fun observeLogs(): Flow<List<IntruderLogEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLog(log: IntruderLogEntity)

  @Query("DELETE FROM intruder_logs WHERE id = :id")
  suspend fun deleteLogById(id: Int)

  @Query("DELETE FROM intruder_logs")
  suspend fun clearAll()
}
