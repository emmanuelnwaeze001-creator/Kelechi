package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WoodlandColorScheme = darkColorScheme(
  primary = EmeraldPrimary,
  onPrimary = DeepMoss,
  primaryContainer = ForestTeal,
  onPrimaryContainer = CreamText,
  secondary = GoldenAcorn,
  onSecondary = DeepMoss,
  secondaryContainer = PineElevated,
  onSecondaryContainer = SoftGold,
  tertiary = ShieldCyan,
  onTertiary = DeepMoss,
  background = DeepMoss,
  onBackground = CreamText,
  surface = ForestSurface,
  onSurface = CreamText,
  surfaceVariant = PineElevated,
  onSurfaceVariant = MistSecondary,
  outline = CanopyBorder,
  error = DangerCoral,
  onError = CreamText,
)

private val WoodlandShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun ForestRunTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = WoodlandColorScheme,
    typography = ForestTypography,
    shapes = WoodlandShapes,
    content = content,
  )
}
