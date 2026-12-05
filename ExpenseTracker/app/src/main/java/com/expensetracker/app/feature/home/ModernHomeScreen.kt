package com.expensetracker.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.feature.dashboard.DashboardViewModel
import com.expensetracker.app.feature.bills.BillsViewModel
import org.koin.androidx.compose.koinViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Navy = Color(0xFF0E2147)
private val Blue = Color(0xFF2F6BFF)
private val BlueSoft = Color(0xFFEAF1FF)
private val Mint = Color(0xFF18A979)
private val Ink = Color(0xFF101828)
private val Muted = Color(0xFF667085)
private val Page = Color(0xFFF6F8FC)

@Composable
fun ModernHomeScreen(
    onAddSpending: () -> Unit,
    onBillsClick: () -> Unit,
    onMonthClick: () -> Unit,
    viewModel: DashboardViewModel = koinViewModel(),
    billsViewModel: BillsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val billsState by billsViewModel.state.collectAsStateWithLifecycle()
    // The purse is the month's base budget after reserving every recurring bill.
    // Use the base budget (not income-inflated effective budget) to avoid counting
    // received income twice in the home summary.
    val monthlyBudget = state.overallLimitMinor ?: state.effectiveBudgetMinor ?: 0L
    val reservedForBills = if (billsState.month == state.yearMonth) billsState.totalMinor else 0L
    // Starting purse is the monthly budget after reserving recurring bills.
    val startingPurse = (monthlyBudget - reservedForBills).coerceAtLeast(0L)
    // Show only spending up to the selected date; matched bill payments are already reserved above.
    val spentTillDate = state.spentThroughSelectedDateMinor
    val purse = (startingPurse - spentTillDate).coerceAtLeast(0L)
    val daysLeft = (state.yearMonth.lengthOfMonth() - state.selectedDate.dayOfMonth + 1).coerceAtLeast(1)
    val dailyAllowance = purse / daysLeft
    val progress = state.overallProgress.coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Page),
        contentPadding = PaddingValues(start = 20.dp, top = 22.dp, end = 20.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Good morning", style = MaterialTheme.typography.titleMedium, color = Muted)
                    Text("Your money, simplified.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Ink)
                }
                Surface(shape = CircleShape, color = BlueSoft, modifier = Modifier.size(46.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Wallet, null, tint = Blue, modifier = Modifier.size(23.dp))
                    }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(32.dp), color = Navy, shadowElevation = 5.dp) {
                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("TODAY'S SPENDING PACE", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = .62f), fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text(dailyAllowance.formatAsCurrency(), style = MaterialTheme.typography.displaySmall, color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                        Surface(shape = CircleShape, color = Color.White.copy(alpha = .10f), modifier = Modifier.size(52.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.CalendarMonth, null, tint = Color.White, modifier = Modifier.size(25.dp))
                            }
                        }
                    }
                    Text(
                        state.selectedDate.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault())),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = .72f),
                    )
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = .08f)).padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PaceMetric("Spent today", state.selectedDaySpentMinor.formatAsCurrency(), Modifier.weight(1f))
                        PaceMetric("Remaining", (dailyAllowance - state.selectedDaySpentMinor).coerceAtLeast(0L).formatAsCurrency(), Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard("Purse", purse.formatAsCurrency(), Icons.Filled.Wallet, Modifier.weight(1f))
                SummaryCard("Spent", spentTillDate.formatAsCurrency(), Icons.Filled.ReceiptLong, Modifier.weight(1f))
            }
        }

        item {
            Surface(shape = RoundedCornerShape(28.dp), color = Color.White, shadowElevation = 1.dp) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Month at a glance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Ink)
                            Text(state.yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())), style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                        Text((progress * 100).toInt().toString() + "%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Blue)
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                        color = Blue,
                        trackColor = BlueSoft,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MiniStat("After bills", purse.formatAsCurrency(), Mint, Modifier.weight(1f))
                        MiniStat("Days left", daysLeft.toString(), Blue, Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionTile("Bills", "Manage monthly bills", Icons.Filled.ReceiptLong, onBillsClick, Modifier.weight(1f))
                ActionTile("Month", "Budget setup", Icons.Filled.CalendarMonth, onMonthClick, Modifier.weight(1f))
            }
        }

        item {
            Surface(
                onClick = onAddSpending,
                shape = RoundedCornerShape(24.dp),
                color = Blue,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(horizontal = 20.dp, vertical = 17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = .16f), modifier = Modifier.size(38.dp)) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Filled.Add, null, modifier = Modifier.size(22.dp)) }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("Add today's spending", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Icon(Icons.Filled.ArrowForward, null)
                }
            }
        }
    }
}

@Composable
private fun PaceMetric(label: String, value: String, modifier: Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = .58f))
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SummaryCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 1.dp, modifier = modifier) {
        Column(
            Modifier.fillMaxWidth().height(154.dp).padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(shape = CircleShape, color = BlueSoft, modifier = Modifier.size(38.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = Blue, modifier = Modifier.size(20.dp)) }
            }
            Text(label, style = MaterialTheme.typography.labelMedium, color = Muted)
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Ink,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, tint: Color, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(18.dp), color = tint.copy(alpha = .08f), modifier = modifier) {
        Column(Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Muted)
            Spacer(Modifier.height(3.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = tint)
        }
    }
}

@Composable
private fun ActionTile(label: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, modifier: Modifier) {
    Surface(onClick = onClick, shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 1.dp, modifier = modifier) {
        Column(
            Modifier.fillMaxWidth().height(142.dp).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(shape = CircleShape, color = BlueSoft, modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = Blue, modifier = Modifier.size(21.dp)) }
            }
            Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Ink)
            Text(description, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}
