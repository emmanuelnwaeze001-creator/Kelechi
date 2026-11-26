package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ForestBiome
import com.example.data.PlayerProgress
import com.example.data.RunRecord
import com.example.data.RunnerCharacter
import com.example.ui.theme.BrightMint
import com.example.ui.theme.CanopyBorder
import com.example.ui.theme.CreamText
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.DeepMoss
import com.example.ui.theme.ForestSurface
import com.example.ui.theme.GoldenAcorn
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PineElevated
import com.example.ui.theme.SoftGold
import java.text.DateFormat
import java.util.Date

@Composable
fun RecordsScreen(
  progress: PlayerProgress,
  topRuns: List<RunRecord>,
  recentRuns: List<RunRecord>,
  onClearHistory: () -> Unit,
  onNavigateBackToPlay: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onNavigateBackToPlay)

  var showTopOnly by remember { mutableStateOf(true) }
  var showClearConfirm by remember { mutableStateOf(false) }

  val displayedRuns = if (showTopOnly) topRuns else recentRuns
  val dateFormatter = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }

  if (showClearConfirm) {
    AlertDialog(
      onDismissRequest = { showClearConfirm = false },
      title = { Text("Clear Run History?") },
      text = { Text("This clears your local run log while keeping your unlocked characters and acorn wallet.") },
      confirmButton = {
        TextButton(
          onClick = {
            onClearHistory()
            showClearConfirm = false
          },
        ) {
          Text("Clear", color = DangerCoral)
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearConfirm = false }) {
          Text("Cancel")
        }
      },
    )
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(DeepMoss, ForestSurface))),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Trail Records",
              style = MaterialTheme.typography.displayMedium,
              color = CreamText,
            )
            Text(
              text = "Saved locally on this device",
              style = MaterialTheme.typography.bodyMedium,
              color = MistSecondary,
            )
          }
          if (displayedRuns.isNotEmpty()) {
            IconButton(
              onClick = { showClearConfirm = true },
              modifier = Modifier.size(48.dp).testTag("clear_history_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "Clear run history",
                tint = MistSecondary,
              )
            }
          }
        }
      }

      // Lifetime Summary Grid
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            LifetimeCard(
              label = "Best Score",
              value = "${progress.bestScore}",
              accent = GoldenAcorn,
              modifier = Modifier.weight(1f),
            )
            LifetimeCard(
              label = "Furthest Trail",
              value = "${progress.bestDistanceMeters} m",
              accent = BrightMint,
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            LifetimeCard(
              label = "Total Runs",
              value = "${progress.totalRuns}",
              accent = CreamText,
              modifier = Modifier.weight(1f),
            )
            LifetimeCard(
              label = "Lifetime Acorns",
              value = "${progress.totalAcornsEver}",
              accent = SoftGold,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Sort Chips
      item {
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FilterChip(
            selected = showTopOnly,
            onClick = { showTopOnly = true },
            label = { Text("Top Scores") },
          )
          FilterChip(
            selected = !showTopOnly,
            onClick = { showTopOnly = false },
            label = { Text("Recent Runs") },
          )
        }
      }

      if (displayedRuns.isEmpty()) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = PineElevated),
            border = BorderStroke(1.dp, CanopyBorder),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(64.dp)
                  .clip(CircleShape)
                  .background(DeepMoss),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.Forest,
                  contentDescription = null,
                  tint = BrightMint,
                  modifier = Modifier.size(32.dp),
                )
              }
              Text(
                text = "No Runs Recorded Yet",
                style = MaterialTheme.typography.titleLarge,
                color = CreamText,
              )
              Text(
                text = "Start a run in the Play tab to log your score, distance, and acorns offline.",
                style = MaterialTheme.typography.bodyMedium,
                color = MistSecondary,
              )
            }
          }
        }
      } else {
        itemsIndexed(displayedRuns, key = { _, item -> item.id }) { index, run ->
          val char = RunnerCharacter.fromId(run.characterId)
          val biome = ForestBiome.fromId(run.biomeReachedId)
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = ForestSurface),
            border = BorderStroke(1.dp, CanopyBorder),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Surface(
                color = if (showTopOnly && index == 0) GoldenAcorn else PineElevated,
                shape = CircleShape,
                modifier = Modifier.size(38.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  if (showTopOnly && index == 0) {
                    Icon(
                      imageVector = Icons.Filled.EmojiEvents,
                      contentDescription = "Top rank",
                      tint = DeepMoss,
                      modifier = Modifier.size(20.dp),
                    )
                  } else {
                    Text(
                      text = "#${index + 1}",
                      style = MaterialTheme.typography.labelLarge,
                      color = CreamText,
                    )
                  }
                }
              }

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${run.score} pts",
                  style = MaterialTheme.typography.titleLarge,
                  color = CreamText,
                )
                Text(
                  text = "${char.displayName} • ${biome.displayName}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = BrightMint,
                )
                Text(
                  text = dateFormatter.format(Date(run.timestampMillis)),
                  style = MaterialTheme.typography.labelSmall,
                  color = MistSecondary,
                )
              }

              Column(horizontalAlignment = Alignment.End) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                    contentDescription = null,
                    tint = MistSecondary,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = "${run.distanceMeters} m",
                    style = MaterialTheme.typography.labelLarge,
                    color = CreamText,
                  )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Spa,
                    contentDescription = null,
                    tint = GoldenAcorn,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = "+${run.acornsCollected}",
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftGold,
                  )
                }
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun LifetimeCard(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = PineElevated),
    border = BorderStroke(1.dp, CanopyBorder),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Text(text = label, style = MaterialTheme.typography.labelSmall, color = MistSecondary)
      Spacer(modifier = Modifier.height(4.dp))
      Text(text = value, style = MaterialTheme.typography.headlineMedium, color = accent)
    }
  }
}
