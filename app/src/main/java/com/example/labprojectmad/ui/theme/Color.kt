package com.example.labprojectmad.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// High-End "Cyber-Aura" Aesthetic Palette
val NeonPurple = Color(0xFFBD00FF)
val ElectricBlue = Color(0xFF00E0FF)
val DeepPink = Color(0xFFFF007A)
val VividCyan = Color(0xFF00FFF0)
val DarkNight = Color(0xFF020205)

val Primary = NeonPurple
val Secondary = ElectricBlue
val Tertiary = DeepPink
val Background = DarkNight
val SurfaceColor = Color(0xFF0D0D1A)

// Base App Colors (Aliases for consistent usage)
val AppBlue = ElectricBlue
val AppPink = DeepPink
val AppCyan = VividCyan
val AppPurple = NeonPurple
val AppOrange = Color(0xFFFF6D00)

// Category Colors - Ultra Vibrant & Glowing
val FitnessColor = Color(0xFF00FF88)
val StudyColor = Color(0xFF2E7DFF)
val FinanceColor = Color(0xFFFFD600)
val PersonalColor = Color(0xFFFF00D4)
val GeneralColor = Color(0xFF9EA7AD)

// Aesthetic Gradients
val MainGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF0F0C29), // Black Pearl
        Color(0xFF302B63), // Deep Blue
        Color(0xFF24243E)  // Rich Navy
    )
)

val MeshGradient = Brush.linearGradient(
    colors = listOf(NeonPurple, ElectricBlue, DeepPink)
)

val AccentGradient = Brush.horizontalGradient(
    colors = listOf(NeonPurple, DeepPink)
)

// Glassmorphism - Ultra Translucent
val GlassWhite = Color(0x0DFFFFFF) // 5% opacity for more translucency
val GlassWhiteHeavy = Color(0x1AFFFFFF) // 10% opacity
val GlassBorder = Color(0x26FFFFFF) // 15% opacity

val SuccessGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF00F260), Color(0xFF0575E6))
)

val Error = Color(0xFFFF3366)

// Aura colors
val AuraPurple = NeonPurple.copy(alpha = 0.15f)
val AuraBlue = ElectricBlue.copy(alpha = 0.15f)
val AuraPink = DeepPink.copy(alpha = 0.15f)
val AuraCyan = VividCyan.copy(alpha = 0.15f)
