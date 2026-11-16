package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class VoltExtendedColors(
  val voidBackground: Color = ObsidianVoid,
  val carbonSurface: Color = DeepCarbon,
  val slateGlass: Color = CockpitSlate,
  val elevatedSlate: Color = CockpitElevated,
  val borderSubtle: Color = HairlineBorder,
  val cyanAccent: Color = ElectricCyan,
  val emeraldWinner: Color = VoltEmerald,
  val violetAccent: Color = PlasmaViolet,
  val amberPower: Color = SolarAmber,
  val orangeCrest: Color = VoltOrange,
  val crimsonAlert: Color = CrimsonAlert,
  val redShadowGlow: Color = LightRedShadowGlow,
  val textSecondary: Color = SlateSilver,
  val textMuted: Color = MutedAsh,
)

val LocalVoltColors = staticCompositionLocalOf { VoltExtendedColors() }

private val VoltSpecDarkColorScheme = darkColorScheme(
  primary = LightRedShadowGlow,
  onPrimary = ObsidianVoid,
  primaryContainer = Color(0xFF3B151A),
  onPrimaryContainer = Color(0xFFFFD6D9),
  secondary = VoltEmerald,
  onSecondary = ObsidianVoid,
  secondaryContainer = Color(0xFF0A3D2E),
  onSecondaryContainer = Color(0xFFA7F3D0),
  tertiary = PlasmaViolet,
  onTertiary = ObsidianVoid,
  tertiaryContainer = Color(0xFF2D2329),
  onTertiaryContainer = Color(0xFFFFE4E6),
  background = ObsidianVoid,
  onBackground = TitaniumWhite,
  surface = DeepCarbon,
  onSurface = TitaniumWhite,
  surfaceVariant = CockpitSlate,
  onSurfaceVariant = SlateSilver,
  surfaceContainerLowest = ObsidianVoid,
  surfaceContainerLow = DeepCarbon,
  surfaceContainer = CockpitSlate,
  surfaceContainerHigh = CockpitElevated,
  outline = HairlineBorder,
  outlineVariant = Color(0xFF3A3E47),
  error = CrimsonAlert,
  onError = ObsidianVoid,
)

private val VoltSpecShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VoltSpecTheme(content: @Composable () -> Unit) {
  val extendedColors = VoltExtendedColors()
  CompositionLocalProvider(LocalVoltColors provides extendedColors) {
    MaterialTheme(
      colorScheme = VoltSpecDarkColorScheme,
      typography = AppTypography,
      shapes = VoltSpecShapes,
      content = content,
    )
  }
}
