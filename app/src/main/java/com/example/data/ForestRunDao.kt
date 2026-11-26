package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ForestRunDao {
  @Query("SELECT * FROM run_records ORDER BY score DESC, timestampMillis DESC LIMIT 50")
  fun observeTopRuns(): Flow<List<RunRecord>>

  @Query("SELECT * FROM run_records ORDER BY timestampMillis DESC LIMIT 50")
  fun observeRecentRuns(): Flow<List<RunRecord>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRun(record: RunRecord)

  @Query("DELETE FROM run_records")
  suspend fun clearRunHistory()

  @Query("SELECT * FROM player_progress WHERE id = 1")
  fun observePlayerProgress(): Flow<PlayerProgress?>

  @Query("SELECT * FROM player_progress WHERE id = 1")
  suspend fun getPlayerProgressOnce(): PlayerProgress?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPlayerProgress(progress: PlayerProgress)
}
