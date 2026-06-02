package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.Category
import com.example.ui.components.CategoryIcon
import com.example.ui.components.CustomKeyboard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (amount: Double, type: String, categoryId: Long, note: String, dateMillis: Long) -> Unit,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    var amountText by remember { mutableStateOf("0") }
    var transactionType by remember { mutableStateOf("EXPENSE") } // "EXPENSE" or "INCOME"
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var noteText by remember { mutableStateOf("") }
    
    // Auto select first entry
    LaunchedEffect(categories, transactionType) {
        if (selectedCategoryId == null && categories.isNotEmpty()) {
            selectedCategoryId = categories.firstOrNull()?.id
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SophisticatedBg)
            .padding(top = 16.dp)
    ) {
        // Upper action bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SophisticatedSurfaceSec)
            ) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer", tint = PremiumText)
            }

            Text(
                text = "Nouvelle Transaction",
                color = PremiumText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            // Save button
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    val catId = selectedCategoryId
                    if (amount > 0.0 && catId != null) {
                        onSave(amount, transactionType, catId, noteText, System.currentTimeMillis())
                    }
                },
                enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0.0 && selectedCategoryId != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PremiumGold,
                    contentColor = Color.Black,
                    disabledContainerColor = SophisticatedSurfaceSec,
                    disabledContentColor = Color.Gray
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(text = "Enregistrer", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Premium Amount Indicator Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(SophisticatedSurface)
                .border(1.dp, PremiumBorder, RoundedCornerShape(24.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "MONTANT SAISI", fontSize = 10.sp, color = PremiumGold, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$currencySymbol ",
                        color = if (transactionType == "INCOME") EmeraldIncome else CoralExpense,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = amountText,
                        color = PremiumText,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Light
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Transaction Type Segment Switcher (INCOME / EXPENSE)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SophisticatedSurface),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Expenses Tab Option
            val isExpenseSelected = transactionType == "EXPENSE"
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isExpenseSelected) CoralExpense.copy(alpha = 0.15f) else Color.Transparent)
                    .clickable { transactionType = "EXPENSE" },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Dépense",
                    color = if (isExpenseSelected) CoralExpense else Slate400,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            // Income Tab Option
            val isIncomeSelected = transactionType == "INCOME"
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isIncomeSelected) EmeraldIncome.copy(alpha = 0.15f) else Color.Transparent)
                    .clickable { transactionType = "INCOME" },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Revenu",
                    color = if (isIncomeSelected) EmeraldIncome else Slate400,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Note Input Field
        OutlinedTextField(
            value = noteText,
            onValueChange = { noteText = it },
            placeholder = { Text("Note explicative (ex: Supermarché)", color = Slate500, fontSize = 13.sp) },
            leadingIcon = { Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(18.dp)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = PremiumText,
                unfocusedTextColor = PremiumText,
                focusedContainerColor = SophisticatedSurface,
                unfocusedContainerColor = SophisticatedSurface,
                focusedBorderColor = PremiumGold,
                unfocusedBorderColor = PremiumBorder
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Category Choice Grid
        Text(
            text = "CHOISIR UNE CATÉGORIE",
            fontSize = 10.sp,
            color = Slate400,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        
        Spacer(modifier = Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val active = selectedCategoryId == category.id
                val parsedColor = try {
                    Color(android.graphics.Color.parseColor(category.colorHex))
                } catch (e: Exception) {
                    PremiumGold
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (active) SophisticatedSurfaceSec else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (active) PremiumGold.copy(alpha = 0.5f) else Color.Transparent,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { selectedCategoryId = category.id }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CategoryIcon(
                            iconName = category.iconName,
                            backgroundColor = parsedColor,
                            size = 36.dp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = category.name,
                            color = if (active) PremiumText else Slate400,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Tactile Numeric Keyboard bound to entry digits
        CustomKeyboard(
            onKeyPress = { k ->
                if (amountText == "0") {
                    amountText = k
                } else if (amountText.length < 8) {
                    amountText += k
                }
            },
            onBackspace = {
                if (amountText.isNotEmpty() && amountText != "0") {
                    amountText = amountText.dropLast(1)
                    if (amountText.isEmpty()) {
                        amountText = "0"
                    }
                }
            },
            showDecimal = true,
            onDecimalPress = {
                if (!amountText.contains(".")) {
                    amountText += "."
                }
            },
            modifier = Modifier.background(SophisticatedSurface)
        )
    }
}
