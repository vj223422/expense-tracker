package com.expensetracker.app.core.theme

import androidx.compose.ui.graphics.Color

// Light palette — intentionally unchanged.
val primaryLight = Color(0xFFFF5A36)
val onPrimaryLight = Color.White
val primaryContainerLight = Color(0xFFFFE1D8)
val onPrimaryContainerLight = Color(0xFF3A0B00)
val secondaryLight = Color(0xFF6C5A55)
val onSecondaryLight = Color.White
val secondaryContainerLight = Color(0xFFF4DED7)
val onSecondaryContainerLight = Color(0xFF251714)
val tertiaryLight = Color(0xFF765A9A)
val onTertiaryLight = Color.White
val tertiaryContainerLight = Color(0xFFF0DFFF)
val onTertiaryContainerLight = Color(0xFF281342)
val errorLight = Color(0xFFBA1A1A)
val onErrorLight = Color.White
val errorContainerLight = Color(0xFFFFDAD6)
val onErrorContainerLight = Color(0xFF410002)
val backgroundLight = Color(0xFFFFF9F6)
val onBackgroundLight = Color(0xFF201A18)
val surfaceLight = Color(0xFFFFF9F6)
val onSurfaceLight = Color(0xFF201A18)
val surfaceVariantLight = Color(0xFFF2E4DF)
val onSurfaceVariantLight = Color(0xFF514541)
val outlineLight = Color(0xFF85736D)
val outlineVariantLight = Color(0xFFD8C7C0)
val surfaceContainerLowestLight = Color.White
val surfaceContainerLowLight = Color(0xFFFFF1EB)
val surfaceContainerLight = Color(0xFFF8EAE4)
val surfaceContainerHighLight = Color(0xFFF2E3DD)
val surfaceContainerHighestLight = Color(0xFFECE0DA)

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

val safeLight = Color(0xFF16845C)
val warningLight = Color(0xFF9A6100)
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
