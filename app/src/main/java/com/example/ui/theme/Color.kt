package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Sophisticated Dark Premium Theme Palette (Base colors)
val DarkSophisticatedBg = Color(0xFF0A0A0A)
val DarkSophisticatedSurface = Color(0xFF161616)
val DarkSophisticatedSurfaceSec = Color(0xFF252525)

// Sophisticated Light Premium Theme Palette (Base colors: matte grey-white & gold)
val LightSophisticatedBg = Color(0xFFE9E9EB)      // Elegant premium light grey-white
val LightSophisticatedSurface = Color(0xFFF3F3F5) // Matte alloy/silver white surface
val LightSophisticatedSurfaceSec = Color(0xFFDDDDDF) // Frame borders and inputs

val PremiumGold = Color(0xFFD4AF37)
val PremiumGoldLight = Color(0xFFF3E5AB) // Mellow golden light tint
val PremiumGoldAlpha = Color(0x22D4AF37) // Translucent glow

val EmeraldIncome = Color(0xFF4ADE80)
val CoralExpense = Color(0xFFF87171)

// General neutral slate tints
val Slate50 = Color(0xFFF8FAFC)
val Slate100 = Color(0xFFF1F5F9)
val Slate300 = Color(0xFFCBD5E1)
val Slate400 = Color(0xFF94A3B8)
val Slate500 = Color(0xFF64748B)
val Slate700 = Color(0xFF334155)
val Slate800 = Color(0xFF1E293B)

// Dynamic Composable color accessors to support both dark mode and "Gris-blanc" light mode dynamically
val SophisticatedBg: Color
    @Composable
    get() = if (androidx.compose.material3.MaterialTheme.colorScheme.background == DarkSophisticatedBg || androidx.compose.material3.MaterialTheme.colorScheme.background == Color(0xFF0A0A0A)) DarkSophisticatedBg else LightSophisticatedBg

val SophisticatedSurface: Color
    @Composable
    get() = if (androidx.compose.material3.MaterialTheme.colorScheme.background == DarkSophisticatedBg || androidx.compose.material3.MaterialTheme.colorScheme.background == Color(0xFF0A0A0A)) DarkSophisticatedSurface else LightSophisticatedSurface

val SophisticatedSurfaceSec: Color
    @Composable
    get() = if (androidx.compose.material3.MaterialTheme.colorScheme.background == DarkSophisticatedBg || androidx.compose.material3.MaterialTheme.colorScheme.background == Color(0xFF0A0A0A)) DarkSophisticatedSurfaceSec else LightSophisticatedSurfaceSec

val PremiumText: Color
    @Composable
    get() = if (androidx.compose.material3.MaterialTheme.colorScheme.background == DarkSophisticatedBg || androidx.compose.material3.MaterialTheme.colorScheme.background == Color(0xFF0A0A0A)) Color.White else Color(0xFF0E0E10)

val PremiumTextSec: Color
    @Composable
    get() = if (androidx.compose.material3.MaterialTheme.colorScheme.background == DarkSophisticatedBg || androidx.compose.material3.MaterialTheme.colorScheme.background == Color(0xFF0A0A0A)) Slate400 else Slate700

val PremiumBorder: Color
    @Composable
    get() = if (androidx.compose.material3.MaterialTheme.colorScheme.background == DarkSophisticatedBg || androidx.compose.material3.MaterialTheme.colorScheme.background == Color(0xFF0A0A0A)) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.08f)

