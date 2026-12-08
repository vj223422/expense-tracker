package com.expensetracker.app.feature.transactions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import java.time.LocalDate
import java.time.YearMonth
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
    val colors = MaterialTheme.colorScheme
    val foreground = if (isDark) darkTextPrimary else colors.onBackground
    val secondary = if (isDark) darkTextSecondary else colors.onSurfaceVariant
    val muted = if (isDark) darkTextMuted else colors.onSurfaceVariant
    val page = if (isDark) darkBackground else colors.background
    val card = if (isDark) darkSurface else colors.surface
    val elevated = if (isDark) darkSurfaceElevated else colors.surfaceContainerLow
    val outline = if (isDark) darkOutline else colors.outlineVariant
    val positive = if (isDark) darkSuccess else Color(0xFF16845C)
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(page),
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
                    Text(
                        text = "Transactions",
                        color = foreground,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )

                    MonthSelector(
                        month = state.selectedMonth,
                        isDark = isDark,
                        surface = card,
                        outline = outline,
                        foreground = foreground,
                        secondary = secondary,
                        onPrevious = viewModel::onPreviousMonth,
                        onNext = viewModel::onNextMonth,
                    )

                    MonthlySummaryCard(
                        month = state.selectedMonth,
                        spent = state.monthlyExpenseMinor,
                        income = state.monthlyIncomeMinor,
                        purse = state.monthlyRemainingMinor,
                        isDark = isDark,
                        surface = card,
                        elevatedSurface = elevated,
                        outline = outline,
                        foreground = foreground,
                        secondary = secondary,
                        positive = positive,
                        negative = negative,
                        accent = accent,
                        accentContainer = accentContainer,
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
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = type == label,
                                    borderColor = outline,
                                    selectedBorderColor = outline,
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
                        TransactionCard(
                            expense = expense,
                            isDark = isDark,
                            surface = card,
                            outline = outline,
                            foreground = foreground,
                            secondary = secondary,
                            positive = positive,
                            onClick = { onEditExpenseClick(expense.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthSelector(
    month: YearMonth,
    isDark: Boolean,
    surface: Color,
    outline: Color,
    foreground: Color,
    secondary: Color,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = surface,
        border = BorderStroke(1.dp, outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onPrevious) {
                Icon(
                    Icons.Default.ChevronLeft,
                    contentDescription = "Previous month",
                    tint = secondary,
                )
            }
            Text(
                text = month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())),
                modifier = Modifier.weight(1f),
                color = foreground,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            IconButton(onClick = onNext) {
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = "Next month",
                    tint = secondary,
                )
            }
        }
    }
}

@Composable
private fun MonthlySummaryCard(
    month: YearMonth,
    spent: Long,
    income: Long,
    purse: Long,
    isDark: Boolean,
    surface: Color,
    elevatedSurface: Color,
    outline: Color,
    foreground: Color,
    secondary: Color,
    positive: Color,
    negative: Color,
    accent: Color,
    accentContainer: Color,
) {
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
    val dateRange = "${month.atDay(1).format(dateFormatter)} – ${month.atEndOfMonth().format(dateFormatter)}"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = surface,
        border = BorderStroke(1.dp, outline),
        shadowElevation = if (isDark) 2.dp else 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(17.dp),
                    color = accentContainer,
                    modifier = Modifier.size(54.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "Monthly Summary",
                        color = foreground,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        dateRange,
                        color = secondary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            HorizontalDivider(color = outline.copy(alpha = if (isDark) 0.75f else 0.65f))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val compact = maxWidth < 340.dp
                if (compact) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SummaryMetric(
                                label = "Spent",
                                value = spent.formatAsCurrency(),
                                valueColor = foreground,
                                modifier = Modifier.weight(1f),
                            )
                            SummaryMetric(
                                label = "Income",
                                value = income.formatAsCurrency(),
                                valueColor = positive,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        SummaryMetric(
                            label = "Purse remaining",
                            value = purse.formatAsCurrency(),
                            valueColor = if (purse >= 0L) positive else negative,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SummaryMetric(
                            label = "Spent",
                            value = spent.formatAsCurrency(),
                            valueColor = foreground,
                            modifier = Modifier.weight(1f),
                        )
                        VerticalMetricDivider(outline)
                        SummaryMetric(
                            label = "Income",
                            value = income.formatAsCurrency(),
                            valueColor = positive,
                            modifier = Modifier.weight(1f),
                        )
                        VerticalMetricDivider(outline)
                        SummaryMetric(
                            label = "Purse",
                            value = purse.formatAsCurrency(),
                            valueColor = if (purse >= 0L) positive else negative,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetric(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            color = valueColor,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun VerticalMetricDivider(color: Color) {
    Box(
        modifier = Modifier
            .padding(horizontal = 7.dp)
            .width(1.dp)
            .height(42.dp)
            .background(color),
    )
}

@Composable
private fun TransactionCard(
    expense: Expense,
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
        if (isDark) Color(0xFF203B30) else Color(0xFFE4F4EA)
    } else {
        tint.copy(alpha = if (isDark) 0.16f else 0.12f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = surface,
        border = BorderStroke(1.dp, outline.copy(alpha = if (isDark) 0.9f else 0.75f)),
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
