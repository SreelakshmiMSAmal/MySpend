package com.sreelakshmims.myspend

import com.sreelakshmims.myspend.data.local.dao.DailySpendingPoint
import com.sreelakshmims.myspend.domain.model.Category
import com.sreelakshmims.myspend.domain.model.CategorySummary
import com.sreelakshmims.myspend.domain.model.Expense
import com.sreelakshmims.myspend.domain.model.NecessityLevel
import com.sreelakshmims.myspend.domain.model.NecessitySummary
import com.sreelakshmims.myspend.domain.model.PaymentMethodSummary
import com.sreelakshmims.myspend.domain.repository.CategoryRepository
import com.sreelakshmims.myspend.domain.repository.ExpenseRepository
import com.sreelakshmims.myspend.presentation.transactions.TransactionsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeExpenseRepository = FakeExpenseRepository()
    private val fakeCategoryRepository = FakeCategoryRepository()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun defaultState_selectsCurrentMonthAndYear() = runTest {
        val viewModel = TransactionsViewModel(fakeExpenseRepository, fakeCategoryRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)

        assertEquals(currentMonth, viewModel.uiState.value.selectedMonth)
        assertEquals(currentYear, viewModel.uiState.value.selectedYear)
        assertFalse(viewModel.uiState.value.showMonthYearPicker)
    }

    @Test
    fun monthNavigation_updatesMonthAndYearCorrectly() = runTest {
        val viewModel = TransactionsViewModel(fakeExpenseRepository, fakeCategoryRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onMonthYearSelected(0, 2026) // Jan 2026
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.selectedMonth)
        assertEquals(2026, viewModel.uiState.value.selectedYear)

        // Previous month from Jan 2026 -> Dec 2025
        viewModel.onPreviousMonth()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(11, viewModel.uiState.value.selectedMonth)
        assertEquals(2025, viewModel.uiState.value.selectedYear)

        // Next month from Dec 2025 -> Jan 2026
        viewModel.onNextMonth()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.selectedMonth)
        assertEquals(2026, viewModel.uiState.value.selectedYear)
    }

    @Test
    fun categoryFilter_combinesWithMonthFilter() = runTest {
        val viewModel = TransactionsViewModel(fakeExpenseRepository, fakeCategoryRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        val categoryFood = Category(id = 1, name = "Food", necessity = NecessityLevel.NECESSITY)
        viewModel.onCategorySelect(categoryFood)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(categoryFood, viewModel.uiState.value.selectedCategory)
    }
}

private class FakeCategoryRepository : CategoryRepository {
    override suspend fun insertCategory(category: Category) {}
    override suspend fun updateCategory(category: Category) {}
    override suspend fun deleteCategory(category: Category) {}
    override fun getAllCategories(): Flow<List<Category>> = flowOf(
        listOf(
            Category(id = 1, name = "Food", necessity = NecessityLevel.NECESSITY),
            Category(id = 2, name = "Books", necessity = NecessityLevel.SEMI_NECESSITY)
        )
    )
    override suspend fun getCategoryById(id: Long): Category? = null
    override suspend fun getCategoryCount(): Int = 2
}

private class FakeExpenseRepository : ExpenseRepository {
    override suspend fun insertExpense(expense: Expense) {}
    override suspend fun updateExpense(expense: Expense) {}
    override suspend fun deleteExpense(expense: Expense) {}
    override suspend fun getExpenseById(id: Long): Expense? = null
    override fun getAllExpenses(): Flow<List<Expense>> = flowOf(emptyList())
    override fun getExpensesBetweenDates(startDate: Long, endDate: Long): Flow<List<Expense>> = flowOf(emptyList())
    override fun getTotalSpentBetweenDates(startDate: Long, endDate: Long): Flow<Long> = flowOf(0L)
    override fun getTotalSpentWOSavings(startDate: Long, endDate: Long): Flow<Long> = flowOf(0L)
    override fun getCategorySummariesBetweenDates(startDate: Long, endDate: Long): Flow<List<CategorySummary>> = flowOf(emptyList())
    override fun getPaymentMethodSummariesBetweenDates(startDate: Long, endDate: Long): Flow<List<PaymentMethodSummary>> = flowOf(emptyList())
    override fun getNecessitySummariesBetweenDates(startDate: Long, endDate: Long): Flow<List<NecessitySummary>> = flowOf(emptyList())
    override fun getDailySpendingTrend(startDate: Long, endDate: Long): Flow<List<DailySpendingPoint>> = flowOf(emptyList())
    override suspend fun deleteExpensesBetweenDates(startDate: Long, endDate: Long): Int = 0
    override suspend fun deleteAllExpenses(): Int = 0
    override suspend fun getExpenseCountBetweenDates(startDate: Long, endDate: Long): Int = 0
    override suspend fun getTotalExpenseCount(): Int = 0
}
