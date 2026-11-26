package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ForestRunRepository(private val dao: ForestRunDao) {

  val playerProgress: Flow<PlayerProgress> = dao.observePlayerProgress().map { it ?: PlayerProgress() }

  val topRuns: Flow<List<RunRecord>> = dao.observeTopRuns()

  val recentRuns: Flow<List<RunRecord>> = dao.observeRecentRuns()

  suspend fun ensureInitialized() {
    if (dao.getPlayerProgressOnce() == null) {
      dao.upsertPlayerProgress(PlayerProgress())
    }
  }

  suspend fun recordCompletedRun(
    score: Int,
    distanceMeters: Int,
    acornsCollected: Int,
    characterId: String,
    biomeReachedId: String,
  ): Boolean {
    val current = dao.getPlayerProgressOnce() ?: PlayerProgress()
    val isNewBest = score > current.bestScore
    dao.insertRun(
      RunRecord(
        score = score,
        distanceMeters = distanceMeters,
        acornsCollected = acornsCollected,
        characterId = characterId,
        biomeReachedId = biomeReachedId,
      ),
    )
    dao.upsertPlayerProgress(
      current.copy(
        acornWallet = current.acornWallet + acornsCollected,
        bestScore = maxOf(current.bestScore, score),
        bestDistanceMeters = maxOf(current.bestDistanceMeters, distanceMeters),
        totalRuns = current.totalRuns + 1,
        totalAcornsEver = current.totalAcornsEver + acornsCollected,
      ),
    )
    return isNewBest
  }

  suspend fun selectOrUnlockCharacter(character: RunnerCharacter): Boolean {
    val current = dao.getPlayerProgressOnce() ?: PlayerProgress()
    val unlocked = current.unlockedCharacters().toMutableSet()
    if (character.id in unlocked) {
      dao.upsertPlayerProgress(current.copy(selectedCharacterId = character.id))
      return true
    }
    if (current.acornWallet >= character.cost) {
      unlocked.add(character.id)
      dao.upsertPlayerProgress(
        current.copy(
          acornWallet = current.acornWallet - character.cost,
          unlockedCharacterIds = unlocked.joinToString(","),
          selectedCharacterId = character.id,
        ),
      )
      return true
    }
    return false
  }

  suspend fun selectOrUnlockBiome(biome: ForestBiome): Boolean {
    val current = dao.getPlayerProgressOnce() ?: PlayerProgress()
    val unlocked = current.unlockedBiomes().toMutableSet()
    if (biome.id in unlocked) {
      dao.upsertPlayerProgress(current.copy(selectedStartBiomeId = biome.id))
      return true
    }
    if (current.acornWallet >= biome.unlockCost) {
      unlocked.add(biome.id)
      dao.upsertPlayerProgress(
        current.copy(
          acornWallet = current.acornWallet - biome.unlockCost,
          unlockedBiomeIds = unlocked.joinToString(","),
          selectedStartBiomeId = biome.id,
        ),
      )
      return true
    }
    return false
  }

  suspend fun setSoundEnabled(enabled: Boolean) {
    val current = dao.getPlayerProgressOnce() ?: PlayerProgress()
    dao.upsertPlayerProgress(current.copy(soundEnabled = enabled))
  }

  suspend fun setHapticsEnabled(enabled: Boolean) {
    val current = dao.getPlayerProgressOnce() ?: PlayerProgress()
    dao.upsertPlayerProgress(current.copy(hapticsEnabled = enabled))
  }

  suspend fun clearHistory() {
    dao.clearRunHistory()
  }
}
