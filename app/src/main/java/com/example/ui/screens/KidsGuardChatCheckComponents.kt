package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DomainVerification
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDestination
import com.example.data.ChatCheckFilter
import com.example.data.KidsGuardChatAlert
import com.example.data.SafetyActionStatus
import com.example.data.SafetyAlertCategory
import com.example.data.SafetyAlertSource
import com.example.data.SafetyRiskLevel
import com.example.data.SmsCheckFilter
import com.example.ui.theme.AccentSosRed
import com.example.ui.theme.AccentWaterBlue
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenBorder
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefOrange
import com.example.ui.theme.RefOrangeDark
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.WalkTheme

@Composable
fun WhatsAppChatsCheckHeader(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag("kids_chat_back_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = PureWhite
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Kids Guard",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                ),
                color = PureWhite
            )
            Surface(
                shape = CircleShape,
                color = LimeAccent.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.65f)),
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = "Kids Guard Privacy Shield",
                        tint = LimeAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .size(48.dp)
                .testTag("kids_chat_settings_btn")
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Privacy & Scan Settings",
                tint = PureWhite
            )
        }
    }
}

@Composable
fun WhatsAppChatsHeroBanner(
    newAlertsCount: Int
) {
    val pulseTransition = rememberInfiniteTransition(label = "alertDotPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.3f)),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0A3323),
                            Color(0xFF105B3E),
                            Color(0xFF166F4B)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = PureWhite, fontWeight = FontWeight.ExtraBold)) {
                                    append("WhatsApp Chats\n")
                                }
                                withStyle(SpanStyle(color = LimeAccent, fontWeight = FontWeight.ExtraBold)) {
                                    append("Check")
                                }
                            },
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 22.sp,
                                lineHeight = 26.sp
                            )
                        )
                        Text(
                            text = "Safety alerts from\nmonitored chats",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.sp,
                                lineHeight = 17.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = Color(0xFFD6EFE0)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    ParentChildSilhouetteArt(
                        modifier = Modifier.size(width = 108.dp, height = 84.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF0B3F2B),
                        border = BorderStroke(1.dp, EmeraldProgress.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = "Privacy Protected",
                                tint = LimeAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Privacy Protected",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = PureWhite,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF0B3F2B),
                        border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(LimeBright.copy(alpha = pulseAlpha))
                            )
                            Text(
                                text = if (newAlertsCount == 0) "All Reviewed" else "$newAlertsCount New Alerts",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = LimeAccent,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentChildSilhouetteArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft glowing hills behind silhouettes
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(LimeBright.copy(alpha = 0.34f), Color.Transparent),
                center = Offset(w * 0.55f, h * 0.52f),
                radius = w * 0.52f
            )
        )

        val horizonPath = Path().apply {
            moveTo(0f, h * 0.88f)
            quadraticTo(w * 0.35f, h * 0.68f, w * 0.68f, h * 0.84f)
            quadraticTo(w * 0.88f, h * 0.92f, w, h * 0.78f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = horizonPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    EmeraldProgress.copy(alpha = 0.38f),
                    LimeBright.copy(alpha = 0.45f)
                )
            )
        )

        // Parent figure (left)
        val figureColor = LimeAccent.copy(alpha = 0.95f)
        drawCircle(
            color = figureColor,
            radius = w * 0.085f,
            center = Offset(w * 0.35f, h * 0.22f)
        )
        drawLine(
            color = figureColor,
            start = Offset(w * 0.35f, h * 0.31f),
            end = Offset(w * 0.35f, h * 0.63f),
            strokeWidth = w * 0.11f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = figureColor,
            start = Offset(w * 0.32f, h * 0.61f),
            end = Offset(w * 0.27f, h * 0.87f),
            strokeWidth = w * 0.055f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = figureColor,
            start = Offset(w * 0.38f, h * 0.61f),
            end = Offset(w * 0.43f, h * 0.87f),
            strokeWidth = w * 0.055f,
            cap = StrokeCap.Round
        )
        // Parent hand reaching child's hand
        drawLine(
            color = figureColor,
            start = Offset(w * 0.39f, h * 0.40f),
            end = Offset(w * 0.54f, h * 0.52f),
            strokeWidth = w * 0.042f,
            cap = StrokeCap.Round
        )

        // Child figure (right)
        val childColor = Color(0xFFD9F99D)
        drawCircle(
            color = childColor,
            radius = w * 0.068f,
            center = Offset(w * 0.68f, h * 0.42f)
        )
        drawLine(
            color = childColor,
            start = Offset(w * 0.68f, h * 0.49f),
            end = Offset(w * 0.68f, h * 0.72f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = childColor,
            start = Offset(w * 0.66f, h * 0.70f),
            end = Offset(w * 0.63f, h * 0.87f),
            strokeWidth = w * 0.046f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = childColor,
            start = Offset(w * 0.70f, h * 0.70f),
            end = Offset(w * 0.73f, h * 0.87f),
            strokeWidth = w * 0.046f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = childColor,
            start = Offset(w * 0.65f, h * 0.55f),
            end = Offset(w * 0.54f, h * 0.52f),
            strokeWidth = w * 0.036f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun ChatCheckFilterRow(
    activeFilter: ChatCheckFilter,
    onSelectFilter: (ChatCheckFilter) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ChatCheckFilter.entries.forEach { filter ->
            val selected = filter == activeFilter
            val icon = when (filter) {
                ChatCheckFilter.ALL_ALERTS -> Icons.Rounded.NotificationsActive
                ChatCheckFilter.WHATSAPP -> Icons.Rounded.ChatBubble
                ChatCheckFilter.SMS -> Icons.Rounded.Sms
            }
            val iconTint = when {
                selected -> LimeDeepInk
                filter == ChatCheckFilter.WHATSAPP -> EmeraldProgress
                filter == ChatCheckFilter.SMS -> AccentWaterBlue
                else -> LimeDeepInk
            }

            Surface(
                onClick = { onSelectFilter(filter) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) LimeBright else PureWhite,
                border = if (selected) null else BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.6f)),
                shadowElevation = if (selected) 4.dp else 2.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("chat_filter_${filter.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = filter.label,
                        tint = iconTint,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = filter.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        ),
                        color = if (selected) LimeDeepInk else InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SmsCheckHeader(
    onBackToAll: () -> Unit,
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
        IconButton(
            onClick = onBackToAll,
            modifier = Modifier
                .size(48.dp)
                .testTag("sms_check_back_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back to Alerts",
                tint = PureWhite
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "SMS Check",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp
                ),
                color = PureWhite
            )
            Text(
                text = "SMS Safety Alerts",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = Color(0xFFD0EAD9)
            )
        }

        IconButton(
            onClick = onBellClick,
            modifier = Modifier
                .size(48.dp)
                .testTag("sms_check_bell_btn")
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = "Run On-Device AI Check",
                    tint = PureWhite,
                    modifier = Modifier.size(25.dp)
                )
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(AccentSosRed)
                )
            }
        }
    }
}

