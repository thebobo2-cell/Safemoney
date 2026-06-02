package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.SophisticatedBg
import com.example.ui.theme.SophisticatedSurface
import com.example.ui.viewmodel.FinanceViewModel

class MainActivity : FragmentActivity() {

    private val viewModel: FinanceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
            val isSetupCompleted by viewModel.isSetupCompleted.collectAsStateWithLifecycle()
            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
            
            MyApplicationTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when {
                        !isSetupCompleted -> {
                            OnboardingScreen(
                                onSetupCompleted = { pin, currency, balance ->
                                    viewModel.setupApp(pin, currency, balance)
                                }
                            )
                        }
                        !isUnlocked -> {
                            val isBiometricAvailable = remember { viewModel.securityManager.isBiometricHardwareAvailable() }
                            AuthScreen(
                                onUnlocked = { /* Already handled by verifying PIN in viewmodel state */ },
                                verifyPin = { pin -> viewModel.verifyPin(pin) },
                                isBiometricAvailable = isBiometricAvailable,
                                onTriggerBiometrics = { triggerBiometricAuth() }
                            )
                        }
                        else -> {
                            MainContainer(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.checkBackgroundAutoLock()
    }

    override fun onStop() {
        super.onStop()
        viewModel.securityManager.onAppBackgrounded()
    }

    // Modern android biometric authenticate launcher
    private fun triggerBiometricAuth() {
        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    // Quiet fallback, user can enter PIN code directly
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    viewModel.verifyPin("") // Passing empty to trigger unlock if master biometrics succeeded
                    Toast.makeText(this@MainActivity, "Déverrouillage biométrique réussi", Toast.LENGTH_SHORT).show()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Toast.makeText(this@MainActivity, "Authentification biométrique échouée", Toast.LENGTH_SHORT).show()
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Accès Sécurisé")
            .setSubtitle("Authentifiez-vous pour déverrouiller l'actif")
            .setNegativeButtonText("Saisir PIN")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}

@Composable
fun MainContainer(viewModel: FinanceViewModel) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Home/Dashboard, 1: History, 2: Budgets, 3: Settings
    var showAddSheet by remember { mutableStateOf(false) }

    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val recentTransactions by viewModel.recentTransactions.collectAsStateWithLifecycle()
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()
    val activeBudgetId by viewModel.activeBudgetId.collectAsStateWithLifecycle()
    val unfilteredTransactions by viewModel.unfilteredTransactions.collectAsStateWithLifecycle()
    val summary by viewModel.financeSummary.collectAsStateWithLifecycle()
    val currency by viewModel.currencySymbol.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SophisticatedBg)
    ) {
        // Content Area depending on current selected tab
        when (selectedTab) {
            0 -> DashboardScreen(
                balance = summary.balance,
                income = summary.income,
                expense = summary.expense,
                currency = currency,
                recentTransactions = recentTransactions,
                onSeeAllTransactions = { selectedTab = 1 }
            )
            1 -> HistoryScreen(
                allTransactions = allTransactions,
                categories = categories,
                currency = currency,
                onDeleteTransaction = { tx -> viewModel.deleteTransaction(tx) }
            )
            2 -> BudgetsScreen(
                budgets = budgets,
                activeBudgetId = activeBudgetId,
                allTransactions = unfilteredTransactions,
                currency = currency,
                onSelectBudget = { id -> viewModel.selectBudget(id) },
                onAddBudget = { name, bal -> viewModel.addBudget(name, bal) },
                onUpdateBudget = { b -> viewModel.updateBudget(b) },
                onDeleteBudget = { b -> viewModel.deleteBudget(b) },
                onVerifyPin = { pin -> viewModel.verifyPin(pin) }
            )
            3 -> SettingsScreen(
                categories = categories,
                isDarkMode = isDarkMode,
                onToggleDarkMode = { viewModel.toggleDarkMode() },
                onChangePin = { old, new -> viewModel.changePin(old, new) },
                onAddCategory = { name, icon, col -> viewModel.addCategory(name, icon, col) },
                onDeleteCategory = { cat -> viewModel.deleteCategory(cat) },
                onExportCSV = { viewModel.exportTransactionsToCSV() },
                onBackupDB = { viewModel.backupLocalDatabase() },
                onRestoreDB = { backFile -> viewModel.restoreDatabase(backFile) }
            )
        }

        // Dock-bar floating overlay at the bottom as shown in the visual instruction
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(24.dp)
                .height(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(SophisticatedSurface)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home Selector
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { selectedTab = 0 }
                        .padding(8.dp)
                ) {
                    val active = selectedTab == 0
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Home",
                        tint = if (active) PremiumGold else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(text = "Dashboard", color = if (active) PremiumGold else Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }

                // History Selector
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { selectedTab = 1 }
                        .padding(8.dp)
                ) {
                    val active = selectedTab == 1
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "Stats",
                        tint = if (active) PremiumGold else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(text = "Journal", color = if (active) PremiumGold else Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }

                // Spacer placeholder in raw row to maintain FAB spacing layout
                Spacer(modifier = Modifier.width(56.dp))

                // Budgets Selector
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { selectedTab = 2 }
                        .padding(8.dp)
                ) {
                    val active = selectedTab == 2
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Budgets",
                        tint = if (active) PremiumGold else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(text = "Budgets", color = if (active) PremiumGold else Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }

                // Settings Selector
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { selectedTab = 3 }
                        .padding(8.dp)
                ) {
                    val active = selectedTab == 3
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Paramètres",
                        tint = if (active) PremiumGold else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(text = "Paramètres", color = if (active) PremiumGold else Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            // High-end Floating Center Add FAB button
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-16).dp)
            ) {
                FloatingActionButton(
                    onClick = { showAddSheet = true },
                    shape = CircleShape,
                    containerColor = PremiumGold,
                    contentColor = Color.Black,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Saisir", modifier = Modifier.size(28.dp))
                }
            }
        }

        // Add Transaction drawer slides up
        if (showAddSheet) {
            AddTransactionSheet(
                categories = categories,
                currencySymbol = currency,
                onDismiss = { showAddSheet = false },
                onSave = { amt, type, catId, note, date ->
                    viewModel.addTransaction(amt, type, catId, note, date)
                    showAddSheet = false
                }
            )
        }
    }
}
