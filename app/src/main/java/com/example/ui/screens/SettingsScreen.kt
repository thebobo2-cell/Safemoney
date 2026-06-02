package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.Category
import com.example.ui.components.CategoryIcon
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    categories: List<Category>,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onChangePin: (oldPin: String, newPin: String) -> Boolean,
    onAddCategory: (name: String, icon: String, colorHex: String) -> Unit,
    onDeleteCategory: (Category) -> Unit,
    onExportCSV: suspend () -> File?,
    onBackupDB: suspend () -> File?,
    onRestoreDB: suspend (File) -> Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // PIN Change form state
    var showPinDialog by remember { mutableStateOf(false) }
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }

    // Category Creation states
    var showCatDialog by remember { mutableStateOf(false) }
    var newCatName by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("restaurant") } // default
    var selectedColorHex by remember { mutableStateOf("#D4AF37") } // default gold

    val availableIcons = listOf(
        "restaurant", "directions_car", "sports_esports", "home",
        "favorite", "school", "payments", "more_horiz"
    )
    val availableColors = listOf("#D4AF37", "#4ADE80", "#F87171", "#F59E0B", "#3B82F6", "#EC4899", "#6366F1", "#8B5CF6")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SophisticatedBg),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Upper Title Header
        item {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    text = "CONFIGURATIONS LOCALES",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = PremiumGold,
                    letterSpacing = 1.8.sp
                )
                Text(
                    text = "Paramètres",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = PremiumText
                )
            }
        }

        // Appearance Row Card
        item {
            SettingsCard(title = "Apparence") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(text = "Thème Sombre", color = PremiumText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Style 'Sophisticated Dark' dorifère", color = Slate500, fontSize = 11.sp)
                        }
                    }
                    Switch(
                        checked = isDarkMode, 
                        onCheckedChange = { onToggleDarkMode() }, 
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = PremiumGold,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = SophisticatedSurfaceSec
                        )
                    )
                }
            }
        }

        // Security settings card
        item {
            SettingsCard(title = "Sécurité & Accès") {
                SettingsActionRow(
                    icon = Icons.Default.Lock,
                    title = "Changer le code PIN",
                    subtitle = "Modifier votre clé d'accès locale",
                    onClick = { showPinDialog = true }
                )
            }
        }

        // CSV Local Export settings card
        item {
            SettingsCard(title = "Rapports & Documents") {
                SettingsActionRow(
                    icon = Icons.Default.Share,
                    title = "Exporter en fichier CSV",
                    subtitle = "Sauvegarder le journal des opérations dans Downloads",
                    onClick = {
                        scope.launch {
                            val exportedFile = onExportCSV()
                            if (exportedFile != null) {
                                Toast.makeText(context, "Succès! Enregistré dans Downloads:\n${exportedFile.name}", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "Échec lors de la génération du CSV local", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )
            }
        }

        // Database Backup Card
        item {
            SettingsCard(title = "Sauvegarde & Restauration") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SettingsActionRow(
                        icon = Icons.Default.Refresh,
                        title = "Sauvegarder la base de données",
                        subtitle = "Sauvegarder le fichier .db dans Documents",
                        onClick = {
                            scope.launch {
                                val backupFile = onBackupDB()
                                if (backupFile != null) {
                                    Toast.makeText(context, "Fichier backup .db créé dans Documents!", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Erreur lors du backup DB", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )

                    Divider(color = PremiumBorder)

                    SettingsActionRow(
                        icon = Icons.Default.Build,
                        title = "Restaurer la base de données",
                        subtitle = "Charger le dernier fichier backup .db disponible",
                        onClick = {
                            scope.launch {
                                // Search for backup db file directly in Documents Directory
                                val documentsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOCUMENTS)
                                val backupFiles = documentsDir.listFiles { _, name -> name.startsWith("Finance_DB_Backup_") && name.endsWith(".db") }
                                
                                val latestBackup = backupFiles?.maxByOrNull { it.lastModified() }
                                if (latestBackup != null) {
                                    val restored = onRestoreDB(latestBackup)
                                    if (restored) {
                                        Toast.makeText(context, "Restauration terminée avec succès!", Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, "Échec de chargement du backup .db", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    Toast.makeText(context, "Aucune sauvegarde DB trouvée dans le dossier Documents", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    )
                }
            }
        }

        // Categories Management Card
        item {
            SettingsCard(title = "Gestion des Catégories") {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Liste des catégories", color = Slate400, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { showCatDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PremiumGold.copy(alpha = 0.15f), contentColor = PremiumGold),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Créer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        categories.forEach { cat ->
                            val parsedColor = try {
                                Color(android.graphics.Color.parseColor(cat.colorHex))
                            } catch (e: Exception) {
                                PremiumGold
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, PremiumBorder, RoundedCornerShape(12.dp))
                                    .background(SophisticatedSurfaceSec)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CategoryIcon(iconName = cat.iconName, backgroundColor = parsedColor, size = 32.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(text = cat.name, color = PremiumText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }

                                if (!cat.isDefault) {
                                    IconButton(
                                        onClick = { onDeleteCategory(cat) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Supprimer", tint = CoralExpense, modifier = Modifier.size(16.dp))
                                    }
                                } else {
                                    Text(text = "Système", color = Slate500, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal PIN Change Dialog
    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Changement Code PIN", color = PremiumText) },
            containerColor = SophisticatedSurface,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Saisissez votre code PIN actuel et configurez votre nouveau code de sécurité.", color = Slate400, fontSize = 12.sp)
                    
                    OutlinedTextField(
                        value = oldPin,
                        onValueChange = { oldPin = it },
                        label = { Text("PIN actuel", color = PremiumGold) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PremiumText, unfocusedTextColor = PremiumText,
                            focusedBorderColor = PremiumGold, unfocusedBorderColor = SophisticatedSurfaceSec
                        )
                    )

                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { newPin = it },
                        label = { Text("Nouveau PIN", color = PremiumGold) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PremiumText, unfocusedTextColor = PremiumText,
                            focusedBorderColor = PremiumGold, unfocusedBorderColor = SophisticatedSurfaceSec
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val success = onChangePin(oldPin, newPin)
                        if (success) {
                            Toast.makeText(context, "Code PIN modifié avec succès!", Toast.LENGTH_SHORT).show()
                            showPinDialog = false
                        } else {
                            Toast.makeText(context, "Erreur: Code PIN actuel incorrect", Toast.LENGTH_LONG).show()
                        }
                        oldPin = ""
                        newPin = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = Color.Black)
                ) {
                    Text("Modifier")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("Annuler", color = Color.Gray)
                }
            }
        )
    }

    // Modal Category Creation Dialog
    if (showCatDialog) {
        AlertDialog(
            onDismissRequest = { showCatDialog = false },
            title = { Text("Créer une Catégorie", color = PremiumText) },
            containerColor = SophisticatedSurface,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = newCatName,
                        onValueChange = { newCatName = it },
                        label = { Text("Nom de la catégorie", color = PremiumGold) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PremiumText, unfocusedTextColor = PremiumText,
                            focusedBorderColor = PremiumGold, unfocusedBorderColor = SophisticatedSurfaceSec
                        )
                    )

                    // Icon choice row
                    Text(text = "Icône visuelle", color = Slate400, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableIcons.take(4).forEach { icon ->
                            val active = selectedIcon == icon
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) PremiumGold.copy(alpha = 0.2f) else SophisticatedSurfaceSec)
                                    .border(1.dp, if (active) PremiumGold else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable { selectedIcon = icon },
                                contentAlignment = Alignment.Center
                            ) {
                                CategoryIcon(iconName = icon, backgroundColor = PremiumGold, size = 24.dp)
                            }
                        }
                    }

                    // Colors choice row
                    Text(text = "Code Couleur", color = Slate400, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableColors.take(4).forEach { colHex ->
                            val active = selectedColorHex == colHex
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(colHex)))
                                    .border(2.dp, if (active) PremiumText else Color.Transparent, CircleShape)
                                    .clickable { selectedColorHex = colHex }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCatName.isNotBlank()) {
                            onAddCategory(newCatName, selectedIcon, selectedColorHex)
                            Toast.makeText(context, "Catégorie créée!", Toast.LENGTH_SHORT).show()
                            showCatDialog = false
                            newCatName = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = Color.Black)
                ) {
                    Text("Créer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCatDialog = false }) {
                    Text("Annuler", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(
            text = title,
            color = Slate400,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, PremiumBorder, RoundedCornerShape(24.dp))
                .background(SophisticatedSurface)
                .padding(20.dp)
        ) {
            content()
        }
    }
}

@Composable
fun SettingsActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, color = PremiumText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text = subtitle, color = Slate500, fontSize = 11.sp)
            }
        }
        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, tint = Slate500, modifier = Modifier.size(16.dp))
    }
}
