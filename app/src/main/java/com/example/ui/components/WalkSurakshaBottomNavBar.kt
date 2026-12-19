package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDestination
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WalkGlassWhiteNav
import com.example.ui.theme.WalkLimeGreen
import com.example.ui.theme.WalkNavInactiveGrey

enum class WalkBottomTab(
    val labelEn: String,
    val labelTe: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val destination: AppDestination,
    val testTag: String
) {
    HOME(
        labelEn = "Home",
        labelTe = "హోమ్",
        activeIcon = Icons.Rounded.Home,
        inactiveIcon = Icons.Outlined.Home,
        destination = AppDestination.WalkAndRun,
        testTag = "footer_home_button"
    ),
    WALK(
        labelEn = "Walk",
        labelTe = "వాక్",
        activeIcon = Icons.AutoMirrored.Rounded.DirectionsWalk,
        inactiveIcon = Icons.AutoMirrored.Rounded.DirectionsWalk,
        destination = AppDestination.LiveGpsTracker,
        testTag = "footer_walk_button"
    ),
    SHIELD(
        labelEn = "Shield",
        labelTe = "రక్షణ",
        activeIcon = Icons.Rounded.Shield,
        inactiveIcon = Icons.Outlined.Shield,
        destination = AppDestination.ParentalControl,
        testTag = "footer_shield_button"
    ),
    AI(
        labelEn = "AI",
        labelTe = "ఏఐ",
        activeIcon = Icons.Rounded.AutoAwesome,
        inactiveIcon = Icons.Outlined.AutoAwesome,
        destination = AppDestination.VoiceControl,
        testTag = "footer_ai_button"
    ),
    PROFILE(
        labelEn = "Profile",
        labelTe = "ప్రొఫైల్",
        activeIcon = Icons.Rounded.Person,
        inactiveIcon = Icons.Outlined.Person,
        destination = AppDestination.Account,
        testTag = "footer_profile_button"
    )
}

/**
 * Locked Global White Glass Bottom Navigation Bar for WalkSuraksha:
 * - Translucent White Glass Background
 * - Active Lime #A8E063 pill with #0A3D2A icon & bold text
 * - Inactive Grey #8AA99E
 * - Tabs: Home (హోమ్), Walk (వాక్), Shield (రక్షణ), AI (ఏఐ), Profile (ప్రొఫైల్)
 */
@Composable
fun WalkSurakshaPremiumBottomNavBar(
    activeTab: WalkBottomTab,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = WalkGlassWhiteNav,
        shadowElevation = 16.dp,
        border = BorderStroke(1.dp, com.example.ui.theme.WalkGoldCoin.copy(alpha = 0.28f)),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            WalkBottomTab.entries.forEach { tab ->
                val isSelected = tab == activeTab
                val contentColor = if (isSelected) com.example.ui.theme.WalkGoldCoin else WalkNavInactiveGrey

                Surface(
                    onClick = { onNavigate(tab.destination) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) com.example.ui.theme.WalkGoldCoin.copy(alpha = 0.16f) else Color.Transparent,
                    border = if (isSelected) BorderStroke(1.dp, com.example.ui.theme.WalkGoldCoin.copy(alpha = 0.42f)) else null,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag(tab.testTag)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                            contentDescription = tab.labelEn,
                            tint = contentColor,
                            modifier = Modifier.size(21.dp)
                        )
                        Text(
                            text = tab.labelEn,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                lineHeight = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = contentColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tab.labelTe,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = NotoSansTeluguFamily,
                                fontSize = 9.sp,
                                lineHeight = 10.5.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = contentColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

fun walkBottomTabFor(destination: AppDestination): WalkBottomTab = when (destination) {
    AppDestination.WalkAndRun,
    AppDestination.HealthTips,
    AppDestination.WaterTracker,
    AppDestination.SleepTracker,
    AppDestination.BpSugarTracker,
    AppDestination.BmiCalculator,
    AppDestination.Breathing,
    AppDestination.FoodDiet,
    AppDestination.MedicationReminder,
    AppDestination.DailyQuiz,
    AppDestination.Reward,
    AppDestination.ReferEarn,
    AppDestination.Leaderboard,
    AppDestination.Upgrade -> WalkBottomTab.HOME

    AppDestination.LiveGpsTracker,
    AppDestination.Challenges,
    AppDestination.ChallengeEvents,
    AppDestination.SmartWatchConnect,
    AppDestination.AutomationAndWatch -> WalkBottomTab.WALK

    AppDestination.ParentalControl,
    AppDestination.FamilyGroup,
    AppDestination.EmergencyContacts,
    AppDestination.FallCrashDetection,
    AppDestination.KidsGuardChatCheck,
    AppDestination.TsApEmergencyDirectory,
    AppDestination.InsurancePlans -> WalkBottomTab.SHIELD

    AppDestination.VoiceControl -> WalkBottomTab.AI

    AppDestination.Account,
    AppDestination.Settings,
    AppDestination.AdminCrm,
    AppDestination.PlayStoreBuild,
    AppDestination.Closing -> WalkBottomTab.PROFILE
}
