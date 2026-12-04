package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [LockedAppEntity::class, IntruderLogEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class LockGuardDatabase : RoomDatabase() {
  abstract fun lockedAppDao(): LockedAppDao

  abstract fun intruderLogDao(): IntruderLogDao

  companion object {
    @Volatile private var INSTANCE: LockGuardDatabase? = null

    fun getInstance(context: Context): LockGuardDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                LockGuardDatabase::class.java,
                "lockguard.db",
              )
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
