package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ForestBiome
import com.example.data.ForestRunDatabase
import com.example.data.ForestRunRepository
import com.example.data.RunnerCharacter
import com.example.game.ForestGameController
import com.example.game.GamePhase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `app name matches Forest Run`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Forest Run", appName)
  }

  @Test
  fun `game controller supports jump double jump and distance progression`() {
    val controller = ForestGameController(
      onEvent = { _, _ -> },
      onGameOver = { _, _, _, _ -> },
    )
    controller.startNewRun(RunnerCharacter.PIP_FOX, ForestBiome.EMERALD_GLADE)
    assertEquals(GamePhase.RUNNING, controller.phase)
    assertTrue(controller.isGrounded)

    controller.triggerJump()
    controller.step(0.016f, 1080f)
    assertTrue(!controller.isGrounded)
    assertEquals(1, controller.jumpsRemaining)

    controller.triggerJump()
    assertEquals(0, controller.jumpsRemaining)

    repeat(30) {
      controller.step(0.016f, 1080f)
    }
    assertTrue(controller.distanceMeters > 0f)
  }

  @Test
  fun `room repository persists run and unlocks character`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, ForestRunDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    val repo = ForestRunRepository(db.forestRunDao())
    repo.ensureInitialized()

    val isNewBest = repo.recordCompletedRun(
      score = 420,
      distanceMeters = 185,
      acornsCollected = 75,
      characterId = RunnerCharacter.PIP_FOX.id,
      biomeReachedId = ForestBiome.EMERALD_GLADE.id,
    )
    assertTrue(isNewBest)

    val progressAfterRun = repo.playerProgress.first()
    assertEquals(420, progressAfterRun.bestScore)
    assertEquals(75, progressAfterRun.acornWallet)

    val unlocked = repo.selectOrUnlockCharacter(RunnerCharacter.LUMA_STAG)
    assertTrue(unlocked)

    val progressAfterUnlock = repo.playerProgress.first()
    assertEquals(RunnerCharacter.LUMA_STAG.id, progressAfterUnlock.selectedCharacterId)
    assertEquals(15, progressAfterUnlock.acornWallet)
    db.close()
  }
}
