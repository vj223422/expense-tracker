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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.CheckboxDefaults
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
import com.expensetracker.app.core.theme.darkAccent
import com.expensetracker.app.core.theme.darkOutline
import com.expensetracker.app.core.theme.darkSurfaceElevated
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
    val foreground = if (isDark) darkTextPrimary else MaterialTheme.colorScheme.onBackground
    val secondary = if (isDark) darkTextSecondary else MaterialTheme.colorScheme.onSurfaceVariant
    val card = if (isDark) darkSurface else MaterialTheme.colorScheme.surface
    val outline = if (isDark) darkOutline else MaterialTheme.colorScheme.outlineVariant
    val accent = if (isDark) darkAccent else MaterialTheme.colorScheme.primary
    val muted = if (isDark) darkTextMuted else MaterialTheme.colorScheme.onSurfaceVariant

    Column(Modifier.fillMaxSize().background(if (isDark) darkBackground else MaterialTheme.colorScheme.background).statusBarsPadding().padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMenuClick) { Icon(Icons.Default.Menu, contentDescription = "Open navigation menu", tint = foreground) }
            Column(Modifier.weight(1f)) {
                Text("Monthly bills", color = foreground, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Recurring commitments, tracked every month", color = secondary, style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, contentDescription = "Add bill", tint = foreground) }
        }
        Surface(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 14.dp),
            shape = MaterialTheme.shapes.large,
            color = card,
            border = BorderStroke(1.dp, outline),
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = viewModel::previousMonth) { Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month", tint = secondary) }
                Box(
                    modifier = Modifier.weight(1f).clickable { displayedYear = state.month.year; showMonthPicker = true }.padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(state.month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())), fontWeight = FontWeight.SemiBold, color = foreground)
                }
                IconButton(onClick = viewModel::nextMonth) { Icon(Icons.Default.ChevronRight, contentDescription = "Next month", tint = secondary) }
            }
        }
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = card,
            border = BorderStroke(1.dp, outline),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("TOTAL RESERVED FOR BILLS", color = secondary)
                Text(state.totalMinor.formatAsCurrency(), color = foreground, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Text("${state.rows.count { it.paid }} of ${state.rows.size} paid · ${state.paidMinor.formatAsCurrency()} paid", color = secondary)
            }
        }
        if (state.rows.isEmpty()) {
            Text("No recurring bills yet. Add rent, loans, internet, groceries or subscriptions.", modifier = Modifier.padding(top = 28.dp), color = secondary)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 16.dp)) {
                items(state.rows, key = { it.bill.id }) { row ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = card,
                        border = BorderStroke(1.dp, outline),
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = row.paid, onCheckedChange = { viewModel.setPaid(row.bill.id, it) }, colors = CheckboxDefaults.colors(checkedColor = accent, uncheckedColor = muted, checkmarkColor = if (isDark) darkBackground else Color.White))
                            Column(Modifier.weight(1f)) {
                                Text(row.bill.name, fontWeight = FontWeight.SemiBold, color = foreground)
                                Text("${row.bill.category} · Due day ${row.bill.dueDay}", color = secondary, style = MaterialTheme.typography.bodySmall)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(row.bill.amountMinor.formatAsCurrency(), fontWeight = FontWeight.Bold, color = foreground)
                                Text(if (row.paid) "PAID" else "UNPAID", color = if (row.paid) accent else muted, style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(onClick = { viewModel.delete(row.bill.id) }) { Icon(Icons.Default.DeleteOutline, contentDescription = "Delete recurring bill", tint = secondary) }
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
            containerColor = card,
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
                                    color = if (selected) accent else if (isDark) darkSurfaceElevated else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (selected) null else BorderStroke(1.dp, outline),
                                ) {
                                    Box(Modifier.padding(vertical = 13.dp, horizontal = 3.dp), contentAlignment = Alignment.Center) {
                                        Text(monthName.take(3), color = if (selected) (if (isDark) darkBackground else MaterialTheme.colorScheme.onPrimary) else foreground, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showMonthPicker = false }) { Text("Close", color = accent) } },
        )
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add recurring bill", color = foreground) },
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
                }) { Text("Save bill", color = if (isDark) darkBackground else MaterialTheme.colorScheme.onPrimary) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel", color = accent) } }
        )
    }
}
