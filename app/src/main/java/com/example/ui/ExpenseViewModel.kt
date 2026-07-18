package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Category
import com.example.data.Expense
import com.example.data.ExpenseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class CategorySpending(
    val category: Category,
    val totalAmount: Double,
    val percentage: Float
)

data class DailySpending(
    val day: Int,
    val amount: Double
)

data class MonthlyStats(
    val totalSpent: Double,
    val categoryTotals: List<CategorySpending>,
    val dailyTrend: List<DailySpending>
)

class ExpenseViewModel(private val repository: ExpenseRepository) : ViewModel() {

    private val _selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _selectedMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH))
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    val allCategories: StateFlow<List<Category>> = repository.allCategories.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentMonthExpenses: StateFlow<List<Expense>> = combine(
        _selectedYear,
        _selectedMonth
    ) { year, month ->
        getPeriodRange(year, month)
    }.flatMapLatest { range ->
        repository.getExpensesForPeriod(range.first, range.second)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val monthlyStats: StateFlow<MonthlyStats> = combine(
        currentMonthExpenses,
        allCategories
    ) { expenses, categories ->
        val total = expenses.sumOf { it.amount }
        
        // Map category name to Category object for O(1) lookups
        val categoryMap = categories.associateBy { it.name }
        val spendMap = expenses.groupBy { it.categoryName }
            .mapValues { (_, expList) -> expList.sumOf { it.amount } }
        
        val categoryTotals = categories.map { category ->
            val amt = spendMap[category.name] ?: 0.0
            val percentage = if (total > 0) ((amt / total) * 100).toFloat() else 0f
            CategorySpending(category, amt, percentage)
        }.filter { it.totalAmount > 0 }.sortedByDescending { it.totalAmount }
        
        // Handle uncategorized expenses where category might have been deleted or doesn't exist anymore
        val knownCategoryNames = categories.map { it.name }.toSet()
        val uncategorizedTotal = expenses.filter { it.categoryName !in knownCategoryNames }.sumOf { it.amount }
        val finalCategoryTotals = if (uncategorizedTotal > 0) {
            val otherCategory = Category("Others", "#9E9E9E", "category")
            val withOthers = categoryTotals.toMutableList()
            val idx = withOthers.indexOfFirst { it.category.name == "Others" }
            if (idx != -1) {
                val existing = withOthers[idx]
                withOthers[idx] = existing.copy(
                    totalAmount = existing.totalAmount + uncategorizedTotal,
                    percentage = (((existing.totalAmount + uncategorizedTotal) / total) * 100).toFloat()
                )
            } else {
                withOthers.add(
                    CategorySpending(
                        otherCategory,
                        uncategorizedTotal,
                        ((uncategorizedTotal / total) * 100).toFloat()
                    )
                )
            }
            withOthers.sortedByDescending { it.totalAmount }
        } else {
            categoryTotals
        }

        // Daily trends
        val calendar = Calendar.getInstance()
        val trendMap = expenses.groupBy {
            calendar.timeInMillis = it.dateMillis
            calendar.get(Calendar.DAY_OF_MONTH)
        }.mapValues { (_, expList) -> expList.sumOf { it.amount } }
        
        calendar.set(Calendar.YEAR, _selectedYear.value)
        calendar.set(Calendar.MONTH, _selectedMonth.value)
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        val dailyTrend = (1..daysInMonth).map { day ->
            DailySpending(day, trendMap[day] ?: 0.0)
        }

        MonthlyStats(total, finalCategoryTotals, dailyTrend)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MonthlyStats(0.0, emptyList(), emptyList())
    )

    fun nextMonth() {
        if (_selectedMonth.value == Calendar.DECEMBER) {
            _selectedMonth.value = Calendar.JANUARY
            _selectedYear.value += 1
        } else {
            _selectedMonth.value += 1
        }
    }

    fun previousMonth() {
        if (_selectedMonth.value == Calendar.JANUARY) {
            _selectedMonth.value = Calendar.DECEMBER
            _selectedYear.value -= 1
        } else {
            _selectedMonth.value -= 1
        }
    }

    fun addExpense(amount: Double, description: String, categoryName: String, dateMillis: Long) {
        viewModelScope.launch {
            repository.insertExpense(Expense(amount = amount, description = description, categoryName = categoryName, dateMillis = dateMillis))
        }
    }

    fun updateExpense(id: Int, amount: Double, description: String, categoryName: String, dateMillis: Long) {
        viewModelScope.launch {
            repository.updateExpense(Expense(id = id, amount = amount, description = description, categoryName = categoryName, dateMillis = dateMillis))
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun addCategory(name: String, colorHex: String, iconName: String) {
        viewModelScope.launch {
            repository.insertCategory(Category(name = name, colorHex = colorHex, iconName = iconName))
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    private fun getPeriodRange(year: Int, month: Int): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.clear()
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val start = calendar.timeInMillis

        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val end = calendar.timeInMillis

        return Pair(start, end)
    }
}

class ExpenseViewModelFactory(private val repository: ExpenseRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExpenseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
