package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

fun getIconByName(name: String): ImageVector {
    return when (name) {
        "restaurant" -> Icons.Default.Restaurant
        "directions_car" -> Icons.Filled.DirectionsCar
        "lightbulb" -> Icons.Default.Lightbulb
        "movie" -> Icons.Default.Movie
        "shopping_bag" -> Icons.Default.ShoppingBag
        "home" -> Icons.Default.Home
        "fitness_center" -> Icons.Default.FitnessCenter
        "school" -> Icons.Default.School
        "pets" -> Icons.Default.Pets
        else -> Icons.Default.Category
    }
}

fun parseHexColor(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        Color.Gray
    }
}

val PRESET_COLORS = listOf(
    "#2ECC71", // Emerald Green
    "#27AE60", // Dark Emerald
    "#3498DB", // Soft Blue
    "#3F51B5", // Indigo
    "#9B59B6", // Amethyst
    "#FF9800", // Orange
    "#E74C3C", // Red
    "#F1C40F", // Yellow
    "#1ABC9C", // Turquoise
    "#FF6F61", // Coral
    "#E91E63", // Pink
    "#7F8C8D"  // Slate Gray
)

val PRESET_ICONS = listOf(
    "restaurant",
    "directions_car",
    "lightbulb",
    "movie",
    "shopping_bag",
    "home",
    "fitness_center",
    "school",
    "pets",
    "category"
)
