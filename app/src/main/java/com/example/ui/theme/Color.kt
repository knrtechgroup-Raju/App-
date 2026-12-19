package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// LOCKED GLOBAL PREMIUM THEME — WalkSuraksha Dark Green Emerald Palette
// Background: 135° Dark Green Gradient #0A3D2A -> #0C4D35 -> #0F5C3F
// Accent Lime: #A8E063 | Luxury Gold (Coins/Premium/Rewards ONLY): #D4AF37
// Cards: Crisp White #FFFFFF (rounded 20dp) | Nav Inactive: #8AA99E
// ============================================================================
val WalkBgTop = Color(0xFF0A3D2A)                 // #0A3D2A (Primary Dark / Gradient Start)
val WalkBgMid = Color(0xFF0C4D35)                 // #0C4D35 (Mid Diagonal Depth)
val WalkBgBottom = Color(0xFF0F5C3F)              // #0F5C3F (Primary / Gradient End)
val WalkCardWhite = Color(0xFFFFFFFF)             // #FFFFFF (All Cards)
val WalkCardInk = Color(0xFF1A1A1A)               // #1A1A1A (Primary Ink inside White Cards)
val WalkCardBorder = Color(0xFFD6EADF)            // Subtle Crisp Mint Card Border
val WalkLimeGreen = Color(0xFFA8E063)             // #A8E063 (Primary Buttons & Active States)
val WalkLimeGlow = Color(0xFFC8F38A)              // Soft Highlight Lime for Gradients & Glow
val WalkDarkGreenText = Color(0xFF0A3D2A)         // #0A3D2A (Dark Green Text on Lime / White)
val WalkHeadingWhite = Color(0xFFFFFFFF)          // #FFFFFF (Heading Text on Dark Canvas)
val WalkSubLightGreen = Color(0xFFC8E6C9)         // #C8E6C9 (Sub Text & Telugu Tagline on Dark Canvas)
val WalkGoldCoin = Color(0xFFD4AF37)              // #D4AF37 (Luxury Gold: Coins / Premium / Rewards ONLY)
val WalkGoldLight = Color(0xFFF5D76E)             // Gold Gradient Highlight
val WalkGoldDark = Color(0xFFB88A1E)              // Gold Gradient Deep Tone
val WalkNavInactiveGrey = Color(0xFF8AA99E)       // #8AA99E (Bottom Nav Inactive Grey)
val WalkGlassWhiteNav = Color(0xF0FFFFFF)         // Translucent White Glass Bottom Navigation

// Primary Brand Palette (Aligned to Locked Premium Theme)
val ForestGreenPrimary = WalkBgBottom             // #0F5C3F
val ForestGreenDeep = WalkBgTop                   // #0A3D2A
val ForestGreenMid = WalkBgMid                    // #0C4D35
val ForestGreenHeroTop = WalkBgTop                // #0A3D2A
val ForestGreenHeroBottom = WalkBgBottom          // #0F5C3F
val ForestGreenSoft = Color(0xFFE8F5EE)           // Soft Mint Pill inside White Cards
val ForestGreenBorder = WalkCardBorder            // #D6EADF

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
val RefGold = WalkGoldCoin                        // #D4AF37 Coins / Premium / Rewards
val RefGoldCardBg = Color(0xFFFFF8E6)
val RefGoldBorder = Color(0xFFF0D78C)
val RefGoldInk = Color(0xFF6B4E00)

val RefCoralRed = Color(0xFFE5484D)
val RefCoralSoft = Color(0xFFFFEFEF)

// Locked Canvas & Card Surface Tokens
val RefCanvasBg = WalkBgTop                       // Locked Dark Green Canvas (#0A3D2A)
val PureWhite = WalkCardWhite                     // Crisp White Card Surface (#FFFFFF)
val SoftCanvas = WalkBgTop                        // Locked Dark Green Canvas
val SurfaceMuted = Color(0xFFEBF2ED)              // Muted Track inside White Cards

