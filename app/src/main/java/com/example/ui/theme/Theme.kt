package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class TradingColors(
    val profit: Color = EmeraldProfit,
    val profitBright: Color = EmeraldBright,
    val profitContainer: Color = EmeraldContainer,
    val loss: Color = CrimsonShort,
    val lossBright: Color = CrimsonBright,
    val lossContainer: Color = CrimsonContainer,
    val gold: Color = PremiumGold,
    val goldBright: Color = PremiumGoldBright,
    val goldContainer: Color = PremiumGoldContainer,
    val blue: Color = ElectricBlue,
    val blueBright: Color = ElectricBlueBright,
    val blueContainer: Color = ElectricBlueContainer,
    val surfaceDeep: Color = ObsidianBg,
    val surfaceCard: Color = ObsidianSurface,
    val surfaceElevated: Color = ObsidianSurfaceElevated,
    val border: Color = ObsidianBorder,
    val borderSubtle: Color = ObsidianBorderSubtle,
    val textSecondary: Color = TextSecondary,
    val textMuted: Color = TextMuted,
)

val LocalTradingColors = staticCompositionLocalOf { TradingColors() }

private val DarkTradingColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = TextPrimary,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = ElectricBlueBright,
    secondary = EmeraldProfit,
    onSecondary = TextOnAccentDark,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = EmeraldBright,
    tertiary = PremiumGold,
    onTertiary = TextOnAccentDark,
    tertiaryContainer = PremiumGoldContainer,
    onTertiaryContainer = PremiumGoldBright,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorderSubtle,
    error = CrimsonShort,
    onError = TextPrimary,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonBright,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun FundingRateTraderTheme(
    content: @Composable () -> Unit,
) {
    val tradingColors = TradingColors()
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    CompositionLocalProvider(LocalTradingColors provides tradingColors) {
        MaterialTheme(
            colorScheme = DarkTradingColorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

object TradingTheme {
    val colors: TradingColors
        @Composable get() = LocalTradingColors.current
}
