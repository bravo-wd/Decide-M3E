@file:OptIn(ExperimentalTextApi::class, ExperimentalMaterial3ExpressiveApi::class)

package com.m3e.decide.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.m3e.decide.R

private fun googleSansFlex(weight: Int): FontFamily = FontFamily(
    Font(
        resId = R.font.google_sans_flex,
        weight = FontWeight(weight),
        variationSettings = FontVariation.Settings(
            FontVariation.width(100f),
            FontVariation.Setting("ROND", 100.0f),
            FontVariation.weight(weight)
        )
    )
)

private val BaseTypography = Typography()

private val FlexRegular = googleSansFlex(FontWeight.Normal.weight)
private val FlexMedium = googleSansFlex(FontWeight.Medium.weight)
private val FlexSemiBold = googleSansFlex(FontWeight.SemiBold.weight)
private val FlexBold = googleSansFlex(FontWeight.Bold.weight)

val DecideTypography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = FlexBold),
    displayMedium = BaseTypography.displayMedium.copy(fontFamily = FlexBold),
    displaySmall = BaseTypography.displaySmall.copy(fontFamily = FlexBold),
    headlineLarge = BaseTypography.headlineLarge.copy(fontFamily = FlexSemiBold),
    headlineMedium = BaseTypography.headlineMedium.copy(fontFamily = FlexSemiBold),
    headlineSmall = BaseTypography.headlineSmall.copy(fontFamily = FlexSemiBold),
    titleLarge = BaseTypography.titleLarge.copy(fontFamily = FlexMedium),
    titleMedium = BaseTypography.titleMedium.copy(fontFamily = FlexMedium),
    titleSmall = BaseTypography.titleSmall.copy(fontFamily = FlexMedium),
    bodyLarge = BaseTypography.bodyLarge.copy(fontFamily = FlexRegular),
    bodyMedium = BaseTypography.bodyMedium.copy(fontFamily = FlexRegular),
    bodySmall = BaseTypography.bodySmall.copy(fontFamily = FlexRegular),
    labelLarge = BaseTypography.labelLarge.copy(fontFamily = FlexMedium),
    labelMedium = BaseTypography.labelMedium.copy(fontFamily = FlexMedium),
    labelSmall = BaseTypography.labelSmall.copy(fontFamily = FlexMedium),
    displayLargeEmphasized = BaseTypography.displayLargeEmphasized.copy(fontFamily = FlexBold),
    displayMediumEmphasized = BaseTypography.displayMediumEmphasized.copy(fontFamily = FlexBold),
    displaySmallEmphasized = BaseTypography.displaySmallEmphasized.copy(fontFamily = FlexBold),
    headlineLargeEmphasized = BaseTypography.headlineLargeEmphasized.copy(fontFamily = FlexSemiBold),
    headlineMediumEmphasized = BaseTypography.headlineMediumEmphasized.copy(fontFamily = FlexSemiBold),
    headlineSmallEmphasized = BaseTypography.headlineSmallEmphasized.copy(fontFamily = FlexSemiBold),
    titleLargeEmphasized = BaseTypography.titleLargeEmphasized.copy(fontFamily = FlexSemiBold),
    titleMediumEmphasized = BaseTypography.titleMediumEmphasized.copy(fontFamily = FlexSemiBold),
    titleSmallEmphasized = BaseTypography.titleSmallEmphasized.copy(fontFamily = FlexSemiBold),
    bodyLargeEmphasized = BaseTypography.bodyLargeEmphasized.copy(fontFamily = FlexMedium),
    bodyMediumEmphasized = BaseTypography.bodyMediumEmphasized.copy(fontFamily = FlexMedium),
    bodySmallEmphasized = BaseTypography.bodySmallEmphasized.copy(fontFamily = FlexMedium),
    labelLargeEmphasized = BaseTypography.labelLargeEmphasized.copy(fontFamily = FlexSemiBold),
    labelMediumEmphasized = BaseTypography.labelMediumEmphasized.copy(fontFamily = FlexSemiBold),
    labelSmallEmphasized = BaseTypography.labelSmallEmphasized.copy(fontFamily = FlexSemiBold)
)
