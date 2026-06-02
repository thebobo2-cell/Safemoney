package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CategoryIcon(
    iconName: String,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    fontSize: TextUnit = 18.sp
) {
    val emoji = when (iconName.lowercase()) {
        "restaurant", "alimentation", "food" -> "🛒"
        "directions_car", "transport", "car" -> "🚗"
        "sports_esports", "loisirs", "entertainment", "game" -> "🎮"
        "home", "logement", "house" -> "🏠"
        "favorite", "sante", "health", "medical" -> "🩺"
        "school", "education", "study" -> "🎓"
        "payments", "salaire", "salary", "income" -> "💰"
        "more_horiz", "autres", "other" -> "📦"
        else -> "🍔"
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = emoji,
            fontSize = fontSize
        )
    }
}
