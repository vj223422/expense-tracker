package com.expensetracker.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.expensetracker.app.core.designsystem.ThemeModeSwitch
import com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.data.prefs.ThemeMode
import com.expensetracker.app.data.model.Expense
import com.expensetracker.app.feature.bills.BillRow
import com.expensetracker.app.feature.bills.BillsState
import com.expensetracker.app.feature.dashboard.DashboardUiState
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CalendarNavy = Color(0xFF101A4B)
private val ExpenseOrange = Color(0xFFFF9D19)
private val BillPurple = Color(0xFFB56BFF)
private val PaidGreen = Color(0xFF8BD929)
private val CalendarMuted = Color(0xFFB9C0D9)

@Composable
fun CalendarFirstHomeContent(
    state: DashboardUiState,
    bills: BillsState,
    isDark: Boolean,
    onSelectDate: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddExpense: () -> Unit,
    onOpenBills: () -> Unit,
    onOpenBudget: () -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
) {
    var selectedTab by rememberSaveable { mutableStateOf("Expenses") }
    var showNavigationMenu by remember { mutableStateOf(false) }
    val selectedDate = state.selectedDate
    val selectedExpenses = remember(state.selectedDayExpenses, selectedDate) {
        state.selectedDayExpenses.filter { !it.isIncome && !it.note.startsWith("Bill payment:", ignoreCase = true) }.sortedByDescending { it.createdAtEpochMillis }
    }
    val billsForDate = remember(bills.rows, state.yearMonth, selectedDate) {
        bills.rows.filter { row ->
            if (row.paid && row.paidAtEpochMillis != null) {
                java.time.Instant.ofEpochMilli(row.paidAtEpochMillis).atZone(java.time.ZoneId.systemDefault()).toLocalDate() == selectedDate
            } else {
                minOf(row.bill.dueDay, state.yearMonth.lengthOfMonth()) == selectedDate.dayOfMonth
            }
        }
    }
    val expenseTotal = selectedExpenses.sumOf { it.amountMinor }
    val billTotal = billsForDate.sumOf { it.bill.amountMinor }
    val pageBackground = if (isDark) Color(0xFF17191D) else Color(0xFFF8F9FC)
    val cardBackground = if (isDark) Color(0xFF22262C) else Color.White
    val primaryText = if (isDark) Color(0xFFF3F4F7) else CalendarNavy
    val secondaryText = if (isDark) Color(0xFFB7BBC5) else Color(0xFF687087)

    Column(
        modifier = Modifier.fillMaxSize().background(pageBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box {
                IconButton(onClick = { showNavigationMenu = true }) {
                    Icon(Icons.Default.Menu, contentDescription = "Open navigation menu", tint = primaryText)
                }
                DropdownMenu(
                    expanded = showNavigationMenu,
                    onDismissRequest = { showNavigationMenu = false },
                    modifier = Modifier.background(cardBackground),
                ) {
                    DropdownMenuItem(
                        text = { Text("Bills", color = primaryText) },
                        leadingIcon = {
                            Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = BillPurple)
                        },
                        onClick = {
                            showNavigationMenu = false
                            onOpenBills()
                        },
                    )
                }
            }
            Text("Expense Tracker", modifier = Modifier.weight(1f), color = primaryText, fontSize = 21.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            TextButton(onClick = onOpenBudget) { Text("Budget", color = primaryText, fontSize = 12.sp) }
            ThemeModeSwitch(isDark = isDark, onThemeSelected = onThemeSelected, modifier = Modifier)
        }

        CalendarMonthCard(
            month = state.yearMonth,
            selectedDate = selectedDate,
            expenseDates = state.daysWithTransactions,
            bills = bills.rows,
            onSelectDate = onSelectDate,
            onPreviousMonth = onPreviousMonth,
            onNextMonth = onNextMonth,
        )

        // The totals pill is also the Expenses/Bills selector; there is no second tab bar.
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(top = 16.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(cardBackground)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DailyTotalSelector(
                title = "Expenses",
                amount = expenseTotal.formatAsCurrency(),
                tint = ExpenseOrange,
                icon = Icons.Default.ShoppingCart,
                selected = selectedTab == "Expenses",
                textColor = primaryText,
                modifier = Modifier.weight(1f),
                onClick = { selectedTab = "Expenses" },
            )
            Box(
                Modifier.width(1.dp).height(38.dp)
                    .background(if (isDark) Color(0xFF414653) else Color(0xFFDDE1EA))
            )
            DailyTotalSelector(
                title = "Bills",
                amount = billTotal.formatAsCurrency(),
                tint = BillPurple,
                icon = Icons.Default.ReceiptLong,
                selected = selectedTab == "Bills",
                textColor = primaryText,
                modifier = Modifier.weight(1f),
                onClick = { selectedTab = "Bills" },
            )
        }

        if (selectedTab == "Expenses") {
            SectionHeading("Expenses on this date", expenseTotal.formatAsCurrency(), primaryText, secondaryText)
            if (selectedExpenses.isEmpty()) {
                EmptyDayMessage("No expenses recorded on this date", secondaryText, cardBackground)
            } else {
                selectedExpenses.forEach { expense ->
                    ExpenseDayRow(expense, cardBackground, primaryText, secondaryText)
                }
            }
        } else {
            SectionHeading("Bills for this date", billTotal.formatAsCurrency(), primaryText, secondaryText)
            if (billsForDate.isEmpty()) {
                EmptyDayMessage("No bills due on this date", secondaryText, cardBackground)
            } else {
                billsForDate.forEach { bill ->
                    BillDayRow(bill, cardBackground, primaryText, secondaryText)
                }
            }
        }

        Button(
            onClick = if (selectedTab == "Expenses") onAddExpense else onOpenBills,
            modifier = Modifier.align(Alignment.End).padding(horizontal = 20.dp, vertical = 18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CalendarNavy, contentColor = Color.White),
            shape = RoundedCornerShape(28.dp),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 13.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (selectedTab == "Expenses") "Add Expense" else "Manage Bills", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun DailyTotalSelector(
    title: String,
    amount: String,
    tint: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    textColor: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(if (selected) CalendarNavy else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(27.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                amount,
                color = if (selected) Color.White else textColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
            )
            Text(
                title,
                color = if (selected) Color.White.copy(alpha = 0.88f) else textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun CalendarMonthCard(
    month: YearMonth,
    selectedDate: LocalDate,
    expenseDates: Set<LocalDate>,
    bills: List<BillRow>,
    onSelectDate: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
) {
    val monthLabel = month.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault()))
    val firstOffset = month.atDay(1).dayOfWeek.value % 7
    val cells: List<LocalDate?> = List(firstOffset) { null } + (1..month.lengthOfMonth()).map(month::atDay)
    val paidDays = bills.filter { it.paid }.mapNotNull { row ->
        row.paidAtEpochMillis?.let { java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate() }
            ?.takeIf { it.year == month.year && it.monthValue == month.monthValue }?.dayOfMonth
    }.toSet()
    val dueDays = bills.filterNot { it.paid }.map { minOf(it.bill.dueDay, month.lengthOfMonth()) }.toSet()

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(26.dp)).background(CalendarNavy)
            .padding(horizontal = 14.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onPreviousMonth) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month", tint = Color.White)
            }
            Text(monthLabel, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onNextMonth) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next month", tint = Color.White)
            }
        }
        Row(Modifier.fillMaxWidth()) {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { day ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(day, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                (0 until 7).forEach { index ->
                    val date = week.getOrNull(index)
                    Box(
                        modifier = Modifier.weight(1f).height(48.dp)
                            .then(if (date != null) Modifier.clickable { onSelectDate(date) } else Modifier),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (date != null) {
                            val selected = date == selectedDate
                            Column(
                                modifier = Modifier.width(42.dp).height(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) Color.White else Color.Transparent)
                                    .padding(top = 4.dp, bottom = 3.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    date.dayOfMonth.toString(),
                                    color = if (selected) CalendarNavy else Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.height(6.dp)) {
                                    if (date in expenseDates) CalendarDot(ExpenseOrange)
                                    if (date.dayOfMonth in dueDays) CalendarDot(BillPurple)
                                    if (date.dayOfMonth in paidDays) CalendarDot(PaidGreen)
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CalendarLegendDot(ExpenseOrange, "Expense")
            Spacer(Modifier.width(16.dp))
            CalendarLegendDot(BillPurple, "Bill due")
            Spacer(Modifier.width(16.dp))
            CalendarLegendDot(PaidGreen, "Bill paid")
        }
    }
}

@Composable
private fun CalendarDot(color: Color) {
    Box(Modifier.size(6.dp).clip(CircleShape).background(color))
}

@Composable
private fun CalendarLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(label, color = Color.White, fontSize = 11.sp)
    }
}

@Composable
private fun SectionHeading(title: String, amount: String, primary: Color, secondary: Color) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(top = 24.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, modifier = Modifier.weight(1f), color = primary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(amount, color = secondary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ExpenseDayRow(expense: Expense, background: Color, primary: Color, secondary: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp),
        shape = RoundedCornerShape(15.dp),
        color = background,
        shadowElevation = 1.dp,
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(expense.note.ifBlank { expense.category.displayName }, color = primary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(expense.category.displayName, color = secondary, fontSize = 12.sp)
            }
            Text(expense.amountMinor.formatAsCurrency(), color = primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun BillDayRow(row: BillRow, background: Color, primary: Color, secondary: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp),
        shape = RoundedCornerShape(15.dp),
        color = background,
        shadowElevation = 1.dp,
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(row.bill.name, color = primary, fontWeight = FontWeight.SemiBold)
                Text(if (row.paid) "Paid" else "Due today", color = if (row.paid) PaidGreen else BillPurple, fontSize = 12.sp)
            }
            Text(row.bill.amountMinor.formatAsCurrency(), color = primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyDayMessage(message: String, textColor: Color, background: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
        shape = RoundedCornerShape(15.dp),
        color = background,
    ) {
        Text(message, modifier = Modifier.padding(18.dp), color = textColor, fontSize = 13.sp)
    }
}
