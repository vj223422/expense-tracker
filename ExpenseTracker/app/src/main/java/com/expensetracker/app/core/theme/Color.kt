package com.expensetracker.app.core.theme

import androidx.compose.ui.graphics.Color

// Light palette — intentionally unchanged.
val primaryLight = Color(0xFFF28A24)
val onPrimaryLight = Color.White
val primaryContainerLight = Color(0xFFFFEBD6)
val onPrimaryContainerLight = Color(0xFF4A2B12)
val secondaryLight = Color(0xFF806B5B)
val onSecondaryLight = Color.White
val secondaryContainerLight = Color(0xFFF2E5D8)
val onSecondaryContainerLight = Color(0xFF34271D)
val tertiaryLight = Color(0xFF7B6A91)
val onTertiaryLight = Color.White
val tertiaryContainerLight = Color(0xFFF0DFFF)
val onTertiaryContainerLight = Color(0xFF281342)
val errorLight = Color(0xFFBA1A1A)
val onErrorLight = Color.White
val errorContainerLight = Color(0xFFFFDAD6)
val onErrorContainerLight = Color(0xFF410002)
val backgroundLight = Color(0xFFFFF9F3)
val onBackgroundLight = Color(0xFF292521)
val surfaceLight = Color(0xFFFFFFFF)
val onSurfaceLight = Color(0xFF292521)
val surfaceVariantLight = Color(0xFFF5EADF)
val onSurfaceVariantLight = Color(0xFF705F52)
val outlineLight = Color(0xFF9C8877)
val outlineVariantLight = Color(0xFFE9D9C8)
val surfaceContainerLowestLight = Color.White
val surfaceContainerLowLight = Color(0xFFFFF6EE)
val surfaceContainerLight = Color(0xFFFAF0E7)
val surfaceContainerHighLight = Color(0xFFF5EADF)
val surfaceContainerHighestLight = Color(0xFFEFE3D7)

// Warm Charcoal dark palette. Keep these semantic tokens centralized.
val darkBackground = Color(0xFF17191D)
val darkSurface = Color(0xFF22262C)
val darkSurfaceElevated = Color(0xFF292E35)
val darkSurfacePressed = Color(0xFF343A42)
val darkAccent = Color(0xFFD99555)
val darkAccentSoft = Color(0xFFB9783F)
val darkAccentContainer = Color(0xFF493629)
val darkOnAccent = Color(0xFF21170F)
val darkTextPrimary = Color(0xFFF0F1F3)
val darkTextSecondary = Color(0xFFC1C5CC)
val darkTextMuted = Color(0xFF9299A3)
val darkOutline = Color(0xFF3A4048)
val darkTrack = Color(0xFF454B53)
val darkSuccess = Color(0xFF78B995)
val darkWarning = Color(0xFFD9A35B)
val darkError = Color(0xFFD9827B)
val darkInfo = Color(0xFF83A9C9)

val primaryDark = darkAccent
val onPrimaryDark = darkOnAccent
val primaryContainerDark = darkAccentContainer
val onPrimaryContainerDark = darkTextPrimary
val secondaryDark = darkAccentSoft
val onSecondaryDark = darkOnAccent
val secondaryContainerDark = darkSurfaceElevated
val onSecondaryContainerDark = darkTextPrimary
val tertiaryDark = darkInfo
val onTertiaryDark = darkBackground
val tertiaryContainerDark = darkSurfaceElevated
val onTertiaryContainerDark = darkTextPrimary
val errorDark = darkError
val onErrorDark = darkBackground
val errorContainerDark = Color(0xFF512B2A)
val onErrorContainerDark = darkTextPrimary
val backgroundDark = darkBackground
val onBackgroundDark = darkTextPrimary
val surfaceDark = darkSurface
val onSurfaceDark = darkTextPrimary
val surfaceVariantDark = darkSurfaceElevated
val onSurfaceVariantDark = darkTextSecondary
val outlineDark = darkTextMuted
val outlineVariantDark = darkOutline
val surfaceContainerLowestDark = darkBackground
val surfaceContainerLowDark = darkSurface
val surfaceContainerDark = darkSurfaceElevated
val surfaceContainerHighDark = darkSurfacePressed
val surfaceContainerHighestDark = darkSurfacePressed

val safeLight = Color(0xFF25845B)
val warningLight = Color(0xFF986018)
val dangerLight = Color(0xFFD43B42)
val safeDark = darkSuccess
val warningDark = darkWarning
val dangerDark = darkError

data class CategoryPalette(
    val food: Color,
    val transport: Color,
    val shopping: Color,
    val bills: Color,
    val entertainment: Color,
    val health: Color,
    val education: Color,
    val other: Color,
)

val categoryPaletteLight = CategoryPalette(
    Color(0xFFE94F45), Color(0xFF238FC4), Color(0xFF9854D8), Color(0xFF249A62),
    Color(0xFFD46A9C), Color(0xFF3977D5), Color(0xFF8B6BC7), Color(0xFF82756F),
)

// Retain distinct category hues; these are semantic series, not the primary accent.
val categoryPaletteDark = CategoryPalette(
    Color(0xFFFF8178), Color(0xFF5BC5F2), Color(0xFFC18BFF), Color(0xFF4DE0A0),
    Color(0xFFF09BC4), Color(0xFF8BB5FF), Color(0xFFBBA0F3), Color(0xFFC4B5AE),
)
