package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDestination
import com.example.data.MedicationColorTag
import com.example.data.MedicationDoseStatus
import com.example.data.MedicationItem
import com.example.ui.theme.EmeraldProgress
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
import com.example.ui.theme.RefCoralRed
import com.example.ui.theme.RefCoralSoft
import com.example.ui.theme.RefGold
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val MissedRedPillBg = Color(0xFFFEE2E2)
private val MissedRedText = Color(0xFFDC2626)
private val UpcomingBorderBlue = Color(0xFFD0DCF0)
private val UpcomingTextBlue = Color(0xFF1D4ED8)
private val AlarmBellBg = Color(0xFFDBEAFE)
private val AlarmBellBlue = Color(0xFF2563EB)
private val CardDivider = Color(0xFFE5EDE8)
private val SheetMintCanvas = Color(0xFFF4F8F5)

/**
 * Subtle decorative capsules, tablets, leaves, and gold coins on the far edges only,
 * keeping all foreground cards, text, and buttons unobstructed.
 */
@Composable
fun MedicationBackgroundDecorOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Left decorative green leaves
        rotate(degrees = -24f, pivot = Offset(14.dp.toPx(), 210.dp.toPx())) {
            drawOval(
                color = LimeBright.copy(alpha = 0.22f),
                topLeft = Offset(-22.dp.toPx(), 196.dp.toPx()),
                size = Size(44.dp.toPx(), 18.dp.toPx())
            )
        }
        rotate(degrees = 18f, pivot = Offset(10.dp.toPx(), h * 0.56f)) {
            drawOval(
                color = ForestGreenPrimary.copy(alpha = 0.08f),
                topLeft = Offset(-20.dp.toPx(), h * 0.55f),
                size = Size(42.dp.toPx(), 16.dp.toPx())
            )
        }

        // Top-left floating capsule silhouette (edge only)
        rotate(degrees = -35f, pivot = Offset(8.dp.toPx(), 96.dp.toPx())) {
            drawRoundRect(
                color = Color.White.copy(alpha = 0.10f),
                topLeft = Offset(-16.dp.toPx(), 88.dp.toPx()),
                size = Size(34.dp.toPx(), 14.dp.toPx()),
                cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
            )
        }

        // Top-right subtle tablet blister corner accent (edge only)
        rotate(degrees = 20f, pivot = Offset(w - 6.dp.toPx(), 150.dp.toPx())) {
            drawRoundRect(
                color = Color.White.copy(alpha = 0.08f),
                topLeft = Offset(w - 18.dp.toPx(), 132.dp.toPx()),
                size = Size(28.dp.toPx(), 38.dp.toPx()),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )
        }

        // Bottom-right subtle gold coins stack motif along far margin
        drawCircle(
            color = RefGold.copy(alpha = 0.14f),
            radius = 14.dp.toPx(),
            center = Offset(w - 6.dp.toPx(), h - 128.dp.toPx())
        )
        drawCircle(
            color = RefGold.copy(alpha = 0.10f),
            radius = 12.dp.toPx(),
            center = Offset(w - 10.dp.toPx(), h - 144.dp.toPx())
        )
    }
}

