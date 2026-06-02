package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.os.Environment
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.FinanceDatabase
import com.example.data.entity.Budget
import com.example.data.entity.Category
import com.example.data.entity.Transaction
import com.example.data.entity.TransactionWithCategory
import com.example.data.repository.FinanceRepository
import com.example.data.security.SecurityManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = FinanceDatabase.getDatabase(application)
    private val repository = FinanceRepository(database.categoryDao(), database.transactionDao(), database.budgetDao())
    val securityManager = SecurityManager(application)

    // UI States
    private val _isUnlocked = MutableStateFlow(!securityManager.hasPin())
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _isSetupCompleted = MutableStateFlow(securityManager.isSetupCompleted)
    val isSetupCompleted: StateFlow<Boolean> = _isSetupCompleted.asStateFlow()

    private val _currencySymbol = MutableStateFlow(securityManager.currencySymbol)
    val currencySymbol: StateFlow<String> = _currencySymbol.asStateFlow()

    private val _isDarkMode = MutableStateFlow(securityManager.isDarkModeEnabled)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _activeBudgetId = MutableStateFlow(securityManager.activeBudgetId)
    val activeBudgetId: StateFlow<Long> = _activeBudgetId.asStateFlow()

    // Database Flows
    val categories: StateFlow<List<Category>> = repository.allCategoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgets: StateFlow<List<Budget>> = repository.allBudgetsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeBudget: StateFlow<Budget?> = combine(repository.allBudgetsFlow, _activeBudgetId) { list: List<Budget>, activeId: Long ->
        list.find { it.id == activeId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allTransactions: StateFlow<List<TransactionWithCategory>> = combine(
        repository.allTransactionsWithCategoryFlow,
        _activeBudgetId
    ) { list: List<TransactionWithCategory>, activeId: Long ->
        list.filter { it.transaction.budgetId == activeId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unfilteredTransactions: StateFlow<List<TransactionWithCategory>> = repository.allTransactionsWithCategoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentTransactions: StateFlow<List<TransactionWithCategory>> = allTransactions.map { list ->
        list.take(5)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Calculations Flow (Balance, Income, Expense)
    val financeSummary = combine(allTransactions, activeBudget) { list: List<TransactionWithCategory>, activeB: Budget? ->
        var income = 0.0
        var expense = 0.0
        list.forEach { item ->
            if (item.transaction.type == "INCOME") {
                income += item.transaction.amount
            } else {
                expense += item.transaction.amount
            }
        }
        val initial = activeB?.initialBalance ?: 0.0
        val balance = initial + income - expense
        FinanceSummary(balance = balance, income = income, expense = expense)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FinanceSummary(0.0, 0.0, 0.0))

    init {
        // Initialize default categories and default budget if none exist
        viewModelScope.launch(Dispatchers.IO) {
            val existing = repository.getAllCategories()
            if (existing.isEmpty()) {
                seedDefaultCategories()
            }
            val existingBudgets = repository.getAllBudgets()
            if (existingBudgets.isEmpty()) {
                repository.insertBudget(com.example.data.entity.Budget(name = "Général", initialBalance = securityManager.initialBalance))
            }
        }
    }

    private suspend fun seedDefaultCategories() {
        val defaults = listOf(
            Category(name = "Alimentation", iconName = "restaurant", colorHex = "#F59E0B", isDefault = true),
            Category(name = "Transport", iconName = "directions_car", colorHex = "#3B82F6", isDefault = true),
            Category(name = "Loisirs", iconName = "sports_esports", colorHex = "#EC4899", isDefault = true),
            Category(name = "Logement", iconName = "home", colorHex = "#6366F1", isDefault = true),
            Category(name = "Santé", iconName = "favorite", colorHex = "#EF4444", isDefault = true),
            Category(name = "Éducation", iconName = "school", colorHex = "#D4AF37", isDefault = true),
            Category(name = "Salaire", iconName = "payments", colorHex = "#10B981", isDefault = true),
            Category(name = "Autres", iconName = "more_horiz", colorHex = "#8B5CF6", isDefault = true)
        )
        repository.insertCategories(defaults)
    }

    // Security Operations
    fun verifyPin(pin: String): Boolean {
        val isValid = securityManager.verifyPin(pin)
        if (isValid) {
            _isUnlocked.value = true
            securityManager.clearBackgroundTime()
        }
        return isValid
    }

    fun lockApp() {
        if (securityManager.hasPin()) {
            _isUnlocked.value = false
        }
    }

    fun checkBackgroundAutoLock() {
        if (securityManager.shouldLockOnForeground()) {
            lockApp()
        } else {
            securityManager.clearBackgroundTime()
        }
    }

    fun setupApp(pin: String, currency: String, initialBal: Double) {
        viewModelScope.launch {
            securityManager.setPin(pin)
            securityManager.currencySymbol = currency
            securityManager.initialBalance = initialBal
            
            withContext(Dispatchers.IO) {
                val existingBudgets = repository.getAllBudgets()
                if (existingBudgets.isNotEmpty()) {
                    val first = existingBudgets.first()
                    repository.updateBudget(first.copy(initialBalance = initialBal))
                } else {
                    repository.insertBudget(com.example.data.entity.Budget(name = "Général", initialBalance = initialBal))
                }
            }
            
            securityManager.isSetupCompleted = true
            _currencySymbol.value = currency
            _isSetupCompleted.value = true
            _isUnlocked.value = true
        }
    }

    fun changePin(oldPin: String, newPin: String): Boolean {
        if (!securityManager.verifyPin(oldPin)) return false
        securityManager.setPin(newPin)
        return true
    }

    fun toggleDarkMode() {
        val newVal = !securityManager.isDarkModeEnabled
        securityManager.isDarkModeEnabled = newVal
        _isDarkMode.value = newVal
    }

    // Budget Operations
    fun selectBudget(budgetId: Long) {
        securityManager.activeBudgetId = budgetId
        _activeBudgetId.value = budgetId
    }

    fun addBudget(name: String, initialBalance: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val id = repository.insertBudget(com.example.data.entity.Budget(name = name, initialBalance = initialBalance))
            withContext(Dispatchers.Main) {
                selectBudget(id)
            }
        }
    }

    fun updateBudget(budget: com.example.data.entity.Budget) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateBudget(budget)
        }
    }

    fun deleteBudget(budget: com.example.data.entity.Budget) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteBudget(budget)
            if (_activeBudgetId.value == budget.id) {
                val remaining = repository.getAllBudgets()
                if (remaining.isNotEmpty()) {
                    withContext(Dispatchers.Main) {
                        selectBudget(remaining.first().id)
                    }
                }
            }
        }
    }

    // Transaction Operations
    fun addTransaction(amount: Double, type: String, categoryId: Long, note: String, dateMillis: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val transaction = Transaction(
                amount = amount,
                type = type, // "INCOME" or "EXPENSE"
                categoryId = categoryId,
                budgetId = _activeBudgetId.value,
                timestamp = dateMillis,
                note = note
            )
            repository.insertTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTransaction(transaction)
        }
    }

    // Category Operations
    fun addCategory(name: String, iconName: String, colorHex: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertCategory(Category(name = name, iconName = iconName, colorHex = colorHex))
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteCategory(category)
        }
    }

    // Export to CSV Functionality (Saved in local Downloads directory)
    suspend fun exportTransactionsToCSV(): File? = withContext(Dispatchers.IO) {
        try {
            val transactionsList = repository.getAllTransactionsWithCategory()
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            
            val csvContent = StringBuilder()
            csvContent.append("ID;Montant;Type;Categorie;Date;Note\n")
            
            for (item in transactionsList) {
                val formattedDate = sdf.format(Date(item.transaction.timestamp))
                val typeFr = if (item.transaction.type == "INCOME") "REVENU" else "DEPENSE"
                val categoryName = item.category?.name ?: "Inconnue"
                csvContent.append(
                    "${item.transaction.id};${item.transaction.amount};$typeFr;$categoryName;$formattedDate;${item.transaction.note}\n"
                )
            }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "Rapport_Depenses_$timestamp.csv"
            
            val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!directory.exists()) {
                directory.mkdirs()
            }
            
            val file = File(directory, fileName)
            FileOutputStream(file).use { fos ->
                fos.write(csvContent.toString().toByteArray())
            }
            
            Log.d("FinanceViewModel", "CSV saved precisely at: ${file.absolutePath}")
            file
        } catch (e: Exception) {
            Log.e("FinanceViewModel", "Failed to export CSV file", e)
            null
        }
    }

    // Local DB Backup Functionality
    suspend fun backupLocalDatabase(): File? = withContext(Dispatchers.IO) {
        try {
            database.close() // Close database to flush write-ahead logging (WAL) safely
            val dbFile = getApplication<Application>().getDatabasePath("finance_database")
            
            val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            if (!directory.exists()) {
                directory.mkdirs()
            }
            
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val backupFile = File(directory, "Finance_DB_Backup_$timestamp.db")
            
            FileInputStream(dbFile).use { fis ->
                FileOutputStream(backupFile).use { fos ->
                    val buffer = ByteArray(1024)
                    var length: Int
                    while (fis.read(buffer).also { length = it } > 0) {
                        fos.write(buffer, 0, length)
                    }
                }
            }
            backupFile
        } catch (e: Exception) {
            Log.e("FinanceViewModel", "DB Backup failed", e)
            null
        }
    }

    // Local DB Restore Functionality
    suspend fun restoreDatabase(backupFile: File): Boolean = withContext(Dispatchers.IO) {
        try {
            database.close() // Close target database safely
            val dbFile = getApplication<Application>().getDatabasePath("finance_database")
            
            FileInputStream(backupFile).use { fis ->
                FileOutputStream(dbFile).use { fos ->
                    val buffer = ByteArray(1024)
                    var length: Int
                    while (fis.read(buffer).also { length = it } > 0) {
                        fos.write(buffer, 0, length)
                    }
                }
            }
            true
        } catch (e: Exception) {
            Log.e("FinanceViewModel", "DB Restore failed", e)
            false
        }
    }
}

data class FinanceSummary(
    val balance: Double,
    val income: Double,
    val expense: Double
)
