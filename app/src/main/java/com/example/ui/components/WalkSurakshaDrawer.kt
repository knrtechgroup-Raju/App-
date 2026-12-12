package com.example.ui.components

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
import androidx.compose.material.icons.rounded.ContactEmergency
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppDestination
import com.example.data.LocalizedStrings
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.example.ui.theme.BrandGold
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LightYellow
import com.example.ui.theme.MintCanvasBottom
import com.example.ui.theme.MintCanvasTop
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange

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
    val homeWellnessItems = listOf(
        DrawerNavEntry(AppDestination.WalkAndRun, strings.navWalkRun, "Home & Steps", Icons.AutoMirrored.Rounded.DirectionsRun, "drawer_walk_run"),
        DrawerNavEntry(AppDestination.Account, "Account", "Profile, Orders & Help", Icons.Rounded.AccountCircle, "drawer_account"),
        DrawerNavEntry(AppDestination.Challenges, "Reports", "Day / Week / Month", Icons.Rounded.EmojiEvents, "drawer_challenges"),
        DrawerNavEntry(AppDestination.Leaderboard, "Leaderboard", "Weekly Top 10", Icons.Rounded.Leaderboard, "drawer_leaderboard"),
        DrawerNavEntry(AppDestination.HealthTips, strings.navTips, "Arogya Chitkalu", Icons.Rounded.Lightbulb, "drawer_tips"),
        DrawerNavEntry(AppDestination.DailyQuiz, strings.navQuiz, "Daily 5 Coins", Icons.Rounded.Quiz, "drawer_quiz")
    )

    val healthTrackersItems = listOf(
        DrawerNavEntry(AppDestination.WaterTracker, strings.navWater, "Neellu Tracker", Icons.Rounded.WaterDrop, "drawer_water"),
        DrawerNavEntry(AppDestination.SleepTracker, strings.navSleep, "Nidra Tracker", Icons.Rounded.Bedtime, "drawer_sleep"),
        DrawerNavEntry(AppDestination.MedicationReminder, "Tablet Reminders", "Pill Schedule • +2 Coins", Icons.Rounded.HealthAndSafety, "drawer_medication"),
        DrawerNavEntry(AppDestination.BmiCalculator, "BMI Calculator", "Body Mass Index", Icons.Rounded.Calculate, "drawer_bmi"),
        DrawerNavEntry(AppDestination.BpSugarTracker, "BP & Sugar Tracker", "Blood Pressure & Sugar", Icons.Rounded.MonitorHeart, "drawer_bp_sugar"),
        DrawerNavEntry(AppDestination.Breathing, strings.navBreathing, "Pranayama +5 Coins", Icons.Rounded.Air, "drawer_breathing")
    )

    val insuranceRewardsItems = listOf(
        DrawerNavEntry(AppDestination.InsurancePlans, strings.navPlans, "5 TATA AIA Plans", Icons.Rounded.HealthAndSafety, "drawer_plans"),
        DrawerNavEntry(AppDestination.Reward, strings.navReward, "Redeem Vouchers", Icons.Rounded.CardGiftcard, "drawer_reward"),
        DrawerNavEntry(AppDestination.ReferEarn, "Refer & Earn", "Friends +50 Coins", Icons.Rounded.Share, "drawer_refer_earn"),
        DrawerNavEntry(AppDestination.Upgrade, strings.navUpgrade, "3d Free • ₹199/mo • ₹999/yr", Icons.Rounded.WorkspacePremium, "drawer_upgrade")
    )

    val familySafetyItems = listOf(
        DrawerNavEntry(AppDestination.FamilyGroup, strings.navFamilyGroup, "FAM Code • Fall Guard", Icons.Rounded.FamilyRestroom, "drawer_family_group"),
        DrawerNavEntry(AppDestination.LiveGpsTracker, strings.navLiveGps, "Male Walker & Route", Icons.Rounded.MyLocation, "drawer_live_gps"),
        DrawerNavEntry(AppDestination.EmergencyContacts, strings.navContacts, "3 SOS Contacts", Icons.Rounded.ContactEmergency, "drawer_contacts")
    )

    val userEmail = com.google.firebase.Firebase.auth.currentUser?.email.orEmpty()
    val isOwner = userEmail.equals("knrtechgroup@gmail.com", ignoreCase = true) || !com.google.firebase.Firebase.auth.currentUser?.uid.isNullOrBlank()

    val settingsAdminItems = listOf(
        DrawerNavEntry(AppDestination.VoiceControl, "Voice Control", "Vani AI Assistant", Icons.Rounded.Mic, "drawer_voice_control"),
        DrawerNavEntry(AppDestination.Settings, strings.navSettings, "Language & FCM Alerts", Icons.Rounded.Settings, "drawer_settings")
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
        drawerContainerColor = PureWhite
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
                        Brush.verticalGradient(listOf(MintCanvasTop, MintCanvasBottom))
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PureWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(R.drawable.app_logo),
                                contentDescription = "App Logo",
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp))
                            )
                        }
                        Column {
                            Text(
                                text = "WalkSuraksha",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            Text(
                                text = "Walk, Earn & Stay Safe",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                        }
                    }

                    Surface(
                        color = LightYellow,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(RoundedCornerShape(50))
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
                                text = "$coins Coins = Rs $coins Voucher FREE",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 1. Home & Wellness
            homeWellnessItems.forEach { item ->
                DrawerNavItemRow(item, currentDestination == item.destination) {
                    onSelectDestination(item.destination)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp), color = SurakshaGreenBorder)
            Text(text = "Health & Fitness Trackers", style = MaterialTheme.typography.labelMedium, color = SurakshaOrange, modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp))

            // 2. Health Trackers
            healthTrackersItems.forEach { item ->
                DrawerNavItemRow(item, currentDestination == item.destination) {
                    onSelectDestination(item.destination)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp), color = SurakshaGreenBorder)
            Text(text = "Insurance & Rewards", style = MaterialTheme.typography.labelMedium, color = SurakshaOrange, modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp))

            // 3. Insurance & Rewards
            insuranceRewardsItems.forEach { item ->
                DrawerNavItemRow(item, currentDestination == item.destination) {
                    onSelectDestination(item.destination)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp), color = SurakshaGreenBorder)
            Text(text = "Family Safety & SOS", style = MaterialTheme.typography.labelMedium, color = SurakshaOrange, modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp))

            // 4. Family Safety
            familySafetyItems.forEach { item ->
                DrawerNavItemRow(item, currentDestination == item.destination) {
                    onSelectDestination(item.destination)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp), color = SurakshaGreenBorder)
            Text(text = "Settings & App Tools", style = MaterialTheme.typography.labelMedium, color = SurakshaOrange, modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp))

            // 5. Settings & Admin
            settingsAdminItems.forEach { item ->
                DrawerNavItemRow(item, currentDestination == item.destination) {
                    onSelectDestination(item.destination)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DrawerNavItemRow(
    item: DrawerNavEntry,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.titleSmall
                )
                    Text(
                    text = item.subLabelTenglish,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) SurakshaGreenDark else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
            selectedContainerColor = SurakshaGreenSoft,
            selectedIconColor = SurakshaGreenDark,
            selectedTextColor = SurakshaGreenDark,
            unselectedContainerColor = PureWhite,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .testTag(item.tag)
    )
}
