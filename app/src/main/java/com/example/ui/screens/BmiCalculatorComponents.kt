package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.BmiRecord
import com.example.ui.theme.ForestGreenBorder
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WalkTheme
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val BmiUnderweightBlue = Color(0xFF2589F5)
internal val BmiNormalGreen = Color(0xFF22C55E)
internal val BmiOverweightYellow = Color(0xFFF59E0B)
internal val BmiObeseRed = Color(0xFFEF4444)

internal data class BmiMeta(
    val shortCategory: String,
    val badgeColor: Color,
    val headline: String,
    val description: String,
    val stepMotivation: String
)

internal fun resolveBmiMeta(bmi: Float): BmiMeta = when {
    bmi < 18.5f -> BmiMeta(
        shortCategory = "Underweight",
        badgeColor = BmiUnderweightBlue,
        headline = "You're slightly underweight.",
        description = "Add nutrient-rich meals, protein & steady strength walks.",
        stepMotivation = "Aim for 6,000+ gentle steps daily."
    )
    bmi < 25.0f -> BmiMeta(
        shortCategory = "Healthy",
        badgeColor = BmiNormalGreen,
        headline = "Great! You're in the healthy range.",
        description = "Maintain this with daily walking and balanced diet.",
        stepMotivation = "Keep it up! Walk 8,000+ steps daily."
    )
    bmi < 30.0f -> BmiMeta(
        shortCategory = "Overweight",
        badgeColor = BmiOverweightYellow,
        headline = "Slightly above healthy range.",
        description = "Boost daily brisk walking and trim refined sugars.",
        stepMotivation = "Target 10,000+ active steps daily."
    )
    else -> BmiMeta(
        shortCategory = "Obese",
        badgeColor = BmiObeseRed,
        headline = "Time for a gentle health reset.",
        description = "Start low-impact 30-min walks and consult your doctor.",
        stepMotivation = "Start with 5,000+ steady steps daily."
    )
}

internal fun bmiToProgressFraction(bmi: Float): Float {
    val clamped = bmi.coerceIn(14f, 38f)
    return when {
        clamped <= 18.5f -> ((clamped - 14f) / (18.5f - 14f)) * 0.25f
        clamped <= 25.0f -> 0.25f + ((clamped - 18.5f) / (25.0f - 18.5f)) * 0.25f
        clamped <= 30.0f -> 0.50f + ((clamped - 25.0f) / (30.0f - 25.0f)) * 0.25f
        else -> 0.75f + ((clamped - 30.0f) / (38.0f - 30.0f)) * 0.25f
    }.coerceIn(0.03f, 0.97f)
}

@Composable
internal fun BmiCircularGauge(
    bmi: Float,
    modifier: Modifier = Modifier
) {
    val animatedFraction by animateFloatAsState(
        targetValue = bmiToProgressFraction(bmi),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "bmiGaugeFraction"
    )
    Box(
        modifier = modifier.size(136.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 11.dp.toPx()
            val inset = strokePx / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            // 4-segment horseshoe arc spanning 135 deg -> 405 deg (total 270 deg)
            val segments = listOf(
                Triple(135f, 64f, listOf(BmiUnderweightBlue, Color(0xFF38BDF8))),
                Triple(203f, 65f, listOf(Color(0xFF4ADE80), BmiNormalGreen)),
                Triple(272f, 65f, listOf(LimeAccent, BmiOverweightYellow)),
                Triple(341f, 64f, listOf(BmiOverweightYellow, BmiObeseRed))
            )

            segments.forEach { (startAngle, sweepAngle, colors) ->
                drawArc(
                    brush = Brush.linearGradient(colors = colors),
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            // Indicator dot on gauge arc
            val angleDeg = 135f + animatedFraction * 270f
            val angleRad = (angleDeg * PI / 180.0).toFloat()
            val radius = arcSize.width / 2f
            val cx = size.width / 2f + radius * cos(angleRad)
            val cy = size.height / 2f + radius * sin(angleRad)
            drawCircle(
                color = ForestGreenDeep,
                radius = 7.dp.toPx(),
                center = Offset(cx, cy)
            )
            drawCircle(
                color = PureWhite,
                radius = 3.5.dp.toPx(),
                center = Offset(cx, cy)
            )
        }

        Surface(
            shape = CircleShape,
            color = PureWhite,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, Color(0xFFE7EFEA)),
            modifier = Modifier.size(94.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Your BMI",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = InkSecondary
                )
                Text(
                    text = String.format(Locale.US, "%.1f", bmi),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = ForestGreenDeep,
                    maxLines = 1
                )
                Text(
                    text = "kg/m²",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = InkMuted
                )
            }
        }
    }
}

