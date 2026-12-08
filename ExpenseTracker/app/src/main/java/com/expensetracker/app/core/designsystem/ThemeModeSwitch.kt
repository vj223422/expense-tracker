package com.expensetracker.app.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.expensetracker.app.data.prefs.ThemeMode
import com.expensetracker.app.core.theme.darkAccent
import com.expensetracker.app.core.theme.darkAccentContainer
import com.expensetracker.app.core.theme.darkOnAccent
import com.expensetracker.app.core.theme.darkSurfaceElevated
import com.expensetracker.app.core.theme.darkTextSecondary

@Composable
fun ThemeModeSwitch(
    isDark: Boolean,
    onThemeSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val trackColor = if (isDark) darkSurfaceElevated else Color(0xFFF0EDEF)
    val inactiveTint = if (isDark) darkTextSecondary else Color(0xFF666873)

    Box(
        modifier = modifier.width(96.dp).height(36.dp),
        contentAlignment = Alignment.Center,
    ) {
      Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(CircleShape)
            .background(trackColor)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ThemeSegment(
            selected = !isDark,
            icon = Icons.Default.LightMode,
            description = "Light mode",
            inactiveTint = inactiveTint,
            modifier = Modifier.weight(1f),
            onClick = { onThemeSelected(ThemeMode.LIGHT) },
        )
        ThemeSegment(
            selected = isDark,
            icon = Icons.Default.DarkMode,
            description = "Dark mode",
            inactiveTint = inactiveTint,
            modifier = Modifier.weight(1f),
            onClick = { onThemeSelected(ThemeMode.DARK) },
        )
      }
    }
}

@Composable
private fun ThemeSegment(
    selected: Boolean,
    icon: ImageVector,
    description: String,
    inactiveTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val isDarkTheme = androidx.compose.material3.MaterialTheme.colorScheme.background == com.expensetracker.app.core.theme.backgroundDark\n    val animatedColor by animateColorAsState(
        targetValue = if (selected) if (isDarkTheme) darkAccent else Color(0xFFFF6508) else if (isDarkTheme) darkSurfaceElevated else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "themeSegment",
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(CircleShape)
            .background(animatedColor)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                contentDescription = description
                this.selected = selected
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected && isDarkTheme) darkOnAccent else if (selected) Color.White else inactiveTint,
            modifier = Modifier.size(18.dp),
        )
    }
}
