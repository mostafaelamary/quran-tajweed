package com.mostafaelamary.qurantajweed.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mostafaelamary.qurantajweed.R
import com.mostafaelamary.qurantajweed.data.prefs.ThemeMode

/** خط "أميري قرآن" المخصص لنص المصحف (رخصة SIL Open Font License 1.1). */
val QuranFontFamily = FontFamily(Font(R.font.amiri_quran, FontWeight.Normal))

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F6E52),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3EBDD),
    onPrimaryContainer = Color(0xFF06251A),
    secondary = Color(0xFF8A6A2F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF2E4C6),
    onSecondaryContainer = Color(0xFF3A2C0C),
    background = Color(0xFFFBF7EE),
    onBackground = Color(0xFF1B1A17),
    surface = Color(0xFFFFFDF7),
    onSurface = Color(0xFF1B1A17),
    surfaceVariant = Color(0xFFEDE5D5),
    onSurfaceVariant = Color(0xFF4B4739),
    outline = Color(0xFF9C9585),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7BCBA6),
    onPrimary = Color(0xFF06251A),
    primaryContainer = Color(0xFF184A38),
    onPrimaryContainer = Color(0xFFCDEFDC),
    secondary = Color(0xFFD9B872),
    onSecondary = Color(0xFF3A2C0C),
    secondaryContainer = Color(0xFF4A3A18),
    onSecondaryContainer = Color(0xFFF2E4C6),
    background = Color(0xFF0F1512),
    onBackground = Color(0xFFE7E3D8),
    surface = Color(0xFF16201B),
    onSurface = Color(0xFFE7E3D8),
    surfaceVariant = Color(0xFF2A332D),
    onSurfaceVariant = Color(0xFFC3C8BF),
    outline = Color(0xFF8D938A),
    error = Color(0xFFF2B8B5),
)

@Composable
fun QuranTajweedTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = Typography(),
        content = content,
    )
}

/** نمط نص الآية بحجم يتحكم فيه المستخدم. */
@Composable
fun quranTextStyle(fontSizeSp: Int): TextStyle = TextStyle(
    fontFamily = QuranFontFamily,
    fontSize = fontSizeSp.sp,
    lineHeight = (fontSizeSp * 2.0f).sp,
    fontWeight = FontWeight.Normal,
    color = MaterialTheme.colorScheme.onSurface,
)
