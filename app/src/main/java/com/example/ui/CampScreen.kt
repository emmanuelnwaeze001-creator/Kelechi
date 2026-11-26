package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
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
fun CampScreen(
  progress: PlayerProgress,
  onSelectOrUnlockCharacter: (RunnerCharacter) -> Unit,
  onSelectOrUnlockBiome: (ForestBiome) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onToggleHaptics: (Boolean) -> Unit,
  onNavigateBackToPlay: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onNavigateBackToPlay)

  val unlockedChars = progress.unlockedCharacters()
  val unlockedBiomes = progress.unlockedBiomes()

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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Woodland Camp",
              style = MaterialTheme.typography.displayMedium,
              color = CreamText,
            )
            Text(
              text = "Unlock runners & trails with earned acorns",
              style = MaterialTheme.typography.bodyMedium,
              color = MistSecondary,
            )
          }
          Surface(
            color = PineElevated,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, GoldenAcorn.copy(alpha = 0.5f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Spa,
                contentDescription = "Acorn wallet",
                tint = GoldenAcorn,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "${progress.acornWallet}",
                style = MaterialTheme.typography.labelLarge,
                color = SoftGold,
              )
            }
          }
        }
      }

      item {
        Text(
          text = "RUNNERS",
          style = MaterialTheme.typography.labelLarge,
          color = BrightMint,
          modifier = Modifier.padding(top = 6.dp),
        )
      }

      items(RunnerCharacter.entries) { character ->
        val isUnlocked = character.id in unlockedChars
        val isSelected = character.id == progress.selectedCharacterId
        val canAfford = progress.acornWallet >= character.cost

        Card(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("character_card_${character.id}"),
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(
            containerColor = if (isSelected) PineElevated else ForestSurface,
          ),
          border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) EmeraldPrimary else CanopyBorder,
          ),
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
                character = character,
                modifier = Modifier.size(54.dp),
              )
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = character.displayName,
                style = MaterialTheme.typography.titleLarge,
                color = CreamText,
              )
              Text(
                text = character.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MistSecondary,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = character.perkLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = BrightMint,
              )
            }

            if (isSelected) {
              Surface(
                color = EmeraldPrimary.copy(alpha = 0.2f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, EmeraldPrimary),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Equipped",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "Active",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldPrimary,
                  )
                }
              }
            } else if (isUnlocked) {
              OutlinedButton(
                onClick = { onSelectOrUnlockCharacter(character) },
                modifier = Modifier.height(48.dp),
              ) {
                Text("Equip", style = MaterialTheme.typography.labelLarge)
              }
            } else {
              Button(
                onClick = { onSelectOrUnlockCharacter(character) },
                enabled = canAfford,
                modifier = Modifier.height(48.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = GoldenAcorn,
                  contentColor = DeepMoss,
                ),
              ) {
                Icon(
                  imageVector = Icons.Filled.Lock,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text("${character.cost}", style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }
      }

      item {
        Text(
          text = "STARTING TRAILS",
          style = MaterialTheme.typography.labelLarge,
          color = BrightMint,
          modifier = Modifier.padding(top = 8.dp),
        )
      }

      items(ForestBiome.entries) { biome ->
        val isUnlocked = biome.id in unlockedBiomes
        val isSelected = biome.id == progress.selectedStartBiomeId
        val canAfford = progress.acornWallet >= biome.unlockCost

        Card(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("biome_card_${biome.id}"),
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(
            containerColor = if (isSelected) PineElevated else ForestSurface,
          ),
          border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) EmeraldPrimary else CanopyBorder,
          ),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(biome.skyTop, biome.groundTop)))
                .border(1.5.dp, biome.fireflyColor, CircleShape),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = biome.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = CreamText,
              )
              Text(
                text = if (biome.unlockCost == 0) "Starter trail" else "Also reached dynamically in-run",
                style = MaterialTheme.typography.bodyMedium,
                color = MistSecondary,
              )
            }
            if (isSelected) {
              Text(
                text = "Selected",
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldPrimary,
                modifier = Modifier.padding(horizontal = 8.dp),
              )
            } else if (isUnlocked) {
              OutlinedButton(
                onClick = { onSelectOrUnlockBiome(biome) },
                modifier = Modifier.height(48.dp),
              ) {
                Text("Select")
              }
            } else {
              Button(
                onClick = { onSelectOrUnlockBiome(biome) },
                enabled = canAfford,
                modifier = Modifier.height(48.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = GoldenAcorn,
                  contentColor = DeepMoss,
                ),
              ) {
                Icon(Icons.Filled.Spa, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("${biome.unlockCost}")
              }
            }
          }
        }
      }

      item {
        Text(
          text = "PREFERENCES",
          style = MaterialTheme.typography.labelLarge,
          color = BrightMint,
          modifier = Modifier.padding(top = 8.dp),
        )
      }

      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = ForestSurface),
          border = BorderStroke(1.dp, CanopyBorder),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = BrightMint)
                Column {
                  Text("Woodland Sound FX", style = MaterialTheme.typography.titleMedium, color = CreamText)
                  Text("Offline synthesized chimes & steps", style = MaterialTheme.typography.bodyMedium, color = MistSecondary)
                }
              }
              Switch(
                checked = progress.soundEnabled,
                onCheckedChange = onToggleSound,
                modifier = Modifier.testTag("sound_switch"),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(Icons.Filled.Vibration, contentDescription = null, tint = BrightMint)
                Column {
                  Text("Haptic Feedback", style = MaterialTheme.typography.titleMedium, color = CreamText)
                  Text("Tactile pulse on jumps & collisions", style = MaterialTheme.typography.bodyMedium, color = MistSecondary)
                }
              }
              Switch(
                checked = progress.hapticsEnabled,
                onCheckedChange = onToggleHaptics,
                modifier = Modifier.testTag("haptics_switch"),
              )
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }
}
