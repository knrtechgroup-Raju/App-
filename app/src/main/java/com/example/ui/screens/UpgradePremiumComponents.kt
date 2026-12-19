package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.CrisisAlert
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.AppDestination
import com.example.data.NetBankingBank
import com.example.data.PaymentMethodOption
import com.example.data.RazorpayKeyMode
import com.example.data.UpgradePlanOption
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefGoldInk
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.SurakshaOrangeSoft
import kotlin.random.Random

internal val PremiumGoldLight = Color(0xFFFFE57F)
internal val PremiumGoldMain = Color(0xFFFFC107)
internal val PremiumGoldDeep = Color(0xFFD99B00)
internal val PremiumGreenCheck = Color(0xFF16A34A)
internal val VerifiedBlue = Color(0xFF1D9BF0)

@Composable
internal fun UpgradeHeroBannerCard(
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.2.dp, PremiumGoldMain.copy(alpha = 0.55f)),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("upgrade_hero_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF062C1E), ForestGreenDeep, Color(0xFF145E3E))
                    )
                )
        ) {
            // Generated Gold Crown + Coins Pile art aligned to the right half
            Image(
                painter = painterResource(id = R.drawable.img_premium_crown_coins_1797412125979),
                contentDescription = "Gold Crown on Gold Coins",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxWidth(0.70f)
                    .height(190.dp)
            )

            // Smooth emerald gradient scrim from left so white & gold copy pops cleanly
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF072E20),
                                Color(0xFF083525).copy(alpha = 0.92f),
                                Color(0xFF003B36).copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(0.62f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Upgrade to",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic
                            ),
                            color = PureWhite
                        )
                        Text(
                            text = "PREMIUM",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            ),
                            color = PremiumGoldLight
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Unlock faster rewards, exclusive insurance benefits & a healthier you!",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            ),
                            color = PureWhite.copy(alpha = 0.92f)
                        )
                    }

                    // Top-Right Gold Crown Seal
                    Surface(
                        shape = CircleShape,
                        color = ForestGreenDeep.copy(alpha = 0.72f),
                        border = BorderStroke(1.5.dp, PremiumGoldMain),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = "Premium Crown",
                                tint = PremiumGoldLight,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                // Bottom 3 Highlight Pills
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF052418).copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        HeroMiniPill(
                            icon = Icons.Rounded.MonetizationOn,
                            label = "2X Coins",
                            tint = PremiumGoldLight
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(16.dp)
                                .background(PureWhite.copy(alpha = 0.2f))
                        )
                        HeroMiniPill(
                            icon = Icons.Rounded.Shield,
                            label = "SOS + AI Guard",
                            tint = LimeAccent
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(16.dp)
                                .background(PureWhite.copy(alpha = 0.2f))
                        )
                        HeroMiniPill(
                            icon = Icons.Rounded.HealthAndSafety,
                            label = "Insurance Boost",
                            tint = PremiumGoldLight
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMiniPill(
    icon: ImageVector,
    label: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            ),
            color = PureWhite,
            maxLines = 1
        )
    }
}

private data class PremiumBenefitItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
    val badge: String? = null,
    val destination: AppDestination? = null
)

private data class PremiumBenefitGroup(
    val header: String,
    val teluguHeader: String,
    val items: List<PremiumBenefitItem>
)

