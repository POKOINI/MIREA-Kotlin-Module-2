package ru.mirea.kotlin.module2

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Цвета оболочки отделены от фиксированных цветов учебных образцов.
private val LightScheme = lightColorScheme(
    primary = Color(0xFF5C18BF), onPrimary = Color.White,
    primaryContainer = Color(0xFFE9DDFF), onPrimaryContainer = Color(0xFF24005A),
    secondary = Color(0xFF655A76), onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE0FA), onSecondaryContainer = Color(0xFF21182F),
    background = Color(0xFFFBF8FF), onBackground = Color(0xFF1D1924),
    surface = Color(0xFFFFFBFF), onSurface = Color(0xFF1D1924),
    surfaceVariant = Color(0xFFE8E0EE), onSurfaceVariant = Color(0xFF494451),
    outline = Color(0xFF7C7487),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFD4BBFF), onPrimary = Color(0xFF32145C),
    primaryContainer = Color(0xFF452479), onPrimaryContainer = Color(0xFFF0E4FF),
    secondary = Color(0xFFCFC1DF), onSecondary = Color(0xFF342B42),
    secondaryContainer = Color(0xFF4A3F59), onSecondaryContainer = Color(0xFFF0E4FA),
    background = Color(0xFF14111A), onBackground = Color(0xFFEAE3F0),
    surface = Color(0xFF1B1821), onSurface = Color(0xFFEAE3F0),
    surfaceVariant = Color(0xFF393442), onSurfaceVariant = Color(0xFFD0C7D9),
    outline = Color(0xFF9B91A5),
)

@Composable
internal fun Module2Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(colorScheme = if (darkTheme) DarkScheme else LightScheme) {
        Surface(color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground, content = content)
    }
}
