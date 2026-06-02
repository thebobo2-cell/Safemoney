package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.Budget
import com.example.data.entity.TransactionWithCategory
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsScreen(
    budgets: List<Budget>,
    activeBudgetId: Long,
    allTransactions: List<TransactionWithCategory>,
    currency: String,
    onSelectBudget: (Long) -> Unit,
    onAddBudget: (String, Double) -> Unit,
    onUpdateBudget: (Budget) -> Unit,
    onDeleteBudget: (Budget) -> Unit,
    onVerifyPin: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var budgetToEdit by remember { mutableStateOf<Budget?>(null) }
    var budgetToDelete by remember { mutableStateOf<Budget?>(null) }

    // PIN Authentication Flow states
    var showPinPromptForAdd by remember { mutableStateOf(false) }
    var pendingAddName by remember { mutableStateOf("") }
    var pendingAddBalance by remember { mutableStateOf(0.0) }

    var showPinPromptForDelete by remember { mutableStateOf(false) }
    var pendingDeleteBudget by remember { mutableStateOf<Budget?>(null) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(SophisticatedBg),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "PORTEFEUILLES",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PremiumGold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "Gestion des budgets",
                            color = PremiumText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Light
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SophisticatedBg,
                    titleContentColor = PremiumText
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PremiumGold,
                contentColor = Color.Black,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 80.dp) // Margin to prevent overlap with dock bar
                    .size(56.dp)
                    .testTag("add_budget_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Ajouter un budget",
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        containerColor = SophisticatedBg
    ) { innerPadding ->
        
        if (budgets.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Slate500,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Aucun budget créé",
                        color = PremiumText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Cliquez sur le bouton '+' pour en ajouter un nouveau.",
                        color = Slate500,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
            ) {
                items(budgets, key = { it.id }) { budget ->
                    // Calcul du solde actuel du budget
                    val budgetTransactions = allTransactions.filter { it.transaction.budgetId == budget.id }
                    var income = 0.0
                    var expense = 0.0
                    budgetTransactions.forEach { item ->
                        if (item.transaction.type == "INCOME") {
                            income += item.transaction.amount
                        } else {
                            expense += item.transaction.amount
                        }
                    }
                    val currentBalance = budget.initialBalance + income - expense
                    val isActive = budget.id == activeBudgetId

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SophisticatedSurface)
                            .border(
                                width = if (isActive) 1.5.dp else 1.dp,
                                color = if (isActive) PremiumGold else PremiumBorder,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectBudget(budget.id) }
                            .padding(16.dp)
                            .testTag("budget_item_card_${budget.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left active state indicator
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isActive) PremiumGold.copy(alpha = 0.15f) else SophisticatedSurfaceSec),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isActive) Icons.Default.CheckCircle else Icons.Default.List,
                                contentDescription = if (isActive) "Active Budget" else "Inactive Budget",
                                tint = if (isActive) PremiumGold else Slate500,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Middle details
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = budget.name,
                                    color = PremiumText,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isActive) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "ACTIF",
                                        color = PremiumGold,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier
                                            .background(PremiumGold.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Solde : %.2f %s (départ: %.2f)".format(currentBalance, currency, budget.initialBalance),
                                color = if (currentBalance >= 0) EmeraldIncome else CoralExpense,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Right actions (Edit & Delete)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { budgetToEdit = budget },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("budget_item_edit_${budget.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Modifier",
                                    tint = PremiumGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            
                            // Prevent deleting default budget if it's the last one
                            if (budgets.size > 1) {
                                IconButton(
                                    onClick = { budgetToDelete = budget },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("budget_item_delete_${budget.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Supprimer",
                                        tint = CoralExpense,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal to Add Budget
    if (showAddDialog) {
        var newName by remember { mutableStateOf("") }
        var newBalanceText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = "Nouveau budget",
                    color = PremiumText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Nom du portefeuille (Ex: Pro, Perso)", color = Slate400) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PremiumGold,
                            unfocusedBorderColor = PremiumBorder,
                            focusedLabelColor = PremiumGold,
                            unfocusedLabelColor = Slate400,
                            focusedTextColor = PremiumText,
                            unfocusedTextColor = PremiumText
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newBalanceText,
                        onValueChange = { newBalanceText = it },
                        label = { Text("Solde initial ($currency)", color = Slate400) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PremiumGold,
                            unfocusedBorderColor = PremiumBorder,
                            focusedLabelColor = PremiumGold,
                            unfocusedLabelColor = Slate400,
                            focusedTextColor = PremiumText,
                            unfocusedTextColor = PremiumText
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            pendingAddName = newName
                            pendingAddBalance = newBalanceText.toDoubleOrNull() ?: 0.0
                            showAddDialog = false
                            showPinPromptForAdd = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = Color.Black),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("save_budget_button")
                ) {
                    Text("Créer", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Annuler", color = Color.Gray)
                }
            },
            containerColor = SophisticatedSurface,
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Modal to Edit Budget
    budgetToEdit?.let { budget ->
        var editName by remember { mutableStateOf(budget.name) }
        var editBalanceText by remember { mutableStateOf(budget.initialBalance.toString()) }

        AlertDialog(
            onDismissRequest = { budgetToEdit = null },
            title = {
                Text(
                    text = "Modifier le budget",
                    color = PremiumText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Nom du portefeuille", color = Slate400) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PremiumGold,
                            unfocusedBorderColor = PremiumBorder,
                            focusedLabelColor = PremiumGold,
                            unfocusedLabelColor = Slate400,
                            focusedTextColor = PremiumText,
                            unfocusedTextColor = PremiumText
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editBalanceText,
                        onValueChange = { editBalanceText = it },
                        label = { Text("Solde de départ ($currency)", color = Slate400) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PremiumGold,
                            unfocusedBorderColor = PremiumBorder,
                            focusedLabelColor = PremiumGold,
                            unfocusedLabelColor = Slate400,
                            focusedTextColor = PremiumText,
                            unfocusedTextColor = PremiumText
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editName.isNotBlank()) {
                            val balance = editBalanceText.toDoubleOrNull() ?: 0.0
                            onUpdateBudget(budget.copy(name = editName, initialBalance = balance))
                            budgetToEdit = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = Color.Black),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Sauvegarder", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { budgetToEdit = null }) {
                    Text("Annuler", color = Color.Gray)
                }
            },
            containerColor = SophisticatedSurface,
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Modal to Delete Budget
    budgetToDelete?.let { budget ->
        AlertDialog(
            onDismissRequest = { budgetToDelete = null },
            title = {
                Text(
                    text = "Supprimer le budget ?",
                    color = PremiumText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Attention: Cette action supprimera également toutes les transactions associées à '%s'. Cette opération est irréversible.".format(budget.name),
                    color = Slate400,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDeleteBudget = budget
                        budgetToDelete = null
                        showPinPromptForDelete = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralExpense, contentColor = Color.White),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("delete_confirm_button")
                ) {
                    Text("Supprimer", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { budgetToDelete = null }) {
                    Text("Annuler", color = Color.Gray)
                }
            },
            containerColor = SophisticatedSurface,
            shape = RoundedCornerShape(24.dp)
        )
    }

    // PIN Authentication Prompts for Budget creation and deletion
    if (showPinPromptForAdd) {
        PinVerificationDialog(
            onDismiss = {
                showPinPromptForAdd = false
                pendingAddName = ""
                pendingAddBalance = 0.0
            },
            onSuccess = {
                onAddBudget(pendingAddName, pendingAddBalance)
                showPinPromptForAdd = false
                pendingAddName = ""
                pendingAddBalance = 0.0
            },
            onVerifyPin = onVerifyPin,
            title = "Code PIN requis : Ajouter",
            message = "Veuillez entrer votre code PIN de sécurité pour autoriser la création du portefeuille '%s'.".format(pendingAddName)
        )
    }

    pendingDeleteBudget?.let { budget ->
        if (showPinPromptForDelete) {
            PinVerificationDialog(
                onDismiss = {
                    showPinPromptForDelete = false
                    pendingDeleteBudget = null
                },
                onSuccess = {
                    onDeleteBudget(budget)
                    showPinPromptForDelete = false
                    pendingDeleteBudget = null
                },
                onVerifyPin = onVerifyPin,
                title = "Code PIN requis : Supprimer",
                message = "Attention : Vous allez supprimer le portefeuille '%s' avec tout son historique de dépenses. Entrez votre code PIN pour confirmer cette action irréversible.".format(budget.name)
            )
        }
    }
}

@Composable
fun PinVerificationDialog(
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    onVerifyPin: (String) -> Boolean,
    title: String,
    message: String
) {
    var pinText by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, color = PremiumText, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = message, color = Slate400, fontSize = 13.sp)
                OutlinedTextField(
                    value = pinText,
                    onValueChange = { 
                        if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                            pinText = it
                            pinError = false
                        }
                    },
                    label = { Text("Code PIN (4 chiffres)", color = PremiumGold) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (pinError) Color.Red else PremiumGold,
                        unfocusedBorderColor = if (pinError) Color.Red else PremiumBorder,
                        focusedLabelColor = if (pinError) Color.Red else PremiumGold,
                        unfocusedLabelColor = Slate400,
                        focusedTextColor = PremiumText,
                        unfocusedTextColor = PremiumText
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("pin_verify_text_field")
                )
                if (pinError) {
                    Text(text = "Code PIN incorrect.", color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (onVerifyPin(pinText)) {
                        onSuccess()
                    } else {
                        pinError = true
                        pinText = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = Color.Black),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("submit_pin_verify_button")
            ) {
                Text("Valider", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler", color = Color.Gray)
            }
        },
        containerColor = SophisticatedSurface,
        shape = RoundedCornerShape(24.dp)
    )
}

