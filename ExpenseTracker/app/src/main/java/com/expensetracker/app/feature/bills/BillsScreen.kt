package com.expensetracker.app.feature.bills

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun BillsScreen(viewModel: BillsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()\n    val isDark = MaterialTheme.colorScheme.background == backgroundDark
    var showAdd by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Other") }
    var dueDay by remember { mutableStateOf("1") }

    Column(Modifier.fillMaxSize().background(if (isDark) darkBackground else Color(0xFFF6F8FC)).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Monthly bills", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Recurring commitments, tracked every month", color = if (isDark) darkTextSecondary else Color(0xFF667085))
            }
            IconButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, contentDescription = "Add bill") }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            IconButton(onClick = viewModel::previousMonth) { Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month") }
            Text(state.month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())), modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            IconButton(onClick = viewModel::nextMonth) { Icon(Icons.Default.ChevronRight, contentDescription = "Next month") }
        }
        Surface(shape = RoundedCornerShape(24.dp), color = if (isDark) darkSurface else Color(0xFF0E2147), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("TOTAL RESERVED FOR BILLS", color = Color.White.copy(alpha = .7f))
                Text(state.totalMinor.formatAsCurrency(), color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Text("${state.rows.count { it.paid }} of ${state.rows.size} paid · ${state.paidMinor.formatAsCurrency()} paid", color = Color.White.copy(alpha = .75f))
            }
        }
        if (state.rows.isEmpty()) {
            Text("No recurring bills yet. Add rent, loans, internet, groceries or subscriptions.", modifier = Modifier.padding(top = 28.dp), color = if (isDark) darkTextSecondary else Color(0xFF667085))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 16.dp)) {
                items(state.rows, key = { it.bill.id }) { row ->
                    Surface(shape = RoundedCornerShape(18.dp), color = if (isDark) darkSurface else Color.White, modifier = Modifier.fillMaxWidth()) {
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
