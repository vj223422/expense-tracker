package com.expensetracker.app.feature.budgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.core.util.parseAmountToMinorUnits
import org.koin.androidx.compose.koinViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Page = Color(0xFFF6F8FC)
private val Navy = Color(0xFF0E2147)
private val Blue = Color(0xFF2F6BFF)
private val BlueSoft = Color(0xFFEAF1FF)
private val Mint = Color(0xFF18A979)
private val Muted = Color(0xFF667085)

@Composable
fun BudgetsScreen(viewModel: BudgetsViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showEditBudget by rememberSaveable { mutableStateOf(false) }

    val remaining = uiState.overallLimitMinor?.minus(uiState.overallSpentMinor) ?: 0L
    val days = uiState.selectedMonth.lengthOfMonth()
    val daily = if (days > 0) remaining / days else 0L

    Column(
        modifier = Modifier.fillMaxSize().background(Page).padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Month setup", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Navy)
                Text("Set the amount you want to manage this month.", style = MaterialTheme.typography.bodyMedium, color = Muted)
            }
            Surface(shape = RoundedCornerShape(16.dp), color = BlueSoft) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = Blue, modifier = Modifier.padding(11.dp))
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = viewModel::onPreviousMonth) { Icon(Icons.Filled.ChevronLeft, "Previous month") }
            Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.weight(1f)) {
                Text(
                    uiState.selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())),
                    modifier = Modifier.padding(vertical = 13.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Navy,
                )
            }
            IconButton(onClick = viewModel::onNextMonth) { Icon(Icons.Filled.ChevronRight, "Next month") }
        }

        Surface(shape = RoundedCornerShape(30.dp), color = Navy, shadowElevation = 4.dp) {
            Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Text("MONTHLY BUDGET", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = .62f), fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        uiState.overallLimitMinor?.formatAsCurrency() ?: "Not set",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { showEditBudget = true }) {
                        Icon(Icons.Filled.Edit, "Edit budget", tint = Color.White)
                    }
                }
                Button(
                    onClick = { showEditBudget = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.Wallet, null)
                    Spacer(Modifier.padding(horizontal = 3.dp))
                    Text(if (uiState.overallLimitMinor == null) "Set budget" else "Edit budget")
                }
            }
        }

        Surface(shape = RoundedCornerShape(28.dp), color = Color.White, shadowElevation = 1.dp) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Daily spending starting point", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Navy)
                Text("After the monthly amount is set, the app can use the month's days to calculate your daily pace.", style = MaterialTheme.typography.bodySmall, color = Muted)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SmallMetric("Available", remaining.formatAsCurrency(), Mint, Modifier.weight(1f))
                    SmallMetric("Per day", daily.formatAsCurrency(), Blue, Modifier.weight(1f))
                }
            }
        }

        Text(
            "Bills are managed separately in Bills. This keeps your fixed commitments and everyday spending visually distinct.",
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
        )
    }

    if (showEditBudget) {
        MonthlyBudgetDialog(
            currentAmount = uiState.overallLimitMinor,
            onDismiss = { showEditBudget = false },
            onSave = {
                viewModel.onSaveLimit(it)
                showEditBudget = false
            },
            onClear = {
                viewModel.onClearLimit()
                showEditBudget = false
            },
        )
    }
}

@Composable
private fun SmallMetric(label: String, value: String, color: Color, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(20.dp), color = color.copy(alpha = .08f), modifier = modifier) {
        Column(Modifier.padding(15.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Muted)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = color)
        }
    }
}

@Composable
private fun MonthlyBudgetDialog(
    currentAmount: Long?,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit,
    onClear: () -> Unit,
) {
    var amountText by rememberSaveable(currentAmount) {
        mutableStateOf(currentAmount?.let { String.format(Locale.US, "%.2f", it / 100.0) } ?: "")
    }
    val parsed = amountText.parseAmountToMinorUnits()
    val valid = parsed != null && parsed > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Monthly budget") },
        text = {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Budget amount") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        },
        confirmButton = {
            TextButton(onClick = { parsed?.let(onSave) }, enabled = valid) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (currentAmount != null) TextButton(onClick = onClear) { Text("Clear") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}
