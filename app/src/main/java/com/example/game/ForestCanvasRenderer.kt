package com.example.game

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import com.example.data.ForestBiome
import com.example.data.RunnerCharacter
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawForestWorld(controller: ForestGameController) {
  val scaleFactor = size.height / ForestGameController.WORLD_HEIGHT
  val worldWidth = (size.width / scaleFactor).coerceAtLeast(600f)

  val shakeOffsetX = if (controller.screenShakeTimer > 0f) {
    sin(controller.screenShakeTimer * 85f) * 10f
  } else 0f
  val shakeOffsetY = if (controller.screenShakeTimer > 0f) {
    cos(controller.screenShakeTimer * 75f) * 8f
  } else 0f

  val prev = controller.previousBiome
  val curr = controller.currentBiome
  val t = controller.biomeBlend

  val skyTop = lerp(prev.skyTop, curr.skyTop, t)
  val skyBottom = lerp(prev.skyBottom, curr.skyBottom, t)
  val farHill = lerp(prev.farHill, curr.farHill, t)
  val midTrees = lerp(prev.midTrees, curr.midTrees, t)
  val nearTrees = lerp(prev.nearTrees, curr.nearTrees, t)
  val groundTop = lerp(prev.groundTop, curr.groundTop, t)
  val groundDirt = lerp(prev.groundDirt, curr.groundDirt, t)
  val fireflyColor = lerp(prev.fireflyColor, curr.fireflyColor, t)

  withTransform({
    scale(scaleX = scaleFactor, scaleY = scaleFactor, pivot = Offset.Zero)
    translate(left = shakeOffsetX, top = shakeOffsetY)
  }) {
    // 1. Sky backdrop
    drawRect(
      brush = Brush.verticalGradient(listOf(skyTop, skyBottom)),
      topLeft = Offset(-20f, -20f),
      size = Size(worldWidth + 40f, ForestGameController.WORLD_HEIGHT + 40f),
    )

    // 2. Soft moon / sun orb + sunbeams
    val orbCenter = Offset(worldWidth * 0.76f, 170f)
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(fireflyColor.copy(alpha = 0.38f), Color.Transparent),
        center = orbCenter,
        radius = 180f,
      ),
      radius = 180f,
      center = orbCenter,
    )
    drawCircle(
      color = fireflyColor.copy(alpha = 0.75f),
      radius = 42f,
      center = orbCenter,
    )

    // Diagonal canopy light shafts
    for (i in 0..2) {
      val shaftX = ((worldWidth * (0.2f + i * 0.35f) - controller.scrollDistancePx * 0.05f) % (worldWidth + 300f))
      val normalizedX = if (shaftX < -200f) shaftX + worldWidth + 300f else shaftX
      val beamPath = Path().apply {
        moveTo(normalizedX, 0f)
        lineTo(normalizedX + 95f, 0f)
        lineTo(normalizedX - 70f, ForestGameController.GROUND_Y)
        lineTo(normalizedX - 185f, ForestGameController.GROUND_Y)
        close()
      }
      drawPath(beamPath, color = fireflyColor.copy(alpha = 0.045f))
    }

    // 3. Far rolling hills (parallax 0.14)
    drawParallaxHills(
      worldWidth = worldWidth,
      groundY = ForestGameController.GROUND_Y,
      scrollPx = controller.scrollDistancePx * 0.14f,
      amplitude = 85f,
      baseHeight = 250f,
      color = farHill,
    )

    // 4. Midground pine silhouettes (parallax 0.32)
    drawParallaxTrees(
      worldWidth = worldWidth,
      groundY = ForestGameController.GROUND_Y,
      scrollPx = controller.scrollDistancePx * 0.32f,
      spacing = 115f,
      treeHeight = 230f,
      color = midTrees,
    )

    // 5. Near canopy trunks & foliage (parallax 0.56)
    drawParallaxTrees(
      worldWidth = worldWidth,
      groundY = ForestGameController.GROUND_Y,
      scrollPx = controller.scrollDistancePx * 0.56f,
      spacing = 175f,
      treeHeight = 290f,
      color = nearTrees,
    )

    // 6. Fireflies
    for (f in controller.fireflies) {
      val pulse = (0.45f + 0.55f * sin(f.phase)).coerceIn(0.15f, 1f)
      drawCircle(
        color = fireflyColor.copy(alpha = pulse * 0.28f),
        radius = f.radius * 3.2f,
        center = Offset(f.x, f.y),
      )
      drawCircle(
        color = fireflyColor.copy(alpha = pulse),
        radius = f.radius,
        center = Offset(f.x, f.y),
      )
    }

    // 7. Ground & mossy trail
    drawRect(
      color = groundDirt,
      topLeft = Offset(-20f, ForestGameController.GROUND_Y),
      size = Size(worldWidth + 40f, ForestGameController.WORLD_HEIGHT - ForestGameController.GROUND_Y + 40f),
    )
    drawRect(
      color = groundTop,
      topLeft = Offset(-20f, ForestGameController.GROUND_Y),
      size = Size(worldWidth + 40f, 18f),
    )
    // Grass tufts scrolling at 1.0x
    val tuftSpacing = 70f
    val tuftOffset = controller.scrollDistancePx % tuftSpacing
    var tx = -tuftOffset
    while (tx < worldWidth + tuftSpacing) {
      drawRoundRect(
        color = groundTop,
        topLeft = Offset(tx, ForestGameController.GROUND_Y - 7f),
        size = Size(22f, 10f),
        cornerRadius = CornerRadius(5f, 5f),
      )
      tx += tuftSpacing
    }

    // 8. Acorns
    for (acorn in controller.acorns) {
      val by = acorn.y + sin(acorn.bobPhase) * 6f
      drawAcorn(Offset(acorn.x, by))
    }

    // 9. Power-Ups
    for (item in controller.powerUps) {
      val by = item.y + sin(item.bobPhase) * 8f
      drawPowerUpOrb(Offset(item.x, by), item.kind, item.bobPhase)
    }

    // 10. Obstacles
    for (obs in controller.obstacles) {
      drawObstacle(obs, groundTop)
    }

    // 11. Wind Dash afterimages
    for (img in controller.afterimages) {
      drawRunnerSprite(
        character = controller.character,
        x = img.x,
        y = img.y,
        isGrounded = controller.isGrounded,
        isSliding = img.isSliding,
        runCycle = controller.runCycle,
        squashX = 1f,
        squashY = 1f,
        alpha = img.alpha * 0.55f,
        hasShield = false,
        isDashing = true,
      )
    }

    // 12. Player Runner
    val blinkAlpha = if (controller.invulnerableTimer > 0f && ((controller.invulnerableTimer * 16f).toInt() % 2 == 0)) {
      0.45f
    } else 1f
    drawRunnerSprite(
      character = controller.character,
      x = ForestGameController.RUNNER_X,
      y = controller.runnerY,
      isGrounded = controller.isGrounded,
      isSliding = controller.isSliding,
      runCycle = controller.runCycle,
      squashX = controller.squashScaleX,
      squashY = controller.squashScaleY,
      alpha = blinkAlpha,
      hasShield = controller.hasShield,
      isDashing = controller.dashTimer > 0f,
    )

    // 13. Particles
    for (p in controller.particles) {
      val a = (p.life / p.maxLife).coerceIn(0f, 1f)
      drawCircle(
        color = p.color.copy(alpha = a),
        radius = p.size * a,
        center = Offset(p.x, p.y),
      )
    }
  }
}

