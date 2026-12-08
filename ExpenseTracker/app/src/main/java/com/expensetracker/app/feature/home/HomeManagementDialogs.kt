package com.expensetracker.app.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expensetracker.app.core.theme.darkAccent\nimport com.expensetracker.app.core.theme.darkBackground\nimport com.expensetracker.app.core.theme.darkError\nimport com.expensetracker.app.core.theme.darkSuccess\nimport com.expensetracker.app.core.theme.darkSurface\nimport com.expensetracker.app.core.theme.darkSurfaceElevated\nimport com.expensetracker.app.core.theme.darkTextMuted\nimport com.expensetracker.app.core.theme.darkTextPrimary\nimport com.expensetracker.app.core.theme.darkTextSecondary\nimport com.expensetracker.app.core.theme.darkWarning\nimport com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.core.util.parseAmountToMinorUnits
import com.expensetracker.app.feature.bills.BillRow
import com.expensetracker.app.feature.bills.BillsViewModel
import com.expensetracker.app.feature.budgets.BudgetsViewModel
import org.koin.androidx.compose.koinViewModel
import java.util.Locale

private val DialogOrange = Color(0xFFFF6508)
private val DialogDark = Color(0xFF22262C)
private val DialogLight = Color(0xFFFFFEFD)
private val RowDark = Color(0xFF292E35)
private val RowLight = Color(0xFFFFFFFF)
private val DialogMutedDark = Color(0xFF9295A1)
private val DialogMutedLight = Color(0xFF777985)

@Composable
fun HomeManagementDialogs(
    showBudget: Boolean,
    onDismissBudget: () -> Unit,
    budgetViewModel: BudgetsViewModel = koinViewModel(),
    showBills: Boolean,
    onDismissBills: () -> Unit,
    billsViewModel: BillsViewModel,
    isDark: Boolean,
) {
    val budgetState by budgetViewModel.uiState.collectAsStateWithLifecycle()
    val billState by billsViewModel.state.collectAsStateWithLifecycle()
    if (showBudget) {
        BudgetEditorSheet(
            amountMinor = budgetState.overallLimitMinor,
            isDark = isDark,
            onDismiss = onDismissBudget,
            onSave = { budgetViewModel.onSaveLimit(it); onDismissBudget() },
        )
    }
    if (showBills) {
        RecurringBillsSheet(
            rows = billState.rows,
            monthLabel = billState.month.month.name.lowercase().replaceFirstChar { it.uppercase() } + " " + billState.month.year,
            isDark = isDark,
            onDismiss = onDismissBills,
            onSaveStatuses = { changes -> changes.forEach { (id, paid) -> billsViewModel.setPaid(id, paid) } },
            onAdd = { name, category, amount, due -> billsViewModel.add(name, category, amount, due) },
            onEdit = { id, name, category, amount, due -> billsViewModel.update(id, name, category, amount, due) },
            onDelete = billsViewModel::delete,
        )
    }
}

@Composable
private fun BudgetEditorSheet(amountMinor: Long?, isDark: Boolean, onDismiss: () -> Unit, onSave: (Long) -> Unit) {
    var amount by rememberSaveable(amountMinor) {
        mutableStateOf(amountMinor?.let { String.format(Locale.US, "%.2f", it / 100.0) } ?: "")
    }
    val parsed = amount.parseAmountToMinorUnits()
    val valid = parsed != null && parsed > 0 && amount != (amountMinor?.let { String.format(Locale.US, "%.2f", it / 100.0) } ?: "")
    val surface = if (isDark) darkSurface else DialogLight
    val foreground = if (isDark) darkTextPrimary else Color(0xFF171820)
    val muted = if (isDark) darkTextSecondary else Color(0xFF555762)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = surface,
        scrimColor = Color.Black.copy(alpha = .62f),
        dragHandle = {
            Box(
                Modifier.padding(vertical = 8.dp).size(width = 38.dp, height = 4.dp)
                    .background(muted.copy(alpha = .45f), CircleShape)
            )
        },
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().imePadding()
                .padding(horizontal = 24.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(14.dp), color = if (isDark) darkSuccess else (if (isDark) darkSuccess else Color(0xFF00C853)).copy(alpha = .14f)) {
                    Icon(Icons.Default.AccountBalanceWallet, null, tint = Color(0xFF00C853), modifier = Modifier.padding(12.dp).size(24.dp))
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Edit Budget", color = foreground, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("Set your monthly spending limit", color = muted, fontSize = 13.sp)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = muted)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Monthly Budget", color = foreground, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' }.let { raw -> if (raw.count { it == '.' } <= 1) raw else amount } },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Text("₹", color = foreground, fontWeight = FontWeight.Bold) },
                    placeholder = { Text("Enter amount") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isDark) darkAccent else DialogOrange,
                        unfocusedBorderColor = if (isDark) Color(0xFF3A4048) else Color(0xFFE4E0E2),
                        focusedTextColor = foreground,
                        unfocusedTextColor = foreground,
                        cursorColor = if (isDark) darkAccent else DialogOrange,
                    ),
                )
                Text("This is your total budget for the month.", color = muted, fontSize = 12.sp)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                ) { Text("Cancel", color = muted) }
                Button(
                    onClick = { parsed?.let(onSave) },
                    enabled = valid,
                    modifier = Modifier.weight(1f).height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isDark) darkAccent else DialogOrange),
                    shape = RoundedCornerShape(16.dp),
                ) { Text("Save Budget", color = if (isDark) Color(0xFF21170F) else Color.White) }
            }
        }
    }
}

