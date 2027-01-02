package com.expensetracker.app.feature.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.expensetracker.app.core.designsystem.ThemeModeSwitch
import com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.core.util.formatAsPreciseBalance
import com.expensetracker.app.data.prefs.ThemeMode
import com.expensetracker.app.data.model.Expense
import com.expensetracker.app.feature.bills.BillRow
import com.expensetracker.app.feature.bills.BillsState
import com.expensetracker.app.feature.dashboard.DashboardUiState
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.text.NumberFormat
import kotlinx.coroutines.launch

private val CalendarNavy = Color(0xFF22262C)
private val ExpenseOrange = Color(0xFF9DE8C4)
private val BillPurple = ExpenseOrange
private val PaidGreen = ExpenseOrange

@Composable
fun CalendarFirstHomeContent(
    state: DashboardUiState,
    bills: BillsState,
    isDark: Boolean,
    onSelectDate: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddExpense: () -> Unit,
    onEditExpense: (Long) -> Unit,
    onDeleteExpense: suspend (Expense) -> Boolean,
    onOpenBills: () -> Unit,
    onOpenBudget: () -> Unit,
    onOpenTransactions: () -> Unit,
    onMenuClick: () -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
) {
    var selectedTab by rememberSaveable { mutableStateOf("Transactions") }
    var showBalanceDetails by rememberSaveable { mutableStateOf(false) }
    val drawerProgress = 0f
    val density = LocalDensity.current
    val selectedDate = state.selectedDate
    val selectedExpenses = remember(state.selectedDayExpenses, selectedDate) {
        state.selectedDayExpenses.filter { !it.isIncome && !it.note.startsWith("Bill payment:", ignoreCase = true) }
            .sortedByDescending { it.createdAtEpochMillis }
    }
    val billsForDate = remember(bills.rows, state.yearMonth, selectedDate) {
        bills.rows.filter { row ->
            if (row.paid && row.paidAtEpochMillis != null) {
                java.time.Instant.ofEpochMilli(row.paidAtEpochMillis).atZone(java.time.ZoneId.systemDefault()).toLocalDate() == selectedDate
            } else minOf(row.bill.dueDay, state.yearMonth.lengthOfMonth()) == selectedDate.dayOfMonth
        }
    }
    val selectedTransactions = remember(state.selectedDayExpenses, selectedDate) {
        state.selectedDayExpenses
            .filter { !it.note.startsWith("Bill payment:", ignoreCase = true) }
            .sortedByDescending { it.createdAtEpochMillis }
    }
    val expenseTotal = selectedExpenses.sumOf { it.amountMinor }
    val receivedTotal = selectedTransactions.filter { it.isIncome }.sumOf { it.amountMinor }
    val billTotal = billsForDate.sumOf { it.bill.amountMinor }
    val pageBackground = if (isDark) Color(0xFF17191D) else Color(0xFFF8F9FC)
    val cardBackground = if (isDark) Color(0xFF22262C) else Color.White
    val primaryText = if (isDark) Color(0xFFF3F4F7) else Color(0xFF252A31)
    val secondaryText = if (isDark) Color(0xFFB7BBC5) else Color(0xFF687087)

    BoxWithConstraints(Modifier.fillMaxSize().background(pageBackground).statusBarsPadding()) {
        val drawerWidth = maxWidth * 0.82f
        val drawerWidthPx = with(density) { drawerWidth.toPx() }

        // Keep the dashboard alive and visible while it shifts, scales and bends in 3D.
        Column(
            Modifier.fillMaxSize().graphicsLayer {
                translationX = drawerWidthPx * drawerProgress
                scaleX = 1f - 0.10f * drawerProgress
                scaleY = 1f - 0.055f * drawerProgress
                rotationY = -10f * drawerProgress
                cameraDistance = 18f * density.density
                transformOrigin = TransformOrigin(0f, 0.5f)
                shape = RoundedCornerShape(30.dp)
                clip = true
                shadowElevation = 18.dp.toPx() * drawerProgress
            }.verticalScroll(rememberScrollState()).padding(bottom = 28.dp),
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.Menu, "Open navigation menu", tint = primaryText)
                }
                Column(Modifier.weight(1f)) {
                    Text("Expense", color = primaryText, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("Expense & Bills Tracker", color = secondaryText, fontSize = 11.sp)
                }
                ThemeModeSwitch(isDark = isDark, onThemeSelected = onThemeSelected)
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HomeKpiCard("Balance", state.remainingMinor.formatAsPreciseBalance(), Icons.Default.AccountBalanceWallet, primaryText, secondaryText, cardBackground, Modifier.weight(1f), highlighted = true, onClick = { showBalanceDetails = true })
                HomeKpiCard("Expenses", state.totalSpentMinor.formatAsCurrency(), Icons.Default.ShoppingCart, primaryText, secondaryText, cardBackground, Modifier.weight(1f), onClick = onAddExpense)
                HomeKpiCard("Bills", bills.totalMinor.formatAsCurrency(), Icons.Default.ReceiptLong, primaryText, secondaryText, cardBackground, Modifier.weight(1f), onClick = onOpenBills)
            }
            CalendarMonthCard(
                month = state.yearMonth, selectedDate = selectedDate, expenseDates = state.daysWithTransactions,
                bills = bills.rows, onSelectDate = onSelectDate,
                onPreviousMonth = onPreviousMonth, onNextMonth = onNextMonth,
            )
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DailyTotalSelector(
                    title = "Transactions",
                    amount = "Expense  −${expenseTotal.formatAsCurrency()}",
                    tint = ExpenseOrange,
                    icon = Icons.Default.ShoppingCart,
                    selected = selectedTab == "Transactions",
                    textColor = primaryText,
                    inactiveBackground = cardBackground,
                    borderColor = if (isDark) Color(0xFF414953) else Color(0xFFD9DEE8),
                    modifier = Modifier.weight(1f),
                    supportingAmount = "Received  +${receivedTotal.formatAsCurrency()}",
                ) { selectedTab = "Transactions" }
                DailyTotalSelector(
                    title = "Bills",
                    amount = billTotal.formatAsCurrency(),
                    tint = ExpenseOrange,
                    icon = Icons.Default.ReceiptLong,
                    selected = selectedTab == "Bills",
                    textColor = primaryText,
                    inactiveBackground = cardBackground,
                    borderColor = if (isDark) Color(0xFF414953) else Color(0xFFD9DEE8),
                    modifier = Modifier.weight(1f),
                ) { selectedTab = "Bills" }
            }
            if (selectedTab == "Transactions") {
                if (selectedTransactions.isEmpty()) EmptyDayMessage("No transactions recorded on this date", secondaryText, cardBackground)
                else selectedTransactions.forEach { expense -> ExpenseDayRow(expense, cardBackground, primaryText, secondaryText, onEdit = { onEditExpense(expense.id) }, onDelete = { onDeleteExpense(expense) }) }
            } else {
                if (billsForDate.isEmpty()) EmptyDayMessage("No bills due on this date", secondaryText, cardBackground)
                else billsForDate.forEach { BillDayRow(it, cardBackground, primaryText, secondaryText) }
            }
        }

        if (showBalanceDetails) {
            val exactBalance = remember(state.remainingMinor) {
                NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
                    minimumFractionDigits = 2
                    maximumFractionDigits = 2
                }.format(state.remainingMinor / 100.0)
            }
            ModalBottomSheet(
                onDismissRequest = { showBalanceDetails = false },
                containerColor = cardBackground,
                contentColor = primaryText,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                dragHandle = {
                    Box(
                        Modifier.padding(vertical = 12.dp).width(36.dp).height(4.dp)
                            .clip(CircleShape).background(secondaryText.copy(alpha = 0.45f))
                    )
                },
            ) {
                Column(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp).padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Remaining balance", color = secondaryText, style = MaterialTheme.typography.labelLarge)
                    Text(exactBalance, color = primaryText, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Exact available balance", color = secondaryText, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun HomeKpiCard(
    title: String,
    amount: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    primary: Color,
    secondary: Color,
    background: Color,
    modifier: Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .height(94.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (highlighted) Color(0xFF25352F) else background)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = ExpenseOrange, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(5.dp))
            Text(amount, color = primary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
        }
        Text(title, color = secondary, fontSize = 10.sp, maxLines = 1, softWrap = false)
        Text("(This Month)", color = secondary, fontSize = 9.sp, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun DrawerItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    primary: Color,
    secondary: Color,
    selected: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(if (selected) Color(0xFF2B3A35) else Color.Transparent)
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = if (selected) ExpenseOrange else secondary, modifier = Modifier.size(23.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, color = primary, fontSize = 16.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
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
    inactiveBackground: Color,
    borderColor: Color,
    modifier: Modifier,
    supportingAmount: String? = null,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    val contentColor = if (selected) Color(0xFF10251D) else textColor
    Row(
        modifier = modifier
            .heightIn(min = 92.dp)
            .clip(shape)
            .background(if (selected) ExpenseOrange else inactiveBackground)
            .then(if (selected) Modifier else Modifier.border(1.dp, borderColor, shape))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (selected) Color(0xFF10251D) else tint,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(9.dp))
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                title,
                color = contentColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Spacer(Modifier.height(5.dp))
            Text(
                amount,
                color = contentColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
            )
            if (supportingAmount != null) {
                Text(
                    supportingAmount,
                    color = contentColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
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
                                    .background(if (selected) ExpenseOrange else Color.Transparent)
                                    .padding(top = 4.dp, bottom = 3.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    date.dayOfMonth.toString(),
                                    color = if (selected) Color(0xFF17211D) else Color.White,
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
            CalendarLegendDot(ExpenseOrange, "Bill due")
            Spacer(Modifier.width(16.dp))
            CalendarLegendDot(ExpenseOrange, "Bill paid")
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
private fun ExpenseDayRow(
    expense: Expense,
    background: Color,
    primary: Color,
    secondary: Color,
    onEdit: () -> Unit,
    onDelete: suspend () -> Boolean,
) {
    var revealed by remember(expense.id) { mutableStateOf(false) }
    var confirmDelete by remember(expense.id) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val actionWidth = 144.dp
    val density = LocalDensity.current
    val actionWidthPx = with(density) { actionWidth.toPx() }
    val offsetX by animateFloatAsState(
        targetValue = if (revealed) -actionWidthPx else 0f,
        animationSpec = tween(180),
        label = "transactionSwipe",
    )

    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(15.dp)),
    ) {
        Row(
            modifier = Modifier.align(Alignment.CenterEnd).width(actionWidth).fillMaxHeight()
                .background(background),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = { revealed = false; onEdit() },
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Edit transaction", tint = primary)
            }
            IconButton(
                onClick = { revealed = false; confirmDelete = true },
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Delete transaction", tint = MaterialTheme.colorScheme.error)
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth()
                .graphicsLayer { translationX = offsetX }
                .pointerInput(expense.id, revealed) {
                    var dragDistance = 0f
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            dragDistance += dragAmount
                        },
                        onDragEnd = {
                            if (dragDistance < -actionWidthPx * 0.25f) revealed = true
                            else if (dragDistance > actionWidthPx * 0.25f) revealed = false
                            dragDistance = 0f
                        },
                        onDragCancel = { dragDistance = 0f },
                    )
                },
            shape = RoundedCornerShape(15.dp),
            color = background,
            shadowElevation = 1.dp,
        ) {
            Row(
                Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(expense.note.ifBlank { expense.category.displayName }, color = primary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(expense.category.displayName, color = secondary, fontSize = 12.sp)
                }
                Text(
                    (if (expense.isIncome) "+" else "−") + expense.amountMinor.formatAsCurrency(),
                    color = if (expense.isIncome) ExpenseOrange else primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete transaction?") },
            text = { Text("This will permanently remove this transaction from your records.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    scope.launch { onDelete() }
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } },
        )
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
                Text(if (row.paid) "Paid" else "Due today", color = ExpenseOrange, fontSize = 12.sp)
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
