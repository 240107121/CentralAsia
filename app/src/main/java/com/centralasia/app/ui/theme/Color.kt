package com.centralasia.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Brand colour tokens. Every screen reads colours from here (or from MaterialTheme),
 * never from hard-coded hex values, so the whole app can be re-skinned in one place.
 */
object BrandColors {
    val Red = Color(0xFFC8102E)          // primary accent
    val RedPressed = Color(0xFFA00D25)
    val RedTint = Color(0xFFFCEEF0)      // very light red for icon backgrounds / selected chips

    val Ink = Color(0xFF111111)          // primary text
    val TextSecondary = Color(0xFF5C5C63)
    val TextTertiary = Color(0xFF9A9AA1)

    val Background = Color(0xFFFFFFFF)   // pure white background
    val SurfaceMuted = Color(0xFFF6F6F7) // inputs, placeholders
    val Divider = Color(0xFFEDEDEF)

    val Success = Color(0xFF1E7F45)
    val SuccessTint = Color(0xFFE9F5EE)
    val Warning = Color(0xFF9A6200)
    val WarningTint = Color(0xFFFFF4E0)
    val Error = Color(0xFFB3261E)

    val Scrim = Color(0x99000000)
}
