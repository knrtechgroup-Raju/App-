package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.ContactEmergency
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppDestination
import com.example.data.LocalizedStrings
import com.example.ui.theme.BrandGold
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WalkTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

data class DrawerNavEntry(
    val destination: AppDestination,
    val label: String,
    val subLabelTenglish: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
fun WalkSurakshaDrawerSheet(
    currentDestination: AppDestination,
    coins: Int,
    strings: LocalizedStrings,
    onSelectDestination: (AppDestination) -> Unit
) {
    val walkPalette = WalkTheme.colors

    val homeWellnessItems = listOf(
        DrawerNavEntry(AppDestination.WalkAndRun, strings.navWalkRun, "Home & Steps", Icons.AutoMirrored.Rounded.DirectionsRun, "drawer_walk_run"),
        DrawerNavEntry(AppDestination.Account, "My Profile", "Account, Orders & Help", Icons.Rounded.AccountCircle, "drawer_account"),
        DrawerNavEntry(AppDestination.Challenges, "Reports", "Day / Week / Month", Icons.Rounded.EmojiEvents, "drawer_challenges"),
        DrawerNavEntry(AppDestination.ChallengeEvents, "Upcoming Events", "Marathons • Friends • Bonus Coins", Icons.Rounded.EmojiEvents, "drawer_challenge_events"),
        DrawerNavEntry(AppDestination.Leaderboard, "Leaderboard", "Weekly Top 10", Icons.Rounded.Leaderboard, "drawer_leaderboard"),
        DrawerNavEntry(AppDestination.HealthTips, strings.navTips, "Arogya Chitkalu", Icons.Rounded.Lightbulb, "drawer_tips"),
        DrawerNavEntry(AppDestination.DailyQuiz, strings.navQuiz, "5 Daily Questions • 25 Coins", Icons.Rounded.Quiz, "drawer_quiz")
    )

    val healthTrackersItems = listOf(
        DrawerNavEntry(AppDestination.FoodDiet, "Food Diet", "Indian Meals • Daily Macros", Icons.Rounded.Restaurant, "drawer_food_diet"),
        DrawerNavEntry(AppDestination.WaterTracker, strings.navWater, "Neellu Tracker", Icons.Rounded.WaterDrop, "drawer_water"),
        DrawerNavEntry(AppDestination.SleepTracker, strings.navSleep, "Nidra Tracker", Icons.Rounded.Bedtime, "drawer_sleep"),
        DrawerNavEntry(AppDestination.MedicationReminder, "Medicine Reminder", "Schedule • +10 Coins", Icons.Rounded.HealthAndSafety, "drawer_medication"),
        DrawerNavEntry(AppDestination.BmiCalculator, "BMI Calculator", "Body Mass Index", Icons.Rounded.Calculate, "drawer_bmi"),
        DrawerNavEntry(AppDestination.BpSugarTracker, "BP & Sugar Tracker", "Blood Pressure & Sugar", Icons.Rounded.MonitorHeart, "drawer_bp_sugar"),
        DrawerNavEntry(AppDestination.Breathing, strings.navBreathing, "Pranayama +5 Coins", Icons.Rounded.Air, "drawer_breathing")
    )

    val insuranceRewardsItems = listOf(
        DrawerNavEntry(AppDestination.InsurancePlans, strings.navPlans, "Life • Health • Term Plans", Icons.Rounded.HealthAndSafety, "drawer_plans"),
        DrawerNavEntry(AppDestination.Reward, strings.navReward, "My Coins & Vouchers", Icons.Rounded.CardGiftcard, "drawer_reward"),
        DrawerNavEntry(AppDestination.ReferEarn, "Refer & Earn", "Friends +50 Coins", Icons.Rounded.Share, "drawer_refer_earn"),
        DrawerNavEntry(AppDestination.Upgrade, strings.navUpgrade, "3d Free • ₹199/mo • ₹999/yr", Icons.Rounded.WorkspacePremium, "drawer_upgrade")
    )

    val kidsGuardItems = listOf(
        DrawerNavEntry(AppDestination.ParentalControl, "Kids Guard", "App Control & Screen Mirror", Icons.Rounded.SupervisorAccount, "drawer_parental_control"),
        DrawerNavEntry(AppDestination.KidsGuardChatCheck, "WhatsApp & SMS Check", "Privacy-First Safety Alerts", Icons.Rounded.ChatBubble, "drawer_kids_guard_chat_check")
    )

    val familySafetyItems = listOf(
        DrawerNavEntry(AppDestination.FamilyGroup, strings.navFamilyGroup, "FAM Code • Fall Guard", Icons.Rounded.FamilyRestroom, "drawer_family_group"),
        DrawerNavEntry(AppDestination.FallCrashDetection, "Fall & Crash Detection", "Auto 30s SOS • GPS • Sensors", Icons.Rounded.HealthAndSafety, "drawer_fall_crash"),
        DrawerNavEntry(AppDestination.LiveGpsTracker, strings.navLiveGps, "Walking & Running Tracker", Icons.Rounded.MyLocation, "drawer_live_gps"),
        DrawerNavEntry(AppDestination.EmergencyContacts, strings.navContacts, "3 SOS • TS & AP Nearby", Icons.Rounded.ContactEmergency, "drawer_contacts"),
        DrawerNavEntry(AppDestination.SmartWatchConnect, "Smart Watch Connect", "Sync. Track. Stay Healthy.", Icons.Rounded.Watch, "drawer_smart_watch_connect")
    )

    val userEmail = Firebase.auth.currentUser?.email.orEmpty()
    val isOwner = userEmail.equals("knrtechgroup@gmail.com", ignoreCase = true) || !Firebase.auth.currentUser?.uid.isNullOrBlank()

    val settingsAdminItems = listOf(
        DrawerNavEntry(AppDestination.VoiceControl, "Gemini AI Agent", "Telugu & English AI", Icons.Rounded.AutoAwesome, "drawer_voice_control"),
        DrawerNavEntry(AppDestination.Settings, strings.navSettings, "Theme, Language & Alerts", Icons.Rounded.Settings, "drawer_settings"),
        DrawerNavEntry(AppDestination.Closing, "Closing Screen", "Walk Today • Live Secure", Icons.Rounded.VerifiedUser, "drawer_closing_screen")
    ) + if (isOwner) {
        listOf(
            DrawerNavEntry(AppDestination.AdminCrm, strings.navAdminCrm, "RevInsure Walk CRM", Icons.Rounded.AdminPanelSettings, "drawer_admin_crm"),
            DrawerNavEntry(AppDestination.AutomationAndWatch, strings.navAutomationWatch, "n8n • Gemini • Watch", Icons.Rounded.AutoAwesome, "drawer_automation_watch"),
            DrawerNavEntry(AppDestination.PlayStoreBuild, strings.navPlayStoreBuild, "AAB • Icon • Listing", Icons.Rounded.Publish, "drawer_play_store")
        )
    } else {
        emptyList()
    }

    ModalDrawerSheet(
        modifier = Modifier.width(308.dp),
        drawerContainerColor = walkPalette.cardSurface
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(walkPalette.heroTop, walkPalette.heroBottom))
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = PureWhite,
                            border = BorderStroke(2.dp, LimeAccent),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Image(
                                    painter = painterResource(R.drawable.app_logo),
                                    contentDescription = "App Logo",
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Walk & Suraksha",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                            Text(
                                text = "Every Step. More Rewards.",
                                style = MaterialTheme.typography.labelSmall,
                                color = LimeAccent
                            )
                        }
                    }

                    Surface(
                        color = PureWhite.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(BrandGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "₹",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = InkPrimary
                                )
                            }
                            Text(
                                text = "$coins Coins • Rs $coins Free Value",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            homeWellnessItems.forEach { item ->
                DrawerNavItemRow(item, currentDestination == item.destination) {
                    onSelectDestination(item.destination)
                }
            }

            DrawerSectionHeader("Health & Fitness Trackers")
            healthTrackersItems.forEach { item ->
                DrawerNavItemRow(item, currentDestination == item.destination) {
                    onSelectDestination(item.destination)
                }
            }

            DrawerSectionHeader("Insurance & Rewards")
            insuranceRewardsItems.forEach { item ->
                DrawerNavItemRow(item, currentDestination == item.destination) {
                    onSelectDestination(item.destination)
                }
            }

            DrawerSectionHeader("Kids Guard")
            kidsGuardItems.forEach { item ->
                DrawerNavItemRow(item, currentDestination == item.destination) {
                    onSelectDestination(item.destination)
                }
            }

            DrawerSectionHeader("Family Safety & SOS")
            familySafetyItems.forEach { item ->
                val isSelected = currentDestination == item.destination ||
                    (item.destination == AppDestination.EmergencyContacts &&
                        currentDestination == AppDestination.TsApEmergencyDirectory)
                DrawerNavItemRow(item, isSelected) {
                    onSelectDestination(item.destination)
                }
            }

            DrawerSectionHeader("Settings & App Tools")
            settingsAdminItems.forEach { item ->
                DrawerNavItemRow(item, currentDestination == item.destination) {
                    onSelectDestination(item.destination)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun DrawerSectionHeader(title: String) {
    val walkPalette = WalkTheme.colors
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        color = walkPalette.cardBorder
    )
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = if (walkPalette.isDark) LimeAccent else ForestGreenPrimary,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
    )
}

@Composable
private fun DrawerNavItemRow(
    item: DrawerNavEntry,
    selected: Boolean,
    onClick: () -> Unit
) {
    val walkPalette = WalkTheme.colors
    NavigationDrawerItem(
        label = {
            Text(
                text = item.label,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label
            )
        },
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = walkPalette.emeraldSoft,
            selectedIconColor = if (walkPalette.isDark) LimeAccent else ForestGreenPrimary,
            selectedTextColor = if (walkPalette.isDark) LimeAccent else ForestGreenPrimary,
            unselectedContainerColor = Color.Transparent,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .testTag(item.tag)
    )
}
