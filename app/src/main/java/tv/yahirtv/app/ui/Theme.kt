package tv.yahirtv.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val YahirColors = darkColorScheme(
    primary = Color(0xFF00AEEF),
    secondary = Color(0xFFFFD166),
    background = Color(0xFF080A0F),
    surface = Color(0xFF171B24)
)

@Composable
fun YahirTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = YahirColors, content = content)
}