private fun DrawScope.drawParallaxHills(
  worldWidth: Float,
  groundY: Float,
  scrollPx: Float,
  amplitude: Float,
  baseHeight: Float,
  color: Color,
) {
  val step = 48f
  val path = Path().apply {
    moveTo(-20f, groundY)
    var x = -20f
    while (x <= worldWidth + 60f) {
      val wx = x + scrollPx
      val h = baseHeight + sin(wx * 0.0045f) * amplitude + cos(wx * 0.009f) * (amplitude * 0.45f)
      lineTo(x, groundY - h)
      x += step
    }
    lineTo(worldWidth + 60f, groundY)
    close()
  }
  drawPath(path, color = color)
}

private fun DrawScope.drawParallaxTrees(
  worldWidth: Float,
  groundY: Float,
  scrollPx: Float,
  spacing: Float,
  treeHeight: Float,
  color: Color,
) {
  val offset = scrollPx % spacing
  var index = ((scrollPx - offset) / spacing).toInt()
  var x = -offset - spacing
  while (x < worldWidth + spacing * 2) {
    val variation = 0.78f + (abs(sin(index * 1.73f)) * 0.42f)
    val h = treeHeight * variation
    val w = spacing * 0.78f
    // Pine layers
    for (tier in 0..2) {
      val tierBottom = groundY - h * (0.18f + tier * 0.24f)
      val tierTop = groundY - h * (0.55f + tier * 0.22f)
      val tierHalfW = w * (0.55f - tier * 0.12f)
      val pinePath = Path().apply {
        moveTo(x, tierTop)
        lineTo(x + tierHalfW, tierBottom)
        lineTo(x - tierHalfW, tierBottom)
        close()
      }
      drawPath(pinePath, color = color)
    }
    // Trunk
    drawRect(
      color = color,
      topLeft = Offset(x - 10f, groundY - h * 0.24f),
      size = Size(20f, h * 0.24f),
    )
    x += spacing
    index++
  }
}

