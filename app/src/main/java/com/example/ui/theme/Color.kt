package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Primary Brand Palette: Dark Forest Gradient (#0A3D2A -> #0F5C3F) + Lime (#C6F16D / #A8E063) + Crisp White
val ForestGreenPrimary = Color(0xFF0F5C3F)     // Core Forest Green (#0F5C3F)
val ForestGreenDeep = Color(0xFF0A3D2A)        // Deep Hero Forest (#0A3D2A)
val ForestGreenMid = Color(0xFF0C4D35)         // Mid Forest Gradient
val ForestGreenHeroTop = Color(0xFF0A3D2A)     // Hero Gradient Top (#0A3D2A)
val ForestGreenHeroBottom = Color(0xFF0F5C3F)  // Hero Gradient Bottom (#0F5C3F)
val ForestGreenSoft = Color(0xFFE7F5EC)        // Soft Mint/Forest Pill
val ForestGreenBorder = Color(0xFFC4E2CE)      // Subtle Forest Card Border

val LimeAccent = Color(0xFFC6F16D)             // Bright Lime Highlight (#C6F16D)
val LimeBright = Color(0xFFA8E063)             // Vibrant Lime Green CTA & Ring (#A8E063)
val LimeDeepInk = Color(0xFF0A3D2A)            // High-Contrast Forest Ink on Lime Pill
val LimeSoft = Color(0xFFECFCCB)               // Soft Lime Pill Container
val LimeBorder = Color(0xFFC6F16D)             // Lime Ring / Highlight Border

val EmeraldProgress = Color(0xFF22C55E)        // Active Progress & Checkmark

// Reference & Semantic Palette (Aligned to Forest Green + Lime + Gold + Clean White)
val RefBlue = ForestGreenPrimary               // Unified Forest Green Primary
val RefBlueDark = ForestGreenDeep
val RefBlueSoft = ForestGreenSoft
val RefBlueBorder = ForestGreenBorder

val RefGreen = Color(0xFF16A34A)               // Emerald Ring & Shield Check
val RefGreenLight = LimeBright
val RefGreenDark = ForestGreenDeep
val RefGreenSoft = ForestGreenSoft
val RefGreenBorder = ForestGreenBorder

val RefOrange = Color(0xFFF59E0B)              // Warm Challenge & Energy Amber
val RefOrangeDark = Color(0xFFD97706)
val RefGold = Color(0xFFFFB800)                // Coins & Trophy Gold
val RefGoldCardBg = Color(0xFFFFF8E6)          // Soft Cream Gold Banner Card
val RefGoldBorder = Color(0xFFFEE3A2)
val RefGoldInk = Color(0xFF78350F)

val RefCoralRed = Color(0xFFE5484D)            // Heart Rate & Measure Red
val RefCoralSoft = Color(0xFFFFEFEF)

val RefCanvasBg = Color(0xFFF4F8F5)            // Clean Soft Mint-White Canvas
val PureWhite = Color(0xFFFFFFFF)              // Crisp Card Surface
val SoftCanvas = RefCanvasBg
val SurfaceMuted = Color(0xFFEBF2ED)           // Muted Pill Track / Chip

val InkPrimary = Color(0xFF0B1F13)             // Crisp Deep Forest Ink for Numbers & Headings
val InkSecondary = Color(0xFF3A5243)           // High-Contrast Forest Slate for Labels
val InkMuted = Color(0xFF5A7263)

// Legacy semantic aliases kept compatible across all screens
val StepWinGreen = ForestGreenPrimary
val StepWinGreenLight = LimeBright
val StepWinGreenDark = ForestGreenDeep
val StepWinGreenSoft = ForestGreenSoft
val StepWinGreenBorder = ForestGreenBorder

val StepWinOrange = RefOrange
val StepWinOrangeDark = RefOrangeDark
val StepWinYellow = RefGold
val SoftLightYellow = RefGoldCardBg
val StepWinOrangeBorder = RefGoldBorder

val BrandDarkBlue = ForestGreenPrimary
val BrandDarkBlueDeep = ForestGreenDeep
val BrandLightBlue = ForestGreenSoft

val SurakshaGreen = ForestGreenPrimary
val SurakshaGreenLime = LimeAccent
val SurakshaGreenDark = ForestGreenDeep
val SurakshaGreenSoft = ForestGreenSoft
val SurakshaGreenBorder = ForestGreenBorder

val SurakshaOrange = RefOrange
val SurakshaOrangeDark = RefOrangeDark
val SurakshaOrangeSoft = RefGoldCardBg
val SurakshaOrangeBorder = RefGoldBorder

val BrandGold = RefGold
val LightYellow = RefGoldCardBg

val PastelPeachCard = RefGoldCardBg
val PastelSkyCard = ForestGreenSoft
val PastelMintCard = LimeSoft
val StreakPillBg = RefGoldCardBg
val MintCanvasTop = ForestGreenPrimary
val MintCanvasBottom = ForestGreenDeep

// Per-Feature Semantic Accents
val AccentWalkGreen = ForestGreenPrimary

val AccentWaterBlue = Color(0xFF0284C7)
val AccentWaterBlueDark = Color(0xFF0369A1)
val AccentWaterBlueSoft = Color(0xFFE0F2FE)

val AccentSleepPurple = Color(0xFF6D4AFF)
val AccentSleepPurpleDark = Color(0xFF4F30D9)
val AccentSleepPurpleSoft = Color(0xFFEEEAFF)

val AccentTipsTeal = Color(0xFF0D9488)
val AccentTipsTealDark = Color(0xFF115E59)
val AccentTipsTealSoft = Color(0xFFCCFBF1)

val AccentQuizYellow = RefGold
val AccentQuizYellowInk = Color(0xFF7A4B00)
val AccentQuizYellowButtonText = InkPrimary
val AccentQuizYellowSoft = RefGoldCardBg

val AccentChallengesPink = RefOrange
val AccentChallengesPinkDark = RefOrangeDark
val AccentChallengesPinkSoft = RefGoldCardBg

val AccentInsuranceDarkBlue = ForestGreenPrimary
val AccentInsuranceDarkBlueSoft = ForestGreenSoft

val AccentRewardGold = RefGold
val AccentRewardGoldInk = Color(0xFF7A5200)
val AccentRewardGoldSoft = RefGoldCardBg

val AccentSosRed = Color(0xFFDC2626)
val AccentSosRedSoft = Color(0xFFFEE2E2)

val AccentBreathingLightBlue = ForestGreenMid
val AccentBreathingLightBlueDark = ForestGreenDeep
val AccentBreathingLightBlueSoft = ForestGreenSoft

// Dark Mode Forest Night Variants
val DarkCanvas = Color(0xFF07140D)             // Deep Forest Night Canvas
val DarkSurface = Color(0xFF0E2117)            // Elevated Forest Card Surface
val DarkSurfaceElevated = Color(0xFF163122)    // Higher Elevation Surface
val DarkSurfaceBorder = Color(0xFF214934)      // Crisp Subtle Forest Border
val DarkInkPrimary = Color(0xFFF1FAF4)         // Crisp Mint-White Primary Text
val DarkInkSecondary = Color(0xFFA7C6B3)       // Balanced Muted Sage Text
