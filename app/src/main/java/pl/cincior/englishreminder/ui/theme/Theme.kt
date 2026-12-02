package pl.cincior.englishreminder.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val ModernLightColorScheme = lightColorScheme(
    primary = LearningBlue,
    onPrimary = PureWhite,
    primaryContainer = LearningBlueContainer,
    onPrimaryContainer = Color(0xFF19265C),
    secondary = LearningTeal,
    onSecondary = PureWhite,
    secondaryContainer = LearningTealContainer,
    onSecondaryContainer = Color(0xFF103B35),
    tertiary = LearningCoral,
    onTertiary = PureWhite,
    tertiaryContainer = LearningCoralContainer,
    onTertiaryContainer = Color(0xFF51251B),
    background = CanvasLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight,
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val ModernDarkColorScheme = darkColorScheme(
    primary = LearningBlueLight,
    onPrimary = Color(0xFF142360),
    primaryContainer = LearningBlueContainerDark,
    onPrimaryContainer = Color(0xFFE0E6FF),
    secondary = LearningTealLight,
    onSecondary = Color(0xFF003731),
    secondaryContainer = LearningTealContainerDark,
    onSecondaryContainer = Color(0xFFB9F0E4),
    tertiary = LearningCoralLight,
    onTertiary = Color(0xFF5C2017),
    tertiaryContainer = LearningCoralContainerDark,
    onTertiaryContainer = Color(0xFFFFDAD1),
    background = CanvasDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark,
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun EnglishReminderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> ModernDarkColorScheme
        else -> ModernLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}