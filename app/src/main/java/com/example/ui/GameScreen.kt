package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.ForestGameController
import com.example.game.GameAudioEvent
import com.example.game.GamePhase
import com.example.game.drawForestWorld
import com.example.ui.theme.BrightMint
import com.example.ui.theme.CanopyBorder
import com.example.ui.theme.CreamText
import com.example.ui.theme.DashViolet
import com.example.ui.theme.DeepMoss
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestSurface
import com.example.ui.theme.GoldenAcorn
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PineElevated
import com.example.ui.theme.ShieldCyan
import com.example.ui.theme.SoftGold
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun GameScreen(
  controller: ForestGameController,
  hapticEvents: SharedFlow<GameAudioEvent>,
  onRestart: () -> Unit,
  onExitToHub: () -> Unit,
) {
  val haptic = LocalHapticFeedback.current

  LaunchedEffect(hapticEvents) {
    hapticEvents.collect { event ->
      when (event) {
        GameAudioEvent.CRASH, GameAudioEvent.SHIELD_BREAK, GameAudioEvent.POWER_UP ->
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        GameAudioEvent.JUMP, GameAudioEvent.DOUBLE_JUMP ->
          haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        else -> Unit
      }
    }
  }

  // Observe frameTick so HUD and Canvas stay synchronized cleanly
  val tick = controller.frameTick
  val hud = controller.hudState

  BackHandler {
    when (hud.phase) {
      GamePhase.RUNNING -> controller.pause()
      GamePhase.PAUSED -> controller.resume()
      GamePhase.GAME_OVER -> onExitToHub()
    }
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(DeepMoss),
  ) {
    val worldWidth = remember(constraints.maxWidth, constraints.maxHeight) {
      val h = constraints.maxHeight.coerceAtLeast(1).toFloat()
      val w = constraints.maxWidth.coerceAtLeast(1).toFloat()
      (ForestGameController.WORLD_HEIGHT * (w / h)).coerceAtLeast(620f)
    }

    // 60fps Game Loop
    LaunchedEffect(hud.phase, worldWidth) {
      if (hud.phase == GamePhase.RUNNING) {
        var lastNanos = withFrameNanos { it }
        while (controller.phase == GamePhase.RUNNING) {
          withFrameNanos { nowNanos ->
            val dt = (nowNanos - lastNanos) / 1_000_000_000f
            lastNanos = nowNanos
            controller.step(dt, worldWidth)
          }
        }
      }
    }

    var dragAccum by remember { mutableFloatStateOf(0f) }

    // Interactive Playfield Canvas
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .pointerInput(hud.phase) {
          if (hud.phase == GamePhase.RUNNING) {
            detectTapGestures(
              onTap = { controller.triggerJump() },
            )
          }
        }
        .pointerInput(hud.phase) {
          if (hud.phase == GamePhase.RUNNING) {
            detectVerticalDragGestures(
              onDragStart = { dragAccum = 0f },
              onVerticalDrag = { _, dragAmount ->
                dragAccum += dragAmount
                if (dragAccum < -34f) {
                  controller.triggerJump()
                  dragAccum = 0f
                } else if (dragAccum > 34f) {
                  controller.triggerSlide()
                  dragAccum = 0f
                }
              },
            )
          }
        }
        .testTag("game_canvas"),
    ) {
      // Read tick inside draw block so Canvas invalidates each frame without recomposing whole tree
      @Suppress("UNUSED_VARIABLE")
      val frame = tick
      drawForestWorld(controller)
    }

    // Top HUD Overlay
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Score & Distance Pill
        Surface(
          color = DeepMoss.copy(alpha = 0.72f),
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, CanopyBorder.copy(alpha = 0.8f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Column {
              Text(
                text = "SCORE",
                style = MaterialTheme.typography.labelSmall,
                color = MistSecondary,
              )
              Text(
                text = "${hud.score}",
                style = MaterialTheme.typography.titleLarge,
                color = CreamText,
                modifier = Modifier.testTag("hud_score"),
              )
            }
            Column {
              Text(
                text = "TRAIL",
                style = MaterialTheme.typography.labelSmall,
                color = MistSecondary,
              )
              Text(
                text = "${hud.distanceMeters} m",
                style = MaterialTheme.typography.titleLarge,
                color = BrightMint,
              )
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Spa,
                contentDescription = "Acorns collected",
                tint = GoldenAcorn,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "${hud.acornsCollected}",
                style = MaterialTheme.typography.titleLarge,
                color = SoftGold,
              )
            }
          }
        }

        // Pause Button
        IconButton(
          onClick = {
            if (hud.phase == GamePhase.RUNNING) controller.pause()
          },
          modifier = Modifier
            .size(48.dp)
            .testTag("pause_button"),
          colors = IconButtonDefaults.iconButtonColors(
            containerColor = DeepMoss.copy(alpha = 0.75f),
            contentColor = CreamText,
          ),
        ) {
          Icon(
            imageVector = Icons.Filled.Pause,
            contentDescription = "Pause run",
          )
        }
      }

      // Biome & Active Power-ups Strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        HudBadge(
          text = hud.currentBiome.displayName,
          containerColor = DeepMoss.copy(alpha = 0.68f),
          contentColor = MistSecondary,
        )
        if (hud.combo > 1) {
          HudBadge(
            text = "x${hud.combo} STREAK",
            containerColor = GoldenAcorn.copy(alpha = 0.92f),
            contentColor = DeepMoss,
          )
        }
        if (hud.hasShield) {
          HudIconBadge(
            icon = Icons.Filled.Shield,
            text = "Shield",
            tint = ShieldCyan,
          )
        }
        if (hud.magnetRemainingSec > 0f) {
          HudIconBadge(
            icon = Icons.Filled.Spa,
            text = "${hud.magnetRemainingSec.toInt() + 1}s",
            tint = GoldenAcorn,
          )
        }
        if (hud.dashRemainingSec > 0f) {
          HudIconBadge(
            icon = Icons.Filled.Bolt,
            text = "${hud.dashRemainingSec.toInt() + 1}s",
            tint = DashViolet,
          )
        }
      }
    }

    // Bottom Ergonomic Action Buttons (Slide & Jump)
    if (hud.phase == GamePhase.RUNNING) {
      Row(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          onClick = { controller.triggerSlide() },
          modifier = Modifier
            .height(56.dp)
            .testTag("slide_button"),
          shape = RoundedCornerShape(18.dp),
          color = DeepMoss.copy(alpha = 0.65f),
          border = BorderStroke(1.dp, CanopyBorder),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.ArrowDownward,
              contentDescription = "Slide",
              tint = MistSecondary,
            )
            Text(
              text = "SLIDE",
              style = MaterialTheme.typography.labelLarge,
              color = CreamText,
            )
          }
        }

        Surface(
          onClick = { controller.triggerJump() },
          modifier = Modifier
            .height(56.dp)
            .testTag("jump_button"),
          shape = RoundedCornerShape(18.dp),
          color = EmeraldPrimary.copy(alpha = 0.88f),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.ArrowUpward,
              contentDescription = "Jump",
              tint = DeepMoss,
            )
            Text(
              text = "JUMP",
              style = MaterialTheme.typography.labelLarge,
              color = DeepMoss,
            )
          }
        }
      }
    }

    // Pause Overlay
    AnimatedVisibility(
      visible = hud.phase == GamePhase.PAUSED,
      enter = fadeIn() + scaleIn(initialScale = 0.94f),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.Center),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(DeepMoss.copy(alpha = 0.72f))
          .padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Card(
          modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth(),
          shape = MaterialTheme.shapes.extraLarge,
          colors = CardDefaults.cardColors(containerColor = ForestSurface),
          border = BorderStroke(1.dp, CanopyBorder),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Run Paused",
              style = MaterialTheme.typography.headlineMedium,
              color = CreamText,
            )
            Text(
              text = "${hud.distanceMeters} m • ${hud.score} pts",
              style = MaterialTheme.typography.bodyMedium,
              color = MistSecondary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
              onClick = { controller.resume() },
              modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("resume_button"),
              colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldPrimary,
                contentColor = DeepMoss,
              ),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text("Resume Run", style = MaterialTheme.typography.labelLarge)
            }
            FilledTonalButton(
              onClick = onRestart,
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            ) {
              Icon(Icons.Filled.Refresh, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text("Restart", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
              onClick = onExitToHub,
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            ) {
              Icon(Icons.Filled.Home, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text("Back to Camp", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    }

    // Game Over Overlay
    AnimatedVisibility(
      visible = hud.phase == GamePhase.GAME_OVER,
      enter = fadeIn() + scaleIn(initialScale = 0.92f),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.Center),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(DeepMoss.copy(alpha = 0.78f))
          .padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Card(
          modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
          shape = MaterialTheme.shapes.extraLarge,
          colors = CardDefaults.cardColors(containerColor = ForestSurface),
          border = BorderStroke(1.5.dp, if (hud.isNewBest) GoldenAcorn else CanopyBorder),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            if (hud.isNewBest) {
              Surface(
                color = GoldenAcorn,
                shape = RoundedCornerShape(50),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = DeepMoss,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "NEW HIGH SCORE!",
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepMoss,
                  )
                }
              }
            }

            Text(
              text = "Trail Complete",
              style = MaterialTheme.typography.displayMedium,
              color = CreamText,
            )

            Text(
              text = "Reached ${hud.currentBiome.displayName} with ${hud.character.displayName}",
              style = MaterialTheme.typography.bodyMedium,
              color = MistSecondary,
            )

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(PineElevated)
                .padding(16.dp),
              horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
              SummaryMetric(label = "SCORE", value = "${hud.score}", color = CreamText)
              SummaryMetric(label = "DISTANCE", value = "${hud.distanceMeters} m", color = BrightMint)
              SummaryMetric(label = "ACORNS", value = "+${hud.acornsCollected}", color = GoldenAcorn)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
              onClick = onRestart,
              modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("play_again_button"),
              colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldPrimary,
                contentColor = DeepMoss,
              ),
            ) {
              Icon(Icons.Filled.Refresh, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text(
                text = "RUN AGAIN",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
              )
            }

            OutlinedButton(
              onClick = onExitToHub,
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("return_hub_button"),
            ) {
              Icon(Icons.Filled.Home, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text("Back to Camp", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HudBadge(
  text: String,
  containerColor: Color,
  contentColor: Color,
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(50),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = contentColor,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
    )
  }
}

@Composable
private fun HudIconBadge(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  text: String,
  tint: Color,
) {
  Surface(
    color = DeepMoss.copy(alpha = 0.78f),
    shape = RoundedCornerShape(50),
    border = BorderStroke(1.dp, tint.copy(alpha = 0.7f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = CreamText,
      )
    }
  }
}

@Composable
private fun SummaryMetric(
  label: String,
  value: String,
  color: Color,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = MistSecondary)
    Spacer(modifier = Modifier.height(2.dp))
    Text(text = value, style = MaterialTheme.typography.titleLarge, color = color)
  }
}