@Composable
fun SmsCheckHeroBanner(
    newSmsAlertsCount: Int
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.28f)),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0A3323),
                            Color(0xFF105B3E),
                            Color(0xFF17704B)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF1D9BF0),
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "SMS",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                ),
                                color = PureWhite
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "SMS Check",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 21.sp
                            ),
                            color = PureWhite
                        )
                        Text(
                            text = "Suspicious SMS & links detected",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = Color(0xFFD6EFE0)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF0A3B28),
                    border = BorderStroke(1.dp, EmeraldProgress.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = "New SMS Alerts",
                            tint = LimeAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (newSmsAlertsCount == 0) "All SMS Reviewed" else "$newSmsAlertsCount New Alerts",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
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
fun SmsSubFilterRow(
    activeSubFilter: SmsCheckFilter,
    onSelectSubFilter: (SmsCheckFilter) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SmsCheckFilter.entries.forEach { subFilter ->
            val selected = subFilter == activeSubFilter
            Surface(
                onClick = { onSelectSubFilter(subFilter) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) LimeBright else PureWhite,
                border = if (selected) null else BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.6f)),
                shadowElevation = if (selected) 4.dp else 1.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("sms_sub_filter_${subFilter.name.lowercase()}")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = subFilter.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        color = if (selected) LimeDeepInk else InkPrimary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun KidsGuardSafetyAlertCard(
    alert: KidsGuardChatAlert,
    onPrimaryLeftAction: () -> Unit,
    onReportAction: () -> Unit,
    onViewDetails: () -> Unit
) {
    val (tileBg, tileIcon, tileIconTint) = remember(alert.category, alert.source) {
        when (alert.category) {
            SafetyAlertCategory.UNKNOWN_CONTACT -> Triple(Color(0xFF22C55E), Icons.Rounded.ChatBubble, PureWhite)
            SafetyAlertCategory.INAPPROPRIATE_WORDS -> Triple(Color(0xFF8B5CF6), Icons.Rounded.ReportProblem, PureWhite)
            SafetyAlertCategory.LOCATION_SHARING -> Triple(Color(0xFF0EA5E9), Icons.Rounded.LocationOn, PureWhite)
            SafetyAlertCategory.NEW_GROUP -> Triple(Color(0xFF16A34A), Icons.Rounded.Groups, PureWhite)
            SafetyAlertCategory.SUSPICIOUS_LINK -> Triple(Color(0xFFEF4444), Icons.Rounded.LinkOff, PureWhite)
            SafetyAlertCategory.OTP_SHARING -> Triple(Color(0xFFF59E0B), Icons.Rounded.PhonelinkLock, PureWhite)
            SafetyAlertCategory.STRANGER_SMS -> Triple(Color(0xFF0284C7), Icons.Rounded.Person, PureWhite)
            SafetyAlertCategory.BULLYING -> Triple(Color(0xFF7C3AED), Icons.Rounded.ReportProblem, PureWhite)
        }
    }

    val riskPillColor = when (alert.riskLevel) {
        SafetyRiskLevel.HIGH -> AccentSosRed
        SafetyRiskLevel.MEDIUM -> RefOrange
        SafetyRiskLevel.LOW -> EmeraldProgress
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("alert_card_${alert.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: App Icon + Title + Time + Risk Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = tileBg,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = tileIcon,
                            contentDescription = alert.source.label,
                            tint = tileIconTint,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = alert.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp,
                            lineHeight = 19.sp
                        ),
                        color = InkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${alert.source.label} • ${alert.firstSeenLabel}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (alert.actionStatus != SafetyActionStatus.PENDING) {
                        StatusChipBadge(status = alert.actionStatus)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = riskPillColor
                ) {
                    Text(
                        text = alert.riskLevel.badgeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.5.sp
                        ),
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }

            // Middle Masked Shield Row (NO CHAT TEXT SHOWN)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF3F6F4),
                border = BorderStroke(1.dp, Color(0xFFE1E8E4)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = "Privacy Mask",
                        tint = InkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = alert.maskedPreviewLabel,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 12.8.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = InkSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Bottom 3 Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (alert.useBlockPrimaryAction) {
                    val isBlocked = alert.actionStatus == SafetyActionStatus.BLOCKED
                    Button(
                        onClick = onPrimaryLeftAction,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBlocked) AccentSosRed else ForestGreenPrimary,
                            contentColor = PureWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("alert_block_${alert.id}")
                    ) {
                        Text(
                            text = if (isBlocked) "Blocked" else "Block",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            ),
                            maxLines = 1
                        )
                    }
                } else {
                    val isAllowed = alert.actionStatus == SafetyActionStatus.ALLOWED
                    OutlinedButton(
                        onClick = onPrimaryLeftAction,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.2.dp,
                            if (isAllowed) EmeraldProgress else ForestGreenBorder
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isAllowed) ForestGreenSoft else PureWhite,
                            contentColor = if (isAllowed) ForestGreenDeep else InkPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("alert_allow_${alert.id}")
                    ) {
                        Text(
                            text = if (isAllowed) "Allowed" else "Allow",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            ),
                            maxLines = 1
                        )
                    }
                }

                val isReported = alert.actionStatus == SafetyActionStatus.REPORTED
                OutlinedButton(
                    onClick = onReportAction,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.2.dp,
                        if (isReported) RefOrangeDark else ForestGreenBorder
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isReported) Color(0xFFFFF8E6) else PureWhite,
                        contentColor = if (isReported) RefOrangeDark else InkPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("alert_report_${alert.id}")
                ) {
                    Text(
                        text = if (isReported) "Reported" else "Report",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        ),
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onViewDetails,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1.18f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("alert_view_${alert.id}")
                ) {
                    Text(
                        text = "View Alert",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        ),
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChipBadge(status: SafetyActionStatus) {
    val (bg, fg, label) = when (status) {
        SafetyActionStatus.BLOCKED -> Triple(Color(0xFFFEE2E2), AccentSosRed, "Contact Blocked")
        SafetyActionStatus.REPORTED -> Triple(Color(0xFFFEF3C7), RefOrangeDark, "Reported to Safety Team")
        SafetyActionStatus.ALLOWED -> Triple(ForestGreenSoft, ForestGreenPrimary, "Allowed & Safe")
        SafetyActionStatus.PENDING -> Triple(SurfaceMuted, InkSecondary, "Pending")
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp
            ),
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun AutoProtectionToggleCard(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("auto_protection_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ForestGreenSoft,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = "Auto Protection",
                        tint = EmeraldProgress,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (enabled) "Auto-protection is ON" else "Auto-protection is OFF",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    ),
                    color = InkPrimary
                )
                Text(
                    text = "Suspicious SMS will be blocked & alerted instantly",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = InkSecondary
                )
            }

            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureWhite,
                    checkedTrackColor = EmeraldProgress,
                    uncheckedThumbColor = PureWhite,
                    uncheckedTrackColor = InkMuted.copy(alpha = 0.45f)
                ),
                modifier = Modifier.testTag("auto_protection_switch")
            )
        }
    }
}

