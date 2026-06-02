package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CustomKeyboard
import com.example.ui.theme.*

@Composable
fun OnboardingScreen(
    onSetupCompleted: (pin: String, currency: String, initialBalance: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableStateOf(-3) } // -3 to -1: Intro, 0: PIN Setup, 1: Currency & Initial Balance
    
    // Step 0 State (PIN Setup)
    var setupPinText by remember { mutableStateOf("") }
    val pinLength = 4
    
    // Step 1 State (Currency & Balance)
    var selectedCurrency by remember { mutableStateOf("€") }
    var initialBalanceText by remember { mutableStateOf("0") }
    val currencies = listOf("€", "$", "£", "CDF", "FCFA", "CHF")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SophisticatedBg)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        
        // Welcome and Step Indicator
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(PremiumGold.copy(alpha = 0.1f))
                    .border(1.dp, PremiumGold.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (step < 0) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.ic_logo_transparent),
                        contentDescription = "Logo",
                        tint = PremiumGold,
                        modifier = Modifier.size(36.dp)
                    )
                } else {
                    val icon = if (step == 0) Icons.Default.Star else Icons.Default.Home
                    Icon(
                        imageVector = icon,
                        contentDescription = "Welcome Icon",
                        tint = PremiumGold,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            val headerText = when (step) {
                -3 -> "SÉCURITÉ & CONFIDENTIALITÉ"
                -2 -> "MULTI-PORTESFEUILLES"
                -1 -> "EXPÉRIENCE PREMIUM LOCALE"
                0 -> "Étape 1: Code de sécurité PIN"
                else -> "Étape 2: Devise & Solde de départ"
            }
            Text(
                text = "BIENVENUE SUR SAFEMONEY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PremiumGold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = headerText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Light,
                color = PremiumText,
                textAlign = TextAlign.Center
            )
        }

        AnimatedContent(
            targetState = step,
            transitionSpec = {
                if (targetState > initialState) {
                    (slideInHorizontally(animationSpec = tween(400)) { width -> width } + fadeIn(animationSpec = tween(400))).togetherWith(
                        slideOutHorizontally(animationSpec = tween(400)) { width -> -width } + fadeOut(animationSpec = tween(400))
                    )
                } else {
                    (slideInHorizontally(animationSpec = tween(400)) { width -> -width } + fadeIn(animationSpec = tween(400))).togetherWith(
                        slideOutHorizontally(animationSpec = tween(400)) { width -> width } + fadeOut(animationSpec = tween(400))
                    )
                }
            },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = "onboard_slide"
        ) { currentStep ->
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // STEP -3 to -1: Introductory slides
                if (currentStep < 0) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
                    ) {
                        val description = when (currentStep) {
                            -3 -> "Safemoney stocke l'intégralité de vos informations confidentielles directement dans votre appareil. Zéro cloud, zéro tracker, confidentialité absolue garantie."
                            -2 -> "Gérez vos dépenses personnelles, professionnelles, ou de vacances de manière cloisonnée. Changez de budget en un clic pour charger un tableau de bord et historique réels."
                            else -> "Bénéficiez d'outils haut de gamme : graphiques élégants, exports en fichier CSV, rapports de sauvegarde et sécurité biométrique avancée."
                        }
                        Text(
                            text = description,
                            color = PremiumTextSec,
                            fontSize = 15.sp,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(48.dp))

                        // Dots indicator
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 0 until 3) {
                                val active = (currentStep + 3) == i
                                Box(
                                    modifier = Modifier
                                        .size(width = if (active) 24.dp else 8.dp, height = 8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (active) PremiumGold else Color.Gray.copy(alpha = 0.3f))
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Passer",
                            color = Color.Gray,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { step = 0 }
                                .padding(16.dp)
                        )

                        Button(
                            onClick = { step++ },
                            colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = Color.Black),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text(
                                text = if (currentStep == -1) "Commencer" else "Suivant",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // STEP 0: Set Security PIN Code
                else if (currentStep == 0) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Configurez un code PIN de 4 chiffres pour sécuriser vos données financières locales.",
                            color = Color.Gray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Dot indicators
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            for (i in 0 until pinLength) {
                                val active = i < setupPinText.length
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(if (active) PremiumGold else SophisticatedSurfaceSec)
                                        .border(1.dp, if (active) PremiumGold else Color.Gray.copy(alpha = 0.3f), CircleShape)
                                )
                            }
                        }
                    }

                    CustomKeyboard(
                        onKeyPress = { k ->
                            if (setupPinText.length < pinLength) {
                                setupPinText += k
                                if (setupPinText.length == pinLength) {
                                    step = 1 // Auto-advance to currency and balance
                                }
                            }
                        },
                        onBackspace = {
                            if (setupPinText.isNotEmpty()) {
                                setupPinText = setupPinText.dropLast(1)
                            }
                        }
                    )
                } 
                
                // STEP 1: Set Currency and Initial Balance
                else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    ) {
                        Text(
                            text = "Sélectionnez votre devise de référence et saisissez votre solde bancaire de départ.",
                            color = Color.Gray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(28.dp))
                        
                        // Currencies Horizontal Selector
                        Text(
                            text = "Devise Principale",
                            color = PremiumGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            for (curr in currencies) {
                                val active = selectedCurrency == curr
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (active) PremiumGold else SophisticatedSurface)
                                        .border(1.dp, if (active) PremiumGold else SophisticatedSurfaceSec, RoundedCornerShape(12.dp))
                                        .clickable { selectedCurrency = curr },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = curr,
                                        color = if (active) Color.Black else PremiumText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Solde Initial
                        Text(
                            text = "Solde de départ ($selectedCurrency)",
                            color = PremiumGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(SophisticatedSurfaceSec),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedCurrency,
                                    color = PremiumGold,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = initialBalanceText,
                                    color = PremiumText,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Light,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Done Button
                        Button(
                            onClick = {
                                val balDouble = initialBalanceText.toDoubleOrNull() ?: 0.0
                                onSetupCompleted(setupPinText, selectedCurrency, balDouble)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = Color.Black),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Text(
                                text = "Commencer l'expérience",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Siguiente")
                        }
                    }

                    // Simple Custom Keyboard bound to initialBalance text
                    CustomKeyboard(
                        onKeyPress = { k ->
                            if (initialBalanceText == "0") {
                                initialBalanceText = k
                            } else if (initialBalanceText.length < 9) {
                                initialBalanceText += k
                            }
                        },
                        onBackspace = {
                            if (initialBalanceText.isNotEmpty() && initialBalanceText != "0") {
                                initialBalanceText = initialBalanceText.dropLast(1)
                                if (initialBalanceText.isEmpty()) {
                                    initialBalanceText = "0"
                                }
                            }
                        },
                        showDecimal = true,
                        onDecimalPress = {
                            if (!initialBalanceText.contains(".")) {
                                initialBalanceText += "."
                            }
                        }
                    )
                }
            }
        }
    }
}
