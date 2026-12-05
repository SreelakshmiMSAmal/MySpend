package com.sreelakshmims.myspend.presentation.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sreelakshmims.myspend.domain.model.Category
import com.sreelakshmims.myspend.domain.repository.CategoryRepository
import com.sreelakshmims.myspend.domain.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow<Category?>(null)
    private val _selectedMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH))
    private val _selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    private val _showMonthYearPicker = MutableStateFlow(false)

    private val _uiState = MutableStateFlow(TransactionsUiState())
    val uiState: StateFlow<TransactionsUiState> = _uiState.asStateFlow()

    init {
        loadTransactions()
    }

    private fun loadTransactions() {
        combine(
            _selectedMonth,
            _selectedYear
        ) { month, year ->
            Pair(month, year)
        }.flatMapLatest { (month, year) ->
            val (startTime, endTime) = getDateRangeForMonth(month, year)
            combine(
                expenseRepository.getExpensesBetweenDates(startTime, endTime),
                categoryRepository.getAllCategories(),
                _selectedCategory,
                _showMonthYearPicker
            ) { expenses, categories, selectedCategory, showPicker ->
                val filteredExpenses = if (selectedCategory != null) {
                    expenses.filter { it.category.id == selectedCategory.id }
                } else {
                    expenses
                }
                val grouped = filteredExpenses.groupBy { 
                    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it.expenseDate))
                }
                TransactionsUiState(
                    groupedExpenses = grouped,
                    categories = categories,
                    selectedCategory = selectedCategory,
                    selectedMonth = month,
                    selectedYear = year,
                    showMonthYearPicker = showPicker,
                    isLoading = false
                )
            }
        }.onEach { newState ->
            _uiState.update { newState }
        }.launchIn(viewModelScope)
    }

    fun onCategorySelect(category: Category?) {
        _selectedCategory.value = category
    }

    fun onPreviousMonth() {
        if (_selectedMonth.value == Calendar.JANUARY) {
            _selectedMonth.value = Calendar.DECEMBER
            _selectedYear.value--
        } else {
            _selectedMonth.value--
        }
    }

    fun onNextMonth() {
        if (_selectedMonth.value == Calendar.DECEMBER) {
            _selectedMonth.value = Calendar.JANUARY
            _selectedYear.value++
        } else {
            _selectedMonth.value++
        }
    }

    fun onMonthYearSelected(month: Int, year: Int) {
        _selectedMonth.value = month
        _selectedYear.value = year
        _showMonthYearPicker.value = false
    }

    fun showMonthYearPicker(show: Boolean) {
        _showMonthYearPicker.value = show
    }

    private fun getDateRangeForMonth(month: Int, year: Int): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.clear()
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis

        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endTime = calendar.timeInMillis

        return Pair(startTime, endTime)
    }
}
