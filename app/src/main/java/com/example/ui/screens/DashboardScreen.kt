package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.TransactionWithCategory
import com.example.ui.components.CategoryIcon
import com.example.ui.components.ChartSegment
import com.example.ui.components.DonutProgressChart
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    balance: Double,
    income: Double,
    expense: Double,
    currency: String,
    recentTransactions: List<TransactionWithCategory>,
    onSeeAllTransactions: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Generate data segments for the chart based on recent transactions categories (Grouped by Category Name)
    val categorySegments = remember(recentTransactions) {
        val expenseTransactions = recentTransactions.filter { it.transaction.type == "EXPENSE" }
        val categoryTotals = expenseTransactions.groupBy { it.category?.name ?: "Autres" }
            .mapValues { entry -> entry.value.sumOf { it.transaction.amount } }

        categoryTotals.map { (name, total) ->
            // Try to find matching category color, default to slate
            val colorHex = expenseTransactions.firstOrNull { (it.category?.name ?: "Autres") == name }?.category?.colorHex ?: "#64748B"
            val parsedColor = try {
                Color(android.graphics.Color.parseColor(colorHex))
            } catch (e: Exception) {
                PremiumGold
            }
            ChartSegment(label = name, amount = total, color = parsedColor)
        }.sortedByDescending { it.amount }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SophisticatedBg),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 120.dp), // Leaves room for our high-end dock bar
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Upper Title Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MEMBRE PREMIUM",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PremiumGold,
                        letterSpacing = 1.8.sp
                    )
                    Text(
                        text = "Tableau de Bord",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = PremiumText
                    )
                }

                // Fancy Gold Crown ring badge
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SophisticatedSurface)
                        .border(1.dp, PremiumGold.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .border(1.5.dp, PremiumGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(PremiumGold, CircleShape)
                        )
                    }
                }
            }
        }

        // Current Balance & Quick Stats Card
        item {
            val isDark = androidx.compose.material3.MaterialTheme.colorScheme.background == DarkSophisticatedBg || androidx.compose.material3.MaterialTheme.colorScheme.background == Color(0xFF0A0A0A)
            val cardGradient = if (isDark) {
                // Mode sombre : la carte soit grise
                Brush.linearGradient(
                    colors = listOf(Color(0xFF2C2C30), Color(0xFF1E1E22))
                )
            } else {
                // Mode claire : la carte reste en noir
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1A1A1E), Color(0xFF0C0C0E))
                )
            }
            val cardBorder = if (isDark) {
                Color.White.copy(alpha = 0.07f)
            } else {
                Color.White.copy(alpha = 0.12f)
            }
            val subBoxBg = if (isDark) {
                Color.Black.copy(alpha = 0.25f)
            } else {
                Color.White.copy(alpha = 0.07f)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .border(1.dp, cardBorder, RoundedCornerShape(32.dp))
                    .background(cardGradient)
                    .padding(24.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Solde Actuel",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Actif",
                                color = EmeraldIncome,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Stylized big amount string
                    val balanceInt = balance.toInt()
                    val balanceDec = String.format(Locale.getDefault(), "%.2f", balance).substringAfter(".")
                    Row(
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "$currency ",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Light
                        )
                        Text(
                            text = String.format("%,d", balanceInt),
                            color = Color.White,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Light
                        )
                        Text(
                            text = ".$balanceDec",
                            color = PremiumGold.copy(alpha = 0.9f),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Light,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Secondary Sub-boxes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Income
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(subBoxBg)
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "REVENUS",
                                    fontSize = 9.sp,
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "+ $currency ${String.format("%,.2f", income)}",
                                    color = EmeraldIncome,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Expense
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(subBoxBg)
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "DÉPENSES",
                                    fontSize = 9.sp,
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "- $currency ${String.format("%,.2f", expense)}",
                                    color = CoralExpense,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Charts & Breakdowns Segment
        item {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Dépenses par catégorie",
                        color = PremiumTextSec,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Statistiques",
                        color = PremiumGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { onSeeAllTransactions() }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Donut Canvas Chart on the left
                    DonutProgressChart(
                        segments = categorySegments,
                        modifier = Modifier.size(100.dp)
                    )

                    // Details Column list on the right
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (categorySegments.isEmpty()) {
                            Text(
                                text = "Aucune dépense ce mois-ci",
                                color = Slate400,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Light,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        } else {
                            categorySegments.take(3).forEach { segment ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(segment.color)
                                        )
                                        Text(
                                            text = segment.label,
                                            color = PremiumTextSec,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "$currency ${String.format("%.0f", segment.amount)}",
                                        color = PremiumText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Activity List Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transactions récentes",
                    color = PremiumTextSec,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Voir tout",
                    color = PremiumGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onSeeAllTransactions() }
                )
            }
        }

        if (recentTransactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Commencez par ajouter votre première transaction locale sécurisée.",
                        color = Slate400,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Light
                    )
                }
            }
        } else {
            items(recentTransactions.take(5)) { item ->
                TransactionRow(
                    transactionWithCategory = item,
                    currency = currency
                )
            }
        }
    }
}

@Composable
fun TransactionRow(
    transactionWithCategory: TransactionWithCategory,
    currency: String,
    modifier: Modifier = Modifier,
    onDelete: (() -> Unit)? = null
) {
    val transaction = transactionWithCategory.transaction
    val category = transactionWithCategory.category
    
    val catColor = remember(category) {
        try {
            Color(android.graphics.Color.parseColor(category?.colorHex ?: "#8B5CF6"))
        } catch (e: Exception) {
            Color(0xFF8B5CF6)
        }
    }

    val formattedDate = remember(transaction.timestamp) {
        val sdf = SimpleDateFormat("dd MMMM, HH:mm", Locale.getDefault())
        sdf.format(Date(transaction.timestamp))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SophisticatedSurface)
            .border(1.dp, PremiumBorder, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryIcon(
            iconName = category?.iconName ?: "more_horiz",
            backgroundColor = catColor,
            size = 40.dp
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = transaction.note.ifEmpty { category?.name ?: "Autre Opération" },
                color = PremiumText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formattedDate,
                color = Slate500,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }

        val isIncome = transaction.type == "INCOME"
        val prefix = if (isIncome) "+" else "-"
        val amtColor = if (isIncome) EmeraldIncome else CoralExpense

        Text(
            text = "$prefix $currency ${String.format(Locale.getDefault(), "%.2f", transaction.amount)}",
            color = amtColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
