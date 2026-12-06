package com.expensetracker.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.core.util.parseAmountToMinorUnits
import com.expensetracker.app.feature.bills.BillsViewModel
import com.expensetracker.app.feature.budgets.BudgetsViewModel
import com.expensetracker.app.feature.dashboard.DashboardViewModel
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
    viewModel: DashboardViewModel = koinViewModel(),
    billsViewModel: BillsViewModel = koinViewModel(),
    budgetsViewModel: BudgetsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val billsState by billsViewModel.state.collectAsStateWithLifecycle()
    val budgetState by budgetsViewModel.uiState.collectAsStateWithLifecycle()
    var showBudgetDialog by rememberSaveable { mutableStateOf(false) }
    var budgetText by rememberSaveable(budgetState.overallLimitMinor) {
        mutableStateOf(budgetState.overallLimitMinor?.let { String.format(Locale.US, "%.2f", it / 100.0) } ?: "")
    }

    // Fixed bills are reserved once; everyday spending is deducted from the remaining cap.
    // Prefer the budget editor's resolved month value (which includes the legacy
    // Room fallback), then dashboard values while its flows finish loading.
    val monthlyBudget = sequenceOf(
        budgetState.overallLimitMinor,
        state.overallLimitMinor,
        state.effectiveBudgetMinor,
    ).filterNotNull().firstOrNull { it > 0L } ?: 0L
    val reservedForBills = if (billsState.month == state.yearMonth) billsState.totalMinor else 0L
    val spentCap = (monthlyBudget - reservedForBills).coerceAtLeast(0L)
    // Home has no date-range selector: purse must use the full current budget-month
    // expense total, not the calendar's selected-date accumulator.
    val spentTillDate = state.totalSpentMinor
    val purse = (spentCap - spentTillDate).coerceAtLeast(0L)
    val daysLeft = (state.yearMonth.lengthOfMonth() - state.selectedDate.dayOfMonth + 1).coerceAtLeast(1)
    // Allocate today's limit before subtracting today's spend, so it is not deducted twice.
    val remainingBeforeToday = (purse + state.selectedDaySpentMinor).coerceAtLeast(0L)
    val perDayLimit = remainingBeforeToday / daysLeft
    val perDayRemaining = (perDayLimit - state.selectedDaySpentMinor).coerceAtLeast(0L)
    val remainingPercentage = if (spentCap > 0L) (purse.toDouble() / spentCap.toDouble()).toFloat().coerceIn(0f, 1f) else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Page),
        contentPadding = PaddingValues(start = 20.dp, top = 22.dp, end = 20.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Good morning", style = MaterialTheme.typography.titleMedium, color = Muted)
                    Text("Your money, simplified.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Ink)
                }
                Surface(shape = CircleShape, color = BlueSoft, modifier = Modifier.size(46.dp)) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Filled.Wallet, null, tint = Blue, modifier = Modifier.size(23.dp)) }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(30.dp), color = Navy, shadowElevation = 5.dp) {
                Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("TODAY • " + state.selectedDate.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault())).uppercase(Locale.getDefault()),
                                style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = .66f), fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(7.dp))
                            Text(state.selectedDaySpentMinor.formatAsCurrency(), style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
                            Text("Spent today", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = .68f))
                        }
                        Surface(shape = CircleShape, color = Color.White.copy(alpha = .10f), modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Filled.CalendarMonth, null, tint = Color.White, modifier = Modifier.size(23.dp)) }
                        }
                    }
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = .09f)).padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PaceMetric("Per-day limit", perDayLimit.formatAsCurrency(), Modifier.weight(1f))
                        PaceMetric("Per-day remaining", perDayRemaining.formatAsCurrency(), Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(26.dp), color = Color.White, shadowElevation = 1.dp) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SPENT CAP", style = MaterialTheme.typography.labelSmall, color = Muted, fontWeight = FontWeight.Bold)
                    Text(spentCap.formatAsCurrency(), style = MaterialTheme.typography.headlineMedium, color = Ink, fontWeight = FontWeight.ExtraBold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Monthly budget", style = MaterialTheme.typography.bodySmall, color = Muted)
                        Text(monthlyBudget.formatAsCurrency(), style = MaterialTheme.typography.bodySmall, color = Ink, fontWeight = FontWeight.SemiBold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Bills reserved", style = MaterialTheme.typography.bodySmall, color = Muted)
                        Text("− " + reservedForBills.formatAsCurrency(), style = MaterialTheme.typography.bodySmall, color = Muted, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(26.dp), color = BlueSoft) {
                Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("PURSE", style = MaterialTheme.typography.labelSmall, color = Blue, fontWeight = FontWeight.Bold)
                        Text(purse.formatAsCurrency(), style = MaterialTheme.typography.headlineMedium, color = Navy, fontWeight = FontWeight.ExtraBold)
                        Text("Spent cap − spending this month", style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                    Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(46.dp)) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Filled.Wallet, null, tint = Blue, modifier = Modifier.size(22.dp)) }
                    }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(26.dp), color = Color.White, shadowElevation = 1.dp) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Month at a glance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Ink)
                            Text(state.yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())), style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                        Text("${(remainingPercentage * 100).toInt()}% left", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Mint)
                    }
                    LinearProgressIndicator(progress = { remainingPercentage }, modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                        color = Mint, trackColor = BlueSoft)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Remaining", style = MaterialTheme.typography.bodySmall, color = Muted)
                        Text(purse.formatAsCurrency(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Ink)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionTile("Bills", "View and manage bills", Icons.Filled.ReceiptLong, onBillsClick, Modifier.weight(1f))
                ActionTile("Month", "Edit monthly budget", Icons.Filled.CalendarMonth, { showBudgetDialog = true }, Modifier.weight(1f))
            }
        }

        item {
            Surface(onClick = onAddSpending, shape = RoundedCornerShape(24.dp), color = Blue, contentColor = Color.White, modifier = Modifier.fillMaxWidth()) {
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

    if (showBudgetDialog) {
        val parsedBudget = budgetText.parseAmountToMinorUnits()
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            title = { Text("Edit monthly budget") },
            text = {
                OutlinedTextField(value = budgetText, onValueChange = { budgetText = it }, label = { Text("Monthly budget") },
                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            },
            confirmButton = {
                TextButton(onClick = {
                    parsedBudget?.takeIf { it > 0L }?.let(budgetsViewModel::onSaveLimit)
                    showBudgetDialog = false
                }, enabled = parsedBudget != null && parsedBudget > 0L) { Text("Save") }
            },
            dismissButton = {
                Row {
                    if (budgetState.overallLimitMinor != null) TextButton(onClick = {
                        budgetsViewModel.onClearLimit()
                        showBudgetDialog = false
                    }) { Text("Clear") }
                    TextButton(onClick = { showBudgetDialog = false }) { Text("Cancel") }
                }
            },
        )
    }
}

@Composable
private fun PaceMetric(label: String, value: String, modifier: Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = .62f))
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ActionTile(label: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit, modifier: Modifier) {
    Surface(onClick = onClick, shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 1.dp, modifier = modifier) {
        Column(Modifier.fillMaxWidth().height(132.dp).padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Surface(shape = CircleShape, color = BlueSoft, modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = Blue, modifier = Modifier.size(21.dp)) }
            }
            Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Ink)
            Text(description, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}
