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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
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

@Composable
fun ModernHomeScreen(
    onAddSpending: () -> Unit,
    onBillsClick: () -> Unit,
    onMonthClick: () -> Unit,
    viewModel: DashboardViewModel = koinViewModel(),
    billsViewModel: BillsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val bills by billsViewModel.state.collectAsStateWithLifecycle()
    val budget = state.overallLimitMinor ?: state.effectiveBudgetMinor ?: 0L
    // Purse: all outgoing transactions in the agreed month window, including bill payments.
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
    val positive = Color(0xFF20D99A)
    val negative = Color(0xFFFF7188)
    val isLight = MaterialTheme.colorScheme.background.red > 0.5f

    // Responsive sizing based on the available device window.
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val screenWidth = configuration.screenWidthDp.dp
    val compactWidth = screenWidth < 360.dp
    val compactHeight = screenHeight < 740.dp
    val horizontalInset = when {
        screenWidth < 350.dp -> 16.dp
        screenWidth >= 600.dp -> 28.dp
        else -> 20.dp
    }
    val heroHeight = (screenHeight.value * 0.30f).dp.coerceIn(224.dp, 286.dp)
    val sectionGap = if (compactHeight) 10.dp else 16.dp
    val metricFontSize = if (compactWidth) 10.sp else 12.sp

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item {
            Box(Modifier.fillMaxWidth().height(heroHeight)) {
                FinanceWaveBackground(isLight, Modifier.fillMaxSize())
                Column(
                    Modifier.fillMaxSize().padding(horizontal = horizontalInset).padding(top = if (compactHeight) 12.dp else 16.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(Modifier.size(46.dp), shape = CircleShape, color = Color(0xFFD8F36A)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("₹", color = Color(0xFF25320C), fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text("Good morning", color = Color.White.copy(alpha = .78f), style = MaterialTheme.typography.bodyMedium)
                            Text("Your finances", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.Default.NotificationsNone, "Notifications", tint = Color.White, modifier = Modifier.size(27.dp))
                    }

                    Column(
                        Modifier.fillMaxWidth().padding(top = 16.dp).padding(horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Text("Spent this month", color = Color.White.copy(alpha = .92f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                        Text(spent.formatAsCurrency(), color = Color.White, style = if (compactWidth) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                        Text("of ${budget.formatAsCurrency()}", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Box(Modifier.fillMaxWidth().height(12.dp).clip(CircleShape).background(Color.White.copy(alpha = .18f))) {
                            Box(Modifier.fillMaxWidth(monthlyProgress).fillMaxHeight().clip(CircleShape).background(Brush.horizontalGradient(listOf(Color(0xFFFFE1C8), Color.White))))
                        }
                        Text("${(monthlyProgress * 100).toInt()}% used  ·  $daysLeft days left", color = Color.White, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = if (compactWidth) 8.dp else 14.dp).padding(top = 3.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Metric("Budget", budget.formatAsCurrency(), Icons.Default.AccountBalanceWallet, Color(0xFF20D99A), Modifier.weight(1f))
                MetricDivider()
                Metric("Bills", bills.totalMinor.formatAsCurrency(), Icons.Default.CalendarMonth, Color(0xFFC875F5), Modifier.weight(1f))
                MetricDivider()
                Metric("Spent", spent.formatAsCurrency(), Icons.Default.TrendingUp, Color(0xFFFF5268), Modifier.weight(1f))
                MetricDivider()
                Metric("Left", purse.formatAsCurrency(), Icons.Default.ReceiptLong, Color(0xFF20D99A), Modifier.weight(1f))
            }
        }

        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = horizontalInset).padding(top = sectionGap), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily spending", Modifier.weight(1f), color = foreground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(state.selectedDate.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())), color = muted, style = MaterialTheme.typography.labelLarge)
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(dailyAllowance.formatAsCurrency(), color = accent, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    Text(" / day", color = muted, modifier = Modifier.padding(start = 5.dp, bottom = 4.dp))
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Spent ${state.selectedDaySpentMinor.formatAsCurrency()}", color = muted, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                        Text(if (dailyDifference >= 0L) "${dailyDifference.formatAsCurrency()} left" else "${(-dailyDifference).formatAsCurrency()} over", color = if (dailyDifference >= 0L) positive else negative, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, maxLines = 1, softWrap = false)
                    }
                }
                Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                    Box(Modifier.fillMaxWidth(dailyProgress).fillMaxHeight().clip(CircleShape).background(Brush.horizontalGradient(listOf(Color(0xFFFF9A77), Color(0xFFFF536D)))))
                }
            }
        }

        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = horizontalInset).padding(top = sectionGap), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Recurring Bills", Modifier.weight(1f), color = foreground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onBillsClick, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("View all  ›") }
                }
                if (bills.rows.isEmpty()) {
                    Text("No recurring bills added yet", color = muted)
                } else {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                            .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = .92f), MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = .82f))))
                            .then(Modifier),
                    ) {
                        bills.rows.sortedBy { it.bill.dueDay }.take(3).forEachIndexed { index, row ->
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                val billIcon = if (row.bill.name.contains("internet", true) || row.bill.name.contains("wifi", true)) Icons.Default.Wifi else Icons.Default.Home
                                val iconTint = if (index % 2 == 0) Color(0xFFD6A4FF) else Color(0xFFFF9A82)
                                Surface(Modifier.size(40.dp), shape = CircleShape, color = iconTint.copy(alpha = .14f)) {
                                    Box(contentAlignment = Alignment.Center) { Icon(billIcon, null, tint = iconTint, modifier = Modifier.size(21.dp)) }
                                }
                                Column(Modifier.weight(1f).padding(horizontal = 13.dp)) {
                                    Text(row.bill.name, color = foreground, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("Due on ${row.bill.dueDay} ${monthAbbreviation(state.selectedDate.monthValue)}", color = muted, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                                }
                                Text(row.bill.amountMinor.formatAsCurrency(), color = foreground, style = if (compactWidth) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                            if (index < minOf(2, bills.rows.size - 1)) HorizontalDivider(Modifier.padding(start = 65.dp, end = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .38f))
                        }
                    }
                }
            }
        }

        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = horizontalInset).padding(top = sectionGap + 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Top Spending", Modifier.weight(1f), color = foreground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onMonthClick, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("This Month  ⌄") }
                }
                if (state.categorySpends.isEmpty()) {
                    Text("Your category spending will appear here", color = muted)
                } else {
                    state.categorySpends.take(5).forEach { CategoryProgressRow(it, Modifier.fillMaxWidth()) }
                }
            }
        }
    }
}

