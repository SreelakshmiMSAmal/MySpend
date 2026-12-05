package com.sreelakshmims.myspend.presentation.debts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sreelakshmims.myspend.domain.model.Debt
import com.sreelakshmims.myspend.domain.model.DebtRepayment
import com.sreelakshmims.myspend.domain.model.DebtStatus
import com.sreelakshmims.myspend.domain.model.DebtSummary
import com.sreelakshmims.myspend.domain.model.DebtType
import com.sreelakshmims.myspend.domain.repository.DebtRepository
import com.sreelakshmims.myspend.util.CurrencyUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DebtsViewModel @Inject constructor(
    private val debtRepository: DebtRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(DebtTab.MONEY_LENT)
    private val _selectedFilter = MutableStateFlow(DebtFilter.ALL)
    private val _selectedSort = MutableStateFlow(DebtSort.NEWEST)
    private val _selectedDebtIdForDetail = MutableStateFlow<Long?>(null)

    private val _showAddEditDebtDialog = MutableStateFlow(false)
    private val _debtToEdit = MutableStateFlow<Debt?>(null)
    private val _showAddRepaymentDialog = MutableStateFlow(false)
    private val _showForgiveConfirmDialog = MutableStateFlow(false)
    private val _showIgnoreConfirmDialog = MutableStateFlow(false)
    private val _showDeleteConfirmDialog = MutableStateFlow(false)
    private val _userMessage = MutableStateFlow<String?>(null)

    private val _uiState = MutableStateFlow(DebtsUiState())
    val uiState: StateFlow<DebtsUiState> = _uiState.asStateFlow()

    init {
        observeDebts()
    }

    private fun observeDebts() {
        combine(
            debtRepository.getAllDebts(),
            _selectedTab,
            _selectedFilter,
            _selectedSort,
            _selectedDebtIdForDetail,
            _showAddEditDebtDialog,
            _debtToEdit,
            _showAddRepaymentDialog,
            _showForgiveConfirmDialog,
            _showIgnoreConfirmDialog,
            _showDeleteConfirmDialog,
            _userMessage
        ) { args ->
            @Suppress("UNCHECKED_CAST")
            val allDebts = args[0] as List<Debt>
            val tab = args[1] as DebtTab
            val filter = args[2] as DebtFilter
            val sort = args[3] as DebtSort
            val detailId = args[4] as Long?
            val showAddEdit = args[5] as Boolean
            val debtToEdit = args[6] as Debt?
            val showRepayment = args[7] as Boolean
            val showForgive = args[8] as Boolean
            val showIgnore = args[9] as Boolean
            val showDelete = args[10] as Boolean
            val message = args[11] as String?

            // Compute Financial Summary
            val lentDebts = allDebts.filter { it.type == DebtType.LENT }
            val borrowedDebts = allDebts.filter { it.type == DebtType.BORROWED }

            val totalLentPaise = lentDebts.sumOf { it.amountPaise }
            val totalBorrowedPaise = borrowedDebts.sumOf { it.amountPaise }
            val totalRepaidToMePaise = lentDebts.sumOf { it.totalRepaidPaise }
            val totalRepaidToOthersPaise = borrowedDebts.sumOf { it.totalRepaidPaise }

            val currentlyOwedToMePaise = lentDebts
                .filter { it.status == DebtStatus.ACTIVE || it.status == DebtStatus.PARTIALLY_PAID }
                .sumOf { it.remainingAmountPaise }

            val currentlyOwedToOthersPaise = borrowedDebts
                .filter { it.status == DebtStatus.ACTIVE || it.status == DebtStatus.PARTIALLY_PAID }
                .sumOf { it.remainingAmountPaise }

            val summary = DebtSummary(
                totalLentPaise = totalLentPaise,
                totalBorrowedPaise = totalBorrowedPaise,
                totalRepaidToMePaise = totalRepaidToMePaise,
                totalRepaidToOthersPaise = totalRepaidToOthersPaise,
                currentlyOwedToMePaise = currentlyOwedToMePaise,
                currentlyOwedToOthersPaise = currentlyOwedToOthersPaise
            )

            // Filter by Tab
            var debtsByTab = when (tab) {
                DebtTab.MONEY_LENT -> allDebts.filter { it.type == DebtType.LENT }
                DebtTab.MONEY_BORROWED -> allDebts.filter { it.type == DebtType.BORROWED }
                DebtTab.ALL -> allDebts
            }

            // Filter by Status
            debtsByTab = when (filter) {
                DebtFilter.ALL -> debtsByTab
                DebtFilter.ACTIVE -> debtsByTab.filter { it.status == DebtStatus.ACTIVE }
                DebtFilter.PARTIALLY_PAID -> debtsByTab.filter { it.status == DebtStatus.PARTIALLY_PAID }
                DebtFilter.SETTLED -> debtsByTab.filter { it.status == DebtStatus.SETTLED }
                DebtFilter.FORGIVEN -> debtsByTab.filter { it.status == DebtStatus.FORGIVEN }
                DebtFilter.IGNORED -> debtsByTab.filter { it.status == DebtStatus.IGNORED }
            }

            // Sort
            val sortedDebts = when (sort) {
                DebtSort.NEWEST -> debtsByTab.sortedByDescending { it.date }
                DebtSort.OLDEST -> debtsByTab.sortedBy { it.date }
                DebtSort.HIGHEST_AMOUNT -> debtsByTab.sortedByDescending { it.amountPaise }
            }

            val selectedDebt = if (detailId != null) allDebts.find { it.id == detailId } else null

            DebtsUiState(
                selectedTab = tab,
                selectedFilter = filter,
                selectedSort = sort,
                summary = summary,
                filteredDebts = sortedDebts,
                selectedDebtForDetail = selectedDebt,
                showAddEditDebtDialog = showAddEdit,
                debtToEdit = debtToEdit,
                showAddRepaymentDialog = showRepayment,
                showForgiveConfirmDialog = showForgive,
                showIgnoreConfirmDialog = showIgnore,
                showDeleteConfirmDialog = showDelete,
                isLoading = false,
                userMessage = message
            )
        }.onEach { newState ->
            _uiState.update { newState }
        }.launchIn(viewModelScope)
    }

    fun onTabSelect(tab: DebtTab) {
        _selectedTab.value = tab
    }

    fun onFilterSelect(filter: DebtFilter) {
        _selectedFilter.value = filter
    }

    fun onSortSelect(sort: DebtSort) {
        _selectedSort.value = sort
    }

    fun onDebtClick(debt: Debt) {
        _selectedDebtIdForDetail.value = debt.id
    }

    fun onDismissDetail() {
        _selectedDebtIdForDetail.value = null
    }

    fun onShowAddDebtDialog() {
        _debtToEdit.value = null
        _showAddEditDebtDialog.value = true
    }

    fun onShowEditDebtDialog(debt: Debt) {
        _debtToEdit.value = debt
        _showAddEditDebtDialog.value = true
    }

    fun onDismissAddEditDebtDialog() {
        _showAddEditDebtDialog.value = false
        _debtToEdit.value = null
    }

    fun saveDebt(
        personName: String,
        type: DebtType,
        amountRupees: Double,
        date: Long,
        note: String?
    ) {
        val trimmedName = personName.trim()
        if (trimmedName.isEmpty()) {
            _userMessage.value = "Please enter person's name."
            return
        }
        if (amountRupees <= 0) {
            _userMessage.value = "Amount must be greater than zero."
            return
        }

        viewModelScope.launch {
            val amountPaise = CurrencyUtils.rupeesToPaise(amountRupees)
            val existing = _debtToEdit.value
            if (existing != null) {
                val updatedDebt = existing.copy(
                    personName = trimmedName,
                    type = type,
                    amountPaise = amountPaise,
                    date = date,
                    note = note
                )
                debtRepository.updateDebt(updatedDebt)
                _userMessage.value = "Debt updated successfully."
            } else {
                val newDebt = Debt(
                    personName = trimmedName,
                    type = type,
                    amountPaise = amountPaise,
                    date = date,
                    note = note,
                    status = DebtStatus.ACTIVE
                )
                debtRepository.insertDebt(newDebt)
                _userMessage.value = "Debt added successfully."
            }
            onDismissAddEditDebtDialog()
        }
    }

    fun onShowAddRepaymentDialog() {
        _showAddRepaymentDialog.value = true
    }

    fun onDismissAddRepaymentDialog() {
        _showAddRepaymentDialog.value = false
    }

    fun addRepayment(amountRupees: Double, repaymentDate: Long, note: String?) {
        val currentDebt = _uiState.value.selectedDebtForDetail ?: return
        if (amountRupees <= 0) {
            _userMessage.value = "Repayment amount must be greater than zero."
            return
        }

        viewModelScope.launch {
            val amountPaise = CurrencyUtils.rupeesToPaise(amountRupees)
            val repayment = DebtRepayment(
                debtId = currentDebt.id,
                amountPaise = amountPaise,
                repaymentDate = repaymentDate,
                note = note
            )
            debtRepository.addRepayment(repayment)
            _userMessage.value = "Repayment recorded successfully."
            onDismissAddRepaymentDialog()
        }
    }

    fun deleteRepayment(repayment: DebtRepayment) {
        viewModelScope.launch {
            debtRepository.deleteRepayment(repayment)
            _userMessage.value = "Repayment deleted."
        }
    }

    fun onShowForgiveDialog() {
        _showForgiveConfirmDialog.value = true
    }

    fun onDismissForgiveDialog() {
        _showForgiveConfirmDialog.value = false
    }

    fun confirmForgiveDebt() {
        val debt = _uiState.value.selectedDebtForDetail ?: return
        viewModelScope.launch {
            debtRepository.updateDebtStatus(debt.id, DebtStatus.FORGIVEN)
            _userMessage.value = "Debt marked as Forgiven."
            onDismissForgiveDialog()
        }
    }

    fun onShowIgnoreDialog() {
        _showIgnoreConfirmDialog.value = true
    }

    fun onDismissIgnoreDialog() {
        _showIgnoreConfirmDialog.value = false
    }

    fun confirmIgnoreDebt() {
        val debt = _uiState.value.selectedDebtForDetail ?: return
        viewModelScope.launch {
            debtRepository.updateDebtStatus(debt.id, DebtStatus.IGNORED)
            _userMessage.value = "Debt marked as Ignored/Written Off."
            onDismissIgnoreDialog()
        }
    }

    fun markDebtAsSettled() {
        val debt = _uiState.value.selectedDebtForDetail ?: return
        viewModelScope.launch {
            debtRepository.updateDebtStatus(debt.id, DebtStatus.SETTLED)
            _userMessage.value = "Debt marked as Settled."
        }
    }

    fun onShowDeleteDialog() {
        _showDeleteConfirmDialog.value = true
    }

    fun onDismissDeleteDialog() {
        _showDeleteConfirmDialog.value = false
    }

    fun confirmDeleteDebt() {
        val debt = _uiState.value.selectedDebtForDetail ?: return
        viewModelScope.launch {
            debtRepository.deleteDebt(debt)
            _userMessage.value = "Debt permanently deleted."
            onDismissDeleteDialog()
            onDismissDetail()
        }
    }

    fun onUserMessageShown() {
        _userMessage.value = null
    }
}
