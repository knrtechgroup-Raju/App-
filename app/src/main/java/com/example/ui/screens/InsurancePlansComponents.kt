package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.InsuranceFeatureChip
import com.example.data.InsurancePlanFilter
import com.example.data.InsurancePlanIconStyle
import com.example.data.InsuranceProductPlan
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

val TataDarkGreenTop = Color(0xFF0A3D2A)
val TataDarkGreenMid = Color(0xFF0F5C3F)
val TataDarkGreenBottom = Color(0xFF093927)
private val TataTealBadge = Color(0xFF0E7154)
private val TataMintChipBg = Color(0xFFF1F8F4)
private val TataMintChipBorder = Color(0xFFD9EAE0)
private val TataTitleInk = Color(0xFF0A3626)
private val TataTitleAccent = Color(0xFF479D35)
private val TataBlueBrand = Color(0xFF1A57A3)
private val TataAiaCrimson = Color(0xFFD31145)

@Composable
fun TataAiaTopBar(
    hasAlerts: Boolean,
    onLogoClick: () -> Unit,
    onBellClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onLogoClick)
                .padding(end = 6.dp)
                .testTag("tata_aia_brand_header"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WalkSurakshaShieldFootprintLogo(modifier = Modifier.size(44.dp))

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = PureWhite, fontWeight = FontWeight.ExtraBold)) {
                            append("Walk")
                        }
                        withStyle(SpanStyle(color = LimeBright, fontWeight = FontWeight.ExtraBold)) {
                            append("Suraksha")
                        }
                    },
                    fontSize = 20.sp,
                    lineHeight = 22.sp,
                    maxLines = 1
                )
                Text(
                    text = "నడవండి • రక్షించుకోండి",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PureWhite.copy(alpha = 0.92f),
                    lineHeight = 13.sp,
                    maxLines = 1
                )
                Text(
                    text = "Walk • Stay Protected",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = PureWhite.copy(alpha = 0.78f),
                    lineHeight = 12.sp,
                    maxLines = 1
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                IconButton(
                    onClick = onBellClick,
                    modifier = Modifier.testTag("plans_alerts_bell_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Insurance Alerts",
                        tint = PureWhite,
                        modifier = Modifier.size(25.dp)
                    )
                }
                if (hasAlerts) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-10).dp, y = 11.dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                            .border(1.5.dp, TataDarkGreenTop, CircleShape)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clickable(onClick = onProfileClick)
                    .testTag("plans_profile_avatar_btn"),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_ramesh_avatar_1797412449484),
                    contentDescription = "Profile",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(2.dp, PureWhite.copy(alpha = 0.85f), CircleShape)
                )
            }
        }
    }
}

@Composable
private fun WalkSurakshaShieldFootprintLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val shieldPath = Path().apply {
            moveTo(w * 0.50f, h * 0.06f)
            lineTo(w * 0.88f, h * 0.20f)
            cubicTo(w * 0.88f, h * 0.58f, w * 0.72f, h * 0.82f, w * 0.50f, h * 0.94f)
            cubicTo(w * 0.28f, h * 0.82f, w * 0.12f, h * 0.58f, w * 0.12f, h * 0.20f)
            close()
        }
        drawPath(
            path = shieldPath,
            brush = Brush.verticalGradient(
                listOf(Color(0xFF288D48), Color(0xFF0E4D2D))
            )
        )
        drawPath(
            path = shieldPath,
            color = PureWhite.copy(alpha = 0.9f),
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
        )
        // Left footprint oval
        drawOval(
            color = PureWhite,
            topLeft = Offset(w * 0.30f, h * 0.36f),
            size = Size(w * 0.15f, h * 0.26f)
        )
        drawOval(
            color = PureWhite,
            topLeft = Offset(w * 0.32f, h * 0.64f),
            size = Size(w * 0.11f, h * 0.10f)
        )
        // Right footprint oval
        drawOval(
            color = LimeBright,
            topLeft = Offset(w * 0.54f, h * 0.30f),
            size = Size(w * 0.15f, h * 0.26f)
        )
        drawOval(
            color = LimeBright,
            topLeft = Offset(w * 0.56f, h * 0.58f),
            size = Size(w * 0.11f, h * 0.10f)
        )
    }
}