val InkPrimary = WalkCardInk                      // #1A1A1A Text inside White Cards
val InkSecondary = Color(0xFF3A5243)              // High-Contrast Forest Slate inside White Cards
val InkMuted = WalkNavInactiveGrey                // #8AA99E Inactive Nav & Subtle Labels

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
val AccentQuizYellowInk = RefGoldInk
val AccentQuizYellowButtonText = WalkDarkGreenText
val AccentQuizYellowSoft = RefGoldCardBg

val AccentChallengesPink = RefOrange
val AccentChallengesPinkDark = RefOrangeDark
val AccentChallengesPinkSoft = RefGoldCardBg

val AccentInsuranceDarkBlue = ForestGreenPrimary
val AccentInsuranceDarkBlueSoft = ForestGreenSoft

val AccentRewardGold = WalkGoldCoin
val AccentRewardGoldInk = RefGoldInk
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

// ============================================================================
// SEMANTIC FEATURE-RELATED BUTTON COLOR SYSTEM
// Gives every action category its own vibrant, high-contrast, attractive color
// instead of making every button the same flat lime green.
// ============================================================================
// 1. Walk / Live Fitness (Energetic Lime-Emerald)
val BtnWalkStart = Color(0xFFB5F256)
val BtnWalkEnd = Color(0xFF65D44E)
val BtnWalkInk = Color(0xFF0A3D2A)

// 2. Hydration / Water (Refreshing Ocean Blue)
val BtnWaterStart = Color(0xFF38BDF8)
val BtnWaterEnd = Color(0xFF0284C7)
val BtnWaterSolid = Color(0xFF0284C7)

// 3. Sleep / Calm / Breathing (Serene Royal Violet)
val BtnSleepStart = Color(0xFF818CF8)
val BtnSleepEnd = Color(0xFF5B21B6)
val BtnSleepSolid = Color(0xFF6D28D9)

// 4. Health Tips / Medicine / Wellness (Clinical Fresh Teal)
val BtnHealthStart = Color(0xFF2DD4BF)
val BtnHealthEnd = Color(0xFF0F766E)
val BtnHealthSolid = Color(0xFF0D9488)

// 5. Food / Diet / Challenges / Streaks (Vibrant Sunset Orange)
val BtnEnergyStart = Color(0xFFFB923C)
val BtnEnergyEnd = Color(0xFFEA580C)
val BtnEnergySolid = Color(0xFFEA580C)

// 6. Safety / Kids Guard / Parental / Family (Protective Royal Indigo)
val BtnSafetyStart = Color(0xFF6366F1)
val BtnSafetyEnd = Color(0xFF3730A3)
val BtnSafetySolid = Color(0xFF4F46E5)

// 7. Insurance / TATA AIA (Trust Sapphire-Emerald)
val BtnInsuranceStart = Color(0xFF2563EB)
val BtnInsuranceEnd = Color(0xFF0F766E)
val BtnInsuranceSolid = Color(0xFF1D4ED8)

// 8. Rewards / Coins / Premium / Leaderboard (Luxury Gold-Amber)
val BtnGoldStart = Color(0xFFFDE047)
val BtnGoldEnd = Color(0xFFD97706)
val BtnGoldSolid = Color(0xFFD4AF37)
val BtnGoldInk = Color(0xFF1C1917)

// 9. AI / Voice Assistant (Modern Aqua-Violet)
val BtnAiStart = Color(0xFF10B981)
val BtnAiEnd = Color(0xFF7C3AED)
val BtnAiSolid = Color(0xFF0F766E)

// 10. Emergency / SOS / Block / Danger (Crisp Crimson Red)
val BtnSosStart = Color(0xFFF87171)
val BtnSosEnd = Color(0xFFDC2626)
val BtnSosSolid = Color(0xFFDC2626)

