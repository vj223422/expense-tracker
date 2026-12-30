package com.expensetracker.app.feature.transactions

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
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
import com.expensetracker.app.core.theme.safeLight
import com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.data.model.Expense
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun TransactionsScreen(
    onEditExpenseClick: (Long) -> Unit,
    onMenuClick: () -> Unit,
    viewModel: TransactionsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var type by remember { mutableStateOf("All") }
    val selectedIds = remember { mutableStateListOf<Long>() }
    var pendingDelete by remember { mutableStateOf<List<Expense>>(emptyList()) }
    val scope = rememberCoroutineScope()

    val isDark = MaterialTheme.colorScheme.background == backgroundDark
    val colors = MaterialTheme.colorScheme
    val foreground = if (isDark) darkTextPrimary else colors.onBackground
    val secondary = if (isDark) darkTextSecondary else colors.onSurfaceVariant
    val muted = if (isDark) darkTextMuted else colors.onSurfaceVariant
    val page = if (isDark) darkBackground else colors.background
    val card = if (isDark) darkSurface else colors.surface
    val elevated = if (isDark) darkSurfaceElevated else colors.surfaceVariant
    val outline = if (isDark) darkOutline else colors.outlineVariant
    val positive = if (isDark) darkSuccess else safeLight
    val negative = if (isDark) darkError else colors.error
    val accent = if (isDark) darkAccent else colors.primary
    val accentContainer = if (isDark) darkAccentContainer else colors.primaryContainer

    // The view model remains the source of truth for monthly totals, purse,
    // search results, month selection, and transaction ordering.
    val groups = state.expensesByDate.mapNotNull { group ->
        val visibleRows = group.expenses.filter { expense ->
            when (type) {
                "Expense" -> !expense.isIncome
                "Income" -> expense.isIncome
                else -> true
            }
        }
        if (visibleRows.isEmpty()) null else group.copy(expenses = visibleRows)
    }

    if (pendingDelete.isNotEmpty()) {
        val count = pendingDelete.size
        AlertDialog(
            onDismissRequest = { pendingDelete = emptyList() },
            containerColor = card,
            titleContentColor = foreground,
            textContentColor = secondary,
            title = { Text(if (count == 1) "Delete transaction?" else "Delete $count transactions?") },
            text = { Text(if (count == 1) "This transaction will be permanently removed from your records." else "These $count transactions will be permanently removed from your records.") },
            confirmButton = {
                TextButton(onClick = {
                    val toDelete = pendingDelete.toList()
                    pendingDelete = emptyList()
                    scope.launch {
                        toDelete.forEach { viewModel.onDeleteExpense(it) }
                        selectedIds.removeAll(toDelete.map { it.id }.toSet())
                    }
                }) { Text("Delete", color = negative) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = emptyList() }) { Text("Cancel", color = secondary) }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(page)
            .statusBarsPadding(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                top = 16.dp,
                end = 18.dp,
                bottom = 120.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            item(key = "transactions-header") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onMenuClick) { Icon(Icons.Default.Menu, contentDescription = "Open navigation menu", tint = foreground) }
                    Text(
                        text = if (selectedIds.isEmpty()) "Transactions" else "${selectedIds.size} selected",
                        color = foreground,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                    if (selectedIds.isNotEmpty()) {
                        IconButton(onClick = { pendingDelete = groups.flatMap { it.expenses }.filter { it.id in selectedIds } }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete selected", tint = negative)
                        }
                        IconButton(onClick = { selectedIds.clear() }) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel selection", tint = secondary)
                        }
                    }
                    }

                    MonthSelector(
                        month = state.selectedMonth,
                        surface = card,
                        outline = outline,
                        foreground = foreground,
                        secondary = secondary,
                        onPrevious = viewModel::onPreviousMonth,
                        onNext = viewModel::onNextMonth,
                        onSelectMonth = viewModel::onMonthChange,
                    )

                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(17.dp),
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = secondary,
                            )
                        },
                        placeholder = {
                            Text("Search transactions", color = muted)
                        },
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("All", "Expense", "Income").forEach { label ->
                            FilterChip(
                                selected = type == label,
                                onClick = { type = label },
                                label = {
                                    Text(
                                        label,
                                        fontWeight = if (type == label) {
                                            FontWeight.SemiBold
                                        } else {
                                            FontWeight.Normal
                                        },
                                    )
                                },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accentContainer,
                                    selectedLabelColor = accent,
                                    labelColor = secondary,
                                ),
                            )
                        }
                    }
                }
            }

            if (groups.isEmpty()) {
                item(key = "empty-transactions") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 54.dp, bottom = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = elevated,
                            modifier = Modifier.size(68.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }
                        Text(
                            "No transactions found",
                            color = foreground,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "Try another month or search term.",
                            color = muted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            } else {
                groups.forEach { group ->
                    item(key = "date-${group.date}") {
                        val dailyNet = group.expenses.sumOf { expense ->
                            if (expense.isIncome) expense.amountMinor else -expense.amountMinor
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 22.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = group.date.toRelativeTransactionDate(),
                                modifier = Modifier.weight(1f),
                                color = foreground,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = (if (dailyNet >= 0L) "+" else "−") +
                                    kotlin.math.abs(dailyNet).formatAsCurrency(),
                                color = if (dailyNet >= 0L) positive else negative,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    items(
                        items = group.expenses,
                        key = { expense -> expense.id },
                    ) { expense ->
                        val selected = expense.id in selectedIds
                        SwipeToDismissTransaction(expense = expense, onDeleteRequest = { pendingDelete = listOf(it) }) {
                        TransactionCard(
                            expense = expense,
                            selected = selected,
                            onLongClick = { if (selected) selectedIds.remove(expense.id) else selectedIds.add(expense.id) },
                            isDark = isDark,
                            surface = card,
                            outline = outline,
                            foreground = foreground,
                            secondary = secondary,
                            positive = positive,
                            onClick = { if (selectedIds.isNotEmpty()) { if (selected) selectedIds.remove(expense.id) else selectedIds.add(expense.id) } else onEditExpenseClick(expense.id) },
                        )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDismissTransaction(expense: Expense, onDeleteRequest: (Expense) -> Unit, content: @Composable () -> Unit) {
    val dismissState = rememberSwipeToDismissBoxState(confirmValueChange = { value ->
        if (value == SwipeToDismissBoxValue.EndToStart) { onDeleteRequest(expense); false } else false
    })
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier.fillMaxSize().padding(bottom = 8.dp).clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.errorContainer).padding(end = 22.dp),
                contentAlignment = Alignment.CenterEnd,
            ) { Icon(Icons.Default.DeleteOutline, contentDescription = "Delete transaction", tint = MaterialTheme.colorScheme.onErrorContainer) }
        },
    ) { content() }
}

@Composable
private fun MonthSelector(
    month: YearMonth,
    surface: Color,
    outline: Color,
    foreground: Color,
    secondary: Color,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSelectMonth: (YearMonth) -> Unit,
) {
    var pickerExpanded by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = surface,
        border = BorderStroke(1.dp, outline),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onPrevious) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month", tint = secondary)
            }
            Box(
                modifier = Modifier.weight(1f).clickable { pickerExpanded = true }.padding(vertical = 15.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())),
                    color = foreground,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
            IconButton(onClick = onNext) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next month", tint = secondary)
            }
        }
    }

    if (pickerExpanded) {
        var displayedYear by remember(month) { mutableStateOf(month.year) }
        val monthNames = java.time.Month.values().map {
            it.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())
        }
        AlertDialog(
            onDismissRequest = { pickerExpanded = false },
            containerColor = surface,
            titleContentColor = foreground,
            textContentColor = secondary,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = { displayedYear-- }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Previous year", tint = secondary)
                    }
                    Text(
                        displayedYear.toString(),
                        color = foreground,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(onClick = { displayedYear++ }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Next year", tint = secondary)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    monthNames.chunked(3).forEachIndexed { rowIndex, rowMonths ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowMonths.forEachIndexed { columnIndex, name ->
                                val monthNumber = rowIndex * 3 + columnIndex + 1
                                val selected = displayedYear == month.year && monthNumber == month.monthValue
                                Surface(
                                    modifier = Modifier.weight(1f).clickable {
                                        onSelectMonth(YearMonth.of(displayedYear, monthNumber))
                                        pickerExpanded = false
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (selected) null else BorderStroke(1.dp, outline),
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 13.dp, horizontal = 3.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            name.take(3),
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else foreground,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickerExpanded = false }) {
                    Text("Close", color = MaterialTheme.colorScheme.primary)
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TransactionCard(
    expense: Expense,
    selected: Boolean = false,
    onLongClick: () -> Unit = {},
    isDark: Boolean,
    surface: Color,
    outline: Color,
    foreground: Color,
    secondary: Color,
    positive: Color,
    onClick: () -> Unit,
) {
    val isIncome = expense.isIncome
    val tint = if (isIncome) positive else expense.category.color()
    val iconBackground = if (isIncome) {
        tint.copy(alpha = if (isDark) 0.16f else 0.12f)
    } else {
        tint.copy(alpha = if (isDark) 0.16f else 0.12f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else outline.copy(alpha = if (isDark) 0.9f else 0.75f)),
        shadowElevation = if (isDark) 1.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = iconBackground,
                modifier = Modifier.size(46.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        expense.category.icon(),
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = expense.note.substringBefore(" [SMS]").ifBlank {
                        expense.category.displayName
                    },
                    color = foreground,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = expense.category.displayName,
                    color = secondary,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Text(
                text = (if (isIncome) "+" else "−") + expense.amountMinor.formatAsCurrency(),
                color = tint,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

private fun LocalDate.toRelativeTransactionDate(): String {
    val today = LocalDate.now()
    return when (this) {
        today -> "Today, " + format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
        today.minusDays(1) -> "Yesterday, " + format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
        else -> format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()))
    }
}