@Composable
private fun FinanceWaveBackground(isLight: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val darkBase = Color(0xFF080913)
        val lightBase = Color(0xFFFFF7F3)
        drawRect(if (isLight) lightBase else darkBase)
        val wave = Path().apply {
            moveTo(0f, h * .43f)
            cubicTo(w * .16f, h * .68f, w * .29f, h * .88f, w * .52f, h * .88f)
            cubicTo(w * .78f, h * .88f, w * .88f, h * .68f, w, h * .42f)
            lineTo(w, 0f)
            lineTo(0f, 0f)
            close()
        }
        drawPath(
            wave,
            Brush.verticalGradient(
                if (isLight) listOf(Color(0xFF7C1325), Color(0xFFD52D24), Color(0xFFFF6B38))
                else listOf(Color(0xFF150B1A), Color(0xFF4B0818), Color(0xFFB30F22), Color(0xFFFF481C)),
                startY = 0f,
                endY = h * .85f,
            ),
        )
        val line = Path().apply {
            moveTo(0f, h * .43f)
            cubicTo(w * .16f, h * .68f, w * .29f, h * .88f, w * .52f, h * .88f)
            cubicTo(w * .78f, h * .88f, w * .88f, h * .68f, w, h * .42f)
        }
        drawPath(line, Brush.horizontalGradient(listOf(Color(0xFFFF6B32), Color(0xFFFFA33D), Color(0xFFFF4A2C))), style = Stroke(width = 15f), alpha = .12f)
        drawPath(line, Brush.horizontalGradient(listOf(Color(0xFFFF6B32), Color(0xFFFFC05A), Color(0xFFFF4A2C))), style = Stroke(width = 5f), alpha = .72f)
        drawPath(line, Color(0xFFFFB04B), style = Stroke(width = 1.5f), alpha = .9f)
    }
}

@Composable
private fun Metric(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, modifier: Modifier) {
    Column(modifier.padding(vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(23.dp))
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 1, softWrap = false)
        Text(value, color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, fontSize = metricFontSize)
    }
}
@Composable private fun MetricDivider() { Box(Modifier.width(1.dp).height(60.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = .42f))) }
private fun monthAbbreviation(month: Int) = listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec").getOrElse(month-1){" "}
