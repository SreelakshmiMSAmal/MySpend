package com.sreelakshmims.myspend.presentation.transactions

import com.sreelakshmims.myspend.domain.model.Category
import com.sreelakshmims.myspend.domain.model.Expense
import java.util.Calendar

data class TransactionsUiState(
    val groupedExpenses: Map<String, List<Expense>> = emptyMap(),
    val categories: List<Category> = emptyList(),
    val selectedCategory: Category? = null,
    val selectedMonth: Int = Calendar.getInstance().get(Calendar.MONTH),
    val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val showMonthYearPicker: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)
