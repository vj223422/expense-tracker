package com.expensetracker.app.feature.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expensetracker.app.core.designsystem.EmptyState
import com.expensetracker.app.core.designsystem.ExpenseListItem
import com.expensetracker.app.core.util.formatAsCurrency
import org.koin.androidx.compose.koinViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Page = Color(0xFFF6F8FC)
private val Navy = Color(0xFF0E2147)
private val Blue = Color(0xFF2F6BFF)
private val BlueSoft = Color(0xFFEAF1FF)
private val Muted = Color(0xFF667085)

@Composable
fun TransactionsScreen(
    onEditExpenseClick: (Long) -> Unit,
    viewModel: TransactionsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().background(Page),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Transactions", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Navy)
                Text("Every expense and income, in one place", style = MaterialTheme.typography.bodyMedium, color = Muted)
            }
            Surface(shape = CircleShape, color = Blue, modifier = Modifier.size(44.dp)) {
                IconButton(onClick = { /* parent FAB handles add */ }) {
                    Icon(Icons.Filled.ReceiptLong, contentDescription = "Bills", tint = Color.White)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = viewModel::onPreviousMonth) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous month")
            }
            Surface(shape = RoundedCornerShape(18.dp), color = BlueSoft, modifier = Modifier.weight(1f)) {
                Text(
                    uiState.selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())),
                    modifier = Modifier.padding(vertical = 12.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Navy,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
            IconButton(onClick = viewModel::onNextMonth) {
                Icon(Icons.Filled.ChevronRight, contentDescription = "Next month")
            }
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Navy,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth().padding(20.dp),
        ) {
            Row(Modifier.padding(22.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Expenses this month", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = .62f))
                    Text(uiState.monthlyExpenseMinor.formatAsCurrency(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
                Surface(shape = CircleShape, color = Color.White.copy(alpha = .10f), modifier = Modifier.size(52.dp)) {
                    Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = Color.White, modifier = Modifier.padding(14.dp))
                }
            }
        }

        if (uiState.isEmpty) {
            EmptyState(
                icon = Icons.Filled.ReceiptLong,
                title = "No transactions this month",
                message = "Your expenses and income will appear here as you add them.",
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                uiState.expensesByDate.forEach { group ->
                    item(key = "date-${group.date}") {
                        Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(group.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Navy, modifier = Modifier.weight(1f))
                            Text(group.totalMinor.formatAsCurrency(), style = MaterialTheme.typography.labelLarge, color = Muted)
                        }
                    }
                    items(group.expenses, key = { it.id }) { expense ->
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.White,
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            ExpenseListItem(
                                expense = expense,
                                onClick = { onEditExpenseClick(expense.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}
