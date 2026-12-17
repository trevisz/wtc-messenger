package br.com.fiap.wtcmessenger.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext


private val LightColors = lightColorScheme(
    primary = Color(0xFF0061A8),
    onPrimary = Color.White,
    secondary = Color(0xFF5E5E5E),
    onSecondary = Color.White,
    background = Color(0xFFF8F9FB),
    surface = Color.White,
    onBackground = Color(0xFF1C1C1C),
    onSurface = Color(0xFF2A2A2A)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF2F9BFF),
    onPrimary = Color.Black,
    secondary = Color(0xFF9FA3A7),
    background = Color(0xFF121212),
    surface = Color(0xFF1C1C1C),
    onBackground = Color(0xFFEDEDED),
    onSurface = Color(0xFFF4F4F4)
)

@Composable
fun WTCMessengerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme =
        if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        } else {
            if (darkTheme) DarkColors else LightColors
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