@Composable
internal fun BmiColourScaleBar(
    bmi: Float,
    modifier: Modifier = Modifier
) {
    val animatedFraction by animateFloatAsState(
        targetValue = bmiToProgressFraction(bmi),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "bmiScaleNeedle"
    )
    val selectedCategory = resolveBmiMeta(bmi).shortCategory

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF6FAF7),
        border = BorderStroke(1.dp, Color(0xFFE3ECE6)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
            ) {
                val barWidth = maxWidth
                val pointerOffsetX = (barWidth * animatedFraction - 8.dp).coerceIn(0.dp, barWidth - 16.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .height(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                            .background(BmiUnderweightBlue)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .background(
                                Brush.horizontalGradient(listOf(BmiNormalGreen, LimeBright))
                            )
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .background(BmiOverweightYellow)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                            .background(BmiObeseRed)
                    )
                }

                // Needle pointing down to exact BMI spot
                Box(
                    modifier = Modifier
                        .offset(x = pointerOffsetX)
                        .size(16.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = PureWhite,
                            radius = 6.dp.toPx(),
                            center = Offset(size.width / 2f, 6.dp.toPx())
                        )
                        val needle = Path().apply {
                            moveTo(size.width / 2f - 5.dp.toPx(), 4.dp.toPx())
                            lineTo(size.width / 2f + 5.dp.toPx(), 4.dp.toPx())
                            lineTo(size.width / 2f, 14.dp.toPx())
                            close()
                        }
                        drawPath(path = needle, color = ForestGreenDeep)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ScaleLabelItem(
                    title = "Underweight",
                    range = "< 18.5",
                    selected = selectedCategory == "Underweight",
                    accentColor = BmiUnderweightBlue,
                    modifier = Modifier.weight(1f)
                )
                ScaleLabelItem(
                    title = "Normal",
                    range = "18.5 - 24.9",
                    selected = selectedCategory == "Healthy",
                    accentColor = ForestGreenDeep,
                    modifier = Modifier.weight(1f)
                )
                ScaleLabelItem(
                    title = "Overweight",
                    range = "25 - 29.9",
                    selected = selectedCategory == "Overweight",
                    accentColor = BmiOverweightYellow,
                    modifier = Modifier.weight(1f)
                )
                ScaleLabelItem(
                    title = "Obese",
                    range = "30 +",
                    selected = selectedCategory == "Obese",
                    accentColor = BmiObeseRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ScaleLabelItem(
    title: String,
    range: String,
    selected: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
            ),
            color = if (selected) accentColor else InkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = range,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal,
                fontFeatureSettings = "tnum"
            ),
            color = if (selected) ForestGreenDeep else InkMuted,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun BmiBottomFeatureRow(
    goalMin: Float,
    goalMax: Float,
    onSetGoalClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Left White Card: Health Tips
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = PureWhite,
            shadowElevation = 4.dp,
            modifier = Modifier
                .weight(1f)
                .height(152.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Eco,
                        contentDescription = null,
                        tint = BmiNormalGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Health Tips",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                }

                HealthTipCompactRow(
                    icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    title = "Stay Active",
                    subtitle = "Walk 30 mins daily"
                )
                HealthTipCompactRow(
                    icon = Icons.Rounded.Spa,
                    title = "Eat Balanced",
                    subtitle = "More fruits & veggies"
                )
            }
        }

        // Right Image Card: Couple Walking + Goal BMI + Set Goal >
        Surface(
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 4.dp,
            modifier = Modifier
                .weight(1f)
                .height(152.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_splash_joggers_1797356541223),
                    contentDescription = "Couple walking in park for healthy BMI goal",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ForestGreenDeep.copy(alpha = 0.25f),
                                    ForestGreenDeep.copy(alpha = 0.88f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Your Goal",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                        Text(
                            text = "BMI ${String.format(Locale.US, "%.1f", goalMin)} - ${String.format(Locale.US, "%.1f", goalMax)}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = LimeAccent,
                            maxLines = 1
                        )
                    }

                    Surface(
                        onClick = onSetGoalClick,
                        shape = RoundedCornerShape(50),
                        color = PureWhite,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 38.dp)
                            .testTag("bmi_set_goal_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Set Goal",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = ForestGreenDeep
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = ForestGreenDeep,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthTipCompactRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(ForestGreenSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BmiNormalGreen,
                modifier = Modifier.size(16.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun BmiHistorySection(
    records: List<BmiRecord>,
    showAll: Boolean,
    isSignedIn: Boolean,
    onToggleViewAll: () -> Unit,
    onSignInForSyncClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayed = if (showAll) records else records.take(3)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "BMI History",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = PureWhite
                )
                if (isSignedIn) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = LimeAccent.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = "Synced with Firebase",
                                tint = LimeAccent,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Firebase Synced",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = LimeAccent
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onToggleViewAll)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("bmi_history_view_all"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showAll) "Show Less" else "View All",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = LimeAccent
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = LimeAccent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (!isSignedIn) {
            Surface(
                onClick = onSignInForSyncClick,
                shape = RoundedCornerShape(14.dp),
                color = PureWhite.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("bmi_firebase_signin_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Sign in with Google to save BMI history in Firebase",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = PureWhite,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Sign In >",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = LimeAccent
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                displayed.forEachIndexed { index, rec ->
                    BmiHistoryRowItem(record = rec, rowIndex = index)
                    if (index < displayed.lastIndex) {
                        HorizontalDivider(
                            color = Color(0xFFECF2EE),
                            thickness = 1.dp,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BmiHistoryRowItem(
    record: BmiRecord,
    rowIndex: Int
) {
    val isWarningDot = record.bmiValue >= 25.0f || (record.bmiValue in 23.4f..23.8f && rowIndex == 1)
    val shortCat = when {
        record.category.contains("Under", ignoreCase = true) -> "Underweight"
        record.category.contains("Over", ignoreCase = true) -> "Overweight"
        record.category.contains("Obese", ignoreCase = true) -> "Obese"
        else -> "Normal"
    }
    val pillBg = when (shortCat) {
        "Normal" -> Color(0xFFE6F7EC)
        "Underweight" -> Color(0xFFE0F2FE)
        "Overweight" -> Color(0xFFFEF3C7)
        else -> Color(0xFFFEE2E2)
    }
    val pillText = when (shortCat) {
        "Normal" -> ForestGreenPrimary
        "Underweight" -> BmiUnderweightBlue
        "Overweight" -> Color(0xFFB45309)
        else -> BmiObeseRed
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (isWarningDot) Color(0xFFFDE68A) else LimeBright.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isWarningDot) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                contentDescription = shortCat,
                tint = if (isWarningDot) Color(0xFFD97706) else ForestGreenDeep,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = record.date.ifBlank { "Today" },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary,
                maxLines = 1
            )
            Text(
                text = "${record.heightCm.toInt()} cm • ${record.weightKg.toInt()} kg",
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = InkSecondary,
                maxLines = 1
            )
        }

        Text(
            text = String.format(Locale.US, "%.1f", record.bmiValue),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum"
            ),
            color = ForestGreenDeep
        )

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = pillBg
        ) {
            Text(
                text = shortCat,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = pillText,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
internal fun BmiBottomNavBar(
    onHomeClick: () -> Unit,
    onActivityClick: () -> Unit,
    onToolsClick: () -> Unit,
    onRewardsClick: () -> Unit,
    onProfileClick: () -> Unit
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
            BmiNavTab(
                icon = Icons.Rounded.Home,
                label = "Home",
                selected = false,
                onClick = onHomeClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_home_button")
            )
            BmiNavTab(
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                label = "Activity",
                selected = false,
                onClick = onActivityClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_activity_button")
            )
            BmiNavTab(
                icon = Icons.Rounded.Calculate,
                label = "Tools",
                selected = true,
                onClick = onToolsClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_tools_button")
            )
            BmiNavTab(
                icon = Icons.Rounded.CardGiftcard,
                label = "Rewards",
                selected = false,
                onClick = onRewardsClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_rewards_button")
            )
            BmiNavTab(
                icon = Icons.Rounded.Person,
                label = "Profile",
                selected = false,
                onClick = onProfileClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_profile_button")
            )
        }
    }
}

@Composable
private fun BmiNavTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val walkPalette = WalkTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) ForestGreenDeep else Color.Transparent,
        shadowElevation = if (selected) 4.dp else 0.dp,
        modifier = modifier.height(54.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) PureWhite else walkPalette.inkSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                ),
                color = if (selected) PureWhite else walkPalette.inkSecondary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun BmiSetGoalDialog(
    currentMin: Float,
    currentMax: Float,
    onDismiss: () -> Unit,
    onSaveGoal: (Float, Float) -> Unit
) {
    var minText by remember { mutableStateOf(String.format(Locale.US, "%.1f", currentMin)) }
    var maxText by remember { mutableStateOf(String.format(Locale.US, "%.1f", currentMax)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Set Target BMI Goal",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = ForestGreenDeep
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Healthy adult BMI is 18.5 - 24.9. Set your preferred target range:",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minText,
                        onValueChange = { minText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Min BMI") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxText,
                        onValueChange = { maxText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Max BMI") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val minVal = (minText.toFloatOrNull() ?: 22.0f).coerceIn(15f, 32f)
                    val maxVal = (maxText.toFloatOrNull() ?: 24.9f).coerceIn(minVal + 0.5f, 35f)
                    onSaveGoal(minVal, maxVal)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDeep, contentColor = PureWhite)
            ) {
                Text("Save Goal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
internal fun BmiInfoDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = ForestGreenPrimary
            )
        },
        title = {
            Text(
                text = "About BMI Categories",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = ForestGreenDeep
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Formula: Weight (kg) / [Height (m)]²", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                Text("• Underweight: Below 18.5", style = MaterialTheme.typography.bodySmall)
                Text("• Normal / Healthy: 18.5 – 24.9", style = MaterialTheme.typography.bodySmall)
                Text("• Overweight: 25.0 – 29.9", style = MaterialTheme.typography.bodySmall)
                Text("• Obese: 30.0 and above", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "BMI is a general wellness indicator. Every saved calculation rewards +5 WalkCoins and syncs to your Firebase history.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDeep, contentColor = PureWhite)
            ) {
                Text("Got It")
            }
        }
    )
}
