package com.expensetracker.app.feature.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expensetracker.app.core.theme.darkAccent
import com.expensetracker.app.core.theme.darkAccentSoft
import com.expensetracker.app.core.theme.darkAccentContainer
import com.expensetracker.app.core.theme.darkBackground
import com.expensetracker.app.core.theme.darkError
import com.expensetracker.app.core.theme.darkInfo
import com.expensetracker.app.core.theme.darkOutline
import com.expensetracker.app.core.theme.darkSuccess
import com.expensetracker.app.core.theme.darkSurface
import com.expensetracker.app.core.theme.darkSurfaceElevated
import com.expensetracker.app.core.theme.darkTextMuted
import com.expensetracker.app.core.theme.darkTextPrimary
import com.expensetracker.app.core.theme.darkTextSecondary
import com.expensetracker.app.core.theme.darkTrack
import com.expensetracker.app.core.theme.darkWarning
import com.expensetracker.app.core.designsystem.CategoryProgressRow
import com.expensetracker.app.core.designsystem.ThemeModeSwitch
import com.expensetracker.app.data.prefs.ThemeMode
import com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.feature.bills.BillsViewModel
import com.expensetracker.app.feature.dashboard.DashboardViewModel
import com.expensetracker.app.feature.budgets.BudgetsViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

private val HeroWhite = Color(0xFFF7F7FA)
private val HeroSecondary = Color(0xD9FFFFFF)
private val PositiveGreen = Color(0xFF78B995)
private val PageBackground = Color(0xFF17191D)
private val BillSurface = Color(0xFF22262C)
private val BillBorder = Color(0xFF3A4048)