@Composable
fun MedicationReminderTopBar(
    hasUnreadAlerts: Boolean,
    onBack: () -> Unit,
    onAlertsClick: () -> Unit,
    onSettingsClick: () -> Unit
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
                .clip(CircleShape)
                .background(PureWhite.copy(alpha = 0.14f))
                .testTag("medicine_back_btn")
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
                text = "Medicine Reminder",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp
                ),
                color = PureWhite,
                maxLines = 1
            )
            Surface(
                shape = CircleShape,
                color = PureWhite.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.5f)),
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Medication,
                        contentDescription = null,
                        tint = LimeBright,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                IconButton(
                    onClick = onAlertsClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("medicine_alerts_bell_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Medicine Alerts",
                        tint = PureWhite,
                        modifier = Modifier.size(23.dp)
                    )
                }
                if (hasUnreadAlerts) {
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

            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("medicine_settings_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Reminder Settings",
                    tint = PureWhite,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun MedicationHeroHeader(
    dateLabel: String,
    takenCount: Int,
    totalCount: Int
) {
    val targetFraction = if (totalCount > 0) (takenCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedSweep by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "MedicineProgressRing"
    )
    val percent = if (totalCount > 0) ((takenCount * 100f) / totalCount).toInt().coerceIn(0, 100) else 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Good Morning!",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 27.sp
                ),
                color = PureWhite
            )
            Text(
                text = "Don't miss your dose today",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                ),
                color = PureWhite.copy(alpha = 0.86f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF0A3A28),
                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.24f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = LimeBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        ),
                        color = PureWhite
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .size(106.dp)
                .testTag("medicine_progress_ring"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val strokePx = 10.dp.toPx()
                drawArc(
                    color = Color(0xFF1F6B4C),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(LimeAccent, LimeBright, EmeraldProgress, LimeAccent)
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedSweep,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 23.sp
                    ),
                    color = PureWhite
                )
                Text(
                    text = "Taken Today",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = PureWhite.copy(alpha = 0.85f)
                )
            }

            // Angled white-bordered capsule badge at top-right of the ring matching reference
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-6).dp, y = 4.dp)
                    .size(28.dp)
            ) {
                rotate(degrees = 42f, pivot = center) {
                    drawRoundRect(
                        color = PureWhite,
                        topLeft = Offset(3.dp.toPx(), 7.dp.toPx()),
                        size = Size(22.dp.toPx(), 13.dp.toPx()),
                        cornerRadius = CornerRadius(6.5.dp.toPx(), 6.5.dp.toPx())
                    )
                    drawRoundRect(
                        color = ForestGreenDeep,
                        topLeft = Offset(5.dp.toPx(), 9.dp.toPx()),
                        size = Size(18.dp.toPx(), 9.dp.toPx()),
                        cornerRadius = CornerRadius(4.5.dp.toPx(), 4.5.dp.toPx())
                    )
                    drawRoundRect(
                        color = PureWhite,
                        topLeft = Offset(14.dp.toPx(), 9.dp.toPx()),
                        size = Size(9.dp.toPx(), 9.dp.toPx()),
                        cornerRadius = CornerRadius(4.5.dp.toPx(), 4.5.dp.toPx())
                    )
                }
            }
        }
    }
}

@Composable
fun MedicationStatsRowCard(
    takenCount: Int,
    missedCount: Int,
    nextDoseTime: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, Color(0xFFE1ECE4))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Taken Column
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4ADE80).copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF53C947)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Taken",
                            tint = PureWhite,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "$takenCount",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        ),
                        color = InkPrimary
                    )
                    Text(
                        text = "Taken",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = InkSecondary
                    )
                }
            }

            Box(modifier = Modifier.width(1.dp).height(34.dp).background(CardDivider))

            // Missed Column
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFCA5A5).copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF87171)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Missed",
                            tint = PureWhite,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "$missedCount",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        ),
                        color = InkPrimary
                    )
                    Text(
                        text = "Missed",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = InkSecondary
                    )
                }
            }

            Box(modifier = Modifier.width(1.dp).height(34.dp).background(CardDivider))

            // Next Dose Column
            Row(
                modifier = Modifier.weight(1.2f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF93C5FD).copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF3B82F6)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Next Dose",
                            tint = PureWhite,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = nextDoseTime,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        ),
                        color = InkPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "Next Dose",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = InkSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun MedicationDoctorDisclaimerStrip(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(14.dp),
        color = ForestGreenSoft,
        border = BorderStroke(1.dp, Color(0xFFB7DEC4))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MedicalServices,
                contentDescription = "Doctor prescription notice",
                tint = ForestGreenPrimary,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Take medicines only as prescribed by your doctor.",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    ),
                    color = ForestGreenDeep
                )
                Text(
                    text = "Enter your exact doctor schedule only — app never recommends doses.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = InkSecondary
                )
            }
        }
    }
}

