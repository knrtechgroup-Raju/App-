package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// LOCKED GLOBAL REFERENCE THEME — WalkSuraksha Peacock Emerald, Gold & Ivory
// Background: Deep Peacock-Emerald Teal #003B36 -> #005248 -> #006B58
// Primary Brand Gold: Brushed Champagne Gold #E5C158 (Logo, Suraksha, Coins, Active Tab)
// Cards: Warm Ivory Cream #FCFAF4 / #FFFFFF with soft Champagne border #E8E2D0
// Semantic Buttons: Jade Mint, Deep Petrol Teal, Champagne Gold, Velvet SOS Red, WhatsApp Green
// Bottom Nav: Deep Emerald-Teal #00423B | Active Gold #E5C158 | Inactive #A7C7C0
// ============================================================================
val WalkBgTop = Color(0xFF003B36)                 // Deep Peacock Emerald Teal (top-left)
val WalkBgMid = Color(0xFF005248)                 // Rich Royal Emerald Teal (center)
val WalkBgBottom = Color(0xFF006B58)              // Luminous Jade Emerald (bottom)
val WalkCardWhite = Color(0xFFFCFAF4)             // Warm Ivory Cream Card Surface
val WalkCardInk = Color(0xFF142420)               // Deep Forest Charcoal Ink inside Cards
val WalkCardBorder = Color(0xFFE8E2D0)            // Soft Champagne-Sand Card Border
val WalkLimeGreen = Color(0xFF52B788)             // Jade Mint Primary Action Accent
val WalkLimeGlow = Color(0xFF7AD6A6)              // Soft Jade Highlight for Gradients
val WalkDarkGreenText = Color(0xFF003B36)         // Deep Peacock Teal Ink
val WalkHeadingWhite = Color(0xFFFFFFFF)          // Crisp White Heading on Dark Teal
val WalkSubLightGreen = Color(0xFFCDE5DF)         // Soft Mint-Silver Subtitle on Dark Teal
val WalkGoldCoin = Color(0xFFE5C158)              // Brushed Champagne Gold (Brand, Coins, Active Tab)
val WalkGoldLight = Color(0xFFF7E49E)             // Gold Highlight Stop
val WalkGoldDark = Color(0xFFC49428)              // Deep Burnished Gold Stop
val WalkNavInactiveGrey = Color(0xFFA7C7C0)       // Soft Mint-Silver Inactive Nav Label
val WalkGlassWhiteNav = Color(0xF500423B)         // Deep Emerald-Teal Bottom Navigation Surface

// Primary Brand Palette (Aligned to Reference Emerald-Teal & Gold System)
val ForestGreenPrimary = Color(0xFF005C52)        // Rich Emerald Teal
val ForestGreenDeep = WalkBgTop                   // #003B36
val ForestGreenMid = WalkBgMid                    // #005248
val ForestGreenHeroTop = WalkBgTop                // #003B36
val ForestGreenHeroBottom = WalkBgBottom          // #006B58
val ForestGreenSoft = Color(0xFFE3F4EB)           // Soft Jade-Mint Pill inside Cards
val ForestGreenBorder = WalkCardBorder            // #E8E2D0

val LimeAccent = Color(0xFF6BC995)                // Jade Mint Highlight
val LimeBright = Color(0xFF52B788)                // Jade Mint Primary CTA
val LimeDeepInk = Color(0xFF003B36)               // High-Contrast Deep Teal Ink
val LimeSoft = Color(0xFFE3F4EB)                  // Soft Mint Pill Container
val LimeBorder = Color(0xFF74C69D)                // Mint Highlight Border

val EmeraldProgress = Color(0xFF39A978)           // Steps & Completion Ring Green

// Reference & Semantic Palette
val RefBlue = Color(0xFF004D47)                   // Deep Petrol Teal (Insurance)
val RefBlueDark = Color(0xFF003B36)
val RefBlueSoft = Color(0xFFE3F2EF)
val RefBlueBorder = WalkCardBorder

val RefGreen = Color(0xFF2E9E6E)
val RefGreenLight = Color(0xFF6BC995)
val RefGreenDark = ForestGreenDeep
val RefGreenSoft = ForestGreenSoft
val RefGreenBorder = ForestGreenBorder

val RefOrange = Color(0xFFE0A43B)                 // Warm Amber-Gold
val RefOrangeDark = Color(0xFFB87F1E)
val RefGold = WalkGoldCoin                        // #E5C158 Champagne Gold
val RefGoldCardBg = Color(0xFFFDF6E2)             // Soft Cream Gold Card Tint
val RefGoldBorder = Color(0xFFEDD99B)             // Gold Card Border
val RefGoldInk = Color(0xFF4A3408)                // Deep Espresso Gold Ink

val RefCoralRed = Color(0xFFD32F2F)               // Velvet SOS Crimson Red
val RefCoralSoft = Color(0xFFFDECEC)

// Locked Canvas & Card Surface Tokens
val RefCanvasBg = WalkBgTop                       // Deep Peacock-Emerald Teal
val PureWhite = Color(0xFFFFFFFF)                 // Crisp White (inputs, contrast badges, text)
val SoftCanvas = WalkBgTop
val SurfaceMuted = Color(0xFFEDE9DC)              // Warm Sand Track inside Ivory Cards

val InkPrimary = WalkCardInk                      // #142420
val InkSecondary = Color(0xFF3B5750)              // Calm Emerald Slate inside Cards
val InkMuted = WalkNavInactiveGrey                // #A7C7C0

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

val BrandDarkBlue = Color(0xFF004843)
val BrandDarkBlueDeep = WalkBgTop
val BrandLightBlue = Color(0xFFE3F2EF)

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
val PastelSkyCard = Color(0xFFE3F2EF)
val PastelMintCard = ForestGreenSoft
val StreakPillBg = RefGoldCardBg
val MintCanvasTop = WalkBgTop
val MintCanvasBottom = WalkBgBottom

