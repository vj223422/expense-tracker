package com.expensetracker.app.feature.bills

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.core.theme.backgroundDark
import com.expensetracker.app.core.theme.darkBackground
import com.expensetracker.app.core.theme.darkSurface
import com.expensetracker.app.core.theme.darkTextMuted
import com.expensetracker.app.core.theme.darkTextSecondary
import com.expensetracker.app.core.theme.darkTextPrimary
import com.expensetracker.app.core.theme.darkSuccess
import com.expensetracker.app.core.theme.darkWarning
import org.koin.androidx.compose.koinViewModel
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun BillsScreen(onMenuClick: () -> Unit, viewModel: BillsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isDark = MaterialTheme.colorScheme.background == backgroundDark
    var showAdd by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Other") }
    var dueDay by remember { mutableStateOf("1") }
    var showMonthPicker by remember { mutableStateOf(false) }
    var displayedYear by remember(state.month) { mutableStateOf(state.month.year) }
    val edgeBrush = if (isDark) Brush.linearGradient(listOf(Color(0xFFFFC078).copy(alpha = .72f), Color(0xFF59616B), Color(0xFF3A414A), Color(0xFFD99555).copy(alpha = .58f))) else Brush.linearGradient(listOf(Color(0xFFFFD7A8), Color(0xFFFFFFFF), Color(0xFFE9D9C8), Color(0xFFF2B66F)))

    Column(Modifier.fillMaxSize().background(if (isDark) darkBackground else MaterialTheme.colorScheme.background).statusBarsPadding().padding(20.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMenuClick) { Icon(Icons.Default.Menu, contentDescription = "Open navigation menu") }
            Column(Modifier.weight(1f)) {
                Text("Monthly bills", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Recurring commitments, tracked every month", color = if (isDark) darkTextSecondary else Color(0xFF667085))
            }
            IconButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, contentDescription = "Add bill") }
        }
        Surface(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 16.dp),
            shape = RoundedCornerShape(18.dp),
            color = if (isDark) Color(0xFF22262C) else MaterialTheme.colorScheme.surface,
            border = if (isDark) BorderStroke(1.dp, edgeBrush) else BorderStroke(1.dp, edgeBrush),
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = viewModel::previousMonth) { Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month") }
                Box(
                    modifier = Modifier.weight(1f).clickable { displayedYear = state.month.year; showMonthPicker = true }.padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(state.month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                }
                IconButton(onClick = viewModel::nextMonth) { Icon(Icons.Default.ChevronRight, contentDescription = "Next month") }
            }
        }
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = if (isDark) Color(0xFF22262C) else Color(0xFFFFF0E1),
            border = if (isDark) BorderStroke(1.dp, edgeBrush) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = if (isDark) 8.dp else 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("TOTAL RESERVED FOR BILLS", color = if (isDark) Color.White.copy(alpha = .7f) else Color(0xFF80634A))
                Text(state.totalMinor.formatAsCurrency(), color = if (isDark) Color.White else Color(0xFF38291D), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Text("${state.rows.count { it.paid }} of ${state.rows.size} paid · ${state.paidMinor.formatAsCurrency()} paid", color = if (isDark) Color.White.copy(alpha = .75f) else Color(0xFF80634A))
            }
        }
        if (state.rows.isEmpty()) {
            Text("No recurring bills yet. Add rent, loans, internet, groceries or subscriptions.", modifier = Modifier.padding(top = 28.dp), color = if (isDark) darkTextSecondary else Color(0xFF667085))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 16.dp)) {
                items(state.rows, key = { it.bill.id }) { row ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isDark) Color(0xFF22262C) else Color.White,
                        border = if (isDark) BorderStroke(1.dp, edgeBrush) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = if (isDark) 5.dp else 2.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = row.paid, onCheckedChange = { viewModel.setPaid(row.bill.id, it) })
                            Column(Modifier.weight(1f)) {
                                Text(row.bill.name, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text("${row.bill.category} · Due day ${row.bill.dueDay}", color = if (isDark) darkTextSecondary else Color(0xFF667085), style = MaterialTheme.typography.bodySmall)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(row.bill.amountMinor.formatAsCurrency(), fontWeight = FontWeight.Bold)
                                Text(if (row.paid) "PAID" else "UNPAID", color = if (row.paid) if (isDark) darkSuccess else Color(0xFF18A979) else if (isDark) darkWarning else Color(0xFFCE6B35), style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(onClick = { viewModel.delete(row.bill.id) }) { Icon(Icons.Default.DeleteOutline, contentDescription = "Delete recurring bill") }
                        }
                    }
                }
            }
        }
    }

    if (showMonthPicker) {
        val monthNames = java.time.Month.values().map { it.getDisplayName(TextStyle.FULL, Locale.getDefault()) }
        AlertDialog(
            onDismissRequest = { showMonthPicker = false },
            containerColor = if (isDark) Color(0xFF22262C) else MaterialTheme.colorScheme.surface,
            title = {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(onClick = { displayedYear-- }) { Icon(Icons.Default.ChevronLeft, contentDescription = "Previous year") }
                    Text(displayedYear.toString(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { displayedYear++ }) { Icon(Icons.Default.ChevronRight, contentDescription = "Next year") }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    monthNames.chunked(3).forEachIndexed { rowIndex, rowMonths ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowMonths.forEachIndexed { columnIndex, monthName ->
                                val monthNumber = rowIndex * 3 + columnIndex + 1
                                val selected = displayedYear == state.month.year && monthNumber == state.month.monthValue
                                Surface(
                                    modifier = Modifier.weight(1f).clickable {
                                        viewModel.changeMonth(YearMonth.of(displayedYear, monthNumber))
                                        showMonthPicker = false
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else if (isDark) Color(0xFF292E35) else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (selected) null else if (isDark) BorderStroke(1.dp, edgeBrush) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                ) {
                                    Box(Modifier.padding(vertical = 13.dp, horizontal = 3.dp), contentAlignment = Alignment.Center) {
                                        Text(monthName.take(3), color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showMonthPicker = false }) { Text("Close") } },
        )
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add recurring bill") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Bill name") }, singleLine = true)
                    OutlinedTextField(amount, { amount = it }, label = { Text("Monthly amount (₹)") }, singleLine = true)
                    OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(dueDay, { dueDay = it }, label = { Text("Due day (1–31)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val minor = ((amount.toDoubleOrNull() ?: 0.0) * 100).toLong()
                    viewModel.add(name, category, minor, dueDay.toIntOrNull() ?: 1)
                    name = ""; amount = ""; category = "Other"; dueDay = "1"; showAdd = false
                }) { Text("Save bill") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
