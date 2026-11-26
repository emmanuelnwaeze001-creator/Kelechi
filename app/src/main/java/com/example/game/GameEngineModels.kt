package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.ForestBiome
import com.example.data.RunnerCharacter

enum class GamePhase {
  RUNNING,
  PAUSED,
  GAME_OVER,
}

enum class ObstacleKind(
  val width: Float,
  val height: Float,
  val isAerial: Boolean,
) {
  MOSSY_STUMP(width = 68f, height = 68f, isAerial = false),
  THORN_BRIAR(width = 88f, height = 56f, isAerial = false),
  DOUBLE_BOULDER(width = 76f, height = 98f, isAerial = false),
  HANGING_VINE(width = 78f, height = 165f, isAerial = true),
  SWOOPING_OWL(width = 84f, height = 56f, isAerial = true),
}

enum class PowerUpKind(val label: String, val durationSec: Float) {
  SHIELD(label = "Canopy Shield", durationSec = 0f),
  MAGNET(label = "Acorn Magnet", durationSec = 7.5f),
  WIND_DASH(label = "Wind Dash", durationSec = 4.2f),
}

data class Obstacle(
  val id: Long,
  val kind: ObstacleKind,
  var x: Float,
  var y: Float,
  var bobPhase: Float = 0f,
)

data class AcornItem(
  val id: Long,
  var x: Float,
  var y: Float,
  var bobPhase: Float = 0f,
  var collected: Boolean = false,
)

data class PowerUpItem(
  val id: Long,
  val kind: PowerUpKind,
  var x: Float,
  var y: Float,
  var bobPhase: Float = 0f,
  var collected: Boolean = false,
)

data class Particle(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var size: Float,
  var life: Float,
  var maxLife: Float,
  val color: Color,
)

data class Firefly(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var phase: Float,
  var radius: Float,
)

data class Afterimage(
  val x: Float,
  val y: Float,
  var alpha: Float,
  val isSliding: Boolean,
)

data class GameHudState(
  val phase: GamePhase = GamePhase.RUNNING,
  val score: Int = 0,
  val distanceMeters: Int = 0,
  val acornsCollected: Int = 0,
  val combo: Int = 1,
  val hasShield: Boolean = false,
  val magnetRemainingSec: Float = 0f,
  val dashRemainingSec: Float = 0f,
  val currentBiome: ForestBiome = ForestBiome.EMERALD_GLADE,
  val character: RunnerCharacter = RunnerCharacter.PIP_FOX,
  val isNewBest: Boolean = false,
  val speedMultiplier: Float = 1.0f,
)

enum class GameAudioEvent {
  JUMP,
  DOUBLE_JUMP,
  SLIDE,
  ACORN_PICKUP,
  POWER_UP,
  SHIELD_BREAK,
  CRASH,
}
