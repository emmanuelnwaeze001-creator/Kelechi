package com.example.data

import androidx.compose.ui.graphics.Color
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class RunnerCharacter(
  val id: String,
  val displayName: String,
  val subtitle: String,
  val cost: Int,
  val perkLabel: String,
  val bodyColor: Color,
  val accentColor: Color,
  val scoreMultiplier: Float = 1.0f,
  val startsWithShield: Boolean = false,
  val magnetDurationBonusSec: Float = 0f,
  val jumpBoostFactor: Float = 1.0f,
) {
  PIP_FOX(
    id = "pip_fox",
    displayName = "Pip the Fox",
    subtitle = "Agile Meadow Sprinter",
    cost = 0,
    perkLabel = "Balanced agility & crisp leap",
    bodyColor = Color(0xFFF77F00),
    accentColor = Color(0xFFFFF3E0),
  ),
  LUMA_STAG(
    id = "luma_stag",
    displayName = "Luma the Stag",
    subtitle = "Grove Antler Mystic",
    cost = 60,
    perkLabel = "+3s Acorn Magnet duration",
    bodyColor = Color(0xFF8D6E63),
    accentColor = Color(0xFF95D5B2),
    magnetDurationBonusSec = 3.0f,
    jumpBoostFactor = 1.04f,
  ),
  BRAMBLE_BADGER(
    id = "bramble_badger",
    displayName = "Bramble the Badger",
    subtitle = "Armored Hollow Guardian",
    cost = 140,
    perkLabel = "Starts every run with a Shield",
    bodyColor = Color(0xFF4A5759),
    accentColor = Color(0xFFEDE0D4),
    startsWithShield = true,
  ),
  SYLPH_SPIRIT(
    id = "sylph_spirit",
    displayName = "Sylph the Spirit",
    subtitle = "Luminous Canopy Wisp",
    cost = 240,
    perkLabel = "+20% Score Multiplier",
    bodyColor = Color(0xFF40916C),
    accentColor = Color(0xFF72EFDD),
    scoreMultiplier = 1.2f,
    jumpBoostFactor = 1.06f,
  );

  companion object {
    fun fromId(id: String): RunnerCharacter = entries.firstOrNull { it.id == id } ?: PIP_FOX
  }
}

enum class ForestBiome(
  val id: String,
  val displayName: String,
  val unlockCost: Int,
  val distanceThresholdMeters: Int,
  val skyTop: Color,
  val skyBottom: Color,
  val farHill: Color,
  val midTrees: Color,
  val nearTrees: Color,
  val groundTop: Color,
  val groundDirt: Color,
  val fireflyColor: Color,
) {
  EMERALD_GLADE(
    id = "emerald_glade",
    displayName = "Emerald Glade",
    unlockCost = 0,
    distanceThresholdMeters = 0,
    skyTop = Color(0xFF0E2B20),
    skyBottom = Color(0xFF2D6A4F),
    farHill = Color(0xFF1B4332),
    midTrees = Color(0xFF143627),
    nearTrees = Color(0xFF0D261C),
    groundTop = Color(0xFF40916C),
    groundDirt = Color(0xFF1E1712),
    fireflyColor = Color(0xFFFFE18C),
  ),
  WHISPERING_PINES(
    id = "whispering_pines",
    displayName = "Whispering Pines",
    unlockCost = 50,
    distanceThresholdMeters = 350,
    skyTop = Color(0xFF0B2538),
    skyBottom = Color(0xFF1F5469),
    farHill = Color(0xFF163D4E),
    midTrees = Color(0xFF102E3C),
    nearTrees = Color(0xFF0A202B),
    groundTop = Color(0xFF2A9D8F),
    groundDirt = Color(0xFF171E24),
    fireflyColor = Color(0xFF72EFDD),
  ),
  AMBER_AUTUMN(
    id = "amber_autumn",
    displayName = "Amber Autumn",
    unlockCost = 100,
    distanceThresholdMeters = 700,
    skyTop = Color(0xFF331814),
    skyBottom = Color(0xFF8C3B2B),
    farHill = Color(0xFF5A251C),
    midTrees = Color(0xFF421A14),
    nearTrees = Color(0xFF2D110D),
    groundTop = Color(0xFFE07A5F),
    groundDirt = Color(0xFF241410),
    fireflyColor = Color(0xFFFFB703),
  ),
  STARLIGHT_HOLLOW(
    id = "starlight_hollow",
    displayName = "Starlight Hollow",
    unlockCost = 160,
    distanceThresholdMeters = 1100,
    skyTop = Color(0xFF0A0E29),
    skyBottom = Color(0xFF241B4B),
    farHill = Color(0xFF19143A),
    midTrees = Color(0xFF120F2E),
    nearTrees = Color(0xFF0B091E),
    groundTop = Color(0xFF5E60CE),
    groundDirt = Color(0xFF121024),
    fireflyColor = Color(0xFFC77DFF),
  );

  companion object {
    fun fromId(id: String): ForestBiome = entries.firstOrNull { it.id == id } ?: EMERALD_GLADE

    fun biomeForDistance(startBiome: ForestBiome, distanceMeters: Int): ForestBiome {
      val startIndex = entries.indexOf(startBiome).coerceAtLeast(0)
      val progressionSteps = (distanceMeters / 350).coerceAtLeast(0)
      val targetIndex = (startIndex + progressionSteps) % entries.size
      return entries[targetIndex]
    }
  }
}

@Entity(tableName = "run_records")
data class RunRecord(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val score: Int,
  val distanceMeters: Int,
  val acornsCollected: Int,
  val characterId: String,
  val biomeReachedId: String,
  val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "player_progress")
data class PlayerProgress(
  @PrimaryKey val id: Int = 1,
  val acornWallet: Int = 0,
  val bestScore: Int = 0,
  val bestDistanceMeters: Int = 0,
  val totalRuns: Int = 0,
  val totalAcornsEver: Int = 0,
  val selectedCharacterId: String = RunnerCharacter.PIP_FOX.id,
  val selectedStartBiomeId: String = ForestBiome.EMERALD_GLADE.id,
  val unlockedCharacterIds: String = RunnerCharacter.PIP_FOX.id,
  val unlockedBiomeIds: String = ForestBiome.EMERALD_GLADE.id,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
) {
  fun unlockedCharacters(): Set<String> =
    unlockedCharacterIds.split(",").filter { it.isNotBlank() }.toSet()

  fun unlockedBiomes(): Set<String> =
    unlockedBiomeIds.split(",").filter { it.isNotBlank() }.toSet()
}
