package com.rahul2327.cardledger.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import com.rahul2327.cardledger.model.AppThemePalette
import com.rahul2327.cardledger.model.CardColorToken
import com.rahul2327.cardledger.model.SpendingCategory
import com.rahul2327.cardledger.model.ThemeMode

@Immutable
data class CardLedgerExtraColors(
    val isDark: Boolean,
    val surfaceLow: Color,
    val surfaceCard: Color,
    val surfaceHigh: Color,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
)

private val LightExtraColors = CardLedgerExtraColors(
    isDark = false,
    surfaceLow = Color(0xFFF0F4F9),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceHigh = Color(0xFFE1E8F2),
    success = Color(0xFF146C2E),
    successContainer = Color(0xFFC4EED0),
    onSuccessContainer = Color(0xFF072711),
    warning = Color(0xFFB06000),
    warningContainer = Color(0xFFFFEFC3),
    onWarningContainer = Color(0xFF3E2200),
)

private val DarkExtraColors = CardLedgerExtraColors(
    isDark = true,
    surfaceLow = Color(0xFF1A1B1E),
    surfaceCard = Color(0xFF1E1F20),
    surfaceHigh = Color(0xFF282A2C),
    success = Color(0xFF6DD58C),
    successContainer = Color(0xFF0F5223),
    onSuccessContainer = Color(0xFFC4EED0),
    warning = Color(0xFFFDD663),
    warningContainer = Color(0xFF4B3700),
    onWarningContainer = Color(0xFFFFEFC3),
)

private val AmoledExtraColors = DarkExtraColors.copy(
    surfaceLow = Color(0xFF0A0A0B),
    surfaceCard = Color(0xFF121315),
    surfaceHigh = Color(0xFF1D1F22),
)

private val OceanLightScheme = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3E3FD),
    onPrimaryContainer = Color(0xFF041E49),
    secondary = Color(0xFF4E5E7A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE6F7),
    onSecondaryContainer = Color(0xFF0E1D33),
    tertiary = Color(0xFFB06000),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFEFC3),
    onTertiaryContainer = Color(0xFF3E2200),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    background = Color(0xFFF8F9FA),
    onBackground = Color(0xFF1F1F1F),
    surface = Color(0xFFF8F9FA),
    onSurface = Color(0xFF1F1F1F),
    surfaceVariant = Color(0xFFE7ECF2),
    onSurfaceVariant = Color(0xFF444746),
    outline = Color(0xFF747775),
    outlineVariant = Color(0xFFDDE3EA),
)

private val OceanDarkScheme = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF004A77),
    onPrimaryContainer = Color(0xFFC2E7FF),
    secondary = Color(0xFFB8C7E0),
    onSecondary = Color(0xFF223047),
    secondaryContainer = Color(0xFF394457),
    onSecondaryContainer = Color(0xFFDCE6F7),
    tertiary = Color(0xFFFDD663),
    onTertiary = Color(0xFF3E2200),
    tertiaryContainer = Color(0xFF4B3700),
    onTertiaryContainer = Color(0xFFFFEFC3),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF690005),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF131314),
    onBackground = Color(0xFFE3E3E3),
    surface = Color(0xFF131314),
    onSurface = Color(0xFFE3E3E3),
    surfaceVariant = Color(0xFF282A2C),
    onSurfaceVariant = Color(0xFFC4C7C5),
    outline = Color(0xFF8E918F),
    outlineVariant = Color(0xFF36383B),
)

private val EmeraldLightScheme = OceanLightScheme.copy(
    primary = Color(0xFF0F6D48),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC2F0D8),
    onPrimaryContainer = Color(0xFF002113),
    secondary = Color(0xFF426655),
    secondaryContainer = Color(0xFFD4EBDE),
    onSecondaryContainer = Color(0xFF0C2016),
    background = Color(0xFFF6FAF8),
    surface = Color(0xFFF6FAF8),
)

private val EmeraldDarkScheme = OceanDarkScheme.copy(
    primary = Color(0xFF7ADBB0),
    onPrimary = Color(0xFF003823),
    primaryContainer = Color(0xFF005235),
    onPrimaryContainer = Color(0xFFB7F4D8),
    secondary = Color(0xFFB2CCC0),
    secondaryContainer = Color(0xFF2E473C),
    onSecondaryContainer = Color(0xFFD4EBDE),
)

private val AmethystLightScheme = OceanLightScheme.copy(
    primary = Color(0xFF6750A4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF21005D),
    secondary = Color(0xFF625B71),
    secondaryContainer = Color(0xFFE8DEF8),
    onSecondaryContainer = Color(0xFF1D192B),
    background = Color(0xFFFAF8FD),
    surface = Color(0xFFFAF8FD),
)

