package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconName: String, // e.g. "shopping_cart", "restaurant", "directions_car", etc.
    val colorHex: String, // Hex string representation
    val isDefault: Boolean = false
)