@Composable
fun MedicationIllustrationBox(
    colorTag: MedicationColorTag,
    modifier: Modifier = Modifier
) {
    val (bgStart, bgEnd) = when (colorTag) {
        MedicationColorTag.GREEN -> Color(0xFFE1FAEA) to Color(0xFF8BE2AA)
        MedicationColorTag.BLUE -> Color(0xFFE0EEFF) to Color(0xFF7CB7FF)
        MedicationColorTag.ORANGE -> Color(0xFFFFEFE0) to Color(0xFFFBB874)
        MedicationColorTag.PURPLE -> Color(0xFFF0E8FF) to Color(0xFFCBB6FB)
    }

    Box(
        modifier = modifier
            .size(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(bgStart, bgEnd))),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            when (colorTag) {
                MedicationColorTag.GREEN -> {
                    // Two-tone capsule + round green tablet
                    rotate(degrees = -38f, pivot = Offset(size.width * 0.44f, size.height * 0.48f)) {
                        drawRoundRect(
                            color = Color(0xFFF97316),
                            topLeft = Offset(4.dp.toPx(), 10.dp.toPx()),
                            size = Size(28.dp.toPx(), 13.dp.toPx()),
                            cornerRadius = CornerRadius(6.5.dp.toPx(), 6.5.dp.toPx())
                        )
                        drawRoundRect(
                            color = PureWhite,
                            topLeft = Offset(17.dp.toPx(), 10.dp.toPx()),
                            size = Size(15.dp.toPx(), 13.dp.toPx()),
                            cornerRadius = CornerRadius(6.5.dp.toPx(), 6.5.dp.toPx())
                        )
                    }
                    drawCircle(
                        color = Color(0xFF16A34A),
                        radius = 6.5.dp.toPx(),
                        center = Offset(size.width * 0.72f, size.height * 0.74f)
                    )
                    drawCircle(
                        color = Color(0xFF86EFAC),
                        radius = 3.2.dp.toPx(),
                        center = Offset(size.width * 0.70f, size.height * 0.71f)
                    )
                }

                MedicationColorTag.BLUE -> {
                    // Crisp white blister strip with 6 blue-tinted tablets
                    rotate(degrees = -26f, pivot = center) {
                        drawRoundRect(
                            color = Color(0xFFF8FAFC),
                            topLeft = Offset(10.dp.toPx(), 6.dp.toPx()),
                            size = Size(24.dp.toPx(), 32.dp.toPx()),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                        val cols = listOf(16.dp.toPx(), 28.dp.toPx())
                        val rows = listOf(12.dp.toPx(), 22.dp.toPx(), 32.dp.toPx())
                        rows.forEach { ry ->
                            cols.forEach { cx ->
                                drawCircle(
                                    color = Color(0xFFCBD5E1),
                                    radius = 3.4.dp.toPx(),
                                    center = Offset(cx, ry)
                                )
                                drawCircle(
                                    color = PureWhite,
                                    radius = 2.4.dp.toPx(),
                                    center = Offset(cx - 0.5.dp.toPx(), ry - 0.5.dp.toPx())
                                )
                            }
                        }
                    }
                }

                MedicationColorTag.ORANGE -> {
                    // Angled golden-orange & white softgel capsule
                    rotate(degrees = -40f, pivot = center) {
                        drawRoundRect(
                            color = PureWhite,
                            topLeft = Offset(4.dp.toPx(), 14.dp.toPx()),
                            size = Size(34.dp.toPx(), 15.dp.toPx()),
                            cornerRadius = CornerRadius(7.5.dp.toPx(), 7.5.dp.toPx())
                        )
                        drawRoundRect(
                            color = Color(0xFFEA580C),
                            topLeft = Offset(4.dp.toPx(), 14.dp.toPx()),
                            size = Size(19.dp.toPx(), 15.dp.toPx()),
                            cornerRadius = CornerRadius(7.5.dp.toPx(), 7.5.dp.toPx())
                        )
                        drawLine(
                            color = PureWhite.copy(alpha = 0.55f),
                            start = Offset(9.dp.toPx(), 17.5.dp.toPx()),
                            end = Offset(17.dp.toPx(), 17.5.dp.toPx()),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                MedicationColorTag.PURPLE -> {
                    // White scored oval tablet
                    rotate(degrees = -32f, pivot = center) {
                        drawOval(
                            color = Color(0xFFDDD6FE),
                            topLeft = Offset(7.dp.toPx(), 13.dp.toPx()),
                            size = Size(30.dp.toPx(), 18.dp.toPx())
                        )
                        drawOval(
                            color = PureWhite,
                            topLeft = Offset(6.dp.toPx(), 11.dp.toPx()),
                            size = Size(30.dp.toPx(), 18.dp.toPx())
                        )
                        drawLine(
                            color = Color(0xFFCBD5E1),
                            start = Offset(21.dp.toPx(), 12.dp.toPx()),
                            end = Offset(21.dp.toPx(), 28.dp.toPx()),
                            strokeWidth = 1.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MedicationScheduleCard(
    medication: MedicationItem,
    onActionClick: () -> Unit,
    onBellToggle: () -> Unit,
    onCardClick: () -> Unit
) {
    val isTaken = medication.status == MedicationDoseStatus.TAKEN
    val isMissed = medication.status == MedicationDoseStatus.MISSED
    val foodDotColor = when {
        medication.foodTiming.contains("Breakfast", ignoreCase = true) -> Color(0xFF16A34A)
        medication.foodTiming.contains("Lunch", ignoreCase = true) -> Color(0xFF0284C7)
        medication.foodTiming.contains("Water", ignoreCase = true) -> Color(0xFF0EA5E9)
        else -> Color(0xFF7C3AED)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onCardClick)
            .testTag("medicine_card_${medication.id}"),
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        shadowElevation = 3.dp,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isMissed -> Color(0xFFFECACA)
                isTaken -> Color(0xFFD7EEDF)
                else -> Color(0xFFE5EDE8)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MedicationIllustrationBox(colorTag = medication.colorTag)

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = medication.medicineName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    ),
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${medication.dosage} • ${medication.quantity}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = medication.time,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = InkSecondary
                    )
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(foodDotColor)
                    )
                    Text(
                        text = medication.foodTiming,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (isTaken && medication.foodTiming.contains("Breakfast", ignoreCase = true)) {
                            Color(0xFF15803D)
                        } else {
                            InkSecondary
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Right Status Button + Alarm Bell Icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    when (medication.status) {
                        MedicationDoseStatus.TAKEN -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFFB4EC51), Color(0xFF6DD43E))
                                        )
                                    )
                                    .clickable(onClick = onActionClick)
                                    .testTag("medicine_status_btn_${medication.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Taken",
                                        tint = PureWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Taken",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        ),
                                        color = PureWhite
                                    )
                                }
                            }
                        }

                        MedicationDoseStatus.MISSED -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MissedRedPillBg,
                                border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onActionClick)
                                    .testTag("medicine_status_btn_${medication.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFF87171)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                    Text(
                                        text = "Missed",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
                                        ),
                                        color = MissedRedText
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onActionClick)
                                    .padding(horizontal = 4.dp, vertical = 3.dp)
                                    .testTag("medicine_take_now_${medication.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Take Now",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.5.sp
                                        ),
                                        color = MissedRedText
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = MissedRedText,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }

                        MedicationDoseStatus.UPCOMING -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PureWhite,
                                border = BorderStroke(1.2.dp, UpcomingBorderBlue),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onActionClick)
                                    .testTag("medicine_status_btn_${medication.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "Upcoming",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
                                        ),
                                        color = InkPrimary
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = UpcomingTextBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onBellToggle,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("medicine_bell_${medication.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (medication.alarmEnabled) AlarmBellBg else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (medication.alarmEnabled) {
                                Icons.Rounded.NotificationsActive
                            } else {
                                Icons.Outlined.Notifications
                            },
                            contentDescription = if (medication.alarmEnabled) "Alarm ON" else "Alarm OFF",
                            tint = if (medication.alarmEnabled) AlarmBellBlue else InkMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MedicationNextAlarmCard(
    nextMedicine: MedicationItem?,
    timeRemainingText: String,
    masterAlarmEnabled: Boolean,
    onToggleMasterAlarm: (Boolean) -> Unit
) {
    val headline = if (nextMedicine != null) {
        "${nextMedicine.medicineName} at ${nextMedicine.time}"
    } else {
        "All doses completed today!"
    }
    val subText = if (nextMedicine != null) {
        timeRemainingText
    } else {
        "+10 Coins earned per dose taken"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("medicine_next_alarm_card"),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF176645), Color(0xFF0A3D2A))
                    )
                )
                .border(1.dp, LimeBright.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF34A853)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Alarm,
                    contentDescription = "Next Alarm",
                    tint = PureWhite,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Next Alarm",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                    color = PureWhite.copy(alpha = 0.85f)
                )
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp
                    ),
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = LimeBright
                )
            }

            Switch(
                checked = masterAlarmEnabled,
                onCheckedChange = onToggleMasterAlarm,
                modifier = Modifier.testTag("medicine_master_alarm_switch"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureWhite,
                    checkedTrackColor = Color(0xFF3BD15B),
                    uncheckedThumbColor = PureWhite,
                    uncheckedTrackColor = PureWhite.copy(alpha = 0.28f)
                )
            )
        }
    }
}

