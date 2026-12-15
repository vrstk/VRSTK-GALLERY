package ru.vrstk.gallery.core.designsystem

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
import ru.vrstk.gallery.core.model.ThemeMode

private val Light = lightColorScheme(
    primary = Color(0xFFFACC15), onPrimary = Color(0xFF09090B),
    background = Color(0xFFFAFAFA), onBackground = Color(0xFF18181B),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF18181B),
    surfaceContainer = Color(0xFFF4F4F5), surfaceVariant = Color(0xFFE4E4E7),
    onSurfaceVariant = Color(0xFF52525B), outline = Color(0xFF71717A),
    secondaryContainer = Color(0xFFFEF3C7), onSecondaryContainer = Color(0xFF18181B),
    error = Color(0xFFB91C1C), onError = Color(0xFFFFFFFF)
)
private val Dark = darkColorScheme(
    primary = Color(0xFFFACC15), onPrimary = Color(0xFF09090B),
    background = Color(0xFF09090B), onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF18181B), onSurface = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFF27272A), surfaceVariant = Color(0xFF323236),
    onSurfaceVariant = Color(0xFFA1A1AA), outline = Color(0xFFA1A1AA),
    secondaryContainer = Color(0xFF3F3107), onSecondaryContainer = Color(0xFFFAFAFA),
    error = Color(0xFFFCA5A5), onError = Color(0xFF450A0A)
)
private val FiraSans = FontFamily(
    Font(R.font.fira_sans_regular, FontWeight.Normal),
    Font(R.font.fira_sans_bold, FontWeight.Bold),
    Font(R.font.fira_sans_extrabold, FontWeight.ExtraBold)
)
private val VrstkType = Typography(
    displayLarge = TextStyle(fontFamily = FiraSans, fontSize = 57.sp, fontWeight = FontWeight.ExtraBold),
    displayMedium = TextStyle(fontFamily = FiraSans, fontSize = 45.sp),
    displaySmall = TextStyle(fontFamily = FiraSans, fontSize = 36.sp),
    headlineMedium = TextStyle(fontFamily = FiraSans, fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontFamily = FiraSans, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold),
    titleSmall = TextStyle(fontFamily = FiraSans, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold),
    labelSmall = TextStyle(fontFamily = FiraSans, fontSize = 11.sp, lineHeight = 16.sp),
    headlineLarge = TextStyle(fontFamily = FiraSans, fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontFamily = FiraSans, fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontFamily = FiraSans, fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
    bodyLarge = TextStyle(fontFamily = FiraSans, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = FiraSans, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = FiraSans, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    labelMedium = TextStyle(fontFamily = FiraSans, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontFamily = FiraSans, fontSize = 12.sp, lineHeight = 16.sp)
)

@Composable
fun VrstkTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(colorScheme = if (dark) Dark else Light, typography = VrstkType, content = content)
}