@Composable
fun ModernHomeScreen(
    onAddSpending: () -> Unit,
    onBillsClick: () -> Unit,
    onMonthClick: () -> Unit,
    isDark: Boolean,
    onThemeSelected: (ThemeMode) -> Unit,
    viewModel: DashboardViewModel = koinViewModel(),
    billsViewModel: BillsViewModel = koinViewModel(),
    budgetsViewModel: BudgetsViewModel = koinViewModel(),
) {
    var showBudgetManager by remember { mutableStateOf(false) }
    var showBillsManager by remember { mutableStateOf(false) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val bills by billsViewModel.state.collectAsStateWithLifecycle()
    var balanceVisible by remember { mutableStateOf(true) }

    // Keep the app's established dashboard calculations as the single source of truth.
    val budget = state.overallLimitMinor ?: state.effectiveBudgetMinor ?: 0L
    val spent = state.purseSpentMinor
    val purse = budget - spent
    val daysLeft = (state.yearMonth.lengthOfMonth() - state.selectedDate.dayOfMonth + 1).coerceAtLeast(1)
    val dailyAllowance = purse.coerceAtLeast(0L) / daysLeft
    val dailyDifference = dailyAllowance - state.selectedDaySpentMinor
    val dailyProgressTarget = if (dailyAllowance > 0L) {
        (state.selectedDaySpentMinor.toFloat() / dailyAllowance.toFloat()).coerceIn(0f, 1f)
    } else if (state.selectedDaySpentMinor > 0L) 1f else 0f
    val monthlyProgressTarget = if (budget > 0L) {
        (spent.toFloat() / budget.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val monthlyProgress by animateFloatAsState(monthlyProgressTarget, tween(320), label = "monthlyProgress")
    val dailyProgress by animateFloatAsState(dailyProgressTarget, tween(320), label = "dailyProgress")

    val foreground = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = if (isDark) darkAccent else Color(0xFFFF6508)
    val positive = if (isDark) darkSuccess else Color(0xFF00C853)
    val negative = if (isDark) darkError else Color(0xFFFF5252)
    val isLight = !isDark
    val hiddenAmount = "₹ ••••••"

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item(key = "hero") {
            Box(Modifier.fillMaxWidth().height(286.dp)) {
                FinanceWaveBackground(isLight, Modifier.fillMaxSize())
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(top = 10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(Modifier.size(46.dp), shape = CircleShape, color = Color(0xFFD4E157)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("VJ", color = Color(0xFF111318), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Column(
                            Modifier.weight(1f).padding(start = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text("Good morning", color = if (isDark) darkTextSecondary else Color(0xD9FFFFFF), fontSize = 14.sp)
                            Text(
                                "Your finances",
                                color = if (isDark) darkTextPrimary else HeroWhite,
                                fontSize = 23.sp,
                                lineHeight = 27.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        ThemeModeSwitch(
                            isDark = isDark,
                            onThemeSelected = onThemeSelected,
                            modifier = Modifier,
                        )
                    }

                    Column(
                        Modifier.padding(start = 56.dp, end = 4.dp).padding(top = 22.dp),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Spent this month", color = if (isDark) darkTextPrimary else HeroWhite, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            IconButton(
                                onClick = { balanceVisible = !balanceVisible },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    if (balanceVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                    contentDescription = if (balanceVisible) "Hide amounts" else "Show amounts",
                                    tint = if (isDark) darkTextPrimary else HeroWhite,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Text(
                            if (balanceVisible) spent.formatAsCurrency() else hiddenAmount,
                            color = if (isDark) darkTextPrimary else HeroWhite,
                            fontSize = 40.sp,
                            lineHeight = 46.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-1).sp,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Text(
                            if (balanceVisible) "of ${budget.formatAsCurrency()}" else "of ••••••",
                            color = if (isDark) darkTextSecondary else HeroSecondary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(12.dp))
                        Box(
                            Modifier.fillMaxWidth().height(11.dp).clip(CircleShape)
                                .background(if (isDark) darkTrack else Color.White.copy(alpha = if (isLight) .28f else .20f)),
                        ) {
                            Box(
                                Modifier.fillMaxWidth(monthlyProgress).fillMaxHeight().clip(CircleShape)
                                    .background(Brush.horizontalGradient(if (isDark) listOf(darkAccentSoft, darkAccent) else listOf(Color(0xFFFFD8BE), Color(0xFFFFF1E6)))),
                            )
                        }
                        Text(
                            "${(monthlyProgressTarget * 100).toInt()}% used  ·  $daysLeft days left",
                            color = if (isDark) darkTextSecondary else HeroSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }

        item(key = "finance-summary") {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Metric(
                    "Budget", budget.formatAsCurrency(), Icons.Default.AccountBalanceWallet,
                    Color(0xFF00C853), Modifier.weight(1f), balanceVisible, onClick = { showBudgetManager = true },
                )
                MetricDivider()
                Metric(
                    "Bills", bills.totalMinor.formatAsCurrency(), Icons.Default.CalendarMonth,
                    Color(0xFFA855F7), Modifier.weight(1f), balanceVisible, onClick = { showBillsManager = true },
                )
                MetricDivider()
                Metric(
                    "Spent", spent.formatAsCurrency(), Icons.Default.TrendingUp,
                    Color(0xFFF43F5E), Modifier.weight(1f), balanceVisible,
                )
                MetricDivider()
                Metric(
                    "Left", purse.formatAsCurrency(), Icons.Default.ReceiptLong,
                    Color(0xFF60A5FA), Modifier.weight(1f), balanceVisible, PositiveGreen,
                )
            }
        }

        item(key = "daily-spending") {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily spending", Modifier.weight(1f), color = foreground, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        state.selectedDate.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())),
                        color = muted,
                        fontSize = 13.sp,
                    )
                }
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val allowanceFont = if (maxWidth < 350.dp) 26.sp else 30.sp
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            if (balanceVisible) dailyAllowance.formatAsCurrency() else hiddenAmount,
                            color = if (isDark) darkAccent else Color(0xFFFF8A55),
                            fontSize = allowanceFont,
                            lineHeight = 36.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Text(" / day", color = muted, fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp, bottom = 5.dp))
                        Spacer(Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                "Spent ${if (balanceVisible) state.selectedDaySpentMinor.formatAsCurrency() else "••••"}",
                                color = muted, fontSize = 12.sp, maxLines = 1, softWrap = false,
                            )
                            Text(
                                if (dailyDifference >= 0L) "${if (balanceVisible) dailyDifference.formatAsCurrency() else "••••"} left"
                                else "${if (balanceVisible) (-dailyDifference).formatAsCurrency() else "••••"} over",
                                color = if (dailyDifference >= 0L) positive else negative,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(if (isDark) darkTrack else Color(0xFF22242D))) {
                    Box(
                        Modifier.fillMaxWidth(dailyProgress).fillMaxHeight().clip(CircleShape)
                            .background(
                                if (dailyDifference < 0L) Brush.horizontalGradient(listOf(negative, negative))
                                else Brush.horizontalGradient(listOf(if (isDark) darkAccentSoft else Color(0xFFFF9A77), if (isDark) darkAccent else Color(0xFFFF536D))),
                            ),
                    )
                }
            }
        }

        item(key = "recurring-bills") {
            val billListState = rememberLazyListState()
            val scope = rememberCoroutineScope()
            val sortedBills = remember(bills.rows) { bills.rows.sortedBy { it.bill.dueDay } }
            val activeIndex by remember(billListState, sortedBills.size) {
                derivedStateOf { billListState.firstVisibleItemIndex.coerceIn(0, (sortedBills.size - 1).coerceAtLeast(0)) }
            }

            Column(
                Modifier.fillMaxWidth().padding(top = 26.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    Modifier.padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Recurring Bills", Modifier.weight(1f), color = foreground, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onBillsClick, contentPadding = PaddingValues(horizontal = 0.dp)) {
                        Text("View all", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(3.dp))
                        Text("›", fontSize = 19.sp)
                    }
                }

                if (sortedBills.isEmpty()) {
                    Surface(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = if (isLight) MaterialTheme.colorScheme.surface else BillSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isLight) MaterialTheme.colorScheme.outlineVariant else BillBorder),
                    ) {
                        Row(
                            Modifier.fillMaxWidth().clickable(onClick = onBillsClick).padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.CalendarMonth, null, tint = Color(0xFFA855F7), modifier = Modifier.size(22.dp))
                            Text("No recurring bills added yet", color = muted, modifier = Modifier.weight(1f).padding(start = 12.dp), fontSize = 14.sp)
                            Text("Add", color = Color(0xFFFF8A55), fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val cardWidth = ((maxWidth - 52.dp) / 2).coerceAtLeast(120.dp)
                        LazyRow(
                            state = billListState,
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(sortedBills, key = { it.bill.id }) { row ->
                                BillCarouselCard(
                                    name = row.bill.name,
                                    category = row.bill.category,
                                    amount = row.bill.amountMinor.formatAsCurrency(),
                                    dueLabel = "Due on ${row.bill.dueDay} ${monthAbbreviation(state.selectedDate.monthValue)}",
                                    paid = row.paid,
                                    visible = balanceVisible,
                                    isDark = !isLight,
                                    modifier = Modifier.width(cardWidth),
                                )
                            }
                        }
                    }
                    if (sortedBills.size > 1) {
                        Row(
                            Modifier.fillMaxWidth().padding(top = 1.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            sortedBills.forEachIndexed { index, _ ->
                                Box(
                                    Modifier.padding(horizontal = 3.dp).size(width = if (index == activeIndex) 18.dp else 6.dp, height = 6.dp)
                                        .clip(CircleShape)
                                        .background(if (index == activeIndex) accent else if (isDark) darkTextMuted else Color(0xFF555762))
                                        .clickable { scope.launch { billListState.animateScrollToItem(index) } },
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "top-spending") {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 26.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Top Spending", Modifier.weight(1f), color = foreground, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onMonthClick, contentPadding = PaddingValues(horizontal = 0.dp)) {
                        Text("This Month  ⌄", fontSize = 13.sp)
                    }
                }
                val topCategories = remember(state.categorySpends) {
                    state.categorySpends.sortedByDescending { it.spentMinor }.take(5)
                }
                if (topCategories.isEmpty()) {
                    Text("Your category spending will appear here", color = muted, fontSize = 14.sp)
                } else {
                    topCategories.forEach { CategoryProgressRow(it, Modifier.fillMaxWidth()) }
                }
            }
        }
    }
    HomeManagementDialogs(
        showBudget = showBudgetManager,
        onDismissBudget = { showBudgetManager = false },
        budgetViewModel = budgetsViewModel,
        showBills = showBillsManager,
        onDismissBills = { showBillsManager = false },
        billsViewModel = billsViewModel,
        isDark = !isLight,
    )

}

@Composable
private fun BillCarouselCard(
    name: String,
    category: String,
    amount: String,
    dueLabel: String,
    paid: Boolean,
    visible: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val isInternet = name.contains("internet", true) || name.contains("wifi", true) || category.contains("internet", true)
    val icon = if (isInternet) Icons.Default.Wifi else if (category.contains("home", true) || name.contains("rent", true)) Icons.Default.Home else Icons.Default.ReceiptLong
    val iconTint = if (isInternet) Color(0xFFC084FC) else if (isDark) darkAccent else Color(0xFFFF9A62)
    val iconBackground = if (isDark) {
        if (isInternet) Color(0xFF2B1B4D) else if (isDark) darkAccentContainer else Color(0xFF332019)
    } else {
        if (isInternet) Color(0xFFF1E7FF) else Color(0xFFFFEEE5)
    }
    val cardSurface = if (isDark) BillSurface else Color(0xFFFFFEFD)
    val cardBorder = if (isDark) BillBorder else Color(0xFFE7E2E0)
    val cardForeground = if (isDark) HeroWhite else Color(0xFF171820)
    val cardMuted = if (isDark) Color(0xFF9295A1) else Color(0xFF777985)

    Surface(
        modifier = modifier.heightIn(min = 118.dp),
        shape = RoundedCornerShape(20.dp),
        color = cardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, cardBorder),
        shadowElevation = if (isDark) 2.dp else 1.dp,
    ) {
        Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.size(32.dp), shape = CircleShape, color = iconBackground) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, null, tint = iconTint, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (paid) {
                        if (isDark) Color(0xFF123A2A) else Color(0xFFE0F6E9)
                    } else {
                        if (isDark) Color(0xFF382719) else Color(0xFFFFF0DC)
                    },
                ) {
                    Text(
                        if (paid) "Paid" else "Pending",
                        color = if (paid) Color(0xFF0A9F50) else Color(0xFFC87500),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
            Text(name, color = cardForeground, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(if (visible) amount else "••••", color = cardForeground, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, null, tint = cardMuted, modifier = Modifier.size(12.dp))
                Text(dueLabel, color = cardMuted, fontSize = 10.sp, modifier = Modifier.padding(start = 5.dp))
            }
        }
    }
}

@Composable
private fun FinanceWaveBackground(isLight: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(if (isLight) Color(0xFF2D1014) else Color(0xFF17191D))
        val rim = Path().apply {
            moveTo(0f, h * .88f)
            cubicTo(w * .18f, h * .91f, w * .34f, h * .94f, w * .50f, h * .94f)
            cubicTo(w * .66f, h * .94f, w * .82f, h * .91f, w, h * .88f)
        }
        val fill = Path().apply {
            addPath(rim)
            lineTo(w, 0f)
            lineTo(0f, 0f)
            close()
        }
        val gradient = if (isLight) {
            listOf(Color(0xFF54100E), Color(0xFF9E1B0D), Color(0xFFE83A08), Color(0xFFFF6A16))
        } else {
            listOf(Color(0xFF17191D), Color(0xFF22262C), Color(0xFF493629), Color(0xFFB9783F))
        }
        drawPath(fill, Brush.verticalGradient(gradient, startY = 0f, endY = h))
        val edge = Brush.horizontalGradient(if (isLight) listOf(Color(0xFFFFA64D), Color(0xFFFF5A1F), Color(0xFFFFB15C)) else listOf(Color(0xFFD99555), Color(0xFFB9783F), Color(0xFFD99555)))
        drawPath(rim, edge, style = Stroke(width = 14f), alpha = .10f)
        drawPath(rim, edge, style = Stroke(width = 5f), alpha = .22f)
        drawPath(rim, edge, style = Stroke(width = 2f), alpha = .95f)
    }
}

@Composable
private fun Metric(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier,
    visible: Boolean,
    valueTint: Color? = null,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier.heightIn(min = 78.dp).clip(RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 2.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, softWrap = false)
        Text(
            if (visible) value else "••••",
            color = valueTint ?: MaterialTheme.colorScheme.onBackground,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MetricDivider() {
    Box(Modifier.width(1.dp).height(40.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = .55f)))
}

private fun monthAbbreviation(month: Int) =
    listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec").getOrElse(month - 1) { "" }
