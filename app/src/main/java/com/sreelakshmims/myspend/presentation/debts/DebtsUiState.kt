package com.sreelakshmims.myspend.presentation.debts

import com.sreelakshmims.myspend.domain.model.Debt
import com.sreelakshmims.myspend.domain.model.DebtSummary

enum class DebtTab {
    MONEY_LENT,     // Money I Lent (People Owe Me)
    MONEY_BORROWED, // Money I Borrowed (I Owe Others)
    ALL             // All Debts
}

enum class DebtFilter {
    ALL,
    ACTIVE,
    PARTIALLY_PAID,
    SETTLED,
    FORGIVEN,
    IGNORED
}

enum class DebtSort {
    NEWEST,
    OLDEST,
    HIGHEST_AMOUNT
}

data class DebtsUiState(
    val selectedTab: DebtTab = DebtTab.MONEY_LENT,
    val selectedFilter: DebtFilter = DebtFilter.ALL,
    val selectedSort: DebtSort = DebtSort.NEWEST,
    val summary: DebtSummary = DebtSummary(),
    val filteredDebts: List<Debt> = emptyList(),
    val selectedDebtForDetail: Debt? = null,
    val showAddEditDebtDialog: Boolean = false,
    val debtToEdit: Debt? = null,
    val showAddRepaymentDialog: Boolean = false,
    val showForgiveConfirmDialog: Boolean = false,
    val showIgnoreConfirmDialog: Boolean = false,
    val showDeleteConfirmDialog: Boolean = false,
    val isLoading: Boolean = false,
    val userMessage: String? = null
)
