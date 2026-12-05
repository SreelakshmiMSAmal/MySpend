package com.sreelakshmims.myspend.presentation.debts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.sreelakshmims.myspend.domain.model.Debt
import com.sreelakshmims.myspend.domain.model.DebtRepayment
import com.sreelakshmims.myspend.domain.model.DebtStatus
import com.sreelakshmims.myspend.domain.model.DebtSummary
import com.sreelakshmims.myspend.domain.model.DebtType
import com.sreelakshmims.myspend.util.CurrencyUtils
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtsScreen(
    viewModel: DebtsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.onUserMessageShown()
        }
    }

    if (uiState.showAddEditDebtDialog) {
        AddEditDebtDialog(
            debtToEdit = uiState.debtToEdit,
            onDismiss = viewModel::onDismissAddEditDebtDialog,
            onSave = viewModel::saveDebt
        )
    }

    if (uiState.selectedDebtForDetail != null) {
        DebtDetailDialog(
            debt = uiState.selectedDebtForDetail!!,
            onDismiss = viewModel::onDismissDetail,
            onShowAddRepayment = viewModel::onShowAddRepaymentDialog,
            onDeleteRepayment = viewModel::deleteRepayment,
            onShowForgive = viewModel::onShowForgiveDialog,
            onShowIgnore = viewModel::onShowIgnoreDialog,
            onMarkSettled = viewModel::markDebtAsSettled,
            onShowEdit = viewModel::onShowEditDebtDialog,
            onShowDelete = viewModel::onShowDeleteDialog
        )
    }

    if (uiState.showAddRepaymentDialog) {
        AddRepaymentDialog(
            remainingPaise = uiState.selectedDebtForDetail?.unadjustedRemainingAmountPaise ?: 0L,
            onDismiss = viewModel::onDismissAddRepaymentDialog,
            onSave = viewModel::addRepayment
        )
    }

    if (uiState.showForgiveConfirmDialog) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissForgiveDialog,
            title = { Text("Forgive Debt?") },
            text = {
                Text(
                    "Are you sure you want to forgive the remaining amount for ${uiState.selectedDebtForDetail?.personName}? " +
                            "This will set active outstanding balance to ₹0 while preserving original records and repayment history."
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmForgiveDebt) {
                    Text("Forgive Debt", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissForgiveDialog) {
                    Text("Cancel")
                }
            }
        )
    }

    if (uiState.showIgnoreConfirmDialog) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissIgnoreDialog,
            title = { Text("Write Off / Ignore Debt?") },
            text = {
                Text(
                    "Are you sure you want to ignore/write off this debt for ${uiState.selectedDebtForDetail?.personName}? " +
                            "This removes it from active outstanding totals without marking it as repaid."
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmIgnoreDebt) {
                    Text("Ignore Debt", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissIgnoreDialog) {
                    Text("Cancel")
                }
            }
        )
    }

    if (uiState.showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissDeleteDialog,
            title = { Text("Delete Debt Record?") },
            text = {
                Text("Are you sure you want to permanently delete this debt record and all its repayment history? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmDeleteDebt) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissDeleteDialog) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Debt Manager") }, windowInsets = WindowInsets(0, 0, 0, 0)) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::onShowAddDebtDialog,
                icon = { Icon(Icons.Default.Add, contentDescription = "Add Debt") },
                text = { Text("Add Debt") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    DebtOverviewHeader(summary = uiState.summary)
                }

                item {
                    DebtTabSelector(
                        selectedTab = uiState.selectedTab,
                        onTabSelect = viewModel::onTabSelect
                    )
                }

                item {
                    DebtFilterAndSortRow(
                        selectedFilter = uiState.selectedFilter,
                        onFilterSelect = viewModel::onFilterSelect,
                        selectedSort = uiState.selectedSort,
                        onSortSelect = viewModel::onSortSelect
                    )
                }

                if (uiState.filteredDebts.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No debts found in this view.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(uiState.filteredDebts) { debt ->
                        DebtItemCard(
                            debt = debt,
                            onClick = { viewModel.onDebtClick(debt) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtOverviewHeader(summary: DebtSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Financial Debt Summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Currently Owed to Me", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            CurrencyUtils.formatPaiseToRupees(summary.currentlyOwedToMePaise),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Total Lent: ${CurrencyUtils.formatPaiseToRupees(summary.totalLentPaise)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Currently I Owe Others", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            CurrencyUtils.formatPaiseToRupees(summary.currentlyOwedToOthersPaise),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Total Borrowed: ${CurrencyUtils.formatPaiseToRupees(summary.totalBorrowedPaise)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "Repaid to Me: ${CurrencyUtils.formatPaiseToRupees(summary.totalRepaidToMePaise)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Repaid to Others: ${CurrencyUtils.formatPaiseToRupees(summary.totalRepaidToOthersPaise)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun DebtTabSelector(
    selectedTab: DebtTab,
    onTabSelect: (DebtTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        DebtTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .clickable { onTabSelect(tab) },
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(50)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                    val label = when (tab) {
                        DebtTab.MONEY_LENT -> "I Lent"
                        DebtTab.MONEY_BORROWED -> "I Borrowed"
                        DebtTab.ALL -> "All Debts"
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
private fun DebtFilterAndSortRow(
    selectedFilter: DebtFilter,
    onFilterSelect: (DebtFilter) -> Unit,
    selectedSort: DebtSort,
    onSortSelect: (DebtSort) -> Unit
) {
    var showSortMenu by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(DebtFilter.entries.toTypedArray()) { filter ->
                    val selected = selectedFilter == filter
                    val label = when (filter) {
                        DebtFilter.ALL -> "All"
                        DebtFilter.ACTIVE -> "Active"
                        DebtFilter.PARTIALLY_PAID -> "Partial"
                        DebtFilter.SETTLED -> "Settled"
                        DebtFilter.FORGIVEN -> "Forgiven"
                        DebtFilter.IGNORED -> "Ignored"
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterSelect(filter) },
                        label = { Text(label, fontSize = 12.sp) }
                    )
                }
            }

            Box {
                IconButton(onClick = { showSortMenu = true }) {
                    Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort Debts")
                }
                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Newest First") },
                        onClick = { onSortSelect(DebtSort.NEWEST); showSortMenu = false },
                        trailingIcon = { if (selectedSort == DebtSort.NEWEST) Icon(Icons.Default.Check, contentDescription = null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Oldest First") },
                        onClick = { onSortSelect(DebtSort.OLDEST); showSortMenu = false },
                        trailingIcon = { if (selectedSort == DebtSort.OLDEST) Icon(Icons.Default.Check, contentDescription = null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Highest Amount") },
                        onClick = { onSortSelect(DebtSort.HIGHEST_AMOUNT); showSortMenu = false },
                        trailingIcon = { if (selectedSort == DebtSort.HIGHEST_AMOUNT) Icon(Icons.Default.Check, contentDescription = null) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DebtItemCard(
    debt: Debt,
    onClick: () -> Unit
) {
    val dateStr = remember(debt.date) {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(debt.date))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(debt.personName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(dateStr, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DirectionBadge(type = debt.type)
                    StatusBadge(status = debt.status)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Original Amount", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(CurrencyUtils.formatPaiseToRupees(debt.amountPaise), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Remaining Balance", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(
                        CurrencyUtils.formatPaiseToRupees(debt.remainingAmountPaise),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (debt.remainingAmountPaise > 0) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }
            }

            if (!debt.note.isNull_or_Empty()) {
                Text(
                    text = "Note: ${debt.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DirectionBadge(type: DebtType) {
    val isLent = type == DebtType.LENT
    val bg = if (isLent) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
    val color = if (isLent) Color(0xFF2E7D32) else Color(0xFFC62828)
    val text = if (isLent) "LENT" else "BORROWED"

    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun StatusBadge(status: DebtStatus) {
    val (bg, color, text) = when (status) {
        DebtStatus.ACTIVE -> Triple(Color(0xFFE3F2FD), Color(0xFF1565C0), "ACTIVE")
        DebtStatus.PARTIALLY_PAID -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "PARTIAL")
        DebtStatus.SETTLED -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "SETTLED")
        DebtStatus.FORGIVEN -> Triple(Color(0xFFF3E5F5), Color(0xFF7B1FA2), "FORGIVEN")
        DebtStatus.IGNORED -> Triple(Color(0xFFECEFF1), Color(0xFF455A64), "IGNORED")
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AddEditDebtDialog(
    debtToEdit: Debt?,
    onDismiss: () -> Unit,
    onSave: (personName: String, type: DebtType, amountRupees: Double, date: Long, note: String?) -> Unit
) {
    var personName by remember { mutableStateOf(debtToEdit?.personName ?: "") }
    var type by remember { mutableStateOf(debtToEdit?.type ?: DebtType.LENT) }
    var amountText by remember { mutableStateOf(debtToEdit?.let { (it.amountPaise / 100.0).toString() } ?: "") }
    var note by remember { mutableStateOf(debtToEdit?.note ?: "") }
    var selectedDate by remember { mutableLongStateOf(debtToEdit?.date ?: System.currentTimeMillis()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (debtToEdit == null) "Add New Debt" else "Edit Debt") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Direction Selection
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { type = DebtType.LENT },
                        color = if (type == DebtType.LENT) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                            Text("I Lent (Owed to Me)", style = MaterialTheme.typography.labelMedium, color = if (type == DebtType.LENT) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { type = DebtType.BORROWED },
                        color = if (type == DebtType.BORROWED) MaterialTheme.colorScheme.error else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                            Text("I Borrowed (I Owe)", style = MaterialTheme.typography.labelMedium, color = if (type == DebtType.BORROWED) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                OutlinedTextField(
                    value = personName,
                    onValueChange = { personName = it },
                    label = { Text("Person's Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note / Description (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    onSave(personName, type, amount, selectedDate, note.ifEmpty { null })
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun DebtDetailDialog(
    debt: Debt,
    onDismiss: () -> Unit,
    onShowAddRepayment: () -> Unit,
    onDeleteRepayment: (DebtRepayment) -> Unit,
    onShowForgive: () -> Unit,
    onShowIgnore: () -> Unit,
    onMarkSettled: () -> Unit,
    onShowEdit: (Debt) -> Unit,
    onShowDelete: () -> Unit
) {
    val dateStr = remember(debt.date) {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(debt.date))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(debt.personName, style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DirectionBadge(type = debt.type)
                        StatusBadge(status = debt.status)
                    }
                }

                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Original Debt:", style = MaterialTheme.typography.bodyMedium)
                                Text(CurrencyUtils.formatPaiseToRupees(debt.amountPaise), fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Repaid:", style = MaterialTheme.typography.bodyMedium)
                                Text(CurrencyUtils.formatPaiseToRupees(debt.totalRepaidPaise), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            HorizontalDivider()
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Remaining Balance:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(CurrencyUtils.formatPaiseToRupees(debt.remainingAmountPaise), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Date: $dateStr", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        if (!debt.note.isNull_or_Empty()) {
                            Text("Note: ${debt.note}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                // Repayment Actions
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (debt.status == DebtStatus.ACTIVE || debt.status == DebtStatus.PARTIALLY_PAID) {
                            Button(
                                onClick = onShowAddRepayment,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Payment, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Record Repayment")
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = onShowForgive,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Forgive", fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = onShowIgnore,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Write Off", fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = onMarkSettled,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Settled", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Repayment History Section
                item {
                    Text("Repayment History (${debt.repayments.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }

                if (debt.repayments.isEmpty()) {
                    item {
                        Text("No repayments recorded yet.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                } else {
                    items(debt.repayments) { repayment ->
                        val rDate = remember(repayment.repaymentDate) {
                            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(repayment.repaymentDate))
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(CurrencyUtils.formatPaiseToRupees(repayment.amountPaise), fontWeight = FontWeight.Bold)
                                    Text(rDate, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    if (!repayment.note.isNull_or_Empty()) {
                                        Text(repayment.note ?: "", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                IconButton(onClick = { onDeleteRepayment(repayment) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Repayment", tint = Color.Gray, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                // Edit / Delete Actions
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { onShowEdit(debt) }) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit Debt")
                        }
                        TextButton(onClick = onShowDelete) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
private fun AddRepaymentDialog(
    remainingPaise: Long,
    onDismiss: () -> Unit,
    onSave: (amountRupees: Double, date: Long, note: String?) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Repayment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Remaining Balance: ${CurrencyUtils.formatPaiseToRupees(remainingPaise)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Repayment Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note / Reference (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    onSave(amount, System.currentTimeMillis(), note.ifEmpty { null })
                }
            ) {
                Text("Save Repayment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun String?.isNull_or_Empty(): Boolean = this == null || this.isEmpty()
