package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [RunRecord::class, PlayerProgress::class],
  version = 1,
  exportSchema = false,
)
abstract class ForestRunDatabase : RoomDatabase() {
  abstract fun forestRunDao(): ForestRunDao

  companion object {
    @Volatile
    private var INSTANCE: ForestRunDatabase? = null

    fun getInstance(context: Context): ForestRunDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          ForestRunDatabase::class.java,
          "forest_run_offline_db",
        ).build()
        INSTANCE = instance
        instance
      }
    }
  }
}
