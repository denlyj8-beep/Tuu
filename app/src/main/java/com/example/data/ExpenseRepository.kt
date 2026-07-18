package com.example.data

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val categoryDao: CategoryDao,
    private val expenseDao: ExpenseDao
) {
    val allCategories: Flow<List<Category>> = categoryDao.getAllCategories()
    val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()

    fun getExpensesForPeriod(startMillis: Long, endMillis: Long): Flow<List<Expense>> {
        return expenseDao.getExpensesForPeriod(startMillis, endMillis)
    }

    suspend fun insertExpense(expense: Expense) {
        expenseDao.insertExpense(expense)
    }

    suspend fun updateExpense(expense: Expense) {
        expenseDao.updateExpense(expense)
    }

    suspend fun deleteExpense(expense: Expense) {
        expenseDao.deleteExpense(expense)
    }

    suspend fun insertCategory(category: Category) {
        categoryDao.insertCategory(category)
    }

    suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category)
        // Automatically delete expenses belonging to deleted custom categories
        expenseDao.deleteExpensesByCategory(category.name)
    }
}
