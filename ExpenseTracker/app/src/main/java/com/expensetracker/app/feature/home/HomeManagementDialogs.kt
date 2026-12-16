package com.expensetracker.app.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandMore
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expensetracker.app.core.theme.darkAccent
import com.expensetracker.app.core.theme.darkBackground
import com.expensetracker.app.core.theme.darkError
import com.expensetracker.app.core.theme.darkOutline
import com.expensetracker.app.core.theme.darkSuccess
import com.expensetracker.app.core.theme.darkSurface
import com.expensetracker.app.core.theme.darkSurfaceElevated
import com.expensetracker.app.core.theme.darkOnAccent
import com.expensetracker.app.core.theme.darkTextMuted
import com.expensetracker.app.core.theme.darkTextPrimary
import com.expensetracker.app.core.theme.darkTextSecondary
import com.expensetracker.app.core.theme.darkWarning
import com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.core.util.parseAmountToMinorUnits
import com.expensetracker.app.feature.bills.BillRow
import com.expensetracker.app.feature.bills.BillsViewModel
import com.expensetracker.app.feature.budgets.BudgetsViewModel
import org.koin.androidx.compose.koinViewModel
import java.util.Locale

private val DialogOrange = Color(0xFFF28A24)
private val DialogDark = Color(0xFF22262C)
private val DialogLight = Color(0xFFFFF9F3)
private val RowDark = Color(0xFF292E35)
private val RowLight = Color(0xFFFFFFFF)
private val DialogMutedDark = Color(0xFF9295A1)
private val DialogMutedLight = Color(0xFF705F52)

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
                Surface(shape = RoundedCornerShape(14.dp), color = (if (isDark) darkSuccess else Color(0xFF00C853)).copy(alpha = .14f)) {
                    Icon(Icons.Default.AccountBalanceWallet, null, tint = Color(0xFF00C853), modifier = Modifier.padding(12.dp).size(24.dp))
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Edit Opening Balance", color = foreground, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("Set the starting amount in your account", color = muted, fontSize = 13.sp)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = muted)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Opening Balance", color = foreground, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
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
                Text("This amount is your starting balance. Received money and expenses update it automatically.", color = muted, fontSize = 12.sp)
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
                ) { Text("Save Balance", color = if (isDark) Color(0xFF21170F) else Color.White) }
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
    var filter by rememberSaveable { mutableStateOf("All") }

    val surface = if (isDark) darkSurface else Color(0xFFFFF9F3)
    val rowSurface = if (isDark) darkSurfaceElevated else Color.White
    val foreground = if (isDark) darkTextPrimary else Color(0xFF30271F)
    val muted = if (isDark) darkTextSecondary else Color(0xFF806B5B)
    val accent = if (isDark) darkAccent else DialogOrange
    val paidColor = if (isDark) darkSuccess else Color(0xFF25845B)
    val pendingColor = if (isDark) darkWarning else Color(0xFFB96E2D)
    val paidTotal = rows.sumOf { if (draftPaid[it.bill.id] == true) it.bill.amountMinor else 0L }
    val pendingTotal = rows.sumOf { if (draftPaid[it.bill.id] != true) it.bill.amountMinor else 0L }
    val total = paidTotal + pendingTotal
    val paidCount = rows.count { draftPaid[it.bill.id] == true }
    val progress = if (total > 0L) (paidTotal.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    val changedStatuses = rows.mapNotNull { row ->
        val draft = draftPaid[row.bill.id] ?: row.paid
        if (draft != row.paid) row.bill.id to draft else null
    }.toMap()
    val visibleRows = when (filter) {
        "Paid" -> rows.filter { draftPaid[it.bill.id] == true }
        "Pending" -> rows.filter { draftPaid[it.bill.id] != true }
        else -> rows
    }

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
            Modifier.fillMaxWidth().fillMaxHeight(.92f)
                .navigationBarsPadding().padding(horizontal = 20.dp),
        ) {
            // Compact branded header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(15.dp),
                    color = accent.copy(alpha = if (isDark) .16f else .13f),
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CalendarMonth, null, tint = accent, modifier = Modifier.size(25.dp))
                    }
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Recurring Bills", color = foreground, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Manage your monthly bills and payment status", color = muted, fontSize = 12.sp)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, "Close", tint = muted)
                }
            }

            // Month badge — the month remains controlled by the existing Bills state.
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isDark) darkSurfaceElevated else Color(0xFFFFEBD6),
                    border = BorderStroke(
                        1.dp,
                        if (isDark) darkAccent.copy(alpha = .55f) else Color(0xFFF0C99F),
                    ),
                ) {
                    Row(
                        Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Default.CalendarMonth, null, tint = accent, modifier = Modifier.size(18.dp))
                        Text(monthLabel, color = foreground, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Default.ExpandMore, null, tint = muted, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Amount-based payment progress; avoids overstating progress when one large bill is pending.
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = if (isDark) darkSurfaceElevated else Color(0xFFFFF0E1),
                border = BorderStroke(
                    1.dp,
                    if (isDark) Brush.linearGradient(listOf(darkAccent.copy(alpha = .9f), Color(0xFF4A4140), darkAccent.copy(alpha = .45f)))
                    else Brush.linearGradient(listOf(Color(0xFFFFD5AD), Color.White, Color(0xFFEBC7A5))),
                ),
                shadowElevation = if (isDark) 7.dp else 3.dp,
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(15.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(104.dp)) {
                        Canvas(Modifier.fillMaxSize()) {
                            val stroke = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
                            drawArc(
                                color = if (isDark) Color(0xFF454B53) else Color(0xFFE9D9C8),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = stroke,
                            )
                            if (progress > 0f) {
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        listOf(Color(0xFFFFB34D), accent, Color(0xFFFFB34D)),
                                    ),
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    style = stroke,
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${(progress * 100).toInt()}%", color = foreground, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Paid", color = muted, fontSize = 12.sp)
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(total.formatAsCurrency(), color = foreground, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        Text("Total bill amount", color = muted, fontSize = 12.sp)
                        HorizontalDivider(color = muted.copy(alpha = .22f))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.CheckCircle, null, tint = paidColor, modifier = Modifier.size(14.dp))
                                    Text("Paid", color = muted, fontSize = 11.sp)
                                }
                                Text(paidTotal.formatAsCurrency(), color = foreground, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Schedule, null, tint = pendingColor, modifier = Modifier.size(14.dp))
                                    Text("Pending", color = muted, fontSize = 11.sp)
                                }
                                Text(pendingTotal.formatAsCurrency(), color = foreground, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // All / Paid / Pending quick filters
            Row(
                Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 12.dp)
                    .background(if (isDark) darkSurfaceElevated else Color(0xFFF2E5D8), CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                listOf("All", "Paid", "Pending").forEach { option ->
                    val count = when (option) {
                        "Paid" -> paidCount
                        "Pending" -> rows.size - paidCount
                        else -> rows.size
                    }
                    val selected = filter == option
                    Box(
                        Modifier.weight(1f).clip(CircleShape)
                            .background(if (selected) accent else Color.Transparent)
                            .clickable { filter = option }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "$option ($count)",
                            color = if (selected) if (isDark) darkOnAccent else Color.White else foreground,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 9.dp)) {
                Text("Your Bills (${visibleRows.size})", Modifier.weight(1f), color = foreground, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                OutlinedButton(
                    onClick = { adding = true; editor = null },
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(1.dp, accent),
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp),
                ) {
                    Icon(Icons.Default.Add, null, tint = accent, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Bill", color = accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            if (visibleRows.isEmpty()) {
                Column(
                    Modifier.weight(1f).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.Default.ReceiptLong, null, tint = accent, modifier = Modifier.size(42.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(if (rows.isEmpty()) "No recurring bills yet" else "No $filter bills", color = foreground, fontWeight = FontWeight.Bold)
                    Text(
                        if (rows.isEmpty()) "Add your first bill to track due dates and payments" else "Try another filter to see your bills",
                        color = muted,
                        fontSize = 13.sp,
                    )
                    if (rows.isEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { adding = true },
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                        ) { Text("Add Bill", color = if (isDark) darkOnAccent else Color.White) }
                    }
                }
            } else {
                LazyColumn(
                    Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                ) {
                    items(visibleRows, key = { it.bill.id }) { row ->
                        val paid = draftPaid[row.bill.id] == true
                        val billName = row.bill.name
                        val paidBackground = if (isDark) Color(0xFF20352D) else Color(0xFFF0F7E9)
                        val cardBorder = if (isDark) Color(0xFF526B5B) else Color(0xFFE0E8D2)
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { editor = row; adding = false },
                            shape = RoundedCornerShape(20.dp),
                            color = if (paid) paidBackground else rowSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isDark) Brush.linearGradient(listOf(cardBorder, Color(0xFF454B53), darkAccent.copy(alpha = .35f)))
                                else Brush.linearGradient(listOf(Color(0xFFE8D2BD), Color.White, Color(0xFFE8D2BD))),
                            ),
                            shadowElevation = if (isDark) 2.dp else 3.dp,
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                BillBrandMark(billName, row.bill.category, isDark)
                                Column(Modifier.weight(1f).padding(start = 11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(billName, color = foreground, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(
                                        "Due on ${row.bill.dueDay} ${monthLabel.takeWhile { it != ' ' }.take(3)} · ${row.bill.category}",
                                        color = muted,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = (if (paid) paidColor else pendingColor).copy(alpha = if (isDark) .20f else .14f),
                                    ) {
                                        Row(
                                            Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                if (paid) Icons.Default.CheckCircle else Icons.Default.Schedule,
                                                null,
                                                tint = if (paid) paidColor else pendingColor,
                                                modifier = Modifier.size(12.dp),
                                            )
                                            Text(
                                                if (paid) "Paid" else "Pending",
                                                color = if (paid) paidColor else pendingColor,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(row.bill.amountMinor.formatAsCurrency(), color = foreground, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                    Checkbox(
                                        checked = paid,
                                        onCheckedChange = { draftPaid[row.bill.id] = it },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = accent,
                                            uncheckedColor = muted,
                                            checkmarkColor = if (isDark) darkOnAccent else Color.White,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (isDark) darkOutline else Color(0xFFE5C7AB)),
                ) {
                    Text("Cancel", color = foreground, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { onSaveStatuses(changedStatuses); onDismiss() },
                    enabled = changedStatuses.isNotEmpty(),
                    modifier = Modifier.weight(1.2f).height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = if (isDark) darkOnAccent else Color.White,
                        disabledContainerColor = accent.copy(alpha = .35f),
                        disabledContentColor = if (isDark) darkOnAccent.copy(alpha = .7f) else Color.White.copy(alpha = .8f),
                    ),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Changes", fontWeight = FontWeight.Bold, maxLines = 1)
                }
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
                adding = false
                editor = null
            },
        )
    }
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Remove bill?") },
            text = { Text("This will stop future recurring bill tracking. Existing expense transactions are not deleted.") },
            confirmButton = {
                TextButton(onClick = { onDelete(target.bill.id); deleteTarget = null }) {
                    Text("Remove", color = if (isDark) darkError else Color(0xFFD43B42))
                }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } },
        )
    }
}

// Recognizable service marks for common subscriptions; unknown bills fall back to category initials.
@Composable
private fun BillBrandMark(name: String, category: String, isDark: Boolean) {
    val normalized = name.lowercase(Locale.ROOT)
    val brand = when {
        "netflix" in normalized -> Triple(Color(0xFF171717), Color(0xFFE50914), "N")
        "jio" in normalized -> Triple(Color(0xFF0866D9), Color.White, "Jio")
        "spotify" in normalized -> Triple(Color(0xFF1DB954), Color(0xFF101010), "≋")
        "youtube" in normalized -> Triple(Color(0xFFFF0033), Color.White, "▶")
        "prime" in normalized || "amazon" in normalized -> Triple(Color(0xFF172B4D), Color(0xFF54C8F5), "a")
        "hotstar" in normalized || "disney" in normalized -> Triple(Color(0xFF17235A), Color(0xFF8ACBFF), "D+")
        "google" in normalized -> Triple(Color(0xFF4285F4), Color.White, "G")
        "apple" in normalized || "icloud" in normalized -> Triple(Color(0xFF4B4B4B), Color.White, "●")
        else -> Triple(
            if (isDark) Color(0xFF493629) else Color(0xFFF2E5D8),
            if (isDark) darkAccent else Color(0xFF806B5B),
            category.take(1).uppercase(Locale.ROOT).ifBlank { "B" },
        )
    }
    Surface(
        modifier = Modifier.size(50.dp),
        shape = RoundedCornerShape(15.dp),
        color = brand.first,
        border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = .10f) else Color.Black.copy(alpha = .05f)),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                brand.third,
                color = brand.second,
                fontSize = if (brand.third.length > 1) 16.sp else 29.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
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
    val foreground = if (isDark) darkTextPrimary else Color(0xFF171820)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) darkSurface else DialogLight,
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
