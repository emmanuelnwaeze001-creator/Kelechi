package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ForestBiome
import com.example.data.PlayerProgress
import com.example.data.RunnerCharacter
import com.example.game.CharacterPreviewCanvas
import com.example.ui.theme.BrightMint
import com.example.ui.theme.CanopyBorder
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepMoss
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestSurface
import com.example.ui.theme.GoldenAcorn
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PineElevated
import com.example.ui.theme.SoftGold

@Composable
fun PlayHubScreen(
  progress: PlayerProgress,
  onStartRun: () -> Unit,
  onOpenCamp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedCharacter = RunnerCharacter.fromId(progress.selectedCharacterId)
  val selectedBiome = ForestBiome.fromId(progress.selectedStartBiomeId)

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(listOf(DeepMoss, ForestSurface)),
      ),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Top Status Bar: Title + Acorn Wallet + Offline Pill
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = PineElevated,
          shape = RoundedCornerShape(50),
          border = BorderStroke(1.dp, CanopyBorder),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.OfflinePin,
              contentDescription = "Offline playable",
              tint = BrightMint,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "100% Offline",
              style = MaterialTheme.typography.labelSmall,
              color = BrightMint,
            )
          }
        }

        Surface(
          color = PineElevated,
          shape = RoundedCornerShape(50),
          border = BorderStroke(1.dp, GoldenAcorn.copy(alpha = 0.5f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Spa,
              contentDescription = "Golden Acorns",
              tint = GoldenAcorn,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "${progress.acornWallet} Acorns",
              style = MaterialTheme.typography.labelLarge,
              color = SoftGold,
            )
          }
        }
      }

      // Hero Key-Art Banner
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(1.dp, CanopyBorder),
        colors = CardDefaults.cardColors(containerColor = ForestSurface),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(225.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_forest_hero),
            contentDescription = "Forest Run woodland trail artwork",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    DeepMoss.copy(alpha = 0.18f),
                    DeepMoss.copy(alpha = 0.88f),
                  ),
                ),
              ),
          )
          Column(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(20.dp),
          ) {
            Text(
              text = "FOREST RUN",
              style = MaterialTheme.typography.displayLarge,
              color = CreamText,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Dash across enchanted trails, leap mossy stumps, and gather golden acorns.",
              style = MaterialTheme.typography.bodyMedium,
              color = MistSecondary,
            )
          }
        }
      }

      // Personal Best & Distance Chips
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        StatHighlightCard(
          icon = Icons.Filled.EmojiEvents,
          label = "Best Score",
          value = if (progress.bestScore > 0) "${progress.bestScore}" else "—",
          tint = GoldenAcorn,
          modifier = Modifier.weight(1f),
        )
        StatHighlightCard(
          icon = Icons.AutoMirrored.Filled.DirectionsRun,
          label = "Longest Trail",
          value = if (progress.bestDistanceMeters > 0) "${progress.bestDistanceMeters} m" else "—",
          tint = BrightMint,
          modifier = Modifier.weight(1f),
        )
      }

      // Equipped Runner & Starting Biome Card (tappable -> Camp)
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clip(MaterialTheme.shapes.large)
          .clickable(onClick = onOpenCamp)
          .testTag("open_camp_card"),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, CanopyBorder),
        colors = CardDefaults.cardColors(containerColor = PineElevated),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(DeepMoss)
              .border(1.dp, CanopyBorder, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
          ) {
            CharacterPreviewCanvas(
              character = selectedCharacter,
              modifier = Modifier.size(54.dp),
            )
          }

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = selectedCharacter.displayName,
              style = MaterialTheme.typography.titleLarge,
              color = CreamText,
            )
            Text(
              text = selectedCharacter.perkLabel,
              style = MaterialTheme.typography.bodyMedium,
              color = BrightMint,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Forest,
                contentDescription = null,
                tint = MistSecondary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "Start Trail: ${selectedBiome.displayName}",
                style = MaterialTheme.typography.labelSmall,
                color = MistSecondary,
              )
            }
          }

          Icon(
            imageVector = Icons.Filled.Tune,
            contentDescription = "Customize runner and trail",
            tint = MistSecondary,
          )
        }
      }

      // Primary Start Run CTA
      Button(
        onClick = onStartRun,
        modifier = Modifier
          .fillMaxWidth()
          .height(62.dp)
          .testTag("start_run_button"),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = EmeraldPrimary,
          contentColor = DeepMoss,
        ),
      ) {
        Icon(
          imageVector = Icons.Filled.PlayArrow,
          contentDescription = null,
          modifier = Modifier.size(28.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "START RUN",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
        )
      }

      // Controls Legend
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = ForestSurface),
        border = BorderStroke(1.dp, CanopyBorder.copy(alpha = 0.6f)),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          ControlHintChip(
            icon = Icons.Filled.ArrowUpward,
            title = "Tap / Swipe Up",
            subtitle = "Jump & Double Jump",
          )
          ControlHintChip(
            icon = Icons.Filled.ArrowDownward,
            title = "Swipe Down",
            subtitle = "Slide / Fast Drop",
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
    }
  }
}

@Composable
private fun StatHighlightCard(
  icon: ImageVector,
  label: String,
  value: String,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = PineElevated),
    border = BorderStroke(1.dp, CanopyBorder),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint)
      }
      Column {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MistSecondary,
        )
        Text(
          text = value,
          style = MaterialTheme.typography.titleLarge,
          color = CreamText,
        )
      }
    }
  }
}

@Composable
private fun ControlHintChip(
  icon: ImageVector,
  title: String,
  subtitle: String,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier = Modifier
        .size(32.dp)
        .clip(CircleShape)
        .background(PineElevated),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = BrightMint,
        modifier = Modifier.size(18.dp),
      )
    }
    Column {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = CreamText,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = MistSecondary,
      )
    }
  }
}