@Composable
private fun RecurringBillsSheet(
    rows: List<BillRow>,
    monthLabel: String,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onSaveStatuses: (Map<Long, Boolean>) -> Unit,
    onAdd: (String, String, Long, Int) -> Unit,
    onEdit: (Long, String, String, Long, Int) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val draftPaid = remember(monthLabel) { mutableStateMapOf<Long, Boolean>() }
    LaunchedEffect(rows) {
        val activeIds = rows.map { it.bill.id }.toSet()
        draftPaid.keys.toList().filterNot { it in activeIds }.forEach(draftPaid::remove)
        rows.forEach { row -> if (row.bill.id !in draftPaid) draftPaid[row.bill.id] = row.paid }
    }
    var editor by remember { mutableStateOf<BillRow?>(null) }
    var adding by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<BillRow?>(null) }
    val surface = if (isDark) DialogDark else Color(0xFFFFFEFD)
    val rowSurface = if (isDark) darkSurfaceElevated else RowLight
    val foreground = if (isDark) Color(0xFFF7F7FA) else Color(0xFF171820)
    val muted = if (isDark) Color(0xFFC4C5CC) else Color(0xFF555762)
    val paidTotal = rows.sumOf { if (draftPaid[it.bill.id] == true) it.bill.amountMinor else 0L }
    val pendingTotal = rows.sumOf { if (draftPaid[it.bill.id] != true) it.bill.amountMinor else 0L }
    val total = paidTotal + pendingTotal
    val changedStatuses = rows.mapNotNull { row ->
        val draft = draftPaid[row.bill.id] ?: row.paid
        if (draft != row.paid) row.bill.id to draft else null
    }.toMap()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = surface,
        scrimColor = Color.Black.copy(alpha = .62f),
        dragHandle = { Box(modifier = Modifier.padding(vertical = 8.dp).size(width = 38.dp, height = 4.dp).background(muted.copy(alpha = .45f), CircleShape)) },
    ) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(.92f).padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Recurring Bills", color = foreground, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Manage your monthly bills and payment status · $monthLabel", color = muted, fontSize = 12.sp)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close", tint = muted) }
            }
            Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 18.dp).background(if (isDark) Color(0xFF252731) else Color(0xFFF4F1F0), RoundedCornerShape(18.dp)).padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                SummaryMetric("Total Bills", total.formatAsCurrency(), Icons.Default.ReceiptLong, Color(0xFFA855F7), foreground, Modifier.weight(1f))
                SummaryMetric("Paid", paidTotal.formatAsCurrency(), Icons.Default.CheckCircle, if (isDark) Color(0xFF00C853) else Color(0xFF0A9F50), foreground, Modifier.weight(1f))
                SummaryMetric("Pending", pendingTotal.formatAsCurrency(), Icons.Default.Schedule, if (isDark) if (isDark) darkWarning else Color(0xFFFFB020) else Color(0xFFC87500), foreground, Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 10.dp)) {
                Text("Your Bills (${rows.size})", Modifier.weight(1f), color = foreground, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = { adding = true; editor = null }, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, if (isDark) darkAccent else DialogOrange)) {
                    Icon(Icons.Default.Add, null, tint = if (isDark) darkAccent else DialogOrange, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Bill", color = if (isDark) darkAccent else DialogOrange)
                }
            }
            if (rows.isEmpty()) {
                Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.CalendarMonth, null, tint = Color(0xFFA855F7), modifier = Modifier.size(42.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No recurring bills yet", color = foreground, fontWeight = FontWeight.Bold)
                    Text("Add your first bill to track due dates and payments", color = muted, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { adding = true }, colors = ButtonDefaults.buttonColors(containerColor = DialogOrange)) { Text("Add Bill", color = Color.White) }
                }
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
                    items(rows, key = { it.bill.id }) { row ->
                        val paid = draftPaid[row.bill.id] ?: row.paid
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { editor = row; adding = false },
                            shape = RoundedCornerShape(16.dp),
                            color = rowSurface,
                            border = BorderStroke(1.dp, if (isDark) Color(0xFF383A45) else Color(0xFFE4E0E2)),
                            shadowElevation = if (isDark) 1.dp else 2.dp,
                        ) {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = CircleShape, color = Color(0xFFA855F7).copy(alpha = .15f), modifier = Modifier.size(40.dp)) {
                                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.ReceiptLong, null, tint = Color(0xFFA855F7)) }
                                }
                                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                    Text(row.bill.name, color = foreground, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    Text("Due on ${row.bill.dueDay} · ${row.bill.category}", color = muted, fontSize = 12.sp)
                                    Text(if (paid) "✓ Paid" else "◷ Pending", color = if (paid) Color(0xFF00C853) else Color(0xFFFFB020), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(row.bill.amountMinor.formatAsCurrency(), color = foreground, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Checkbox(checked = paid, onCheckedChange = { draftPaid[row.bill.id] = it })
                                }
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) { Text("Cancel") }
                Button(onClick = { onSaveStatuses(changedStatuses); onDismiss() }, enabled = changedStatuses.isNotEmpty(), modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = DialogOrange), shape = RoundedCornerShape(16.dp)) { Text("Save Changes", color = Color.White) }
            }
        }
    }
    if (adding || editor != null) {
        BillEditorDialog(
            initial = editor,
            isDark = isDark,
            onDismiss = { adding = false; editor = null },
            onDelete = { editor?.let { deleteTarget = it }; adding = false; editor = null },
            onSave = { name, category, amount, due ->
                if (editor == null) onAdd(name, category, amount, due) else editor?.let { onEdit(it.bill.id, name, category, amount, due) }
                adding = false; editor = null
            },
        )
    }
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Remove bill?") },
            text = { Text("This will stop future recurring bill tracking. Existing expense transactions are not deleted.") },
            confirmButton = { TextButton(onClick = { onDelete(target.bill.id); deleteTarget = null }) { Text("Remove", color = if (isDark) darkError else Color(0xFFFF5252)) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun SummaryMetric(label: String, amount: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, foreground: Color, modifier: Modifier) {
    Column(modifier.padding(horizontal = 5.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(17.dp))
        Text(label, color = foreground.copy(alpha = .72f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
        Text(amount, color = foreground, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun BillEditorDialog(
    initial: BillRow?,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onSave: (String, String, Long, Int) -> Unit,
) {
    var name by rememberSaveable(initial?.bill?.id) { mutableStateOf(initial?.bill?.name.orEmpty()) }
    var amount by rememberSaveable(initial?.bill?.id) { mutableStateOf(initial?.bill?.amountMinor?.let { String.format(Locale.US, "%.2f", it / 100.0) }.orEmpty()) }
    var category by rememberSaveable(initial?.bill?.id) { mutableStateOf(initial?.bill?.category ?: "Other") }
    var dueDay by rememberSaveable(initial?.bill?.id) { mutableStateOf(initial?.bill?.dueDay?.toString() ?: "1") }
    val parsed = amount.parseAmountToMinorUnits()
    val due = dueDay.toIntOrNull()
    val valid = name.isNotBlank() && parsed != null && parsed > 0 && due != null && due in 1..31
    val foreground = if (isDark) Color(0xFFF7F7FA) else Color(0xFF171820)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) DialogDark else DialogLight,
        shape = RoundedCornerShape(26.dp),
        title = { Text(if (initial == null) "Add Bill" else "Edit Bill", color = foreground, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Bill Name") }, singleLine = true)
                OutlinedTextField(amount, { amount = it.filter { c -> c.isDigit() || c == '.' } }, modifier = Modifier.fillMaxWidth(), label = { Text("Amount (₹)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(category, { category = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Category") }, singleLine = true)
                OutlinedTextField(dueDay, { dueDay = it.filter(Char::isDigit).take(2) }, modifier = Modifier.fillMaxWidth(), label = { Text("Due day (1–31)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                if (!valid && (name.isNotBlank() || amount.isNotBlank() || dueDay != "1")) Text("Enter a name, positive amount and due day from 1 to 31.", color = Color(0xFFFF5252), fontSize = 12.sp)
            }
        },
        confirmButton = { Button(onClick = { parsed?.let { onSave(name.trim(), category.trim().ifBlank { "Other" }, it, due!!) } }, enabled = valid, colors = ButtonDefaults.buttonColors(containerColor = DialogOrange)) { Text("Save Bill", color = Color.White) } },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (initial != null) TextButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, null, tint = Color(0xFFFF5252)); Text("Delete", color = Color(0xFFFF5252)) }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}