@Composable
fun TataAiaHeroSection(
    onBadgeClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Left Bilingual Title & TATA AIA Headline
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "Insurance Plans",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 25.sp,
                    lineHeight = 29.sp
                ),
                color = PureWhite
            )
            Text(
                text = "బీమా ప్లాన్లు",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    lineHeight = 28.sp
                ),
                color = LimeBright
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "TATA AIA Life Insurance Plans",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                ),
                color = PureWhite
            )
            Text(
                text = "టాటా AIA లైఫ్ ఇన్సూరెన్స్ ప్లాన్లు",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp
                ),
                color = PureWhite.copy(alpha = 0.92f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Choose protection for every stage of life",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = PureWhite.copy(alpha = 0.88f)
            )
            Text(
                text = "జీవితంలోని ప్రతి దశకు రక్షణను ఎంచుకోండి",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = PureWhite.copy(alpha = 0.85f)
            )
        }

        // Right: TATA AIA Badge Card + Only TATA AIA Label + Verified Shield
        Column(
            modifier = Modifier.width(148.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TataAiaBadgeCard(
                onClick = onBadgeClick,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Only TATA AIA Life Plans",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp
                ),
                color = PureWhite,
                textAlign = TextAlign.Center
            )
            Text(
                text = "కేవలం TATA AIA ప్లాన్లు",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                ),
                color = LimeBright,
                textAlign = TextAlign.Center
            )

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(LimeBright.copy(alpha = 0.35f), Color.Transparent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF81E05A), Color(0xFF2FA14A))
                            )
                        )
                        .border(1.5.dp, PureWhite.copy(alpha = 0.9f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = "Only TATA AIA Life Plans Verified",
                        tint = PureWhite,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TataAiaBadgeCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("tata_aia_badge_card"),
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, Color(0xFFDDEEE4))
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // TATA Mark
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Canvas(modifier = Modifier.size(width = 30.dp, height = 16.dp)) {
                        drawOval(
                            color = TataBlueBrand,
                            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                            size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawLine(
                            color = TataBlueBrand,
                            start = Offset(size.width * 0.25f, size.height * 0.34f),
                            end = Offset(size.width * 0.75f, size.height * 0.34f),
                            strokeWidth = 2.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = TataBlueBrand,
                            start = Offset(size.width * 0.50f, size.height * 0.34f),
                            end = Offset(size.width * 0.50f, size.height * 0.85f),
                            strokeWidth = 2.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    Text(
                        text = "TATA",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        color = TataBlueBrand,
                        letterSpacing = 0.6.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(Color(0xFFE0E7E3))
                )

                // AIA Life Insurance Mark
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "AIA",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = TataAiaCrimson,
                        lineHeight = 15.sp
                    )
                    Text(
                        text = "Life Insurance",
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        lineHeight = 9.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider(color = Color(0xFFE8EFEA), thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(3.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Life Insurance • Tata AIA",
                    fontSize = 7.8.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = Color(0xFF16A34A),
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

@Composable
fun TataAiaCategoriesRow(
    activeFilter: InsurancePlanFilter?,
    onSelectFilter: (InsurancePlanFilter) -> Unit
) {
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InsurancePlanFilter.entries.forEach { filter ->
                // On initial load (activeFilter == null), highlight Term in bright Lime matching reference while keeping all 5 plans visible
                val isHighlighted = if (activeFilter == null) {
                    filter == InsurancePlanFilter.TERM
                } else {
                    activeFilter == filter
                }
                val icon = when (filter) {
                    InsurancePlanFilter.TERM -> Icons.Rounded.VerifiedUser
                    InsurancePlanFilter.WEALTH -> Icons.AutoMirrored.Rounded.TrendingUp
                    InsurancePlanFilter.SAVINGS -> Icons.Rounded.AccountBalanceWallet
                    InsurancePlanFilter.PENSION -> Icons.Rounded.BeachAccess
                    InsurancePlanFilter.CHILD -> Icons.Rounded.Groups
                }

                Surface(
                    onClick = { onSelectFilter(filter) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isHighlighted) LimeBright else Color(0xFF0A3927).copy(alpha = 0.72f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isHighlighted) LimeBright else PureWhite.copy(alpha = 0.25f)
                    ),
                    shadowElevation = if (isHighlighted) 4.dp else 0.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("filter_chip_${filter.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isHighlighted) LimeDeepInk else PureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = filter.label,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isHighlighted) LimeDeepInk else PureWhite,
                                lineHeight = 14.sp
                            )
                            Text(
                                text = filter.labelTe,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isHighlighted) LimeDeepInk.copy(alpha = 0.85f) else PureWhite.copy(alpha = 0.88f),
                                lineHeight = 12.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        IconButton(
            onClick = {
                scope.launch {
                    scrollState.animateScrollTo((scrollState.value + 220).coerceAtMost(scrollState.maxValue))
                }
            },
            modifier = Modifier.testTag("categories_scroll_next_btn")
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0A3927).copy(alpha = 0.82f))
                    .border(1.dp, PureWhite.copy(alpha = 0.28f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "More categories",
                    tint = PureWhite,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun TataAiaPlanCard(
    plan: InsuranceProductPlan,
    onCardClick: () -> Unit,
    onGetQuote: () -> Unit
) {
    Surface(
        onClick = onCardClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .testTag("plan_card_${plan.id}"),
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        shadowElevation = 5.dp,
        border = BorderStroke(1.dp, Color(0xFFE0EDE5))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle watermark shield + leaf on right matching reference
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = null,
                tint = Color(0xFF15803D).copy(alpha = 0.12f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 14.dp, bottom = 14.dp)
                    .size(46.dp)
                    .alpha(0.75f)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top Row: Left 3D Shield Emblem + Middle Titles/Descriptions + Right Category Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    TataPlanShieldArtwork(
                        iconStyle = plan.iconStyle,
                        modifier = Modifier
                            .width(64.dp)
                            .height(74.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 6.dp)
                            ) {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                color = TataTitleInk,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        ) {
                                            append(plan.title)
                                        }
                                        if (plan.titleAccent.isNotBlank()) {
                                            append(" ")
                                            withStyle(
                                                SpanStyle(
                                                    color = TataTitleAccent,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            ) {
                                                append(plan.titleAccent)
                                            }
                                        }
                                    },
                                    fontSize = 15.5.sp,
                                    lineHeight = 19.sp
                                )
                                Text(
                                    text = plan.titleTelugu,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF154534),
                                    lineHeight = 17.sp
                                )
                            }

                            // Top-Right Category Pill
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = TataTealBadge
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = plan.badgeTag,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PureWhite,
                                        lineHeight = 11.sp,
                                        maxLines = 1
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = plan.badgeTagTelugu,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = PureWhite.copy(alpha = 0.92f),
                                            lineHeight = 11.sp,
                                            maxLines = 1
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(LimeBright)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = plan.descriptionEn,
                            fontSize = 11.sp,
                            lineHeight = 14.5.sp,
                            color = Color(0xFF2B463C),
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = plan.descriptionTe,
                            fontSize = 11.sp,
                            lineHeight = 14.5.sp,
                            color = Color(0xFF4B665B),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Bottom Row: 3 Feature Chips + '>' + Get Quote Lime Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    plan.featureChips.take(3).forEach { chip ->
                        PlanBilingualFeatureChip(
                            chip = chip,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TataTitleAccent,
                        modifier = Modifier.size(16.dp)
                    )

                    Button(
                        onClick = onGetQuote,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LimeBright,
                            contentColor = LimeDeepInk
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("get_quote_${plan.id}")
                    ) {
                        Text(
                            text = "Get Quote",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(ForestGreenDeep),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TataPlanShieldArtwork(
    iconStyle: InsurancePlanIconStyle,
    modifier: Modifier = Modifier
) {
    val cardBg: Color
    val shieldColors: List<Color>
    val symbolIcon: ImageVector
    val symbolTint: Color

    when (iconStyle) {
        InsurancePlanIconStyle.SAMPOORNA_SHIELD -> {
            cardBg = Color(0xFFECF7EE)
            shieldColors = listOf(Color(0xFF39A949), Color(0xFF0E6C34))
            symbolIcon = Icons.Rounded.Check
            symbolTint = LimeBright
        }
        InsurancePlanIconStyle.PARAM_WEALTH_SHIELD -> {
            cardBg = Color(0xFFE7F5F2)
            shieldColors = listOf(Color(0xFF1E9E76), Color(0xFF0E5E4B))
            symbolIcon = Icons.AutoMirrored.Rounded.TrendingUp
            symbolTint = PureWhite
        }
        InsurancePlanIconStyle.MAHA_STAR_SHIELD -> {
            cardBg = Color(0xFFEAF3F9)
            shieldColors = listOf(Color(0xFF1E6A91), Color(0xFF0C415C))
            symbolIcon = Icons.Rounded.Star
            symbolTint = LimeBright
        }
        InsurancePlanIconStyle.FORTUNE_RUPEE_SHIELD -> {
            cardBg = Color(0xFFF6F5E3)
            shieldColors = listOf(Color(0xFFC9A63B), Color(0xFF6B6E24))
            symbolIcon = Icons.Rounded.CurrencyRupee
            symbolTint = PureWhite
        }
        InsurancePlanIconStyle.PENSION_UMBRELLA_SHIELD -> {
            cardBg = Color(0xFFF3EEFA)
            shieldColors = listOf(Color(0xFF8C5AD2), Color(0xFF5D349B))
            symbolIcon = Icons.Rounded.BeachAccess
            symbolTint = LimeBright
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(width = 48.dp, height = 56.dp)) {
            val w = size.width
            val h = size.height
            val shield = Path().apply {
                moveTo(w * 0.50f, h * 0.05f)
                lineTo(w * 0.90f, h * 0.20f)
                cubicTo(w * 0.90f, h * 0.62f, w * 0.72f, h * 0.85f, w * 0.50f, h * 0.96f)
                cubicTo(w * 0.28f, h * 0.85f, w * 0.10f, h * 0.62f, w * 0.10f, h * 0.20f)
                close()
            }
            drawPath(
                path = shield,
                brush = Brush.verticalGradient(shieldColors)
            )
            drawPath(
                path = shield,
                color = PureWhite.copy(alpha = 0.7f),
                style = Stroke(width = 1.6.dp.toPx())
            )
            // Small green leaf accent at bottom right of the shield
            val leaf = Path().apply {
                moveTo(w * 0.58f, h * 0.82f)
                quadraticTo(w * 0.86f, h * 0.64f, w * 0.95f, h * 0.76f)
                quadraticTo(w * 0.82f, h * 0.95f, w * 0.58f, h * 0.82f)
                close()
            }
            drawPath(path = leaf, color = Color(0xFF4FB848))
        }

        Icon(
            imageVector = symbolIcon,
            contentDescription = null,
            tint = symbolTint,
            modifier = Modifier
                .size(22.dp)
                .offset(y = (-2).dp)
        )
    }
}

@Composable
private fun PlanBilingualFeatureChip(
    chip: InsuranceFeatureChip,
    modifier: Modifier = Modifier
) {
    val icon = when (chip.iconKey) {
        "heart" -> Icons.Rounded.Favorite
        "rupee" -> Icons.Rounded.CurrencyRupee
        "trend" -> Icons.AutoMirrored.Rounded.TrendingUp
        "gift" -> Icons.Rounded.CardGiftcard
        "plus" -> Icons.Rounded.AddCircleOutline
        "car" -> Icons.Rounded.DirectionsCar
        "lock" -> Icons.Rounded.Lock
        "calendar" -> Icons.Rounded.CalendarMonth
        "umbrella" -> Icons.Rounded.BeachAccess
        "clock" -> Icons.Rounded.Schedule
        else -> Icons.Rounded.VerifiedUser
    }

    Surface(
        modifier = modifier.heightIn(min = 42.dp),
        shape = RoundedCornerShape(10.dp),
        color = TataMintChipBg,
        border = BorderStroke(0.8.dp, TataMintChipBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF157A4B),
                modifier = Modifier.size(13.dp)
            )
            Column {
                Text(
                    text = chip.titleEn,
                    fontSize = 8.4.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    lineHeight = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = chip.titleTe,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Medium,
                    color = InkSecondary,
                    lineHeight = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun TataAiaAdvisorFooter(
    onTalkToAdvisorClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = onTalkToAdvisorClick,
            shape = RoundedCornerShape(18.dp),
            color = Color.Transparent,
            shadowElevation = 8.dp,
            border = BorderStroke(1.2.dp, LimeBright.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .minimumInteractiveComponentSize()
                .testTag("talk_to_advisor_whatsapp_btn")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF199B44), Color(0xFF47C54F))
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // WhatsApp style speech bubble badge
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .border(2.dp, PureWhite, CircleShape)
                        .background(Color(0xFF16A34A)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(20.dp)) {
                        drawRoundRect(
                            color = Color.Transparent,
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                        drawLine(
                            color = PureWhite,
                            start = Offset(size.width * 0.30f, size.height * 0.32f),
                            end = Offset(size.width * 0.65f, size.height * 0.68f),
                            strokeWidth = 2.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = PureWhite,
                            radius = 2.2.dp.toPx(),
                            center = Offset(size.width * 0.32f, size.height * 0.34f)
                        )
                        drawCircle(
                            color = PureWhite,
                            radius = 2.2.dp.toPx(),
                            center = Offset(size.width * 0.66f, size.height * 0.66f)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Talk to Advisor",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite,
                        lineHeight = 20.sp
                    )
                    Text(
                        text = "సలహాదారుతో మాట్లాడండి",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PureWhite.copy(alpha = 0.95f),
                        lineHeight = 16.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(PureWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Chat on WhatsApp",
                        tint = Color(0xFF15803D),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Free guidance • No obligation",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PureWhite
            )
            Text(
                text = "ఉచిత మార్గదర్శనం • ఎలాంటి బాధ్యత లేదు",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = PureWhite.copy(alpha = 0.88f)
            )
        }

        Text(
            text = "Plans are from TATA AIA Life Insurance. Premium & benefits subject to plan terms. Please read brochure carefully.",
            fontSize = 10.sp,
            lineHeight = 13.5.sp,
            color = PureWhite.copy(alpha = 0.72f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

@Composable
fun TataAiaBottomNavBar(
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
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TataNavTab(
                labelEn = "Walk",
                labelTe = "వాక్",
                selected = true,
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                testTag = "ins_nav_walk",
                onClick = { onNavigate(AppDestination.WalkAndRun) }
            )
            TataNavTab(
                labelEn = "Health",
                labelTe = "హెల్త్",
                selected = false,
                icon = Icons.Outlined.FavoriteBorder,
                testTag = "ins_nav_health",
                onClick = { onNavigate(AppDestination.HealthTips) }
            )
            TataNavTab(
                labelEn = "AI",
                labelTe = "AI",
                selected = false,
                icon = Icons.Rounded.AutoAwesome,
                testTag = "ins_nav_ai",
                onClick = { onNavigate(AppDestination.VoiceControl) }
            )
            TataNavTab(
                labelEn = "Safety",
                labelTe = "సేఫ్టీ",
                selected = false,
                icon = Icons.Outlined.Shield,
                testTag = "ins_nav_safety",
                onClick = { onNavigate(AppDestination.FamilyGroup) }
            )
            TataNavTab(
                labelEn = "Profile",
                labelTe = "ప్రొఫైల్",
                selected = false,
                icon = Icons.Outlined.Person,
                testTag = "ins_nav_profile",
                onClick = { onNavigate(AppDestination.Account) }
            )
        }
    }
}

@Composable
private fun TataNavTab(
    labelEn: String,
    labelTe: String,
    selected: Boolean,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    val inactiveColor = Color(0xFF6B7280)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) LimeBright else Color.Transparent,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = labelEn,
                tint = if (selected) ForestGreenDeep else inactiveColor,
                modifier = Modifier.size(21.dp)
            )
            Text(
                text = labelEn,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (selected) ForestGreenDeep else inactiveColor,
                lineHeight = 12.sp
            )
            Text(
                text = labelTe,
                fontSize = 9.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) ForestGreenDeep else inactiveColor,
                lineHeight = 11.sp
            )
        }
    }
}