@Composable
internal fun UpgradeBenefitsVerticalCard(
    modifier: Modifier = Modifier,
    onFeatureClick: (AppDestination) -> Unit = {}
) {
    val benefitGroups = remember {
        listOf(
            PremiumBenefitGroup(
                header = "Safety & Family",
                teluguHeader = "రక్షణ & ఫ్యామిలీ",
                items = listOf(
                    PremiumBenefitItem(
                        title = "Voice SOS Guard & Siren",
                        subtitle = "Hands-free Telugu/English/Hindi SOS & alarm siren",
                        icon = Icons.Rounded.Mic,
                        iconTint = Color(0xFFDC2626),
                        iconBg = Color(0xFFFEE2E2),
                        badge = "PRO",
                        destination = AppDestination.VoiceControl
                    ),
                    PremiumBenefitItem(
                        title = "Fall & Crash Detection",
                        subtitle = "Real-time motion sensor alert & auto countdown",
                        icon = Icons.Rounded.CrisisAlert,
                        iconTint = Color(0xFFB91C1C),
                        iconBg = Color(0xFFFEE2E2),
                        destination = AppDestination.FallCrashDetection
                    ),
                    PremiumBenefitItem(
                        title = "Emergency Contacts Auto-SOS",
                        subtitle = "3s hold sends SMS, WhatsApp & Maps link + auto call",
                        icon = Icons.Rounded.ContactPhone,
                        iconTint = Color(0xFF15803D),
                        iconBg = Color(0xFFDCFCE7),
                        destination = AppDestination.EmergencyContacts
                    ),
                    PremiumBenefitItem(
                        title = "Safety Family & Kids Guard",
                        subtitle = "Live family tracking, safe zones & chat safety check",
                        icon = Icons.Rounded.SupervisorAccount,
                        iconTint = Color(0xFFEA580C),
                        iconBg = Color(0xFFFFEDD5),
                        destination = AppDestination.ParentalControl
                    )
                )
            ),
            PremiumBenefitGroup(
                header = "AI & Smart Sync",
                teluguHeader = "AI & స్మార్ట్ వాచ్",
                items = listOf(
                    PremiumBenefitItem(
                        title = "Gemini AI Voice Assistant",
                        subtitle = "Smart Telugu/English coaching & voice navigation",
                        icon = Icons.Rounded.AutoAwesome,
                        iconTint = Color(0xFF6D28D9),
                        iconBg = Color(0xFFEDE9FE),
                        badge = "AI",
                        destination = AppDestination.VoiceControl
                    ),
                    PremiumBenefitItem(
                        title = "Smart Watch Connect",
                        subtitle = "Sync watch steps, heart rate & instant SOS",
                        icon = Icons.Rounded.Watch,
                        iconTint = Color(0xFF0F766E),
                        iconBg = Color(0xFFCCFBF1),
                        destination = AppDestination.SmartWatchConnect
                    )
                )
            ),
            PremiumBenefitGroup(
                header = "Health & Wellness",
                teluguHeader = "ఆరోగ్యం & ఫిట్‌నెస్",
                items = listOf(
                    PremiumBenefitItem(
                        title = "BP, Sugar & BMI Analytics",
                        subtitle = "Unlimited vitals logs, health reports & trends",
                        icon = Icons.Rounded.MonitorHeart,
                        iconTint = Color(0xFFBE185D),
                        iconBg = Color(0xFFFCE7F3),
                        destination = AppDestination.BpSugarTracker
                    ),
                    PremiumBenefitItem(
                        title = "Water, Sleep, Breathing & Pills",
                        subtitle = "Full daily reminders, sleep score & guided breathing",
                        icon = Icons.Rounded.Medication,
                        iconTint = Color(0xFF0284C7),
                        iconBg = Color(0xFFE0F2FE),
                        destination = AppDestination.MedicationReminder
                    )
                )
            ),
            PremiumBenefitGroup(
                header = "Rewards & Insurance",
                teluguHeader = "రివార్డ్స్ & ఇన్సూరెన్స్",
                items = listOf(
                    PremiumBenefitItem(
                        title = "TATA AIA Insurance Boost",
                        subtitle = "Higher protection cover & member discounts",
                        icon = Icons.Rounded.HealthAndSafety,
                        iconTint = Color(0xFF1D4ED8),
                        iconBg = Color(0xFFDBEAFE),
                        destination = AppDestination.InsurancePlans
                    ),
                    PremiumBenefitItem(
                        title = "2X Walking Coins & Daily Quiz",
                        subtitle = "Double step coins, quiz rewards & pro challenges",
                        icon = Icons.Rounded.MonetizationOn,
                        iconTint = PremiumGoldDeep,
                        iconBg = Color(0xFFFEF3C7),
                        badge = "2X",
                        destination = AppDestination.DailyQuiz
                    ),
                    PremiumBenefitItem(
                        title = "Refer & Earn Extra Bonus",
                        subtitle = "Earn ₹50 + 7 days free Premium per friend",
                        icon = Icons.Rounded.CardGiftcard,
                        iconTint = PremiumGreenCheck,
                        iconBg = Color(0xFFDCFCE7),
                        destination = AppDestination.ReferEarn
                    ),
                    PremiumBenefitItem(
                        title = "No Ads & 24x7 Priority Support",
                        subtitle = "100% ad-free experience with faster assistance",
                        icon = Icons.Rounded.VerifiedUser,
                        iconTint = Color(0xFF4F46E5),
                        iconBg = Color(0xFFE0E7FF)
                    )
                )
            )
        )
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        shadowElevation = 5.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("upgrade_benefits_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "All Premium Features",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        ),
                        color = ForestGreenDeep
                    )
                    Text(
                        text = "యాప్ లోని అన్ని ప్రీమియం ఫీచర్లు",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                            fontSize = 10.5.sp
                        ),
                        color = InkSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFDFF7C6),
                    border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = PremiumGreenCheck,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "12 Features",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ForestGreenDeep
                        )
                    }
                }
            }

            benefitGroups.forEachIndexed { groupIndex, group ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF1F7F3),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = if (groupIndex == 0) 2.dp else 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = group.header.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                letterSpacing = 0.6.sp
                            ),
                            color = ForestGreenDeep
                        )
                        Text(
                            text = group.teluguHeader,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                fontSize = 10.sp
                            ),
                            color = InkSecondary
                        )
                    }
                }

                group.items.forEachIndexed { index, item ->
                    val rowModifier = if (item.destination != null) {
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onFeatureClick(item.destination) }
                            .padding(vertical = 5.dp, horizontal = 2.dp)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp, horizontal = 2.dp)
                    }
                    Row(
                        modifier = rowModifier,
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(item.iconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = item.iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (item.badge != null) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFFFEF3C7),
                                        border = BorderStroke(0.5.dp, PremiumGoldMain)
                                    ) {
                                        Text(
                                            text = item.badge,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = Color(0xFF92400E),
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Included",
                            tint = PremiumGreenCheck,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (index < group.items.lastIndex) {
                        HorizontalDivider(color = Color(0xFFEDF2EE), thickness = 1.dp)
                    }
                }
            }
        }
    }
}

