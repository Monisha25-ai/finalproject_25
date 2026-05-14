package com.example.finalproject.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Listen : Screen("listen", "Listen", Icons.Default.PlayArrow)
    object PoetsCorner : Screen("poets", "Poets", Icons.Default.Face)
}
