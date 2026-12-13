package com.shekh.ludoroyale.ui.theme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0F6E4A), secondary = Color(0xFF134E8E), tertiary = Color(0xFFD99B26),
    background = Color(0xFFF5F8FC), surface = Color.White, onPrimary = Color.White, onSecondary = Color.White
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF25A874), secondary = Color(0xFF3B82F6), tertiary = Color(0xFFF5B942),
    background = Color(0xFF0B1320), surface = Color(0xFF131E32), onPrimary = Color(0xFF042F1E), onSecondary = Color.White
)
@Composable
fun LudoRoyaleTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