private val AmethystDarkScheme = OceanDarkScheme.copy(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
)

private val SunsetLightScheme = OceanLightScheme.copy(
    primary = Color(0xFF9A5B00),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDDB7),
    onPrimaryContainer = Color(0xFF321B00),
    secondary = Color(0xFF745A40),
    secondaryContainer = Color(0xFFFBE0C5),
    onSecondaryContainer = Color(0xFF2A1806),
    background = Color(0xFFFDF9F5),
    surface = Color(0xFFFDF9F5),
)

private val SunsetDarkScheme = OceanDarkScheme.copy(
    primary = Color(0xFFF6BE6A),
    onPrimary = Color(0xFF4F2C00),
    primaryContainer = Color(0xFF704100),
    onPrimaryContainer = Color(0xFFFFDDB7),
    secondary = Color(0xFFDFC2A4),
    secondaryContainer = Color(0xFF53402C),
    onSecondaryContainer = Color(0xFFFBE0C5),
)

private val RoseLightScheme = OceanLightScheme.copy(
    primary = Color(0xFFA63458),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD9E2),
    onPrimaryContainer = Color(0xFF3E001A),
    secondary = Color(0xFF75565E),
    secondaryContainer = Color(0xFFFFD9E1),
    onSecondaryContainer = Color(0xFF2B151B),
    background = Color(0xFFFDF8F9),
    surface = Color(0xFFFDF8F9),
)

private val RoseDarkScheme = OceanDarkScheme.copy(
    primary = Color(0xFFFFB1C4),
    onPrimary = Color(0xFF65062A),
    primaryContainer = Color(0xFF881B41),
    onPrimaryContainer = Color(0xFFFFD9E2),
    secondary = Color(0xFFE3BDC6),
    secondaryContainer = Color(0xFF5A3F47),
    onSecondaryContainer = Color(0xFFFFD9E1),
)

val LocalCardLedgerColors = staticCompositionLocalOf { DarkExtraColors }

val LocalHideBalances = compositionLocalOf { false }

val MonoFontFamily: FontFamily = FontFamily.Monospace

@Composable
fun CardLedgerTheme(
    themeMode: ThemeMode,
    themePalette: AppThemePalette = AppThemePalette.OCEAN,
    hideBalances: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.DARK, ThemeMode.AMOLED -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }
    val isAmoled = themeMode == ThemeMode.AMOLED

    val baseScheme: ColorScheme = when (themePalette) {
        AppThemePalette.DYNAMIC -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (useDark) OceanDarkScheme else OceanLightScheme
            }
        }
        AppThemePalette.OCEAN -> if (useDark) OceanDarkScheme else OceanLightScheme
        AppThemePalette.EMERALD -> if (useDark) EmeraldDarkScheme else EmeraldLightScheme
        AppThemePalette.AMETHYST -> if (useDark) AmethystDarkScheme else AmethystLightScheme
        AppThemePalette.SUNSET -> if (useDark) SunsetDarkScheme else SunsetLightScheme
        AppThemePalette.ROSE -> if (useDark) RoseDarkScheme else RoseLightScheme
    }

    val scheme = if (isAmoled) {
        baseScheme.copy(
            background = Color(0xFF000000),
            surface = Color(0xFF000000),
            surfaceVariant = Color(0xFF1A1C1F),
            outlineVariant = Color(0xFF282A2E),
        )
    } else {
        baseScheme
    }

    val extras = when {
        isAmoled -> AmoledExtraColors
        useDark -> DarkExtraColors
        else -> LightExtraColors
    }

    CompositionLocalProvider(
        LocalCardLedgerColors provides extras,
        LocalHideBalances provides hideBalances,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography(),
            content = content,
        )
    }
}

fun CardColorToken.swatchColor(isDark: Boolean): Color =
    Color(if (isDark) darkSwatch else lightSwatch)

fun CardColorToken.accentColor(isDark: Boolean): Color =
    Color(if (isDark) darkAccent else lightAccent)

fun CardColorToken.softBgColor(isDark: Boolean): Color =
    Color(if (isDark) darkSoftBg else lightSoftBg)

fun SpendingCategory.chartColor(isDark: Boolean): Color =
    Color(if (isDark) darkColor else lightColor)

fun AppThemePalette.previewColor(isDark: Boolean): Color =
    Color(if (isDark) darkSwatch else lightSwatch)
