package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "locked_apps")
data class LockedAppEntity(
  @PrimaryKey val packageName: String,
  val appName: String,
  val category: String,
  val isLocked: Boolean,
  val iconKey: String,
  val sortOrder: Int,
)

@Entity(tableName = "intruder_logs")
data class IntruderLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val appName: String,
  val timestamp: Long,
  val photoPath: String?,
  val attemptCount: Int,
  val reason: String,
)