private fun DrawScope.drawAcorn(center: Offset) {
  // Soft glow
  drawCircle(
    color = Color(0xFFFFB703).copy(alpha = 0.24f),
    radius = 22f,
    center = center,
  )
  // Acorn nut
  drawOval(
    color = Color(0xFFFFB703),
    topLeft = Offset(center.x - 11f, center.y - 6f),
    size = Size(22f, 24f),
  )
  // Highlight
  drawOval(
    color = Color(0xFFFFE18C),
    topLeft = Offset(center.x - 6f, center.y - 2f),
    size = Size(7f, 10f),
  )
  // Acorn cap
  drawRoundRect(
    color = Color(0xFF7F4F24),
    topLeft = Offset(center.x - 13f, center.y - 14f),
    size = Size(26f, 11f),
    cornerRadius = CornerRadius(6f, 6f),
  )
  drawRect(
    color = Color(0xFF582F0E),
    topLeft = Offset(center.x - 2.5f, center.y - 20f),
    size = Size(5f, 7f),
  )
}

private fun DrawScope.drawPowerUpOrb(center: Offset, kind: PowerUpKind, phase: Float) {
  val color = when (kind) {
    PowerUpKind.SHIELD -> Color(0xFF4CC9F0)
    PowerUpKind.MAGNET -> Color(0xFFFFB703)
    PowerUpKind.WIND_DASH -> Color(0xFFC77DFF)
  }
  val pulse = 1f + sin(phase * 2f) * 0.1f
  drawCircle(
    color = color.copy(alpha = 0.25f),
    radius = 30f * pulse,
    center = center,
  )
  drawCircle(
    color = color,
    radius = 20f * pulse,
    center = center,
  )
  drawCircle(
    color = Color.White.copy(alpha = 0.85f),
    radius = 20f * pulse,
    center = center,
    style = Stroke(width = 3f),
  )
  // Inner emblem
  when (kind) {
    PowerUpKind.SHIELD -> {
      drawCircle(color = Color(0xFF0A1C14), radius = 8f, center = center, style = Stroke(width = 3.5f))
    }
    PowerUpKind.MAGNET -> {
      drawArc(
        color = Color(0xFF0A1C14),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(center.x - 8f, center.y - 7f),
        size = Size(16f, 16f),
        style = Stroke(width = 4f),
      )
    }
    PowerUpKind.WIND_DASH -> {
      val bolt = Path().apply {
        moveTo(center.x + 2f, center.y - 10f)
        lineTo(center.x - 6f, center.y + 1f)
        lineTo(center.x + 1f, center.y + 1f)
        lineTo(center.x - 3f, center.y + 10f)
        lineTo(center.x + 7f, center.y - 1f)
        lineTo(center.x, center.y - 1f)
        close()
      }
      drawPath(bolt, color = Color(0xFF0A1C14))
    }
  }
}

