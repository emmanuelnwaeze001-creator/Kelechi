package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsManager
import com.example.data.ForestBiome
import com.example.data.ForestRunDatabase
import com.example.data.ForestRunRepository
import com.example.data.PlayerProgress
import com.example.data.RunRecord
import com.example.data.RunnerCharacter
import com.example.game.ForestGameController
import com.example.game.GameAudioEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HubTab(val label: String) {
  PLAY("Play"),
  CAMP("Camp"),
  RECORDS("Records"),
}

class ForestRunViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: ForestRunRepository
  val soundManager = SoundEffectsManager()

  val playerProgress: StateFlow<PlayerProgress>
  val topRuns: StateFlow<List<RunRecord>>
  val recentRuns: StateFlow<List<RunRecord>>

  private val _currentTab = MutableStateFlow(HubTab.PLAY)
  val currentTab: StateFlow<HubTab> = _currentTab.asStateFlow()

  private val _isPlaying = MutableStateFlow(false)
  val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

  private val _hapticEvents = MutableSharedFlow<GameAudioEvent>(extraBufferCapacity = 8)
  val hapticEvents = _hapticEvents.asSharedFlow()

  val gameController: ForestGameController

  init {
    val dao = ForestRunDatabase.getInstance(application).forestRunDao()
    repository = ForestRunRepository(dao)

    playerProgress = repository.playerProgress.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = PlayerProgress(),
    )

    topRuns = repository.topRuns.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

    recentRuns = repository.recentRuns.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

    gameController = ForestGameController(
      onEvent = { event, combo ->
        when (event) {
          GameAudioEvent.JUMP -> soundManager.playJump()
          GameAudioEvent.DOUBLE_JUMP -> soundManager.playDoubleJump()
          GameAudioEvent.SLIDE -> soundManager.playSlide()
          GameAudioEvent.ACORN_PICKUP -> soundManager.playAcorn(combo)
          GameAudioEvent.POWER_UP -> soundManager.playPowerUp()
          GameAudioEvent.SHIELD_BREAK -> soundManager.playShieldBreak()
          GameAudioEvent.CRASH -> soundManager.playCrash()
        }
        if (playerProgress.value.hapticsEnabled) {
          _hapticEvents.tryEmit(event)
        }
      },
      onGameOver = { score, distanceMeters, acornsCollected, biomeReached ->
        val charId = playerProgress.value.selectedCharacterId
        viewModelScope.launch {
          val isNewBest = repository.recordCompletedRun(
            score = score,
            distanceMeters = distanceMeters,
            acornsCollected = acornsCollected,
            characterId = charId,
            biomeReachedId = biomeReached.id,
          )
          if (isNewBest) {
            gameController.markNewBest()
          }
        }
      },
    )

    viewModelScope.launch {
      repository.ensureInitialized()
      playerProgress.collect { progress ->
        soundManager.enabled = progress.soundEnabled
      }
    }
  }

  fun selectTab(tab: HubTab) {
    _currentTab.value = tab
  }

  fun startRun() {
    val progress = playerProgress.value
    val character = RunnerCharacter.fromId(progress.selectedCharacterId)
    val startBiome = ForestBiome.fromId(progress.selectedStartBiomeId)
    soundManager.enabled = progress.soundEnabled
    gameController.startNewRun(character = character, startBiome = startBiome)
    _isPlaying.value = true
  }

  fun restartRun() {
    startRun()
  }

  fun exitToHub() {
    _isPlaying.value = false
  }

  fun selectOrUnlockCharacter(character: RunnerCharacter) {
    viewModelScope.launch {
      repository.selectOrUnlockCharacter(character)
    }
  }

  fun selectOrUnlockBiome(biome: ForestBiome) {
    viewModelScope.launch {
      repository.selectOrUnlockBiome(biome)
    }
  }

  fun setSoundEnabled(enabled: Boolean) {
    soundManager.enabled = enabled
    viewModelScope.launch {
      repository.setSoundEnabled(enabled)
    }
  }

  fun setHapticsEnabled(enabled: Boolean) {
    viewModelScope.launch {
      repository.setHapticsEnabled(enabled)
    }
  }

  fun clearHistory() {
    viewModelScope.launch {
      repository.clearHistory()
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundManager.release()
  }
}
