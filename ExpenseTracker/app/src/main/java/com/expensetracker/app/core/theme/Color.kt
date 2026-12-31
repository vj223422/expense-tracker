package com.expensetracker.app.core.theme

import androidx.compose.ui.graphics.Color

// Light palette — intentionally unchanged.
val primaryLight = Color(0xFFD9823B)
val onPrimaryLight = Color.White
val primaryContainerLight = Color(0xFFF5E2D0)
val onPrimaryContainerLight = Color(0xFF4A2B12)
val secondaryLight = Color(0xFF806B5B)
val onSecondaryLight = Color.White
val secondaryContainerLight = Color(0xFFF2E5D8)
val onSecondaryContainerLight = Color(0xFF34271D)
val tertiaryLight = Color(0xFF7B6A91)
val onTertiaryLight = Color.White
val tertiaryContainerLight = Color(0xFFF0DFFF)
val onTertiaryContainerLight = Color(0xFF281342)
val errorLight = Color(0xFFB65F5B)
val onErrorLight = Color.White
val errorContainerLight = Color(0xFFF3DEDA)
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
val darkAccent = Color(0xFF9DE8C4)
val darkAccentSoft = Color(0xFF9DE8C4)
val darkAccentContainer = Color(0xFF2B3A35)
val darkOnAccent = Color(0xFF17211D)
val darkTextPrimary = Color(0xFFF0F1F3)
val darkTextSecondary = Color(0xFFC1C5CC)
val darkTextMuted = Color(0xFF9299A3)
val darkOutline = Color(0xFF3A4048)
val darkTrack = Color(0xFF454B53)
val darkSuccess = Color(0xFF9DE8C4)
val darkWarning = Color(0xFF9DE8C4)
val darkError = Color(0xFFD9827B)
val darkInfo = Color(0xFF9DE8C4)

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

val safeLight = Color(0xFF54866C)
val warningLight = Color(0xFF9A784B)
val dangerLight = Color(0xFFB76561)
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
    Color(0xFFC97870), Color(0xFF648FA8), Color(0xFF9478AE), Color(0xFF6D967D),
    Color(0xFFB77D96), Color(0xFF718DB7), Color(0xFF9182B2), Color(0xFF91877F),
)

// Retain distinct category hues; these are semantic series, not the primary accent.
val categoryPaletteDark = CategoryPalette(
    Color(0xFFD88D85), Color(0xFF83B5C9), Color(0xFFB29ACB), Color(0xFF83B89B),
    Color(0xFFC99AB0), Color(0xFF91A9CF), Color(0xFFADA1C9), Color(0xFFB7ACA5),
)