private fun DrawScope.drawObstacle(obs: Obstacle, mossColor: Color) {
  val w = obs.kind.width
  val h = obs.kind.height
  when (obs.kind) {
    ObstacleKind.MOSSY_STUMP -> {
      drawRoundRect(
        color = Color(0xFF5C3A21),
        topLeft = Offset(obs.x + 4f, obs.y + 8f),
        size = Size(w - 8f, h - 8f),
        cornerRadius = CornerRadius(10f, 10f),
      )
      drawOval(
        color = Color(0xFFA47148),
        topLeft = Offset(obs.x + 4f, obs.y),
        size = Size(w - 8f, 18f),
      )
      // Moss cap
      drawRoundRect(
        color = mossColor,
        topLeft = Offset(obs.x, obs.y + 10f),
        size = Size(w * 0.65f, 14f),
        cornerRadius = CornerRadius(7f, 7f),
      )
    }
    ObstacleKind.THORN_BRIAR -> {
      val spikes = 3
      val spikeW = w / spikes
      for (i in 0 until spikes) {
        val sx = obs.x + i * spikeW
        val path = Path().apply {
          moveTo(sx, obs.y + h)
          lineTo(sx + spikeW / 2f, obs.y)
          lineTo(sx + spikeW, obs.y + h)
          close()
        }
        drawPath(path, color = Color(0xFF3A1D28))
        drawPath(path, color = Color(0xFFFF595E).copy(alpha = 0.7f), style = Stroke(width = 3f))
      }
    }
    ObstacleKind.DOUBLE_BOULDER -> {
      drawCircle(
        color = Color(0xFF495057),
        radius = w * 0.48f,
        center = Offset(obs.x + w * 0.5f, obs.y + h - w * 0.45f),
      )
      drawCircle(
        color = Color(0xFF6C757D),
        radius = w * 0.36f,
        center = Offset(obs.x + w * 0.44f, obs.y + w * 0.38f),
      )
      drawRoundRect(
        color = mossColor,
        topLeft = Offset(obs.x + 12f, obs.y + 4f),
        size = Size(w * 0.55f, 12f),
        cornerRadius = CornerRadius(6f, 6f),
      )
    }
    ObstacleKind.HANGING_VINE -> {
      // Trunk vine from top of screen down to obs.y + h
      drawRect(
        color = Color(0xFF2B4C3B),
        topLeft = Offset(obs.x + w * 0.38f, 0f),
        size = Size(w * 0.24f, obs.y + h - 22f),
      )
      drawRoundRect(
        color = Color(0xFFE63946),
        topLeft = Offset(obs.x + 6f, obs.y + h - 46f),
        size = Size(w - 12f, 46f),
        cornerRadius = CornerRadius(18f, 18f),
      )
      drawCircle(
        color = Color(0xFFFFB703),
        radius = 8f,
        center = Offset(obs.x + w * 0.5f, obs.y + h - 23f),
      )
    }
    ObstacleKind.SWOOPING_OWL -> {
      val oy = obs.y + sin(obs.bobPhase) * 10f
      val flap = sin(obs.bobPhase * 2.2f) * 18f
      // Wings
      val wingPath = Path().apply {
        moveTo(obs.x + 12f, oy + h * 0.45f)
        lineTo(obs.x + w * 0.5f, oy + h * 0.25f - flap)
        lineTo(obs.x + w - 8f, oy + h * 0.45f)
        lineTo(obs.x + w * 0.5f, oy + h * 0.65f)
        close()
      }
      drawPath(wingPath, color = Color(0xFF4A355B))
      drawOval(
        color = Color(0xFF6D4C7D),
        topLeft = Offset(obs.x + 14f, oy + 12f),
        size = Size(w - 28f, h - 18f),
      )
      // Glowing eyes
      drawCircle(color = Color(0xFFFFD166), radius = 5f, center = Offset(obs.x + 26f, oy + 26f))
      drawCircle(color = Color(0xFFFFD166), radius = 5f, center = Offset(obs.x + 39f, oy + 26f))
    }
  }
}

