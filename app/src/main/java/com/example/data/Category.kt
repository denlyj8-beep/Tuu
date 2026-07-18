package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey val name: String,
    val colorHex: String,
    val iconName: String
) {
    companion object {
        val DEFAULT_CATEGORIES = listOf(
            Category("Food", "#4CAF50", "restaurant"),       // Green
            Category("Transport", "#2196F3", "directions_car"), // Blue
            Category("Utilities", "#9C27B0", "lightbulb"),      // Purple
            Category("Entertainment", "#FF9800", "movie"),     // Orange
            Category("Shopping", "#E91E63", "shopping_bag"),    // Pink
            Category("Others", "#9E9E9E", "category")           // Gray
        )
    }
}