@Composable
internal fun UpgradeChoosePlanSection(
    selectedPlan: UpgradePlanOption,
    onSelectPlan: (UpgradePlanOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val plans = remember {
        listOf(
            UpgradePlanOption.MONTHLY,
            UpgradePlanOption.QUARTERLY,
            UpgradePlanOption.YEARLY
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Choose Your Plan",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                ),
                color = PureWhite
            )
            Text(
                text = "Cancel Anytime",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = LimeAccent
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            plans.forEach { plan ->
                val isSelected = selectedPlan == plan
                val isBestValue = plan == UpgradePlanOption.QUARTERLY
                val cardBrush = if (isSelected) {
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF3FFE2), Color(0xFFD6F79B), LimeBright)
                    )
                } else {
                    Brush.verticalGradient(colors = listOf(PureWhite, PureWhite))
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = if (isBestValue) 0.dp else 10.dp)
                ) {
                    Surface(
                        onClick = { onSelectPlan(plan) },
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) LimeBright else Color(0xFFD7E4DC)
                        ),
                        shadowElevation = if (isSelected) 8.dp else 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isBestValue) 168.dp else 156.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardBrush)
                            .testTag("plan_card_${plan.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    top = if (isBestValue) 20.dp else 12.dp,
                                    bottom = 10.dp,
                                    start = 6.dp,
                                    end = 6.dp
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = plan.title,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ForestGreenDeep,
                                maxLines = 1
                            )

                            val periodSuffix = when (plan) {
                                UpgradePlanOption.MONTHLY -> "/month"
                                UpgradePlanOption.QUARTERLY -> "/3 months"
                                UpgradePlanOption.YEARLY -> "/year"
                                else -> ""
                            }

                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            fontSize = 23.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ForestGreenDeep
                                        )
                                    ) {
                                        append("₹${plan.priceInr}")
                                    }
                                    withStyle(
                                        SpanStyle(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InkSecondary
                                        )
                                    ) {
                                        append(" $periodSuffix")
                                    }
                                },
                                maxLines = 1
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = plan.subtitle,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 11.sp,
                                        fontWeight = if (plan == UpgradePlanOption.QUARTERLY) FontWeight.ExtraBold else FontWeight.Medium
                                    ),
                                    color = if (plan == UpgradePlanOption.QUARTERLY) ForestGreenPrimary else InkSecondary,
                                    maxLines = 1
                                )
                                if (plan == UpgradePlanOption.YEARLY) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalOffer,
                                            contentDescription = null,
                                            tint = PremiumGreenCheck,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = "Save 33%",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = PremiumGreenCheck
                                        )
                                    }
                                }
                            }

                            Icon(
                                imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = if (isSelected) "Selected" else "Not selected",
                                tint = if (isSelected) PremiumGreenCheck else InkMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (isBestValue) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFD6F79B),
                            border = BorderStroke(1.dp, LimeBright),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (-10).dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = PremiumGoldDeep,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "BEST VALUE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = LimeDeepInk
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dynamic Selected Plan Highlights Card
        val planPerks = remember(selectedPlan) {
            when (selectedPlan) {
                UpgradePlanOption.MONTHLY -> listOf(
                    "Zero Ads + 2X Walking Coins & Daily Quiz",
                    "Voice SOS Guard, Siren & Fall/Crash Detection",
                    "Emergency Contacts Auto-SOS (SMS + WhatsApp + Maps)",
                    "Gemini AI Voice, Kids Guard & Safety Family",
                    "All Health Trackers (BP, Sugar, BMI, Water, Sleep, Pills, Breathing)"
                )
                UpgradePlanOption.QUARTERLY -> listOf(
                    "Everything in Monthly Plan + Save 16% (₹83/month)",
                    "Voice SOS Guard, Fall/Crash Detection & Live Family Map",
                    "Smart Watch Sync & Unlimited BP/Sugar/BMI Reports",
                    "TATA AIA Insurance Discount Boost & Priority Challenges",
                    "Zero Ads + 24x7 Priority Safety Support"
                )
                UpgradePlanOption.YEARLY -> listOf(
                    "All 12 Premium Features Unlocked + Save 33% (₹67/month)",
                    "Full-Year Voice SOS, Fall/Crash & Kids Guard Protection",
                    "Maximum TATA AIA Insurance Cover & Member Discount",
                    "Extra Refer & Earn Bonus + 2X Coins All Year",
                    "Zero Ads, Gemini AI Voice, Smart Watch & Priority Support"
                )
                else -> listOf(
                    "Try 0 Ads + 2X Coins + All WalkSuraksha Safety Features"
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0A4A33).copy(alpha = 0.85f),
            border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("selected_plan_features_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedPlan.title} Plan Includes",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        ),
                        color = PureWhite
                    )
                    Text(
                        text = selectedPlan.durationLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = LimeAccent
                    )
                }
                planPerks.forEach { perk ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = LimeAccent,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(14.dp)
                        )
                        Text(
                            text = perk,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp
                            ),
                            color = PureWhite.copy(alpha = 0.94f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun UpgradePaymentMethodCard(
    selectedPlan: UpgradePlanOption,
    selectedMethod: PaymentMethodOption,
    selectedMode: RazorpayKeyMode,
    selectedBank: NetBankingBank,
    onSelectMethod: (PaymentMethodOption) -> Unit,
    onSelectMode: (RazorpayKeyMode) -> Unit,
    onSelectBank: (NetBankingBank) -> Unit,
    modifier: Modifier = Modifier
) {
    val activePlan = if (selectedPlan.isFreeTrial) UpgradePlanOption.QUARTERLY else selectedPlan
    val durationText = when (activePlan) {
        UpgradePlanOption.MONTHLY -> "for 1 Month • Inclusive of taxes"
        UpgradePlanOption.QUARTERLY -> "for 3 Months • Inclusive of taxes"
        UpgradePlanOption.YEARLY -> "for 1 Year • Inclusive of taxes"
        else -> "Inclusive of taxes"
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        shadowElevation = 5.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("upgrade_payment_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Payment Method",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = InkSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFEAF7ED),
                    border = BorderStroke(1.dp, Color(0xFFC8EBD0))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = PremiumGreenCheck,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Secure Payment",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ForestGreenDeep
                        )
                    }
                }
            }

            // 4 Options Row: UPI, Card, Paytm Wallet, More
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaymentMethodTile(
                    selected = selectedMethod == PaymentMethodOption.UPI,
                    onClick = { onSelectMethod(PaymentMethodOption.UPI) },
                    testTagName = "pay_method_upi",
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = ForestGreenDeep, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic)) {
                                    append("UPI")
                                }
                                withStyle(SpanStyle(color = PremiumGreenCheck, fontWeight = FontWeight.ExtraBold)) {
                                    append("▸")
                                }
                            },
                            fontSize = 17.sp
                        )
                    }
                }

                PaymentMethodTile(
                    selected = selectedMethod == PaymentMethodOption.CARD,
                    onClick = { onSelectMethod(PaymentMethodOption.CARD) },
                    testTagName = "pay_method_card",
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        MastercardLogoIcon()
                        Text(
                            text = "Card",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = InkPrimary,
                            maxLines = 1
                        )
                    }
                }

                PaymentMethodTile(
                    selected = selectedMethod == PaymentMethodOption.PAYTM_WALLET,
                    onClick = { onSelectMethod(PaymentMethodOption.PAYTM_WALLET) },
                    testTagName = "pay_method_paytm",
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color(0xFF002E6E), fontWeight = FontWeight.ExtraBold)) {
                                    append("Pay")
                                }
                                withStyle(SpanStyle(color = Color(0xFF00BAF2), fontWeight = FontWeight.ExtraBold)) {
                                    append("tm")
                                }
                            },
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Wallet",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = InkSecondary,
                            maxLines = 1
                        )
                    }
                }

                PaymentMethodTile(
                    selected = selectedMethod == PaymentMethodOption.NET_BANKING || selectedMethod == PaymentMethodOption.QR_CODE,
                    onClick = { onSelectMethod(PaymentMethodOption.NET_BANKING) },
                    testTagName = "pay_method_more",
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .border(1.5.dp, InkPrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = null,
                                tint = InkPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "More",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = InkSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Expand extra Bank / Razorpay Key mode chips cleanly if "More" is chosen
            AnimatedVisibility(visible = selectedMethod == PaymentMethodOption.NET_BANKING) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NetBankingBank.entries.forEach { bank ->
                            FilterChip(
                                selected = selectedBank == bank,
                                onClick = { onSelectBank(bank) },
                                label = { Text(bank.displayName, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreenSoft,
                                    selectedLabelColor = ForestGreenDeep
                                )
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RazorpayKeyMode.entries.forEach { mode ->
                            FilterChip(
                                selected = selectedMode == mode,
                                onClick = { onSelectMode(mode) },
                                label = { Text(mode.label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreenDeep,
                                    selectedLabelColor = PureWhite
                                )
                            )
                        }
                    }
                }
            }

            // Light Green Total Payable Bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFECF8EE),
                border = BorderStroke(1.dp, Color(0xFFD2EED6)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Total Payable",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = ForestGreenDeep
                        )
                        Text(
                            text = durationText,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = InkSecondary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "₹${activePlan.priceInr}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = ForestGreenDeep
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = PremiumGreenCheck,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "256-bit Encrypted",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = PremiumGreenCheck
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodTile(
    selected: Boolean,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Color(0xFFEDF9EE) else Color(0xFFFAFAFA),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) PremiumGreenCheck else Color(0xFFE3EAE5)
        ),
        modifier = modifier
            .height(58.dp)
            .testTag(testTagName)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                content()
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected payment method",
                    tint = PremiumGreenCheck,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun MastercardLogoIcon() {
    Canvas(modifier = Modifier.size(width = 30.dp, height = 18.dp)) {
        val r = size.height / 2f
        drawCircle(
            color = Color(0xFFEB001B),
            radius = r,
            center = Offset(size.width * 0.36f, r)
        )
        drawCircle(
            color = Color(0xFFF79E1B).copy(alpha = 0.9f),
            radius = r,
            center = Offset(size.width * 0.64f, r)
        )
    }
}

@Composable
internal fun UpgradeTestimonialCard(
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        shadowElevation = 5.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("upgrade_testimonial_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "“",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 26.sp
                    ),
                    color = LimeBright
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(5) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = PremiumGoldMain,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Text(
                text = "Premium made my walks more rewarding! I earned twice the coins and got a better insurance plan for my family.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                ),
                color = InkPrimary
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_priya_avatar_1797412124877),
                        contentDescription = "Priya Sharma photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, LimeBright, CircleShape)
                    )
                    Column {
                        Text(
                            text = "Priya Sharma",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = ForestGreenDeep
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Premium Member • Hyderabad",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = PremiumGoldMain,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Verified User",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = InkSecondary
                    )
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Verified User",
                        tint = VerifiedBlue,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun UpgradeTestSandboxDialog(
    plan: UpgradePlanOption,
    method: PaymentMethodOption,
    onSuccess: () -> Unit,
    onFail: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = "Razorpay Test Sandbox",
                style = MaterialTheme.typography.titleLarge,
                color = SurakshaGreenDark
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Plan: ${plan.title} (${plan.durationLabel})\nMethod: ${method.title} (${method.subtitle})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkPrimary
                )
                Text(
                    text = "Test Key mode simulation: Confirming payment activates Premium (0 Ads + 2X Coins) and syncs with Firebase.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onSuccess,
                colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite),
                modifier = Modifier.testTag("sandbox_success_button")
            ) {
                Text("Pay ₹${plan.priceInr} (Success)")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onFail,
                    border = BorderStroke(1.dp, Color(0xFFD32F2F)),
                    modifier = Modifier.testTag("sandbox_fail_button")
                ) {
                    Text("Simulate Fail", color = Color(0xFFD32F2F))
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
internal fun UpgradeSuccessCelebrationDialog(
    planTitle: String,
    paymentId: String,
    methodLabel: String,
    isSignedIn: Boolean,
    onDismiss: () -> Unit
) {
    val confettiTransition = rememberInfiniteTransition(label = "premiumConfetti")
    val fallProgress by confettiTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Restart),
        label = "confettiFall"
    )
    val confettiParticles = remember {
        val rnd = Random(2026)
        List(28) {
            Triple(
                rnd.nextFloat(),
                rnd.nextFloat(),
                listOf(SurakshaGreen, SurakshaOrange, PremiumGoldMain, LimeBright)[it % 4]
            )
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn()) {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(2.dp, LimeBright)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    ) {
                        confettiParticles.forEach { (xRatio, offset, color) ->
                            val y = ((fallProgress + offset) % 1f) * size.height
                            drawCircle(
                                color = color.copy(alpha = 0.72f),
                                radius = 7f,
                                center = Offset(xRatio * size.width, y)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(SurakshaGreenSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = SurakshaGreen,
                                modifier = Modifier.size(44.dp)
                            )
                        }

                        Text(
                            text = "Welcome to WalkSuraksha Premium!",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = SurakshaGreenDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("premium_success_headline")
                        )

                        Text(
                            text = "Plan: $planTitle\n0 Ads Activated • 2X Coins Started\nMethod: ${methodLabel.ifBlank { "UPI" }}\nRef ID: ${paymentId.ifBlank { "Verified" }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary,
                            textAlign = TextAlign.Center
                        )

                        Surface(
                            color = SurakshaOrangeSoft,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SurakshaOrangeBorder)
                        ) {
                            Text(
                                text = if (isSignedIn) "Firebase Premium Synced ✓" else "Local Premium Active ✓",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = SurakshaOrange,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        Button(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("premium_celebration_done_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreenDeep,
                                contentColor = PureWhite
                            )
                        ) {
                            Text("Awesome! Start Earning 2X Coins", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
