package de.voicecalc.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

object RetroColors {
    val Chassis = Color(0xFF1A1B1D)          // Mattes Anthrazit-Gehäuse (Braun ET66)
    val ChassisBorder = Color(0xFF2D2F33)
    val LcdBezel = Color(0xFF111214)         // Tiefschwarzer Display-Rahmen
    val LcdBackground = Color(0xFF9EA788)    // Klassisches Olivgrün-LCD
    val LcdInk = Color(0xFF181D14)           // Dunkle LCD-Segmente
    val LcdInkMuted = Color(0xFF47503E)      // Verlauf / Nebenwerte im LCD

    val KeyDigit = Color(0xFF26272B)         // Zifferntasten
    val KeyFunction = Color(0xFF3A3936)      // Warmgrau für Funktions- & Operatortasten
    val KeyActiveToggle = Color(0xFF52504A)  // Aktivierte Toggle-Taste (z. B. a/b)
    val KeyEquals = Color(0xFFE5A910)        // Braun-Gelb für "="
    val KeyClear = Color(0xFFC93B2B)         // Signal-Rot für "AC"
    val KeyPttIdle = Color(0xFF2E5B43)       // Gedämpftes Retro-Grün für Voice-Taste
    val KeyPttActive = Color(0xFFD94A2B)     // Aktiv-Orange/Rot beim Sprechen

    val LedOff = Color(0xFF3B3D40)
    val LedListening = Color(0xFFFF3B30)
    val LedHandsFree = Color(0xFF34C759)
}

val LcdFont = FontFamily.Monospace

@Composable
fun RetroCalcTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = RetroColors.Chassis,
            surface = RetroColors.Chassis,
            onBackground = Color.White,
            onSurface = Color.White
        ),
        content = content
    )
}
