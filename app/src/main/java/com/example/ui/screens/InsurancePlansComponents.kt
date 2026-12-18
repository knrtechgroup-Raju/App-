package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Elderly
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.InsurancePlanFilter
import com.example.data.InsurancePlanIconStyle
import com.example.data.InsuranceProductPlan
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefGold

private val PopularGoldStart = Color(0xFFFCD34D)
private val PopularGoldEnd = Color(0xFFF59E0B)
private val CardDivider = Color(0xFFE6EEE9)
private val StatGreen = Color(0xFF16A34A)
private val StatBlue = Color(0xFF1D8BF1)
private val PurpleCare = Color(0xFF7C3AED)

@Composable
fun InsuranceTopHeaderBar(
    hasAlerts: Boolean,
    onBack: () -> Unit,
    onShieldClick: () -> Unit,
    onBellClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(PureWhite.copy(alpha = 0.14f))
                    .testTag("plans_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = PureWhite
                )
            }

            Text(
                text = "Insurance Plans",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                ),
                color = PureWhite,
                maxLines = 1
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onShieldClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("plans_promise_badge_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.14f))
                        .border(1.2.dp, LimeBright.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = "WalkSuraksha Promise",
                        tint = LimeBright,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Box(contentAlignment = Alignment.Center) {
                IconButton(
                    onClick = onBellClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("plans_alerts_bell_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Insurance Alerts",
                        tint = PureWhite,
                        modifier = Modifier.size(23.dp)
                    )
                }
                if (hasAlerts) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-10).dp, y = 10.dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                            .border(1.5.dp, ForestGreenDeep, CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
fun InsuranceHeroFamilyBanner(
    onPromiseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.42f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF0B452F),
                            Color(0xFF136846),
                            Color(0xFF197B53)
                        )
                    )
                )
        ) {
            // Right Side: Happy Indian Family Photo smoothly blended into the emerald gradient
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxWidth(0.56f)
                    .fillMaxHeight()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_indian_family_insurance_1797363932816),
                    contentDescription = "Happy Indian Family",
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF136846),
                                    Color(0xFF136846).copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            // Left Content: Headlines + WalkSuraksha Promise Pill
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.64f)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "PROTECT YOUR FAMILY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp
                        ),
                        color = LimeBright
                    )

                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = PureWhite, fontWeight = FontWeight.ExtraBold)) {
                                append("Live ")
                            }
                            withStyle(SpanStyle(color = LimeBright, fontWeight = FontWeight.ExtraBold)) {
                                append("Worry Free")
                            }
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 23.sp,
                            lineHeight = 27.sp
                        ),
                        maxLines = 1
                    )

                    Text(
                        text = "Life • Health • Term Plans for Every Need",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = PureWhite.copy(alpha = 0.90f),
                        maxLines = 2
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    onClick = onPromiseClick,
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF0A3D2A).copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.45f)),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = LimeBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "WalkSuraksha Promise",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = PureWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InsuranceFiltersBar(
    selectedFilter: InsurancePlanFilter,
    onSelectFilter: (InsurancePlanFilter) -> Unit,
    onSortClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InsurancePlanFilter.entries.forEach { filter ->
                val isSelected = selectedFilter == filter
                val icon = when (filter) {
                    InsurancePlanFilter.ALL -> Icons.Rounded.VerifiedUser
                    InsurancePlanFilter.LIFE -> Icons.Rounded.MonitorHeart
                    InsurancePlanFilter.HEALTH -> Icons.Rounded.AddBox
                    InsurancePlanFilter.TERM -> Icons.Rounded.BeachAccess
                    InsurancePlanFilter.FAMILY -> Icons.Rounded.Groups
                }
                Surface(
                    onClick = { onSelectFilter(filter) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) ForestGreenPrimary else PureWhite,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) ForestGreenPrimary else Color(0xFFD5E4DA)
                    ),
                    shadowElevation = if (isSelected) 3.dp else 1.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("filter_chip_${filter.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) PureWhite else ForestGreenPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = if (isSelected) PureWhite else InkPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
            onClick = onSortClick,
            modifier = Modifier
                .size(48.dp)
                .testTag("insurance_sort_btn")
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PureWhite)
                    .border(1.dp, Color(0xFFD5E4DA), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Sort & Filter Plans",
                    tint = InkPrimary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
fun InsurancePlanProductCard(
    plan: InsuranceProductPlan,
    isSelectedForCompare: Boolean,
    onToggleCompare: () -> Unit,
    onGetQuote: () -> Unit
) {
    val badgeBg: Color
    val badgeText: Color
    val iconGradient: List<Color>
    val mainIcon: ImageVector
    val statColors: List<Color>

    when (plan.iconStyle) {
        InsurancePlanIconStyle.SHIELD_FAMILY -> {
            badgeBg = Color(0xFFDCFCE7)
            badgeText = Color(0xFF15803D)
            iconGradient = listOf(Color(0xFF0A4D31), Color(0xFF16A34A))
            mainIcon = Icons.Rounded.Shield
            statColors = listOf(StatGreen, StatGreen, StatGreen)
        }
        InsurancePlanIconStyle.HEART_PULSE -> {
            badgeBg = Color(0xFFDCFCE7)
            badgeText = Color(0xFF15803D)
            iconGradient = listOf(Color(0xFF0F766E), Color(0xFF10B981))
            mainIcon = Icons.Rounded.MonitorHeart
            statColors = listOf(StatGreen, StatGreen, StatGreen)
        }
        InsurancePlanIconStyle.HOME_HEART -> {
            badgeBg = Color(0xFFDBEAFE)
            badgeText = Color(0xFF1D4ED8)
            iconGradient = listOf(Color(0xFF1D4ED8), Color(0xFF3B82F6))
            mainIcon = Icons.Rounded.Home
            statColors = listOf(StatBlue, StatGreen, StatGreen)
        }
        InsurancePlanIconStyle.SENIOR_COUPLE -> {
            badgeBg = Color(0xFFF3E8FF)
            badgeText = Color(0xFF6D28D9)
            iconGradient = listOf(Color(0xFF6D28D9), Color(0xFF9333EA))
            mainIcon = Icons.Rounded.Elderly
            statColors = listOf(StatGreen, StatGreen, PurpleCare)
        }
    }

    val statIcons = when (plan.iconStyle) {
        InsurancePlanIconStyle.SHIELD_FAMILY -> listOf(
            Icons.Rounded.VerifiedUser,
            Icons.Rounded.CalendarToday,
            Icons.Rounded.Schedule
        )
        InsurancePlanIconStyle.HEART_PULSE -> listOf(
            Icons.Rounded.AddBox,
            Icons.Rounded.AccountBalanceWallet,
            Icons.Rounded.Groups
        )
        InsurancePlanIconStyle.HOME_HEART -> listOf(
            Icons.Rounded.Shield,
            Icons.Rounded.AddBox,
            Icons.Rounded.Favorite
        )
        InsurancePlanIconStyle.SENIOR_COUPLE -> listOf(
            Icons.Rounded.LocalHospital,
            Icons.Rounded.AccountBalanceWallet,
            Icons.Rounded.Groups
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .testTag("plan_card_${plan.id}")
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = if (plan.isMostPopular) 10.dp else 0.dp),
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            shadowElevation = if (plan.isMostPopular) 6.dp else 3.dp,
            border = BorderStroke(
                width = if (plan.isMostPopular) 2.dp else 1.dp,
                color = if (plan.isMostPopular) RefGold else Color(0xFFE1ECE4)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Row: Icon + Title + Pill + Subtitle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(iconGradient)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = mainIcon,
                            contentDescription = plan.title,
                            tint = PureWhite,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = plan.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.5.sp
                            ),
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = badgeBg
                            ) {
                                Text(
                                    text = plan.badgeTag,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    ),
                                    color = badgeText,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }

                            Text(
                                text = plan.subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // 3 Stats Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlanStatCell(
                        icon = statIcons[0],
                        tint = statColors[0],
                        value = plan.stat1.value,
                        label = plan.stat1.label,
                        modifier = Modifier.weight(1f)
                    )
                    Box(modifier = Modifier.width(1.dp).height(30.dp).background(CardDivider))
                    PlanStatCell(
                        icon = statIcons[1],
                        tint = statColors[1],
                        value = plan.stat2.value,
                        label = plan.stat2.label,
                        modifier = Modifier.weight(1f)
                    )
                    Box(modifier = Modifier.width(1.dp).height(30.dp).background(CardDivider))
                    PlanStatCell(
                        icon = statIcons[2],
                        tint = statColors[2],
                        value = plan.stat3.value,
                        label = plan.stat3.label,
                        modifier = Modifier.weight(1.05f)
                    )
                }

                // Buttons Row: Compare + Get Quote ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onToggleCompare,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = 1.4.dp,
                            color = if (isSelectedForCompare) ForestGreenPrimary else Color(0xFFB7DEC4)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelectedForCompare) Color(0xFFE7F5EC) else PureWhite,
                            contentColor = InkPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("compare_btn_${plan.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(19.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (isSelectedForCompare) ForestGreenPrimary else PureWhite)
                                .border(
                                    1.4.dp,
                                    if (isSelectedForCompare) ForestGreenPrimary else InkMuted,
                                    RoundedCornerShape(5.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelectedForCompare) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected to compare",
                                    tint = PureWhite,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSelectedForCompare) "Added" else "Compare",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = if (isSelectedForCompare) ForestGreenDeep else InkPrimary
                        )
                    }

                    Button(
                        onClick = onGetQuote,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = LimeDeepInk
                        ),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(LimeAccent, LimeBright, Color(0xFF8CD643))
                                )
                            )
                            .testTag("get_quote_${plan.id}")
                    ) {
                        Text(
                            text = "Get Quote",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            ),
                            color = LimeDeepInk
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = LimeDeepInk,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Gold MOST POPULAR Ribbon overlapping top-right
        if (plan.isMostPopular) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 12.dp),
                shape = RoundedCornerShape(10.dp),
                color = Color.Transparent,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .background(Brush.horizontalGradient(listOf(PopularGoldStart, PopularGoldEnd)))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "MOST POPULAR",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.5.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color(0xFF3F2300)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanStatCell(
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp
                ),
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun InsuranceCompareFloatingBar(
    selectedPlans: List<InsuranceProductPlan>,
    onClearCompare: () -> Unit,
    onCompareNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("insurance_compare_floating_bar"),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF145C3E), Color(0xFF0A3D2A))
                    )
                )
                .border(1.2.dp, LimeBright.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Overlapping 2 Plan Icons
            Box(modifier = Modifier.width(66.dp).height(40.dp)) {
                val first = selectedPlans.getOrNull(0)
                val second = selectedPlans.getOrNull(1)
                CompareCircleIcon(
                    iconStyle = first?.iconStyle ?: InsurancePlanIconStyle.SHIELD_FAMILY,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                CompareCircleIcon(
                    iconStyle = second?.iconStyle ?: InsurancePlanIconStyle.HEART_PULSE,
                    dimmed = second == null,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = 24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Compare",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    ),
                    color = PureWhite
                )
                Text(
                    text = "${selectedPlans.size} ${if (selectedPlans.size == 1) "Plan" else "Plans"} Selected",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = PureWhite.copy(alpha = 0.85f)
                )
            }

            IconButton(
                onClick = onClearCompare,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("clear_compare_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear compare selection",
                    tint = PureWhite.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Button(
                onClick = onCompareNow,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LimeBright,
                    contentColor = LimeDeepInk
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("compare_now_btn")
            ) {
                Text(
                    text = "Compare Now",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                )
                Spacer(modifier = Modifier.width(5.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun CompareCircleIcon(
    iconStyle: InsurancePlanIconStyle,
    dimmed: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bg = when {
        dimmed -> Color(0xFF1F6E4B)
        iconStyle == InsurancePlanIconStyle.SHIELD_FAMILY -> Color(0xFF16A34A)
        iconStyle == InsurancePlanIconStyle.HEART_PULSE -> Color(0xFF10B981)
        iconStyle == InsurancePlanIconStyle.HOME_HEART -> Color(0xFF2563EB)
        else -> Color(0xFF7C3AED)
    }
    val icon = when (iconStyle) {
        InsurancePlanIconStyle.SHIELD_FAMILY -> Icons.Rounded.Shield
        InsurancePlanIconStyle.HEART_PULSE -> Icons.Rounded.MonitorHeart
        InsurancePlanIconStyle.HOME_HEART -> Icons.Rounded.Home
        InsurancePlanIconStyle.SENIOR_COUPLE -> Icons.Rounded.Elderly
    }
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.8.dp, PureWhite, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PureWhite.copy(alpha = if (dimmed) 0.55f else 1f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun InsuranceBottomNavBar(
    onNavigate: (AppDestination) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = PureWhite,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, Color(0xFFE3ECE6))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            InsBottomTab(
                label = "Home",
                selected = false,
                icon = Icons.Outlined.Home,
                testTag = "ins_nav_home",
                onClick = { onNavigate(AppDestination.WalkAndRun) }
            )
            InsBottomTab(
                label = "Activity",
                selected = false,
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                testTag = "ins_nav_activity",
                onClick = { onNavigate(AppDestination.LiveGpsTracker) }
            )
            InsBottomTab(
                label = "Rewards",
                selected = false,
                icon = Icons.Rounded.CardGiftcard,
                testTag = "ins_nav_rewards",
                onClick = { onNavigate(AppDestination.Reward) }
            )
            InsBottomTab(
                label = "Insurance",
                selected = true,
                icon = Icons.Rounded.Shield,
                testTag = "ins_nav_insurance",
                onClick = {}
            )
            InsBottomTab(
                label = "Profile",
                selected = false,
                icon = Icons.Outlined.Person,
                testTag = "ins_nav_profile",
                onClick = { onNavigate(AppDestination.Account) }
            )
        }
    }
}

@Composable
private fun InsBottomTab(
    label: String,
    selected: Boolean,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color(0xFFE5F6D3) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) ForestGreenDeep else InkSecondary,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                fontSize = 11.sp
            ),
            color = if (selected) ForestGreenDeep else InkSecondary
        )
    }
}