@Composable
fun AlertDetailsHeader(
    onBack: () -> Unit,
    onRunOnDeviceScan: () -> Unit,
    onResetAlertStatus: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag("alert_details_back_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back to Alerts",
                tint = PureWhite
            )
        }

        Text(
            text = "Alert Details",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp
            ),
            color = PureWhite
        )

        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("alert_details_menu_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Alert Options",
                    tint = PureWhite
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Run On-Device Scan") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Security, contentDescription = null)
                    },
                    onClick = {
                        menuExpanded = false
                        onRunOnDeviceScan()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Reset Alert to Pending") },
                    leadingIcon = {
                        Icon(Icons.Rounded.DomainVerification, contentDescription = null)
                    },
                    onClick = {
                        menuExpanded = false
                        onResetAlertStatus()
                    }
                )
            }
        }
    }
}

@Composable
fun AlertDetailsContent(
    alert: KidsGuardChatAlert,
    lastOnDeviceScanLabel: String,
    onBlockContact: () -> Unit,
    onReportToSafetyTeam: () -> Unit,
    onAllowAndContinue: () -> Unit,
    onGotIt: () -> Unit
) {
    val riskBadgeColor = when (alert.riskLevel) {
        SafetyRiskLevel.HIGH -> AccentSosRed
        SafetyRiskLevel.MEDIUM -> RefOrange
        SafetyRiskLevel.LOW -> EmeraldProgress
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Dark Green Hero Risk Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.25f)),
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0A3323),
                                Color(0xFF0F4E35)
                            )
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = riskBadgeColor.copy(alpha = 0.2f),
                            border = BorderStroke(2.dp, riskBadgeColor.copy(alpha = 0.5f)),
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Error,
                                    contentDescription = alert.riskLevel.badgeLabel,
                                    tint = riskBadgeColor,
                                    modifier = Modifier.size(46.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = riskBadgeColor,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        ) {
                            Text(
                                text = alert.riskLevel.badgeLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                ),
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Text(
                        text = alert.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp
                        ),
                        color = PureWhite
                    )
                    Text(
                        text = "${alert.source.label} • ${alert.firstSeenLabel}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color(0xFFD0EAD9)
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0A3927),
                        border = BorderStroke(1.dp, EmeraldProgress.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = "Privacy Protected",
                                tint = LimeAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Chat content hidden to protect privacy",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                ),
                                color = PureWhite
                            )
                        }
                    }
                }
            }
        }

        // Metadata White Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetadataRow(
                    icon = Icons.Rounded.Schedule,
                    label = "First seen:",
                    value = alert.firstSeenLabel
                )
                HorizontalDivider(color = SurfaceMuted)
                MetadataRow(
                    icon = Icons.Rounded.Person,
                    label = "Risk:",
                    value = "${alert.riskSignalSummary} (Sender: ${alert.senderType.label})"
                )
                HorizontalDivider(color = SurfaceMuted)
                MetadataRow(
                    icon = Icons.Rounded.VisibilityOff,
                    label = "Preview:",
                    value = "Hidden for your child's safety"
                )
                HorizontalDivider(color = SurfaceMuted)
                MetadataRow(
                    icon = Icons.Rounded.Security,
                    label = "Privacy Mode:",
                    value = lastOnDeviceScanLabel
                )
                if (alert.actionStatus != SafetyActionStatus.PENDING) {
                    HorizontalDivider(color = SurfaceMuted)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Status:",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = InkSecondary
                        )
                        StatusChipBadge(status = alert.actionStatus)
                    }
                }
            }
        }

        // Take Action White Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Take Action",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    ),
                    color = InkPrimary
                )

                Button(
                    onClick = onBlockContact,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentSosRed,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("details_block_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (alert.actionStatus == SafetyActionStatus.BLOCKED) "Contact Blocked ✓" else "Block Contact",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    )
                }

                OutlinedButton(
                    onClick = onReportToSafetyTeam,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, ForestGreenBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureWhite,
                        contentColor = InkPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("details_report_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = null,
                        tint = ForestGreenDeep,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (alert.actionStatus == SafetyActionStatus.REPORTED) "Reported to Safety Team ✓" else "Report to Safety Team",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                    )
                }

                Button(
                    onClick = onAllowAndContinue,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("details_allow_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (alert.actionStatus == SafetyActionStatus.ALLOWED) "Allowed & Safe ✓" else "Allow & Continue",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    )
                }
            }
        }

        // Privacy Lock Note Box
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFEFF5F1),
            border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Zero Chat Text Stored",
                    tint = InkMuted,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "No private chat text is shown here. Only safety signals are shared.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 17.sp
                    ),
                    color = InkSecondary
                )
            }
        }

        // Got It Full-Width Dark Green Button
        Button(
            onClick = onGotIt,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreenDeep,
                contentColor = PureWhite
            ),
            border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .testTag("details_got_it_btn")
        ) {
            Text(
                text = "Got It",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.5.sp
                )
            )
        }
    }
}

