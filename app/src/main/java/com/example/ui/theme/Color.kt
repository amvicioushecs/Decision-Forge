package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf

object ThemeConfig {
    var isDarkMode by mutableStateOf(false)
    var isInitialized by mutableStateOf(false)
}

val FieryOrange = Color(0xFFF28C38)
val MintGreen = Color(0xFF4CAF50)
val WarningRed = Color(0xFFE53935)
val LightCharcoal = Color(0xFF3E4145)

val DeepCharcoal: Color
    get() = if (ThemeConfig.isDarkMode) Color(0xFFECEFF1) else Color(0xFF2C2F33)

val OffWhite: Color
    get() = if (ThemeConfig.isDarkMode) Color(0xFF1E1F22) else Color(0xFFF5F5F0)

val SteelGray: Color
    get() = if (ThemeConfig.isDarkMode) Color(0xFF8E95A0) else Color(0xFFA3A9B0)

val PureWhite: Color
    get() = if (ThemeConfig.isDarkMode) Color(0xFF2B2D31) else Color(0xFFFFFFFF)


