package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.Category
import com.example.data.entity.Transaction
import com.example.data.entity.TransactionWithCategory
import com.example.ui.theme.*
import java.text.DateFormatSymbols
import java.util.*

@Composable
fun HistoryScreen(
    allTransactions: List<TransactionWithCategory>,
    categories: List<Category>,
    currency: String,
    onDeleteTransaction: (Transaction) -> Unit,
    modifier: Modifier = Modifier
) {
    // Filter parameters states
    var selectedType by remember { mutableStateOf("ALL") } // "ALL", "INCOME", "EXPENSE"
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) } // null = All categories
    var selectedMonth by remember { mutableStateOf<Int?>(null) } // null = All months (0-11)
    var selectedYear by remember { mutableStateOf<Int?>(Calendar.getInstance().get(Calendar.YEAR)) } // e.g. 2026

    // Dropdown selectors states
    var showMonthDropdown by remember { mutableStateOf(false) }
    var showYearDropdown by remember { mutableStateOf(false) }

    val months = remember { DateFormatSymbols(Locale.getDefault()).months.take(12) }
    val years = remember { listOf(2027, 2026, 2025, 2024) }

    // Multi-factor filtration logic
    val filteredTransactions = remember(allTransactions, selectedType, selectedCategoryId, selectedMonth, selectedYear) {
        allTransactions.filter { item ->
            val calendar = Calendar.getInstance().apply { timeInMillis = item.transaction.timestamp }
            
            val matchesType = selectedType == "ALL" || item.transaction.type == selectedType
            val matchesCategory = selectedCategoryId == null || item.transaction.categoryId == selectedCategoryId
            val matchesMonth = selectedMonth == null || calendar.get(Calendar.MONTH) == selectedMonth
            val matchesYear = selectedYear == null || calendar.get(Calendar.YEAR) == selectedYear

            matchesType && matchesCategory && matchesMonth && matchesYear
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SophisticatedBg)
    ) {
        
        // Page Title Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "HISTORIQUE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PremiumGold,
                letterSpacing = 1.8.sp
            )
            Text(
                text = "Grand Journal",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PremiumText
            )
        }

        // Dropdown Calendar Filters Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Month Dropdown Trigger
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SophisticatedSurface)
                    .border(1.dp, PremiumBorder, RoundedCornerShape(12.dp))
                    .clickable { showMonthDropdown = true },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = if (selectedMonth == null) "Tous les mois" else months[selectedMonth!!],
                        color = PremiumText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(16.dp))
                }
                
                DropdownMenu(
                    expanded = showMonthDropdown,
                    onDismissRequest = { showMonthDropdown = false },
                    modifier = Modifier.background(SophisticatedSurfaceSec)
                ) {
                    DropdownMenuItem(
                        text = { Text("Tous les mois", color = PremiumText) },
                        onClick = {
                            selectedMonth = null
                            showMonthDropdown = false
                        }
                    )
                    months.forEachIndexed { index, mName ->
                        DropdownMenuItem(
                            text = { Text(mName, color = PremiumText) },
                            onClick = {
                                selectedMonth = index
                                showMonthDropdown = false
                            }
                        )
                    }
                }
            }

            // Year Dropdown Trigger
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SophisticatedSurface)
                    .border(1.dp, PremiumBorder, RoundedCornerShape(12.dp))
                    .clickable { showYearDropdown = true },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = if (selectedYear == null) "Toutes les années" else selectedYear.toString(),
                        color = PremiumText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(16.dp))
                }

                DropdownMenu(
                    expanded = showYearDropdown,
                    onDismissRequest = { showYearDropdown = false },
                    modifier = Modifier.background(SophisticatedSurfaceSec)
                ) {
                    DropdownMenuItem(
                        text = { Text("Toutes les années", color = PremiumText) },
                        onClick = {
                            selectedYear = null
                            showYearDropdown = false
                        }
                    )
                    years.forEach { y ->
                        DropdownMenuItem(
                            text = { Text(y.toString(), color = PremiumText) },
                            onClick = {
                                selectedYear = y
                                showYearDropdown = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Transaction Type Filter Chips Row (Toutes, Revenu, Dépense)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filterTypes = listOf("ALL" to "Toutes", "EXPENSE" to "Dépenses", "INCOME" to "Revenus")
            
            for ((typeCode, label) in filterTypes) {
                val active = selectedType == typeCode
                val badgeColor = when (typeCode) {
                    "EXPENSE" -> CoralExpense
                    "INCOME" -> EmeraldIncome
                    else -> PremiumGold
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(if (active) badgeColor.copy(alpha = 0.15f) else SophisticatedSurface)
                        .border(1.dp, if (active) badgeColor else Color.Transparent, RoundedCornerShape(50.dp))
                        .clickable { selectedType = typeCode },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (active) badgeColor else Slate400,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Category Selection Filter Row
        Text(
            text = "FILTRER PAR CATÉGORIE",
            fontSize = 9.sp,
            color = Slate500,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // "Toutes" Category Chip
            item {
                val isAllSel = selectedCategoryId == null
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isAllSel) PremiumGold.copy(alpha = 0.15f) else SophisticatedSurface)
                        .border(1.dp, if (isAllSel) PremiumGold else PremiumBorder, RoundedCornerShape(10.dp))
                        .clickable { selectedCategoryId = null }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Toutes",
                        color = if (isAllSel) PremiumGold else PremiumText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            items(categories) { cat ->
                val isSelected = selectedCategoryId == cat.id
                val catColor = try {
                    Color(android.graphics.Color.parseColor(cat.colorHex))
                } catch (e: Exception) {
                    PremiumGold
                }

                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) catColor.copy(alpha = 0.15f) else SophisticatedSurface)
                        .border(1.dp, if (isSelected) catColor else PremiumBorder, RoundedCornerShape(10.dp))
                        .clickable { selectedCategoryId = cat.id }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(catColor))
                        Text(
                            text = cat.name,
                            color = if (isSelected) catColor else PremiumText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Journal Items List
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredTransactions.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillParentMaxSize()
                            .padding(bottom = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Slate500, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Aucune transaction correspondante",
                                color = Slate400,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Light
                            )
                        }
                    }
                }
            } else {
                items(filteredTransactions) { item ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        TransactionRow(
                            transactionWithCategory = item,
                            currency = currency,
                            modifier = Modifier.padding(end = 64.dp) // Leave spot for delete tap
                        )
                        
                        // Deluxe Delete Trigger
                        IconButton(
                            onClick = { onDeleteTransaction(item.transaction) },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CoralExpense.copy(alpha = 0.15f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Supprimer",
                                tint = CoralExpense,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
