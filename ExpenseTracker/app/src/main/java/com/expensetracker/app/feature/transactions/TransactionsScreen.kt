package com.expensetracker.app.feature.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expensetracker.app.core.designsystem.color
import com.expensetracker.app.core.designsystem.icon
import com.expensetracker.app.core.theme.backgroundDark
import com.expensetracker.app.core.theme.darkAccent
import com.expensetracker.app.core.theme.darkAccentContainer
import com.expensetracker.app.core.theme.darkBackground
import com.expensetracker.app.core.theme.darkError
import com.expensetracker.app.core.theme.darkOutline
import com.expensetracker.app.core.theme.darkSuccess
import com.expensetracker.app.core.theme.darkSurface
import com.expensetracker.app.core.theme.darkSurfaceElevated
import com.expensetracker.app.core.theme.darkTextMuted
import com.expensetracker.app.core.theme.darkTextPrimary
import com.expensetracker.app.core.theme.darkTextSecondary
import com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.data.model.Expense
import org.koin.androidx.compose.koinViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TransactionsScreen(
    onEditExpenseClick: (Long) -> Unit,
    viewModel: TransactionsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var type by remember { mutableStateOf("All") }
    val isDark = MaterialTheme.colorScheme.background == backgroundDark
    val foreground = if (isDark) darkTextPrimary else MaterialTheme.colorScheme.onBackground
    val muted = if (isDark) darkTextSecondary else MaterialTheme.colorScheme.onSurfaceVariant
    val page = if (isDark) darkBackground else Color(0xFFFFF9F6)
    val card = if (isDark) darkSurface else Color.White
    val raised = if (isDark) darkSurfaceElevated else Color(0xFFFFF1EB)
    val border = if (isDark) darkOutline else Color(0xFFE8DCD6)
    val positive = if (isDark) darkSuccess else Color(0xFF16845C)
    val negative = if (isDark) darkError else Color(0xFFD43B42)

    val groups = state.expensesByDate.mapNotNull { group ->
        val rows = group.expenses.filter {
            when (type) {
                "Expense" -> !it.isIncome
                "Income" -> it.isIncome
                else -> true
            }
        }
        if (rows.isEmpty()) null else group.copy(expenses = rows)
    }

    Column(
        Modifier.fillMaxSize().background(page),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, top = 14.dp, end = 18.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            item(key = "transactions-header") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            "Transactions",
                            color = foreground,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "Your money, organised day by day",
                            color = muted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = if (isDark) darkSurface else Color(0xFF2D2522),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isDark) border else Color(0xFF443832)),
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "TOTAL SPENT",
                                        color = if (isDark) darkTextSecondary else Color(0xFFD8C9C1),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        state.monthlyExpenseMinor.formatAsCurrency(),
                                        color = Color(0xFFF7F3EF),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("INCOME", color = if (isDark) darkTextSecondary else Color(0xFFD8C9C1), style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        state.monthlyIncomeMinor.formatAsCurrency(),
                                        color = if (isDark) darkSuccess else Color(0xFF8DD6AC),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                            HorizontalDivider(color = Color.White.copy(alpha = .13f))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Purse remaining", color = if (isDark) darkTextSecondary else Color(0xFFD8C9C1), style = MaterialTheme.typography.labelMedium)
                                    Text(
                                        state.monthlyRemainingMinor.formatAsCurrency(),
                                        color = if (state.monthlyRemainingMinor >= 0L) {
                                            if (isDark) darkSuccess else Color(0xFF8DD6AC)
                                        } else {
                                            if (isDark) darkError else Color(0xFFFFA39D)
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Surface(shape = RoundedCornerShape(50), color = if (isDark) darkAccentContainer else Color(0xFF594031)) {
                                    Text(
                                        state.selectedMonth.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault())),
                                        color = if (isDark) darkAccent else Color(0xFFFFD2AD),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = card,
                        border = androidx.compose.foundation.BorderStroke(1.dp, border),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 6.dp)) {
                            IconButton(onClick = viewModel::onPreviousMonth) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month", tint = muted)
                            }
                            Text(
                                state.selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())),
                                modifier = Modifier.weight(1f),
                                color = foreground,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            IconButton(onClick = viewModel::onNextMonth) {
                                Icon(Icons.Default.ChevronRight, contentDescription = "Next month", tint = muted)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(17.dp),
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = muted) },
                        placeholder = { Text("Search transactions", color = muted) },
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "Expense", "Income").forEach { label ->
                            FilterChip(
                                selected = type == label,
                                onClick = { type = label },
                                label = { Text(label, fontWeight = if (type == label) FontWeight.SemiBold else FontWeight.Normal) },
                                shape = RoundedCornerShape(50),
                                colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (isDark) darkAccentContainer else Color(0xFFFFE1D8),
                                    selectedLabelColor = if (isDark) darkAccent else Color(0xFF8B321C),
                                    labelColor = muted,
                                ),
                            )
                        }
                    }
                }
            }

            if (groups.isEmpty()) {
                item(key = "empty-transactions") {
                    Column(
                        Modifier.fillMaxWidth().padding(top = 54.dp, bottom = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(shape = CircleShape, color = raised, modifier = Modifier.size(68.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = if (isDark) darkAccent else Color(0xFFB65D36), modifier = Modifier.size(30.dp))
                            }
                        }
                        Text("No transactions found", color = foreground, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Try another month or search term.", color = muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                groups.forEach { group ->
                    item(key = "date-${group.date}") {
                        val dayNet = group.expenses.sumOf { if (it.isIncome) it.amountMinor else -it.amountMinor }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                group.date.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault())),
                                modifier = Modifier.weight(1f),
                                color = foreground,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                (if (dayNet >= 0L) "+" else "−") + kotlin.math.abs(dayNet).formatAsCurrency(),
                                color = if (dayNet >= 0L) positive else negative,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    items(group.expenses, key = { it.id }) { expense ->
                        TransactionCard(
                            expense = expense,
                            isDark = isDark,
                            card = card,
                            border = border,
                            foreground = foreground,
                            muted = muted,
                            onClick = { onEditExpenseClick(expense.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionCard(
    expense: Expense,
    isDark: Boolean,
    card: Color,
    border: Color,
    foreground: Color,
    muted: Color,
    onClick: () -> Unit,
) {
    val income = expense.isIncome
    val tint = if (income) {
        if (isDark) darkSuccess else Color(0xFF16845C)
    } else {
        expense.category.color()
    }
    val iconBackground = if (income) {
        if (isDark) Color(0xFF203B30) else Color(0xFFE4F4EA)
    } else {
        tint.copy(alpha = if (isDark) .16f else .12f)
    }

    Surface(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = card,
        border = androidx.compose.foundation.BorderStroke(1.dp, border.copy(alpha = if (isDark) .9f else .75f)),
        shadowElevation = if (isDark) 1.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(shape = RoundedCornerShape(14.dp), color = iconBackground, modifier = Modifier.size(46.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(expense.category.icon(), contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                }
            }
            Column(Modifier.weight(1f).padding(start = 12.dp, end = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    expense.note.substringBefore(" [SMS]").ifBlank { expense.category.displayName },
                    color = foreground,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    expense.category.displayName,
                    color = muted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    (if (income) "+" else "−") + expense.amountMinor.formatAsCurrency(),
                    color = tint,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                )
                Text(
                    if (income) "INCOME" else "EXPENSE",
                    color = muted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                )
            }
        }
    }
}
