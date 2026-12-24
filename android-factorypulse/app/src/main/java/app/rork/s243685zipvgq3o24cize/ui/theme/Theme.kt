package app.rork.s243685zipvgq3o24cize.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val Burgundy = Color(0xFF7B1E2E)
val BurgundyDark = Color(0xFF571320)
val Gold = Color(0xFFB98A2F)

private val LightColors = lightColorScheme(
    primary = Color(0xFF7B1E2E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF6DEE1),
    onPrimaryContainer = Color(0xFF33101A),
    secondary = Color(0xFF9C4A57),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFBEEEF),
    onSecondaryContainer = Color(0xFF3E141C),
    tertiary = Color(0xFF8A6516),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF5E7C8),
    onTertiaryContainer = Color(0xFF2E2205),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    background = Color(0xFFFAF7F6),
    onBackground = Color(0xFF241719),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF241719),
    surfaceVariant = Color(0xFFF1E7E6),
    onSurfaceVariant = Color(0xFF5C4A4D),
    outline = Color(0xFFD5C4C2),
    outlineVariant = Color(0xFFE8DCDA),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

/** Professional burgundy-and-white light theme with large, worker-friendly shapes. */
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LightColors,
        shapes = AppShapes,
        content = content,
    )
}