fun DrawScope.drawRunnerSprite(
  character: RunnerCharacter,
  x: Float,
  y: Float,
  isGrounded: Boolean,
  isSliding: Boolean,
  runCycle: Float,
  squashX: Float,
  squashY: Float,
  alpha: Float,
  hasShield: Boolean,
  isDashing: Boolean,
) {
  val width = if (isSliding && isGrounded) ForestGameController.SLIDE_WIDTH else ForestGameController.RUNNER_WIDTH
  val height = if (isSliding && isGrounded) ForestGameController.SLIDE_HEIGHT else ForestGameController.RUNNER_HEIGHT
  val pivot = Offset(x + width / 2f, y + height)

  withTransform({
    scale(scaleX = squashX, scaleY = squashY, pivot = pivot)
  }) {
    val bodyColor = if (isDashing) Color(0xFFC77DFF).copy(alpha = alpha) else character.bodyColor.copy(alpha = alpha)
    val accentColor = character.accentColor.copy(alpha = alpha)
    val legSwing = if (isGrounded && !isSliding) sin(runCycle) * 11f else 5f

    // Tail / Cape
    val tailPath = Path().apply {
      moveTo(x + 14f, y + height * 0.52f)
      lineTo(x - 18f, y + height * 0.36f + sin(runCycle) * 4f)
      lineTo(x - 4f, y + height * 0.64f)
      close()
    }
    drawPath(tailPath, color = bodyColor)
    drawCircle(color = accentColor, radius = 7f, center = Offset(x - 14f, y + height * 0.4f + sin(runCycle) * 4f))

    // Legs
    if (!isSliding) {
      drawRoundRect(
        color = bodyColor,
        topLeft = Offset(x + 16f + legSwing, y + height - 24f),
        size = Size(12f, 24f),
        cornerRadius = CornerRadius(6f, 6f),
      )
      drawRoundRect(
        color = bodyColor,
        topLeft = Offset(x + width - 28f - legSwing, y + height - 24f),
        size = Size(12f, 24f),
        cornerRadius = CornerRadius(6f, 6f),
      )
    }

    // Torso
    drawRoundRect(
      color = bodyColor,
      topLeft = Offset(x + 8f, y + (if (isSliding) 4f else 22f)),
      size = Size(width - 16f, height - (if (isSliding) 8f else 36f)),
      cornerRadius = CornerRadius(18f, 18f),
    )

    // Chest / belly accent
    drawOval(
      color = accentColor,
      topLeft = Offset(x + width * 0.42f, y + (if (isSliding) 10f else 32f)),
      size = Size(width * 0.38f, height * 0.32f),
    )

    // Head
    val headTop = if (isSliding) y + 2f else y + 2f
    val headLeft = if (isSliding) x + width - 44f else x + width * 0.25f
    drawCircle(
      color = bodyColor,
      radius = 20f,
      center = Offset(headLeft + 18f, headTop + 20f),
    )

    // Ears or Antlers per character
    when (character) {
      RunnerCharacter.LUMA_STAG -> {
        drawLine(
          color = accentColor,
          start = Offset(headLeft + 14f, headTop + 4f),
          end = Offset(headLeft + 4f, headTop - 16f),
          strokeWidth = 4.5f,
        )
        drawLine(
          color = accentColor,
          start = Offset(headLeft + 24f, headTop + 4f),
          end = Offset(headLeft + 34f, headTop - 16f),
          strokeWidth = 4.5f,
        )
      }
      RunnerCharacter.SYLPH_SPIRIT -> {
        drawCircle(
          color = accentColor.copy(alpha = 0.5f * alpha),
          radius = 28f,
          center = Offset(headLeft + 18f, headTop + 18f),
        )
      }
      else -> {
        // Pointed forest ears
        val leftEar = Path().apply {
          moveTo(headLeft + 6f, headTop + 10f)
          lineTo(headLeft + 10f, headTop - 8f)
          lineTo(headLeft + 18f, headTop + 6f)
          close()
        }
        val rightEar = Path().apply {
          moveTo(headLeft + 20f, headTop + 6f)
          lineTo(headLeft + 28f, headTop - 8f)
          lineTo(headLeft + 32f, headTop + 10f)
          close()
        }
        drawPath(leftEar, color = bodyColor)
        drawPath(rightEar, color = bodyColor)
      }
    }

    // Expressive Eye
    drawCircle(
      color = Color(0xFF0A1C14).copy(alpha = alpha),
      radius = 4f,
      center = Offset(headLeft + 27f, headTop + 18f),
    )
    drawCircle(
      color = Color.White.copy(alpha = alpha),
      radius = 1.6f,
      center = Offset(headLeft + 28.2f, headTop + 16.8f),
    )
  }

  // Canopy Shield bubble
  if (hasShield) {
    val center = Offset(x + width / 2f, y + height / 2f)
    val shieldR = maxOf(width, height) * 0.72f
    drawCircle(
      color = Color(0xFF4CC9F0).copy(alpha = 0.16f),
      radius = shieldR,
      center = center,
    )
    drawCircle(
      color = Color(0xFF4CC9F0).copy(alpha = 0.85f),
      radius = shieldR,
      center = center,
      style = Stroke(width = 3.5f),
    )
  }
}

@Composable
fun CharacterPreviewCanvas(
  character: RunnerCharacter,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val scale = minOf(size.width / 110f, size.height / 110f)
    withTransform({
      scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    }) {
      drawRunnerSprite(
        character = character,
        x = 24f,
        y = 18f,
        isGrounded = true,
        isSliding = false,
        runCycle = 0.6f,
        squashX = 1f,
        squashY = 1f,
        alpha = 1f,
        hasShield = character.startsWithShield,
        isDashing = false,
      )
    }
  }
}