// Per-Feature Semantic Accents (for inner icons/rings inside Ivory cards)
val AccentWalkGreen = Color(0xFF3EA573)

val AccentWaterBlue = Color(0xFF1D8EC4)
val AccentWaterBlueDark = Color(0xFF0B6B9B)
val AccentWaterBlueSoft = Color(0xFFE3F3FB)

val AccentSleepPurple = Color(0xFF7B61B8)
val AccentSleepPurpleDark = Color(0xFF53398F)
val AccentSleepPurpleSoft = Color(0xFFF1ECFA)

val AccentTipsTeal = Color(0xFF1E9B84)
val AccentTipsTealDark = Color(0xFF0D6B5A)
val AccentTipsTealSoft = Color(0xFFE2F5F0)

val AccentQuizYellow = WalkGoldCoin
val AccentQuizYellowInk = RefGoldInk
val AccentQuizYellowButtonText = Color(0xFF2D230B)
val AccentQuizYellowSoft = RefGoldCardBg

val AccentChallengesPink = Color(0xFFE07A5F)      // Warm Terracotta Coral
val AccentChallengesPinkDark = Color(0xFFC2583B)
val AccentChallengesPinkSoft = Color(0xFFFDF0EB)

val AccentInsuranceDarkBlue = Color(0xFF004742)   // Deep Petrol Teal (TATA AIA Card)
val AccentInsuranceDarkBlueSoft = Color(0xFFE3F2EF)

val AccentRewardGold = WalkGoldCoin
val AccentRewardGoldInk = RefGoldInk
val AccentRewardGoldSoft = RefGoldCardBg

val AccentSosRed = Color(0xFFD32F2F)              // Velvet SOS Red
val AccentSosRedSoft = Color(0xFFFDECEC)

val AccentBreathingLightBlue = Color(0xFF2B8C7E)
val AccentBreathingLightBlueDark = ForestGreenDeep
val AccentBreathingLightBlueSoft = ForestGreenSoft

// Dark Mode Tokens aligned to Locked Peacock-Emerald + Warm Ivory System
val DarkCanvas = WalkBgTop
val DarkSurface = WalkCardWhite
val DarkSurfaceElevated = PureWhite
val DarkSurfaceBorder = ForestGreenBorder
val DarkInkPrimary = WalkCardInk
val DarkInkSecondary = InkSecondary

// ============================================================================
// REFERENCE-EXACT SEMANTIC BUTTON COLOR SYSTEM
// Every button harmonizes with the Peacock Emerald + Brushed Gold + Ivory theme:
// ============================================================================
// 1. Walk / View Details / Manage (Soft Jade Mint)
val BtnWalkStart = Color(0xFF6BC995)
val BtnWalkEnd = Color(0xFF3EA573)
val BtnWalkInk = Color(0xFFFFFFFF)

// 2. Hydration / Water (Calm Aqua Teal-Blue)
val BtnWaterStart = Color(0xFF38A5C7)
val BtnWaterEnd = Color(0xFF0C7496)
val BtnWaterSolid = Color(0xFF1485AA)

// 3. Sleep / Calm / Breathing (Muted Royal Plum-Slate)
val BtnSleepStart = Color(0xFF8B72C9)
val BtnSleepEnd = Color(0xFF5B4397)
val BtnSleepSolid = Color(0xFF6D52AE)

// 4. Health Tips / Medicine / Wellness (Jade Emerald Teal)
val BtnHealthStart = Color(0xFF47B89B)
val BtnHealthEnd = Color(0xFF0D7D69)
val BtnHealthSolid = Color(0xFF1B8F78)

// 5. Food / Diet / Challenges / Streaks (Warm Antique Terracotta-Gold)
val BtnEnergyStart = Color(0xFFEB9866)
val BtnEnergyEnd = Color(0xFFD06A37)
val BtnEnergySolid = Color(0xFFD4743E)

// 6. Safety / Kids Guard / Parental / Family (Deep Petrol Teal-Slate)
val BtnSafetyStart = Color(0xFF1B6E68)
val BtnSafetyEnd = Color(0xFF00423D)
val BtnSafetySolid = Color(0xFF0F5C56)

// 7. Insurance / TATA AIA (Signature Deep Petrol Teal from Reference)
val BtnInsuranceStart = Color(0xFF005C55)
val BtnInsuranceEnd = Color(0xFF003834)
val BtnInsuranceSolid = Color(0xFF004944)

// 8. Rewards / Coins / Redeem / Premium (Signature Champagne Gold from Reference)
val BtnGoldStart = Color(0xFFF6E298)
val BtnGoldEnd = Color(0xFFC8982B)
val BtnGoldSolid = Color(0xFFE5C158)
val BtnGoldInk = Color(0xFF2D230B)

// 9. WhatsApp Share (Official WhatsApp Emerald Green from Reference)
val BtnWhatsAppStart = Color(0xFF25D366)
val BtnWhatsAppEnd = Color(0xFF128C7E)
val BtnWhatsAppSolid = Color(0xFF1EA952)

// 10. AI / Voice Assistant (Emerald Teal to Brushed Gold-Jade)
val BtnAiStart = Color(0xFF39A978)
val BtnAiEnd = Color(0xFF004D47)
val BtnAiSolid = Color(0xFF006B58)

// 11. Emergency / SOS / Block / Danger (Signature Velvet Crimson Red from Reference)
val BtnSosStart = Color(0xFFE53935)
val BtnSosEnd = Color(0xFFB71C1C)
val BtnSosSolid = Color(0xFFD32F2F)
