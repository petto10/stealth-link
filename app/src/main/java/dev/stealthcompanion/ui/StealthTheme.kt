package dev.stealthcompanion.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

internal val SignalGreen = Color(0xffbbf47c)
internal val SignalCyan = Color(0xff6edff6)
internal val SignalText = Color(0xffedf5f2)
internal val SignalMuted = Color(0xffb5c8c0)
internal val SignalBase = Color(0xff111d1d)

private val LightColors = lightColorScheme(
    primary = Color(0xff325c0b),
    onPrimary = Color.White,
    primaryContainer = Color(0xffd5f3bb),
    onPrimaryContainer = Color(0xff172d08),
    secondary = Color(0xff00647a),
    onSecondary = Color.White,
    secondaryContainer = Color(0xffd0f0f9),
    onSecondaryContainer = Color(0xff073641),
    tertiary = Color(0xff515b37),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xffe6edcf),
    onTertiaryContainer = Color(0xff222b12),
    background = Color(0xfff2f6f3),
    onBackground = Color(0xff17241f),
    surface = Color(0xfffcfefb),
    onSurface = Color(0xff17241f),
    surfaceVariant = Color(0xffe1ebe4),
    onSurfaceVariant = Color(0xff465953),
    surfaceTint = Color(0xff325c0b),
    outline = Color(0xff667973),
    outlineVariant = Color(0xffcbd9d0),
    inverseSurface = Color(0xff24322d),
    inverseOnSurface = Color(0xffeef6ef),
    inversePrimary = SignalGreen,
    surfaceBright = Color(0xfffcfefb),
    surfaceDim = Color(0xffdce7df),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xfff7faf6),
    surfaceContainer = Color(0xffedf3ed),
    surfaceContainerHigh = Color(0xffe7eee8),
    surfaceContainerHighest = Color(0xffdce7df),
)

private val DarkColors = darkColorScheme(
    primary = SignalGreen,
    onPrimary = Color(0xff152509),
    primaryContainer = Color(0xff29432a),
    onPrimaryContainer = Color(0xffd6fdb1),
    secondary = SignalCyan,
    onSecondary = Color(0xff072931),
    secondaryContainer = Color(0xff143d46),
    onSecondaryContainer = Color(0xffb2ecf6),
    tertiary = Color(0xfff2c87f),
    onTertiary = Color(0xff36240a),
    tertiaryContainer = Color(0xff503c21),
    onTertiaryContainer = Color(0xffffe3ad),
    background = Color(0xff101716),
    onBackground = Color(0xffe9f1eb),
    surface = Color(0xff182120),
    onSurface = Color(0xffe9f1eb),
    surfaceVariant = Color(0xff253331),
    onSurfaceVariant = Color(0xffbbcec3),
    surfaceTint = SignalGreen,
    outline = Color(0xff829a8f),
    outlineVariant = Color(0xff354743),
    inverseSurface = Color(0xffe4efe7),
    inverseOnSurface = Color(0xff17241f),
    inversePrimary = Color(0xff325c0b),
    surfaceBright = Color(0xff293a36),
    surfaceDim = Color(0xff111918),
    surfaceContainerLowest = Color(0xff0d1514),
    surfaceContainerLow = Color(0xff151f1d),
    surfaceContainer = Color(0xff1a2522),
    surfaceContainerHigh = Color(0xff202d29),
    surfaceContainerHighest = Color(0xff293a35),
)

private val defaultType = Typography()
private val StealthType = defaultType.copy(
    headlineLarge = defaultType.headlineLarge.copy(
        fontSize = 34.sp,
        lineHeight = 39.sp,
        letterSpacing = (-1.1).sp,
        fontWeight = FontWeight.Black,
    ),
    headlineSmall = defaultType.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleLarge = defaultType.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    titleMedium = defaultType.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelMedium = defaultType.labelMedium.copy(fontWeight = FontWeight.SemiBold),
)

@Composable
internal fun StealthTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, typography = StealthType, content = content)
}
