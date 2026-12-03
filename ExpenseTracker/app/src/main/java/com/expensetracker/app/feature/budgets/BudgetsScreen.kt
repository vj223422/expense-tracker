package com.expensetracker.app.feature.budgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

@Composable
fun BudgetsScreen(viewModel: BudgetsViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showEditBudget by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        MonthSelector(
            monthText = uiState.selectedMonth.format(
                DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()),
            ),
            onPrevious = viewModel::onPreviousMonth,
            onNext = viewModel::onNextMonth,
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Monthly budget", style = MaterialTheme.typography.titleMedium)
            Text(
                uiState.overallLimitMinor?.formatAsCurrency() ?: "Not set",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "Spent: " + uiState.overallSpentMinor.formatAsCurrency(),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (uiState.overallLimitMinor != null) {
                val remaining = uiState.overallLimitMinor - uiState.overallSpentMinor
                Text(
                    if (remaining >= 0) "Remaining: " + remaining.formatAsCurrency()
                    else "Over budget: " + (-remaining).formatAsCurrency(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (remaining >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Button(
            onClick = { showEditBudget = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (uiState.overallLimitMinor == null) "Set Budget" else "Edit Budget")
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "Bills are recorded from the Bills tab. This budget is saved separately for each month.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
private fun MonthSelector(
    monthText: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        OutlinedButton(onClick = onPrevious) {
            androidx.compose.material3.Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous month")
        }
        Text(monthText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        OutlinedButton(onClick = onNext) {
            androidx.compose.material3.Icon(Icons.Filled.ChevronRight, contentDescription = "Next month")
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
            TextButton(onClick = { parsed?.let(onSave) }, enabled = valid) {
                Text("Save")
            }
        },
        dismissButton = {
            Row {
                if (currentAmount != null) {
                    TextButton(onClick = onClear) { Text("Clear") }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}
