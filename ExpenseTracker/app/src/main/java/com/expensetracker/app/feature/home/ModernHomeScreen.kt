package com.expensetracker.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expensetracker.app.core.designsystem.CategoryProgressRow
import com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.feature.bills.BillsViewModel
import com.expensetracker.app.feature.dashboard.DashboardViewModel
import org.koin.androidx.compose.koinViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ModernHomeScreen(
    onAddSpending: () -> Unit,
    onBillsClick: () -> Unit,
    onMonthClick: () -> Unit,
    viewModel: DashboardViewModel = koinViewModel(),
    billsViewModel: BillsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val bills by billsViewModel.state.collectAsStateWithLifecycle()

    val budget = state.overallLimitMinor ?: state.effectiveBudgetMinor ?: 0L
    // Purse includes every outgoing transaction from the previous month's final day
    // through this month's final day. Recurring bill commitments remain a separate figure.
    val spent = state.purseSpentMinor
    val purse = budget - spent
    val daysLeft = (state.yearMonth.lengthOfMonth() - state.selectedDate.dayOfMonth + 1).coerceAtLeast(1)
    val dailyAllowance = purse.coerceAtLeast(0L) / daysLeft
    // Keep the negative difference visible: zero-left alone hides how far over the limit
    // the user has gone on the selected day.
    val dailyDifference = dailyAllowance - state.selectedDaySpentMinor
    val dailyProgress = if (dailyAllowance > 0L) {
        (state.selectedDaySpentMinor.toFloat() / dailyAllowance.toFloat()).coerceIn(0f, 1f)
    } else if (state.selectedDaySpentMinor > 0L) 1f else 0f
    val monthlyProgress = if (budget > 0L) (spent.toFloat() / budget.toFloat()).coerceIn(0f, 1f) else 0f
    val background = MaterialTheme.colorScheme.background
    val foreground = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = MaterialTheme.colorScheme.primary
    val positive = Color(0xFF20B77A)
    val negative = Color(0xFFFF777D)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(background),
        contentPadding = PaddingValues(bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        // Full-bleed hero surface: the flat gradient now has a soft lifted edge,
        // a subtle highlight rim and rounded lower corners, while staying integrated
        // with the page (no inset card margins or separate card container).
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp),
                color = Color.Transparent,
                shadowElevation = 24.dp,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF50101C),
                                    Color(0xFF9F1425),
                                    Color(0xFFE52E1B),
                                    Color(0xFFFF5B27),
                                ),
                                startY = 0f,
                                endY = 900f,
                            )
                        )
                        .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(42.dp),
                        shape = CircleShape,
                        color = accent.copy(alpha = .16f),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("₹", color = accent, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        }
                    }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("Good morning", color = muted, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Your finances",
                            color = foreground,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        Icons.Default.AccountBalanceWallet,
                        contentDescription = "Budget",
                        tint = accent,
                        modifier = Modifier.size(24.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(
                        "SPENT THIS MONTH",
                        color = Color.White.copy(alpha = .82f),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        spent.formatAsCurrency(),
                        color = Color.White,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Text(
                        "of ${budget.formatAsCurrency()} budget",
                        color = Color.White.copy(alpha = .94f),
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        softWrap = false,
                    )
                    LinearProgressIndicator(
                        progress = { monthlyProgress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = .24f),
                    )
                    Text(
                        "${(monthlyProgress * 100).toInt()}% used  ·  $daysLeft days left",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Metric("Budget", budget.formatAsCurrency(), Icons.Default.AccountBalanceWallet, accent, Modifier.weight(1f))
                Metric("Bills planned", bills.totalMinor.formatAsCurrency(), Icons.Default.CalendarMonth, Color(0xFFB56BE8), Modifier.weight(1f))
                Metric("Spent", spent.formatAsCurrency(), Icons.Default.TrendingUp, Color(0xFFE65C59), Modifier.weight(1f))
                Metric("Left", purse.formatAsCurrency(), Icons.Default.ReceiptLong, positive, Modifier.weight(1f))
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 24.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Daily spending",
                        modifier = Modifier.weight(1f),
                        color = foreground,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        state.selectedDate.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())),
                        color = muted,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        dailyAllowance.formatAsCurrency(),
                        color = accent,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Text(" / day", color = muted, modifier = Modifier.padding(start = 5.dp, bottom = 4.dp))
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "Spent ${state.selectedDaySpentMinor.formatAsCurrency()}",
                            color = muted,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Text(
                            if (dailyDifference >= 0L) "${dailyDifference.formatAsCurrency()} left"
                            else "${(-dailyDifference).formatAsCurrency()} over",
                            color = if (dailyDifference >= 0L) positive else negative,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { dailyProgress },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = if (dailyDifference >= 0L) accent else negative,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 28.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Recurring bills",
                        modifier = Modifier.weight(1f),
                        color = foreground,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = onBillsClick, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                        Text("View all")
                    }
                }
                if (bills.rows.isEmpty()) {
                    Text("No recurring bills added yet", color = muted, style = MaterialTheme.typography.bodyMedium)
                } else {
                    bills.rows.sortedBy { it.bill.dueDay }.take(3).forEachIndexed { index, row ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                modifier = Modifier.size(32.dp),
                                shape = CircleShape,
                                color = accent.copy(alpha = .13f),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Home, null, tint = accent, modifier = Modifier.size(17.dp))
                                }
                            }
                            Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                                Text(
                                    row.bill.name,
                                    color = foreground,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "Due ${row.bill.dueDay}${daySuffix(row.bill.dueDay)}",
                                    color = muted,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            Text(
                                row.bill.amountMinor.formatAsCurrency(),
                                color = foreground,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                        if (index < minOf(2, bills.rows.size - 1)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .38f))
                        }
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 25.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Top spending",
                        modifier = Modifier.weight(1f),
                        color = foreground,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = onMonthClick, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                        Text("This month")
                    }
                }
                if (state.categorySpends.isEmpty()) {
                    Text("Your category spending will appear here", color = muted, style = MaterialTheme.typography.bodyMedium)
                } else {
                    state.categorySpends.take(5).forEach { CategoryProgressRow(it, Modifier.fillMaxWidth()) }
                }
            }
        }
    }
}

@Composable
private fun Metric(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier,
) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            fontSize = 9.sp,
        )
        Text(
            value,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            fontSize = 10.sp,
        )
    }
}

private fun daySuffix(day: Int): String = when {
    day in 11..13 -> "th"
    day % 10 == 1 -> "st"
    day % 10 == 2 -> "nd"
    day % 10 == 3 -> "rd"
    else -> "th"
}
