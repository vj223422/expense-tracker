package com.expensetracker.app.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsNone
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
import com.expensetracker.app.core.designsystem.CategoryProgressRow
import com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.feature.bills.BillsViewModel
import com.expensetracker.app.feature.dashboard.DashboardViewModel
import org.koin.androidx.compose.koinViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

private val HeroWhite = Color.White
private val HeroSecondary = Color(0xD9FFFFFF)
private val PositiveGreen = Color(0xFF00E676)

@Composable
fun ModernHomeScreen(
    onAddSpending: () -> Unit,
    onBillsClick: () -> Unit,
    onMonthClick: () -> Unit,
    onThemeToggle: () -> Unit,
    viewModel: DashboardViewModel = koinViewModel(),
    billsViewModel: BillsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val bills by billsViewModel.state.collectAsStateWithLifecycle()
    var balanceVisible by remember { mutableStateOf(true) }
    val budget = state.overallLimitMinor ?: state.effectiveBudgetMinor ?: 0L
    // Keep the agreed purse calculation: all outgoing transactions in the month window.
    val spent = state.purseSpentMinor
    val purse = budget - spent
    val daysLeft = (state.yearMonth.lengthOfMonth() - state.selectedDate.dayOfMonth + 1).coerceAtLeast(1)
    val dailyAllowance = purse.coerceAtLeast(0L) / daysLeft
    val dailyDifference = dailyAllowance - state.selectedDaySpentMinor
    val dailyProgress = if (dailyAllowance > 0L) (state.selectedDaySpentMinor.toFloat() / dailyAllowance.toFloat()).coerceIn(0f, 1f) else if (state.selectedDaySpentMinor > 0L) 1f else 0f
    val monthlyProgress = if (budget > 0L) (spent.toFloat() / budget.toFloat()).coerceIn(0f, 1f) else 0f
    val foreground = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = MaterialTheme.colorScheme.primary
    val positive = Color(0xFF059669)
    val negative = Color(0xFFE11D48)
    val isLight = MaterialTheme.colorScheme.background.red > 0.5f
    val hiddenAmount = "₹ ••••••"

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item {
            Box(Modifier.fillMaxWidth().height(330.dp)) {
                FinanceWaveBackground(isLight, Modifier.fillMaxSize())
                Column(Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(top = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(Modifier.size(44.dp), shape = CircleShape, color = Color(0xFFD4E157)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("VJ", color = Color(0xFF111318), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Good morning", color = HeroSecondary, fontSize = 13.sp, fontWeight = FontWeight.Normal)
                            Text("Your finances", color = HeroWhite, fontSize = 22.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = onThemeToggle, modifier = Modifier.size(40.dp)) {
                            Icon(if (isLight) Icons.Default.DarkMode else Icons.Default.LightMode, if (isLight) "Switch to dark mode" else "Switch to light mode", tint = HeroWhite, modifier = Modifier.size(22.dp))
                        }
                        Icon(Icons.Default.NotificationsNone, "Notifications", tint = HeroWhite, modifier = Modifier.size(24.dp))
                    }
                    Column(
                        Modifier.padding(start = 56.dp, end = 28.dp).padding(top = 24.dp),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Spent this month", color = HeroWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            IconButton(onClick = { balanceVisible = !balanceVisible }, modifier = Modifier.size(24.dp)) {
                                Icon(if (balanceVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff, "Toggle balance visibility", tint = HeroWhite, modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(if (balanceVisible) spent.formatAsCurrency() else hiddenAmount, color = HeroWhite, fontSize = 40.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp, maxLines = 1, softWrap = false)
                        Text(if (balanceVisible) "of ${budget.formatAsCurrency()}" else "of ••••••", color = HeroSecondary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(12.dp))
                        Box(Modifier.fillMaxWidth().height(12.dp).clip(CircleShape).background(Color.White.copy(alpha = if (isLight) .28f else .22f))) {
                            Box(Modifier.fillMaxWidth(monthlyProgress).fillMaxHeight().clip(CircleShape).background(Brush.horizontalGradient(listOf(Color(0xFFFFD8BE), Color(0xFFFFF1E6)))))
                        }
                        Text("${(monthlyProgress * 100).toInt()}% used  •  $daysLeft days left", color = HeroSecondary, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 16.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Metric("Budget", budget.formatAsCurrency(), Icons.Default.AccountBalanceWallet, if (isLight) Color(0xFF059669) else Color(0xFF00D26A), Modifier.weight(1f), balanceVisible)
                MetricDivider()
                Metric("Bills", bills.totalMinor.formatAsCurrency(), Icons.Default.CalendarMonth, if (isLight) Color(0xFF9333EA) else Color(0xFFC084FC), Modifier.weight(1f), balanceVisible)
                MetricDivider()
                Metric("Spent", spent.formatAsCurrency(), Icons.Default.TrendingUp, if (isLight) Color(0xFFE11D48) else Color(0xFFF43F5E), Modifier.weight(1f), balanceVisible)
                MetricDivider()
                Metric("Left", purse.formatAsCurrency(), Icons.Default.ReceiptLong, if (isLight) Color(0xFF4F46E5) else Color(0xFF818CF8), Modifier.weight(1f), balanceVisible, PositiveGreen)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily spending", Modifier.weight(1f), color = foreground, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(state.selectedDate.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())), color = muted, fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(if (balanceVisible) dailyAllowance.formatAsCurrency() else hiddenAmount, color = accent, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    Text(" / day", color = muted, modifier = Modifier.padding(start = 5.dp, bottom = 4.dp))
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Spent ${if (balanceVisible) state.selectedDaySpentMinor.formatAsCurrency() else "••••"}", color = muted, fontSize = 12.sp, maxLines = 1, softWrap = false)
                        Text(if (dailyDifference >= 0L) "${if (balanceVisible) dailyDifference.formatAsCurrency() else "••••"} left" else "${if (balanceVisible) (-dailyDifference).formatAsCurrency() else "••••"} over", color = if (dailyDifference >= 0L) positive else negative, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, softWrap = false)
                    }
                }
                Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                    Box(Modifier.fillMaxWidth(dailyProgress).fillMaxHeight().clip(CircleShape).background(Brush.horizontalGradient(listOf(Color(0xFFFF9A77), Color(0xFFFF536D)))))
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Recurring Bills", Modifier.weight(1f), color = foreground, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onBillsClick, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("View all  ›", fontSize = 13.sp) }
                }
                if (bills.rows.isEmpty()) {
                    Text("No recurring bills added yet", color = muted)
                } else {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surface).then(Modifier)) {
                        bills.rows.sortedBy { it.bill.dueDay }.take(3).forEachIndexed { index, row ->
                            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                val isInternet = row.bill.name.contains("internet", true) || row.bill.name.contains("wifi", true)
                                val billIcon = if (isInternet) Icons.Default.Wifi else Icons.Default.Home
                                val iconTint = if (isInternet) Color(0xFFC084FC) else if (isLight) Color(0xFF334155) else Color.White
                                val iconBg = if (isInternet) (if (isLight) Color(0xFFF3E8FF) else Color(0xFF2B1B4D)) else (if (isLight) Color(0xFFE2E8F0) else Color(0xFF1E2235))
                                Surface(Modifier.size(42.dp), shape = CircleShape, color = iconBg) {
                                    Box(contentAlignment = Alignment.Center) { Icon(billIcon, null, tint = iconTint, modifier = Modifier.size(20.dp)) }
                                }
                                Column(Modifier.weight(1f).padding(start = 14.dp, end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(row.bill.name, color = foreground, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("Due on ${row.bill.dueDay} ${monthAbbreviation(state.selectedDate.monthValue)}", color = muted, fontSize = 12.sp, maxLines = 1)
                                }
                                Text(if (balanceVisible) row.bill.amountMinor.formatAsCurrency() else "••••", color = foreground, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                            }
                            if (index < minOf(2, bills.rows.size - 1)) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .45f))
                        }
                    }
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Top Spending", Modifier.weight(1f), color = foreground, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onMonthClick, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("This Month  ⌄", fontSize = 13.sp) }
                }
                if (state.categorySpends.isEmpty()) Text("Your category spending will appear here", color = muted)
                else state.categorySpends.take(5).forEach { CategoryProgressRow(it, Modifier.fillMaxWidth()) }
            }
        }
    }
}

@Composable
private fun FinanceWaveBackground(isLight: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(if (isLight) Color(0xFF2D1014) else Color(0xFF140A12))
        // Keep both ends on the same baseline and use a compact, symmetric dip.
        // The warm layered strokes create a visible halo without an expensive blur pass.
        val rim = Path().apply {
            moveTo(0f, h * .70f)
            cubicTo(w * .16f, h * .80f, w * .30f, h * .84f, w * .50f, h * .84f)
            cubicTo(w * .70f, h * .84f, w * .84f, h * .80f, w, h * .70f)
        }
        val bottom = Path().apply {
            addPath(rim)
            lineTo(w, 0f)
            lineTo(0f, 0f)
            close()
        }
        val gradient = if (isLight) listOf(Color(0xFF2D1014), Color(0xFFD9381E), Color(0xFFFF6A00)) else listOf(Color(0xFF140A12), Color(0xFF7A160E), Color(0xFFE64200))
        drawPath(bottom, Brush.verticalGradient(gradient, startY = 0f, endY = h))
        val glow = Brush.horizontalGradient(listOf(Color(0xFFFFA64D), Color(0xFFFF3D00), Color(0xFFFFB15C)))
        drawPath(rim, glow, style = Stroke(width = 22f), alpha = .12f)
        drawPath(rim, glow, style = Stroke(width = 12f), alpha = .22f)
        drawPath(rim, glow, style = Stroke(width = 5f), alpha = .38f)
        drawPath(rim, glow, style = Stroke(width = 2.5f), alpha = .98f)
    }
}

@Composable
private fun Metric(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, modifier: Modifier, visible: Boolean, valueTint: Color? = null) {
    Column(modifier.padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, softWrap = false)
        Text(if (visible) value else "••••", color = valueTint ?: MaterialTheme.colorScheme.onBackground, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
    }
}
@Composable private fun MetricDivider() { Box(Modifier.width(1.dp).height(36.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = .55f))) }
private fun monthAbbreviation(month: Int) = listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec").getOrElse(month-1) { " " }
