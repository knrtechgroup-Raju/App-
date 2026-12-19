package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// LOCKED GLOBAL DESIGN SYSTEM — WalkSuraksha Dark Green Brand Palette
// Background: Dark Green Gradient #0A3D2A (top) -> #0F5C3F (bottom)
// ============================================================================
val WalkBgTop = Color(0xFF0A3D2A)                 // #0A3D2A (Gradient Top & Dark Ink on Lime)
val WalkBgMid = Color(0xFF0C4D35)                 // #0C4D35 (Mid Gradient Step)
val WalkBgBottom = Color(0xFF0F5C3F)              // #0F5C3F (Gradient Bottom)
val WalkCardWhite = Color(0xFFFFFFFF)             // #FFFFFF (All Cards & Bottom Nav)
val WalkCardInk = Color(0xFF1A1A1A)               // #1A1A1A (Text inside White Cards)
val WalkCardBorder = Color(0xFFC4E2CE)            // Subtle Card Border
val WalkLimeGreen = Color(0xFFA8E063)             // #A8E063 (Primary Button & Lime Accent)
val WalkDarkGreenText = Color(0xFF0A3D2A)         // #0A3D2A (Dark Green Text on Lime / Cards)
val WalkHeadingWhite = Color(0xFFFFFFFF)          // #FFFFFF (Heading Text on Dark Background)
val WalkSubLightGreen = Color(0xFFC8E6C9)         // #C8E6C9 (Sub Text on Dark Background)
val WalkGoldCoin = Color(0xFFFFC107)              // #FFC107 (Gold Coins ONLY)
val WalkNavInactiveGrey = Color(0xFF6B7280)       // #6B7280 (Bottom Nav Inactive Grey)

// Primary Brand Palette (Aligned to Global Dark Green System)
val ForestGreenPrimary = WalkBgBottom             // #0F5C3F
val ForestGreenDeep = WalkBgTop                   // #0A3D2A
val ForestGreenMid = WalkBgMid                    // #0C4D35
val ForestGreenHeroTop = WalkBgTop                // #0A3D2A
val ForestGreenHeroBottom = WalkBgBottom          // #0F5C3F
val ForestGreenSoft = Color(0xFFE7F5EC)           // Soft Mint Pill inside White Cards
val ForestGreenBorder = Color(0xFFC4E2CE)         // Subtle Card Border

val LimeAccent = Color(0xFFC6F16D)                // Bright Lime Highlight
val LimeBright = WalkLimeGreen                    // #A8E063 Primary CTA & Active Pill
val LimeDeepInk = WalkDarkGreenText               // #0A3D2A High-Contrast Ink on Lime Pill
val LimeSoft = Color(0xFFECFCCB)                  // Soft Lime Pill Container
val LimeBorder = WalkLimeGreen                    // #A8E063 Highlight Border

val EmeraldProgress = Color(0xFF22C55E)           // Active Progress & Checkmark

// Reference & Semantic Palette
val RefBlue = ForestGreenPrimary
val RefBlueDark = ForestGreenDeep
val RefBlueSoft = ForestGreenSoft
val RefBlueBorder = ForestGreenBorder

val RefGreen = Color(0xFF16A34A)
val RefGreenLight = LimeBright
val RefGreenDark = ForestGreenDeep
val RefGreenSoft = ForestGreenSoft
val RefGreenBorder = ForestGreenBorder

val RefOrange = Color(0xFFF59E0B)
val RefOrangeDark = Color(0xFFD97706)
val RefGold = WalkGoldCoin                        // #FFC107 Coins & Trophy Gold
val RefGoldCardBg = Color(0xFFFFF8E6)
val RefGoldBorder = Color(0xFFFEE3A2)
val RefGoldInk = Color(0xFF78350F)

val RefCoralRed = Color(0xFFE5484D)
val RefCoralSoft = Color(0xFFFFEFEF)

// Locked Canvas & Card Surface Tokens
val RefCanvasBg = WalkBgTop                       // Locked Dark Green Canvas (#0A3D2A)
val PureWhite = WalkCardWhite                     // Crisp White Card Surface (#FFFFFF)
val SoftCanvas = WalkBgTop                        // Locked Dark Green Canvas
val SurfaceMuted = Color(0xFFEBF2ED)              // Muted Track inside White Cards

val InkPrimary = WalkCardInk                      // #1A1A1A Text inside White Cards
val InkSecondary = Color(0xFF3A5243)              // High-Contrast Forest Slate inside White Cards
val InkMuted = WalkNavInactiveGrey                // #6B7280 Inactive Nav & Subtle Labels

// Legacy semantic aliases kept compatible across all screens
val StepWinGreen = ForestGreenPrimary
val StepWinGreenLight = LimeBright
val StepWinGreenDark = ForestGreenDeep
val StepWinGreenSoft = ForestGreenSoft
val StepWinGreenBorder = ForestGreenBorder

val StepWinOrange = RefOrange
val StepWinOrangeDark = RefOrangeDark
val StepWinYellow = WalkGoldCoin
val SoftLightYellow = RefGoldCardBg
val StepWinOrangeBorder = RefGoldBorder

val BrandDarkBlue = ForestGreenPrimary
val BrandDarkBlueDeep = ForestGreenDeep
val BrandLightBlue = ForestGreenSoft

val SurakshaGreen = ForestGreenPrimary
val SurakshaGreenLime = LimeBright
val SurakshaGreenDark = ForestGreenDeep
val SurakshaGreenSoft = ForestGreenSoft
val SurakshaGreenBorder = ForestGreenBorder

val SurakshaOrange = RefOrange
val SurakshaOrangeDark = RefOrangeDark
val SurakshaOrangeSoft = RefGoldCardBg
val SurakshaOrangeBorder = RefGoldBorder

val BrandGold = WalkGoldCoin
val LightYellow = RefGoldCardBg

val PastelPeachCard = RefGoldCardBg
val PastelSkyCard = ForestGreenSoft
val PastelMintCard = LimeSoft
val StreakPillBg = RefGoldCardBg
val MintCanvasTop = WalkBgTop
val MintCanvasBottom = WalkBgBottom

// Per-Feature Semantic Accents (for inner icons/rings inside White cards)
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

val AccentQuizYellow = WalkGoldCoin
val AccentQuizYellowInk = Color(0xFF7A4B00)
val AccentQuizYellowButtonText = WalkDarkGreenText
val AccentQuizYellowSoft = RefGoldCardBg

val AccentChallengesPink = RefOrange
val AccentChallengesPinkDark = RefOrangeDark
val AccentChallengesPinkSoft = RefGoldCardBg

val AccentInsuranceDarkBlue = ForestGreenPrimary
val AccentInsuranceDarkBlueSoft = ForestGreenSoft

val AccentRewardGold = WalkGoldCoin
val AccentRewardGoldInk = Color(0xFF7A5200)
val AccentRewardGoldSoft = RefGoldCardBg

val AccentSosRed = Color(0xFFDC2626)
val AccentSosRedSoft = Color(0xFFFEE2E2)

val AccentBreathingLightBlue = ForestGreenMid
val AccentBreathingLightBlueDark = ForestGreenDeep
val AccentBreathingLightBlueSoft = ForestGreenSoft

// Dark Mode Tokens aligned to Locked Global Dark Green + White Card Design System
val DarkCanvas = WalkBgTop
val DarkSurface = PureWhite
val DarkSurfaceElevated = PureWhite
val DarkSurfaceBorder = ForestGreenBorder
val DarkInkPrimary = WalkCardInk
val DarkInkSecondary = InkSecondary
