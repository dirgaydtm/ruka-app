package com.example.ruka.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ruka.R

// Only Regular + Bold shipped; other weights would silently fall back to these.
val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

private fun style(size: Int, line: Int, bold: Boolean) = TextStyle(
    fontFamily = Poppins,
    fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    fontSize = size.sp,
    lineHeight = line.sp,
)

val RukaTypography = Typography(
    displayLarge = style(44, 52, bold = true),
    displayMedium = style(34, 42, bold = true),
    displaySmall = style(28, 36, bold = true),
    headlineLarge = style(24, 32, bold = true),
    headlineMedium = style(20, 28, bold = true),
    headlineSmall = style(18, 26, bold = true),
    titleLarge = style(18, 24, bold = true),
    titleMedium = style(16, 22, bold = true),
    titleSmall = style(14, 20, bold = false),
    bodyLarge = style(16, 24, bold = false),
    bodyMedium = style(14, 20, bold = false),
    bodySmall = style(12, 16, bold = false),
    labelLarge = style(15, 20, bold = true).copy(letterSpacing = 0.2.sp),
    labelMedium = style(12, 16, bold = false),
    labelSmall = style(10, 14, bold = false),
)