@Composable
private fun MetadataRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = ForestGreenPrimary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                ),
                color = InkPrimary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = InkSecondary
            )
        }
    }
}

@Composable
fun KidsGuardChatBottomNavBar(
    onNavigate: (AppDestination) -> Unit
) {
    val walkPalette = WalkTheme.colors
    Surface(
        color = walkPalette.navBarSurface,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, walkPalette.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            KidsGuardNavTab(
                icon = Icons.Rounded.Home,
                label = "Home",
                selected = false,
                onClick = { onNavigate(AppDestination.WalkAndRun) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("kids_nav_home")
            )
            KidsGuardNavTab(
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                label = "Activity",
                selected = false,
                onClick = { onNavigate(AppDestination.LiveGpsTracker) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("kids_nav_activity")
            )
            KidsGuardNavTab(
                icon = Icons.Rounded.FamilyRestroom,
                label = "Kids Guard",
                selected = true,
                onClick = { onNavigate(AppDestination.ParentalControl) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("kids_nav_kids_guard")
            )
            KidsGuardNavTab(
                icon = Icons.Rounded.CardGiftcard,
                label = "Rewards",
                selected = false,
                onClick = { onNavigate(AppDestination.Reward) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("kids_nav_rewards")
            )
            KidsGuardNavTab(
                icon = Icons.Rounded.Person,
                label = "Profile",
                selected = false,
                onClick = { onNavigate(AppDestination.Account) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("kids_nav_profile")
            )
        }
    }
}

@Composable
private fun KidsGuardNavTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val walkPalette = WalkTheme.colors
    val activeInk = if (walkPalette.isDark) LimeAccent else ForestGreenDeep

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        modifier = modifier.height(54.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Surface(
                    shape = CircleShape,
                    color = ForestGreenPrimary,
                    border = BorderStroke(1.5.dp, LimeBright),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = walkPalette.inkSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                ),
                color = if (selected) activeInk else walkPalette.inkSecondary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
