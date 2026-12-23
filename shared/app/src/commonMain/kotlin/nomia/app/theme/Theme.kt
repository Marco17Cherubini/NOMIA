package nomia.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import nomia.workspace.ModuleKind

/** Spacing scale, in steps of four. */
object Spacing {
    val small = 8.dp
    val medium = 16.dp
    val large = 24.dp
}

/** Smallest size of anything that can be tapped. */
val MinimumTouchTarget = 48.dp

/** A surface colour and the colour of the content on it; every pair has a contrast of at least 7:1. */
data class Tone(val surface: Color, val content: Color)

/** Each module keeps one hue in both themes, so it is recognized before its name is read. */
@Composable
fun moduleTone(kind: ModuleKind): Tone {
    val isDark = isSystemInDarkTheme()
    return when (kind) {
        ModuleKind.FOOD -> tone(isDark, 0xFFCFE6C2, 0xFF1E3A14)
        ModuleKind.FINANCE -> tone(isDark, 0xFFC5DDF5, 0xFF0E3050)
        ModuleKind.DOCUMENTS -> tone(isDark, 0xFFF3DF9E, 0xFF463300)
        ModuleKind.SCHEDULE -> tone(isDark, 0xFFDCD5F7, 0xFF30235E)
        ModuleKind.HEALTH -> tone(isDark, 0xFFF7D0CD, 0xFF5C1A1D)
        ModuleKind.CUSTOM -> tone(isDark, 0xFFD9DEDC, 0xFF26302D)
    }
}

private fun tone(isDark: Boolean, light: Long, deep: Long) =
    if (isDark) Tone(surface = Color(deep), content = Color(light)) else Tone(Color(light), Color(deep))

private val LightColors: ColorScheme =
    lightColorScheme(
        primary = Color(0xFF1C4A40),
        onPrimary = Color.White,
        background = Color(0xFFF5F7F6),
        onBackground = Color(0xFF15201D),
        surface = Color(0xFFF5F7F6),
        onSurface = Color(0xFF15201D),
        onSurfaceVariant = Color(0xFF46544F),
        surfaceContainerHigh = Color.White,
        surfaceContainer = Color.White,
        error = Color(0xFFA3211F),
    )

private val DarkColors: ColorScheme =
    darkColorScheme(
        primary = Color(0xFF9AD3C3),
        onPrimary = Color(0xFF06372D),
        background = Color(0xFF0F1614),
        onBackground = Color(0xFFE6ECEA),
        surface = Color(0xFF0F1614),
        onSurface = Color(0xFFE6ECEA),
        onSurfaceVariant = Color(0xFFB4C1BC),
        surfaceContainerHigh = Color(0xFF1D2724),
        surfaceContainer = Color(0xFF1D2724),
        error = Color(0xFFFFB3AC),
    )

private val NomiaTypography =
    Typography().run {
        copy(
            headlineMedium = headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.02).em),
            titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.01).em),
        )
    }

private val NomiaShapes = Shapes(large = RoundedCornerShape(24.dp), extraLarge = RoundedCornerShape(28.dp))

@Composable
fun NomiaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = NomiaTypography,
        shapes = NomiaShapes,
        content = content,
    )
}
