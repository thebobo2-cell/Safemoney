package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CustomKeyboard
import com.example.ui.theme.*

@Composable
fun AuthScreen(
    onUnlocked: () -> Unit,
    verifyPin: (String) -> Boolean,
    isBiometricAvailable: Boolean,
    onTriggerBiometrics: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pinText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val pinLength = 4 // Target PIN length

    LaunchedEffect(pinText) {
        if (pinText.length == pinLength) {
            val success = verifyPin(pinText)
            if (success) {
                onUnlocked()
            } else {
                errorMessage = "Code PIN incorrect"
                pinText = "" // Clear entry
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SophisticatedBg)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // App top identity
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 48.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(PremiumGold.copy(alpha = 0.1f))
                    .border(1.dp, PremiumGold.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_logo_transparent),
                    contentDescription = "Safemoney",
                    tint = PremiumGold,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "COFFRE-FORT SÉCURISÉ",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PremiumGold,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Entrez votre code PIN",
                fontSize = 20.sp,
                fontWeight = FontWeight.Light,
                color = PremiumText
            )
            
            if (errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Dot indicators
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 24.dp)
        ) {
            for (i in 0 until pinLength) {
                val filled = i < pinText.length
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(if (filled) PremiumGold else SophisticatedSurfaceSec)
                        .border(1.dp, if (filled) PremiumGold else Color.Gray.copy(alpha = 0.3f), CircleShape)
                )
            }
        }

        // Keyboard & Biometric Quick Trigger
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isBiometricAvailable) {
                IconButton(
                    onClick = { onTriggerBiometrics() },
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(PremiumGold.copy(alpha = 0.15f))
                        .border(1.dp, PremiumGold.copy(alpha = 0.4f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = "Biométrie",
                        tint = PremiumGold,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            CustomKeyboard(
                onKeyPress = { key ->
                    if (pinText.length < pinLength) {
                        errorMessage = ""
                        pinText += key
                    }
                },
                onBackspace = {
                    if (pinText.isNotEmpty()) {
                        errorMessage = ""
                        pinText = pinText.dropLast(1)
                    }
                }
            )
        }
    }
}
