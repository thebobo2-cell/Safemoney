package com.example.data.repository

import com.example.data.dao.BudgetDao
import com.example.data.dao.CategoryDao
import com.example.data.dao.TransactionDao
import com.example.data.entity.Budget
import com.example.data.entity.Category
import com.example.data.entity.Transaction
import com.example.data.entity.TransactionWithCategory
import kotlinx.coroutines.flow.Flow

class FinanceRepository(
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao
) {
    val allCategoriesFlow: Flow<List<Category>> = categoryDao.getAllCategoriesFlow()
    
    val allTransactionsWithCategoryFlow: Flow<List<TransactionWithCategory>> = 
        transactionDao.getAllTransactionsWithCategoryFlow()

    val allBudgetsFlow: Flow<List<Budget>> = budgetDao.getAllBudgetsFlow()

    fun getRecentTransactionsWithCategoryFlow(limit: Int): Flow<List<TransactionWithCategory>> =
        transactionDao.getRecentTransactionsWithCategoryFlow(limit)

    suspend fun getAllBudgets(): List<Budget> = budgetDao.getAllBudgets()

    suspend fun getBudgetById(id: Long): Budget? = budgetDao.getBudgetById(id)

    suspend fun insertBudget(budget: Budget): Long = budgetDao.insertBudget(budget)

    suspend fun updateBudget(budget: Budget) = budgetDao.updateBudget(budget)

    suspend fun deleteBudget(budget: Budget) = budgetDao.deleteBudget(budget)

    suspend fun getAllCategories(): List<Category> = categoryDao.getAllCategories()
    
    suspend fun getAllTransactionsWithCategory(): List<TransactionWithCategory> =
        transactionDao.getAllTransactionsWithCategory()
    
    suspend fun getCategoryById(id: Long): Category? = categoryDao.getCategoryById(id)

    suspend fun insertCategory(category: Category): Long =
        categoryDao.insertCategory(category)

    suspend fun insertCategories(categories: List<Category>): List<Long> =
        categoryDao.insertCategories(categories)

    suspend fun deleteCategory(category: Category) =
        categoryDao.deleteCategory(category)

    suspend fun insertTransaction(transaction: Transaction): Long =
        transactionDao.insertTransaction(transaction)

    suspend fun deleteTransaction(transaction: Transaction) =
        transactionDao.deleteTransaction(transaction)

    suspend fun updateTransaction(transaction: Transaction) =
        transactionDao.updateTransaction(transaction)

    suspend fun clearAllData() {
        transactionDao.deleteAllTransactions()
        categoryDao.deleteAllCategories()
        budgetDao.deleteAllBudgets()
    }
}
