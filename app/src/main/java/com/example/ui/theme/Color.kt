package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core HadirQu Brand Palette (derived from the uploaded HadirQu dashboard screenshot)
val BrandViolet = Color(0xFF6C4DF6)
val BrandIndigo = Color(0xFF5567F5)
val BrandBlue = Color(0xFF4A90F7)
val BrandLavenderSoft = Color(0xFFEEEBFE)
val BrandLavenderPill = Color(0xFFEDE9FE)

// Canvas & Surface Tokens
val CanvasLight = Color(0xFFF4F6FB)
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceSubtle = Color(0xFFF8FAFC)
val BorderSoft = Color(0xFFE6ECF5)
val GridLineSoft = Color(0xFFEEF2F7)

// Ink / Typography Tokens
val InkPrimary = Color(0xFF0F172A)
val InkSecondary = Color(0xFF475569)
val InkMuted = Color(0xFF64748B)
val InkSubtle = Color(0xFF94A3B8)

// Semantic KPI & Status Tokens
val KpiPurpleBg = Color(0xFFF1EEFE)
val KpiPurpleFg = Color(0xFF7352F3)

val KpiBlueBg = Color(0xFFEBF3FE)
val KpiBlueFg = Color(0xFF3B82F6)

val KpiGreenBg = Color(0xFFE8F8F0)
val KpiGreenFg = Color(0xFF10B981)

val KpiAmberBg = Color(0xFFFEF4E6)
val KpiAmberFg = Color(0xFFF59E0B)

val StatusDangerBg = Color(0xFFFEECEC)
val StatusDangerFg = Color(0xFFEF4444)

val StatusInfoBg = Color(0xFFEAF2FF)
val StatusInfoFg = Color(0xFF2563EB)

// Dark Theme Companion Tokens
val CanvasDark = Color(0xFF0B1120)
val SurfaceDark = Color(0xFF131C31)
val SurfaceDarkVariant = Color(0xFF1E293B)
val BorderDark = Color(0xFF26334D)
val BrandVioletLight = Color(0xFF9D8BFF)
val BrandBlueLight = Color(0xFF7CB2FF)

// Reusable Brand Brushes
val HadirQuHeroBrush = Brush.linearGradient(
    colors = listOf(BrandViolet, BrandIndigo, BrandBlue)
)

val HadirQuLogoBrush = Brush.linearGradient(
    colors = listOf(BrandViolet, BrandBlue)
)