@Composable
fun AddMedicineCtaSection(
    onAddClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        listOf(LimeAccent, LimeBright, Color(0xFF8CD643))
                    )
                )
                .clickable(onClick = onAddClick)
                .testTag("add_medicine_cta_btn"),
            shape = RoundedCornerShape(50),
            color = Color.Transparent,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(PureWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color(0xFF3A9D23),
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Add Medicine",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.5.sp
                    ),
                    color = LimeDeepInk
                )
            }
        }

        Text(
            text = "Set alarm • Never miss a dose",
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = InkSecondary
        )
    }
}

@Composable
fun MedicationBottomNavBar(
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
            MedBottomTab(
                label = "Home",
                selected = false,
                icon = Icons.Outlined.Home,
                testTag = "med_nav_home",
                onClick = { onNavigate(AppDestination.WalkAndRun) }
            )
            MedBottomTab(
                label = "Medicine",
                selected = true,
                icon = Icons.Rounded.Medication,
                testTag = "med_nav_medicine",
                onClick = {}
            )
            MedBottomTab(
                label = "Activity",
                selected = false,
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                testTag = "med_nav_activity",
                onClick = { onNavigate(AppDestination.LiveGpsTracker) }
            )
            MedBottomTab(
                label = "Rewards",
                selected = false,
                icon = Icons.Rounded.CardGiftcard,
                testTag = "med_nav_rewards",
                onClick = { onNavigate(AppDestination.Reward) }
            )
            MedBottomTab(
                label = "Profile",
                selected = false,
                icon = Icons.Outlined.Person,
                testTag = "med_nav_profile",
                onClick = { onNavigate(AppDestination.Account) }
            )
        }
    }
}

@Composable
private fun MedBottomTab(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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

fun formatMedicineHeaderDate(): String {
    val cal = Calendar.getInstance()
    return SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).format(cal.time)
}

fun computeTimeRemainingForNextDose(timeLabel: String?): String {
    if (timeLabel.isNullOrBlank()) return "Scheduled"
    return runCatching {
        val sdf = SimpleDateFormat("h:mm a", Locale.US)
        val parsed = sdf.parse(timeLabel.trim().uppercase(Locale.US)) ?: return@runCatching "Scheduled at $timeLabel"
        val now = Calendar.getInstance()
        val parsedCal = Calendar.getInstance().apply { time = parsed }
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, parsedCal.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, parsedCal.get(Calendar.MINUTE))
            set(Calendar.SECOND, 0)
            if (timeInMillis <= now.timeInMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val diffMin = ((target.timeInMillis - now.timeInMillis) / 60_000L).toInt().coerceAtLeast(1)
        val hrs = diffMin / 60
        val mins = diffMin % 60
        when {
            hrs > 0 && mins > 0 -> "in $hrs hrs $mins mins"
            hrs > 0 -> "in $hrs hrs"
            else -> "in $mins mins"
        }
    }.getOrDefault("Scheduled at $timeLabel")
}
