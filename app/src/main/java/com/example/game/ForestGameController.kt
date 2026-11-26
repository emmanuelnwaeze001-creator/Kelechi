package com.example.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.data.ForestBiome
import com.example.data.RunnerCharacter
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class ForestGameController(
  private val onEvent: (GameAudioEvent, Int) -> Unit,
  private val onGameOver: (score: Int, distanceMeters: Int, acornsCollected: Int, biomeReached: ForestBiome) -> Unit,
) {
  companion object {
    const val WORLD_HEIGHT = 1000f
    const val GROUND_Y = 765f
    const val RUNNER_X = 165f
    const val RUNNER_WIDTH = 66f
    const val RUNNER_HEIGHT = 86f
    const val SLIDE_WIDTH = 82f
    const val SLIDE_HEIGHT = 44f
    const val GRAVITY = 2750f
    const val BASE_JUMP_VELOCITY = -960f
    const val DOUBLE_JUMP_VELOCITY = -880f
    const val BASE_SPEED = 420f
    const val MAX_SPEED = 860f
  }

  var frameTick by mutableLongStateOf(0L)
    private set

  var hudState = GameHudState()
    private set

  var phase: GamePhase = GamePhase.RUNNING
    private set

  var character: RunnerCharacter = RunnerCharacter.PIP_FOX
    private set
  var startBiome: ForestBiome = ForestBiome.EMERALD_GLADE
    private set
  var currentBiome: ForestBiome = ForestBiome.EMERALD_GLADE
    private set
  var previousBiome: ForestBiome = ForestBiome.EMERALD_GLADE
    private set
  var biomeBlend: Float = 1f
    private set

  // Runner physics
  var runnerY: Float = GROUND_Y - RUNNER_HEIGHT
    private set
  var runnerVy: Float = 0f
    private set
  var jumpsRemaining: Int = 2
    private set
  var isGrounded: Boolean = true
    private set
  var isSliding: Boolean = false
    private set
  var slideTimer: Float = 0f
    private set
  var coyoteTimer: Float = 0f
    private set
  var jumpBufferTimer: Float = 0f
    private set
  var runCycle: Float = 0f
    private set
  var squashScaleX: Float = 1f
    private set
  var squashScaleY: Float = 1f
    private set
  var invulnerableTimer: Float = 0f
    private set
  var screenShakeTimer: Float = 0f
    private set

  // World & progression
  var scrollDistancePx: Float = 0f
    private set
  var speed: Float = BASE_SPEED
    private set
  var distanceMeters: Float = 0f
    private set
  var scoreAccum: Float = 0f
    private set
  var acornsCollected: Int = 0
    private set
  var combo: Int = 1
    private set
  var comboDecayTimer: Float = 0f
    private set

  // Power-ups
  var hasShield: Boolean = false
    private set
  var magnetTimer: Float = 0f
    private set
  var dashTimer: Float = 0f
    private set

  // Entities
  val obstacles = mutableListOf<Obstacle>()
  val acorns = mutableListOf<AcornItem>()
  val powerUps = mutableListOf<PowerUpItem>()
  val particles = mutableListOf<Particle>()
  val fireflies = mutableListOf<Firefly>()
  val afterimages = mutableListOf<Afterimage>()

  private var nextEntityId = 1L
  private var nextObstacleDist = 520f
  private var nextAcornDist = 260f
  private var nextPowerUpDist = 1800f
  private var afterimageCooldown = 0f
  private val rng = Random(System.currentTimeMillis())

  fun startNewRun(character: RunnerCharacter, startBiome: ForestBiome) {
    this.character = character
    this.startBiome = startBiome
    this.currentBiome = startBiome
    this.previousBiome = startBiome
    this.biomeBlend = 1f

    phase = GamePhase.RUNNING
    runnerY = GROUND_Y - RUNNER_HEIGHT
    runnerVy = 0f
    jumpsRemaining = 2
    isGrounded = true
    isSliding = false
    slideTimer = 0f
    coyoteTimer = 0f
    jumpBufferTimer = 0f
    runCycle = 0f
    squashScaleX = 1f
    squashScaleY = 1f
    invulnerableTimer = 0f
    screenShakeTimer = 0f

    scrollDistancePx = 0f
    speed = BASE_SPEED
    distanceMeters = 0f
    scoreAccum = 0f
    acornsCollected = 0
    combo = 1
    comboDecayTimer = 0f

    hasShield = character.startsWithShield
    magnetTimer = 0f
    dashTimer = 0f

    obstacles.clear()
    acorns.clear()
    powerUps.clear()
    particles.clear()
    afterimages.clear()
    fireflies.clear()

    repeat(24) {
      fireflies.add(
        Firefly(
          x = rng.nextFloat() * 1400f,
          y = 120f + rng.nextFloat() * (GROUND_Y - 170f),
          vx = -20f - rng.nextFloat() * 35f,
          vy = -12f + rng.nextFloat() * 24f,
          phase = rng.nextFloat() * (2f * PI.toFloat()),
          radius = 2.5f + rng.nextFloat() * 3.5f,
        ),
      )
    }

    nextObstacleDist = 480f
    nextAcornDist = 220f
    nextPowerUpDist = 1750f

    syncHud(isNewBest = false)
    frameTick++
  }

  fun pause() {
    if (phase == GamePhase.RUNNING) {
      phase = GamePhase.PAUSED
      syncHud(hudState.isNewBest)
      frameTick++
    }
  }

  fun resume() {
    if (phase == GamePhase.PAUSED) {
      phase = GamePhase.RUNNING
      syncHud(hudState.isNewBest)
      frameTick++
    }
  }

  fun markNewBest() {
    hudState = hudState.copy(isNewBest = true)
  }

  fun triggerJump() {
    if (phase != GamePhase.RUNNING) return
    jumpBufferTimer = 0.12f
    tryConsumeJump()
  }

  fun triggerSlide() {
    if (phase != GamePhase.RUNNING) return
    if (!isGrounded) {
      // Fast-fall from mid-air
      runnerVy = maxOf(runnerVy, 920f)
      isSliding = true
      slideTimer = 0.45f
      onEvent(GameAudioEvent.SLIDE, combo)
      return
    }
    if (!isSliding) {
      isSliding = true
      slideTimer = 0.58f
      squashScaleX = 1.24f
      squashScaleY = 0.72f
      spawnDust(RUNNER_X + 20f, GROUND_Y, 5, currentBiome.groundTop)
      onEvent(GameAudioEvent.SLIDE, combo)
    } else {
      slideTimer = maxOf(slideTimer, 0.35f)
    }
  }

  private fun tryConsumeJump() {
    if (jumpBufferTimer <= 0f) return
    val canFirstJump = isGrounded || coyoteTimer > 0f
    if (canFirstJump) {
      isGrounded = false
      coyoteTimer = 0f
      isSliding = false
      slideTimer = 0f
      runnerVy = BASE_JUMP_VELOCITY * character.jumpBoostFactor
      jumpsRemaining = 1
      jumpBufferTimer = 0f
      squashScaleX = 0.82f
      squashScaleY = 1.22f
      spawnDust(RUNNER_X + 25f, GROUND_Y, 7, currentBiome.groundTop)
      onEvent(GameAudioEvent.JUMP, combo)
    } else if (jumpsRemaining > 0) {
      isSliding = false
      slideTimer = 0f
      runnerVy = DOUBLE_JUMP_VELOCITY * character.jumpBoostFactor
      jumpsRemaining = 0
      jumpBufferTimer = 0f
      squashScaleX = 0.84f
      squashScaleY = 1.18f
      spawnDust(RUNNER_X + 25f, runnerY + RUNNER_HEIGHT, 9, Color(0xFF95D5B2))
      onEvent(GameAudioEvent.DOUBLE_JUMP, combo)
    }
  }

  fun step(rawDtSeconds: Float, worldWidth: Float) {
    if (phase != GamePhase.RUNNING) return
    val dt = rawDtSeconds.coerceIn(0.001f, 0.045f)

    // Speed & dash scaling
    val targetSpeed = (BASE_SPEED + distanceMeters * 0.28f).coerceAtMost(MAX_SPEED)
    val dashBonus = if (dashTimer > 0f) 1.55f else 1.0f
    speed = targetSpeed * dashBonus

    val moveDx = speed * dt
    scrollDistancePx += moveDx
    val metersDelta = moveDx / 28f
    distanceMeters += metersDelta
    scoreAccum += metersDelta * 2.2f * character.scoreMultiplier

    // Smooth biome transition
    val targetBiome = ForestBiome.biomeForDistance(startBiome, distanceMeters.toInt())
    if (targetBiome != currentBiome) {
      previousBiome = currentBiome
      currentBiome = targetBiome
      biomeBlend = 0f
    }
    if (biomeBlend < 1f) {
      biomeBlend = (biomeBlend + dt * 0.65f).coerceAtMost(1f)
    }

    // Timers
    if (coyoteTimer > 0f) coyoteTimer -= dt
    if (jumpBufferTimer > 0f) {
      jumpBufferTimer -= dt
      tryConsumeJump()
    }
    if (invulnerableTimer > 0f) invulnerableTimer -= dt
    if (screenShakeTimer > 0f) screenShakeTimer -= dt
    if (magnetTimer > 0f) magnetTimer = (magnetTimer - dt).coerceAtLeast(0f)
    if (dashTimer > 0f) {
      dashTimer = (dashTimer - dt).coerceAtLeast(0f)
      afterimageCooldown -= dt
      if (afterimageCooldown <= 0f) {
        afterimageCooldown = 0.045f
        afterimages.add(Afterimage(RUNNER_X, runnerY, 0.55f, isSliding))
      }
    }
    if (combo > 1) {
      comboDecayTimer -= dt
      if (comboDecayTimer <= 0f) {
        combo = 1
      }
    }

    // Squash & stretch recovery
    squashScaleX += (1f - squashScaleX) * (dt * 12f).coerceAtMost(1f)
    squashScaleY += (1f - squashScaleY) * (dt * 12f).coerceAtMost(1f)

    // Slide & vertical physics
    if (isSliding) {
      slideTimer -= dt
      if (slideTimer <= 0f) {
        isSliding = false
      }
    }

    val currentHeight = if (isSliding && isGrounded) SLIDE_HEIGHT else RUNNER_HEIGHT
    if (!isGrounded) {
      runnerVy += GRAVITY * dt
      runnerY += runnerVy * dt
      val groundTop = GROUND_Y - currentHeight
      if (runnerY >= groundTop) {
        runnerY = groundTop
        runnerVy = 0f
        isGrounded = true
        jumpsRemaining = 2
        squashScaleX = 1.18f
        squashScaleY = 0.84f
        spawnDust(RUNNER_X + 26f, GROUND_Y, 5, currentBiome.groundTop)
        tryConsumeJump()
      }
    } else {
      runnerY = GROUND_Y - currentHeight
      coyoteTimer = 0.09f
      runCycle += dt * (speed / 38f)
    }

    // Spawning
    nextObstacleDist -= moveDx
    if (nextObstacleDist <= 0f) {
      spawnObstaclePattern(worldWidth)
      val minGap = (360f + speed * 0.32f)
      val maxGap = minGap + 230f
      nextObstacleDist = minGap + rng.nextFloat() * (maxGap - minGap)
    }

    nextAcornDist -= moveDx
    if (nextAcornDist <= 0f) {
      spawnAcornArc(worldWidth)
      nextAcornDist = 340f + rng.nextFloat() * 300f
    }

    nextPowerUpDist -= moveDx
    if (nextPowerUpDist <= 0f) {
      spawnPowerUp(worldWidth)
      nextPowerUpDist = 2200f + rng.nextFloat() * 1400f
    }

    // Update obstacles & check collisions
    val runnerHitX = RUNNER_X + 10f
    val runnerHitW = (if (isSliding && isGrounded) SLIDE_WIDTH else RUNNER_WIDTH) - 20f
    val runnerHitY = runnerY + 8f
    val runnerHitH = currentHeight - 14f

    val obsIter = obstacles.iterator()
    while (obsIter.hasNext()) {
      val obs = obsIter.next()
      val extraSpeed = if (obs.kind == ObstacleKind.SWOOPING_OWL) 1.18f else 1.0f
      obs.x -= moveDx * extraSpeed
      obs.bobPhase += dt * 5f

      val drawnY = if (obs.kind == ObstacleKind.SWOOPING_OWL) {
        obs.y + sin(obs.bobPhase) * 10f
      } else {
        obs.y
      }

      if (obs.x + obs.kind.width < -120f) {
        obsIter.remove()
        continue
      }

      if (invulnerableTimer <= 0f && dashTimer <= 0f) {
        val obsInsetX = 12f
        val obsInsetY = 10f
        val hit = rectsOverlap(
          runnerHitX,
          runnerHitY,
          runnerHitW,
          runnerHitH,
          obs.x + obsInsetX,
          drawnY + obsInsetY,
          obs.kind.width - obsInsetX * 2,
          obs.kind.height - obsInsetY * 2,
        )
        if (hit) {
          if (hasShield) {
            hasShield = false
            invulnerableTimer = 1.25f
            screenShakeTimer = 0.22f
            spawnDust(RUNNER_X + 35f, runnerY + 35f, 14, Color(0xFF4CC9F0))
            obsIter.remove()
            onEvent(GameAudioEvent.SHIELD_BREAK, combo)
          } else {
            screenShakeTimer = 0.35f
            spawnDust(RUNNER_X + 35f, runnerY + 35f, 20, Color(0xFFFF595E))
            phase = GamePhase.GAME_OVER
            onEvent(GameAudioEvent.CRASH, combo)
            val finalScore = scoreAccum.toInt()
            val finalDist = distanceMeters.toInt()
            syncHud(hudState.isNewBest)
            onGameOver(finalScore, finalDist, acornsCollected, currentBiome)
            frameTick++
            return
          }
        }
      } else if (dashTimer > 0f) {
        // Wind Dash smashes obstacles for bonus score!
        val smash = rectsOverlap(
          runnerHitX - 10f,
          runnerHitY - 10f,
          runnerHitW + 20f,
          runnerHitH + 20f,
          obs.x,
          drawnY,
          obs.kind.width,
          obs.kind.height,
        )
        if (smash) {
          scoreAccum += 25f * character.scoreMultiplier
          spawnDust(obs.x + obs.kind.width / 2f, drawnY + obs.kind.height / 2f, 12, Color(0xFFC77DFF))
          obsIter.remove()
        }
      }
    }

    // Update acorns & magnet pull
    val runnerCenterX = RUNNER_X + RUNNER_WIDTH / 2f
    val runnerCenterY = runnerY + currentHeight / 2f
    val acornIter = acorns.iterator()
    while (acornIter.hasNext()) {
      val acorn = acornIter.next()
      acorn.x -= moveDx
      acorn.bobPhase += dt * 4.2f

      if (magnetTimer > 0f) {
        val dx = runnerCenterX - acorn.x
        val dy = runnerCenterY - acorn.y
        val dist = hypot(dx, dy)
        if (dist < 380f && dist > 1f) {
          val pull = 780f * dt
          acorn.x += (dx / dist) * pull
          acorn.y += (dy / dist) * pull
        }
      }

      if (acorn.x < -80f) {
        acornIter.remove()
        continue
      }

      val distToPlayer = hypot(acorn.x - runnerCenterX, acorn.y - runnerCenterY)
      if (distToPlayer < 52f) {
        acornsCollected += 1
        combo = (combo + 1).coerceAtMost(4)
        comboDecayTimer = 2.6f
        scoreAccum += (12 * combo) * character.scoreMultiplier
        spawnDust(acorn.x, acorn.y, 7, Color(0xFFFFB703))
        onEvent(GameAudioEvent.ACORN_PICKUP, combo)
        acornIter.remove()
      }
    }

    // Update power-ups
    val powerIter = powerUps.iterator()
    while (powerIter.hasNext()) {
      val item = powerIter.next()
      item.x -= moveDx
      item.bobPhase += dt * 3.5f
      if (item.x < -90f) {
        powerIter.remove()
        continue
      }
      val distToPlayer = hypot(item.x - runnerCenterX, item.y - runnerCenterY)
      if (distToPlayer < 56f) {
        when (item.kind) {
          PowerUpKind.SHIELD -> hasShield = true
          PowerUpKind.MAGNET -> magnetTimer = item.kind.durationSec + character.magnetDurationBonusSec
          PowerUpKind.WIND_DASH -> {
            dashTimer = item.kind.durationSec
            invulnerableTimer = maxOf(invulnerableTimer, 0.5f)
          }
        }
        val color = when (item.kind) {
          PowerUpKind.SHIELD -> Color(0xFF4CC9F0)
          PowerUpKind.MAGNET -> Color(0xFFFFB703)
          PowerUpKind.WIND_DASH -> Color(0xFFC77DFF)
        }
        spawnDust(item.x, item.y, 12, color)
        onEvent(GameAudioEvent.POWER_UP, combo)
        powerIter.remove()
      }
    }

    // Update particles
    val partIter = particles.iterator()
    while (partIter.hasNext()) {
      val p = partIter.next()
      p.x += p.vx * dt
      p.y += p.vy * dt
      p.vy += 450f * dt
      p.life -= dt
      if (p.life <= 0f) partIter.remove()
    }

    // Update afterimages
    val afterIter = afterimages.iterator()
    while (afterIter.hasNext()) {
      val img = afterIter.next()
      img.alpha -= dt * 2.4f
      if (img.alpha <= 0f) afterIter.remove()
    }

    // Update fireflies
    for (f in fireflies) {
      f.x += (f.vx - moveDx * 0.18f) * dt
      f.y += f.vy * dt
      f.phase += dt * 3f
      if (f.x < -30f) {
        f.x = worldWidth + 40f + rng.nextFloat() * 120f
        f.y = 120f + rng.nextFloat() * (GROUND_Y - 170f)
      }
    }

    syncHud(hudState.isNewBest)
    frameTick++
  }

  private fun spawnObstaclePattern(worldWidth: Float) {
    val spawnX = worldWidth + 90f
    val allowAerial = distanceMeters > 60f
    val roll = rng.nextFloat()
    val kind = when {
      !allowAerial && roll < 0.55f -> ObstacleKind.MOSSY_STUMP
      !allowAerial -> ObstacleKind.THORN_BRIAR
      roll < 0.26f -> ObstacleKind.MOSSY_STUMP
      roll < 0.48f -> ObstacleKind.THORN_BRIAR
      roll < 0.66f -> ObstacleKind.DOUBLE_BOULDER
      roll < 0.84f -> ObstacleKind.HANGING_VINE
      else -> ObstacleKind.SWOOPING_OWL
    }

    val y = when (kind) {
      ObstacleKind.HANGING_VINE -> GROUND_Y - 56f - kind.height // Leaves 56f slide clearance below!
      ObstacleKind.SWOOPING_OWL -> GROUND_Y - 58f - kind.height // Slide under or jump over!
      else -> GROUND_Y - kind.height
    }

    obstacles.add(Obstacle(id = nextEntityId++, kind = kind, x = spawnX, y = y))
  }

  private fun spawnAcornArc(worldWidth: Float) {
    val startX = worldWidth + 110f
    val arcType = rng.nextInt(3)
    val count = 4 + rng.nextInt(3)
    for (i in 0 until count) {
      val x = startX + i * 52f
      val y = when (arcType) {
        0 -> GROUND_Y - 42f // Ground trail
        1 -> {
          val t = i.toFloat() / (count - 1).coerceAtLeast(1)
          GROUND_Y - 46f - sin(t * PI.toFloat()) * 140f // Jump arc
        }
        else -> GROUND_Y - 155f // High canopy arc
      }
      acorns.add(AcornItem(id = nextEntityId++, x = x, y = y, bobPhase = i * 0.6f))
    }
  }

  private fun spawnPowerUp(worldWidth: Float) {
    val kinds = PowerUpKind.entries
    val kind = kinds[rng.nextInt(kinds.size)]
    val x = worldWidth + 120f
    val y = GROUND_Y - 135f - rng.nextFloat() * 75f
    powerUps.add(PowerUpItem(id = nextEntityId++, kind = kind, x = x, y = y))
  }

  private fun spawnDust(x: Float, y: Float, count: Int, color: Color) {
    repeat(count) {
      particles.add(
        Particle(
          x = x,
          y = y,
          vx = -140f + rng.nextFloat() * 280f,
          vy = -220f + rng.nextFloat() * 140f,
          size = 4f + rng.nextFloat() * 6f,
          life = 0.35f + rng.nextFloat() * 0.25f,
          maxLife = 0.6f,
          color = color,
        ),
      )
    }
  }

  private fun rectsOverlap(
    ax: Float,
    ay: Float,
    aw: Float,
    ah: Float,
    bx: Float,
    by: Float,
    bw: Float,
    bh: Float,
  ): Boolean {
    return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by
  }

  private fun syncHud(isNewBest: Boolean) {
    hudState = GameHudState(
      phase = phase,
      score = scoreAccum.toInt(),
      distanceMeters = distanceMeters.toInt(),
      acornsCollected = acornsCollected,
      combo = combo,
      hasShield = hasShield,
      magnetRemainingSec = magnetTimer,
      dashRemainingSec = dashTimer,
      currentBiome = currentBiome,
      character = character,
      isNewBest = isNewBest,
      speedMultiplier = speed / BASE_SPEED,
    )
  }
}
