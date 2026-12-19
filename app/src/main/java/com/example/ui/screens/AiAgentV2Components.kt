package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AiAgentAction
import com.example.data.AiAgentMessage
import com.example.data.AppDestination
import com.example.ui.theme.AccentSosRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WalkBgBottom
import com.example.ui.theme.WalkBgTop
import com.example.ui.theme.WalkCardBorder
import com.example.ui.theme.WalkDarkGreenText
import com.example.ui.theme.WalkLimeGreen
import com.example.ui.theme.WalkNavInactiveGrey
import com.example.ui.theme.WalkSubLightGreen
import java.text.NumberFormat
import java.util.Locale

val AiV2MintBgTop = WalkBgTop
val AiV2MintBgBottom = WalkBgBottom
val AiV2Green = Color(0xFF0A8A4A)
val AiV2GreenDark = WalkDarkGreenText
val AiV2GreenVibrant = WalkLimeGreen
val AiV2GreenSoft = Color(0xFFECFDF3)
val AiV2GreenBorder = Color(0xFFBBE7CC)
val AiV2CardBorder = WalkCardBorder
val AiV2Blue = Color(0xFF2563EB)
val AiV2BlueSoft = Color(0xFFDBEAFE)
val AiV2GoldBg = Color(0xFFFEF08A)
val AiV2GoldText = Color(0xFF854D0E)
val AiV2WarmCream = PureWhite
val AiV2OrangeTint = Color(0xFFF59E0B)

@Composable
fun GeminiRobotLeafAvatar(
    size: Dp = 44.dp,
    showOnlineDot: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h * 0.54f

            // Outer soft ring halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFD1FAE5), Color(0xFFA7F3D0).copy(alpha = 0.55f))
                ),
                radius = w * 0.48f,
                center = Offset(cx, h * 0.5f)
            )
            drawCircle(
                color = Color(0xFF86EFAC),
                radius = w * 0.46f,
                center = Offset(cx, h * 0.5f),
                style = Stroke(width = w * 0.04f)
            )

            // Cute leaf sprout on top
            val leafPath = Path().apply {
                moveTo(cx, h * 0.23f)
                cubicTo(cx - w * 0.14f, h * 0.05f, cx + w * 0.02f, h * 0.02f, cx + w * 0.18f, h * 0.08f)
                cubicTo(cx + w * 0.16f, h * 0.22f, cx + w * 0.06f, h * 0.25f, cx, h * 0.23f)
                close()
            }
            drawPath(
                path = leafPath,
                brush = Brush.linearGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A)))
            )

            // Ear muffs
            drawCircle(
                color = Color(0xFF10B981),
                radius = w * 0.09f,
                center = Offset(cx - w * 0.30f, cy)
            )
            drawCircle(
                color = Color(0xFF10B981),
                radius = w * 0.09f,
                center = Offset(cx + w * 0.30f, cy)
            )

            // White Robot Head
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE6F4EC))),
                topLeft = Offset(cx - w * 0.28f, cy - h * 0.24f),
                size = Size(w * 0.56f, h * 0.46f),
                cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
            )

            // Dark Emerald Visor
            drawRoundRect(
                color = Color(0xFF0A3D2A),
                topLeft = Offset(cx - w * 0.21f, cy - h * 0.15f),
                size = Size(w * 0.42f, h * 0.28f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
            )

            // Glowing Eyes
            drawCircle(
                color = Color(0xFF6EE7B7),
                radius = w * 0.048f,
                center = Offset(cx - w * 0.095f, cy - h * 0.03f)
            )
            drawCircle(
                color = Color(0xFF6EE7B7),
                radius = w * 0.048f,
                center = Offset(cx + w * 0.095f, cy - h * 0.03f)
            )

            // Cute tiny smile
            drawArc(
                color = Color(0xFF6EE7B7),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.07f, cy + h * 0.01f),
                size = Size(w * 0.14f, h * 0.07f),
                style = Stroke(width = w * 0.025f, cap = StrokeCap.Round)
            )

            if (showOnlineDot) {
                val dotCenter = Offset(w * 0.84f, h * 0.82f)
                drawCircle(color = PureWhite, radius = w * 0.14f, center = dotCenter)
                drawCircle(color = Color(0xFF16A34A), radius = w * 0.10f, center = dotCenter)
            }
        }
    }
}

@Composable
fun GeminiFourPointStarCanvas(
    color: Color,
    size: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val path = Path().apply {
            moveTo(cx, 0f)
            quadraticTo(cx, cy, w, cy)
            quadraticTo(cx, cy, cx, h)
            quadraticTo(cx, cy, 0f, cy)
            quadraticTo(cx, cy, cx, 0f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
fun AiAgentV2TopHeader(
    voiceOutputEnabled: Boolean,
    onBack: () -> Unit,
    onBellClick: () -> Unit,
    onClearChat: () -> Unit,
    onToggleVoiceOutput: () -> Unit,
    onShowDisclaimer: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = Color.Transparent,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("ai_v2_back_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.14f))
                        .border(1.dp, PureWhite.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            GeminiRobotLeafAvatar(size = 44.dp, showOnlineDot = true)

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = PureWhite, fontWeight = FontWeight.ExtraBold)) {
                            append("Gemini ")
                        }
                        withStyle(SpanStyle(color = WalkLimeGreen, fontWeight = FontWeight.ExtraBold)) {
                            append("AI Agent")
                        }
                    },
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    GeminiFourPointStarCanvas(color = WalkLimeGreen, size = 12.dp)
                    Text(
                        text = "Your Health + Insurance Assistant",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                        color = WalkSubLightGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onBellClick,
                modifier = Modifier.testTag("ai_v2_bell_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.14f))
                        .border(1.dp, PureWhite.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsNone,
                        contentDescription = "Safety notifications",
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-7).dp, y = 7.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(AccentSosRed)
                            .border(1.dp, PureWhite, CircleShape)
                    )
                }
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("ai_v2_menu_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PureWhite.copy(alpha = 0.14f))
                            .border(1.dp, PureWhite.copy(alpha = 0.22f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "More AI options",
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("New / Clear Chat") },
                        leadingIcon = {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = AiV2Green)
                        },
                        onClick = {
                            menuExpanded = false
                            onClearChat()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(if (voiceOutputEnabled) "Auto-Speak Reply: ON" else "Auto-Speak Reply: OFF")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (voiceOutputEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = null,
                                tint = AiV2Green
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleVoiceOutput()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("General Health Info Notice") },
                        leadingIcon = {
                            Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = AiV2Green)
                        },
                        onClick = {
                            menuExpanded = false
                            onShowDisclaimer()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AiAgentV2HeroOrbSection(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb_pulse")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_scale"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp),
            contentAlignment = Alignment.Center
        ) {
            // Subtle dot grid decoration on corners
            Canvas(modifier = Modifier.matchParentSize()) {
                val dotColor = Color(0xFF9AC5AC).copy(alpha = 0.25f)
                for (row in 0..4) {
                    for (col in 0..4) {
                        drawCircle(
                            color = dotColor,
                            radius = 2.dp.toPx(),
                            center = Offset(18.dp.toPx() + col * 8.dp.toPx(), 16.dp.toPx() + row * 8.dp.toPx())
                        )
                        drawCircle(
                            color = dotColor,
                            radius = 2.dp.toPx(),
                            center = Offset(size.width - 18.dp.toPx() - col * 8.dp.toPx(), size.height - 16.dp.toPx() - row * 8.dp.toPx())
                        )
                    }
                }

                val cx = size.width / 2f
                val cy = size.height / 2f

                // Large outer emerald aura
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF34D399).copy(alpha = 0.32f),
                            Color(0xFF86EFAC).copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = 74.dp.toPx() * glowPulse
                    ),
                    radius = 74.dp.toPx() * glowPulse,
                    center = Offset(cx, cy)
                )

                // Soft ring behind sphere
                drawCircle(
                    color = Color(0xFFBBF7D0).copy(alpha = 0.6f),
                    radius = 50.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5.dp.toPx())
                )

                // Back half of tilted orbit ring
                rotate(degrees = -16f, pivot = Offset(cx, cy)) {
                    drawArc(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFA7F3D0), PureWhite, Color(0xFF6EE7B7))
                        ),
                        startAngle = 175f,
                        sweepAngle = 190f,
                        useCenter = false,
                        topLeft = Offset(cx - 68.dp.toPx(), cy - 17.dp.toPx()),
                        size = Size(136.dp.toPx(), 34.dp.toPx()),
                        style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Glowing 3D Green Orb
                val orbRadius = 40.dp.toPx()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF86EFAC),
                            Color(0xFF22C55E),
                            Color(0xFF0A8A4A),
                            Color(0xFF065F33)
                        ),
                        center = Offset(cx - orbRadius * 0.25f, cy - orbRadius * 0.28f),
                        radius = orbRadius * 1.45f
                    ),
                    radius = orbRadius,
                    center = Offset(cx, cy)
                )

                // Inner specular highlight
                drawCircle(
                    color = PureWhite.copy(alpha = 0.28f),
                    radius = orbRadius * 0.35f,
                    center = Offset(cx - orbRadius * 0.28f, cy - orbRadius * 0.32f)
                )

                // Main Center 4-Point White Star
                fun starPath(center: Offset, r: Float): Path {
                    return Path().apply {
                        moveTo(center.x, center.y - r)
                        quadraticTo(center.x, center.y, center.x + r, center.y)
                        quadraticTo(center.x, center.y, center.x, center.y + r)
                        quadraticTo(center.x, center.y, center.x - r, center.y)
                        quadraticTo(center.x, center.y, center.x, center.y - r)
                        close()
                    }
                }
                drawPath(path = starPath(Offset(cx - 2.dp.toPx(), cy + 2.dp.toPx()), 18.dp.toPx()), color = PureWhite)
                drawPath(path = starPath(Offset(cx + 16.dp.toPx(), cy - 13.dp.toPx()), 7.dp.toPx()), color = PureWhite.copy(alpha = 0.95f))

                // Surrounding sparkle dots & tiny stars
                drawPath(path = starPath(Offset(cx + 42.dp.toPx(), cy - 42.dp.toPx()), 5.dp.toPx()), color = Color(0xFF22C55E).copy(alpha = 0.65f))
                drawPath(path = starPath(Offset(cx - 46.dp.toPx(), cy - 36.dp.toPx()), 4.dp.toPx()), color = Color(0xFF22C55E).copy(alpha = 0.45f))
                drawCircle(color = Color(0xFF4ADE80), radius = 2.5.dp.toPx(), center = Offset(cx + 52.dp.toPx(), cy + 32.dp.toPx()))
                drawCircle(color = Color(0xFF4ADE80).copy(alpha = 0.6f), radius = 2.dp.toPx(), center = Offset(cx - 56.dp.toPx(), cy + 28.dp.toPx()))

                // Front arc of tilted orbit ring overlapping sphere
                rotate(degrees = -16f, pivot = Offset(cx, cy)) {
                    drawArc(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFBBF7D0), PureWhite, Color(0xFF86EFAC))
                        ),
                        startAngle = 0f,
                        sweepAngle = 175f,
                        useCenter = false,
                        topLeft = Offset(cx - 68.dp.toPx(), cy - 17.dp.toPx()),
                        size = Size(136.dp.toPx(), 34.dp.toPx()),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        // Indicator dots (first lime active)
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(WalkLimeGreen)
            )
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(PureWhite.copy(alpha = 0.35f))
            )
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(PureWhite.copy(alpha = 0.35f))
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Namaste!",
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold,
            color = PureWhite,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = PureWhite, fontWeight = FontWeight.ExtraBold)) {
                    append("Nenu Mee ")
                }
                withStyle(SpanStyle(color = WalkLimeGreen, fontWeight = FontWeight.ExtraBold)) {
                    append("WalkSuraksha AI")
                }
            },
            fontSize = 22.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Meeru em aduguthunnaro, nenu sahayam chestha! 👋",
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = NotoSansTeluguFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium
            ),
            color = WalkSubLightGreen,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "Ask me about walks, food, health tips & insurance.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
            color = WalkSubLightGreen.copy(alpha = 0.9f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AiAgentV2FeatureCardsRow(
    onWalkingCoachClick: () -> Unit,
    onHealthTipsClick: () -> Unit,
    onInsuranceGuideClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FeatureTopicCard(
            title = "Walking Coach",
            subtitle = "Daily steps & goals",
            containerColor = PureWhite,
            borderColor = AiV2CardBorder,
            iconBg = Color(0xFFDCFCE7),
            arrowColor = AiV2Green,
            modifier = Modifier
                .weight(1f)
                .testTag("ai_v2_card_walking_coach"),
            onClick = onWalkingCoachClick
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                contentDescription = "Walking Coach",
                tint = AiV2Green,
                modifier = Modifier.size(22.dp)
            )
        }

        FeatureTopicCard(
            title = "Health Tips",
            subtitle = "Diet, sleep & wellness",
            containerColor = AiV2WarmCream,
            borderColor = Color(0xFFF3E6C8),
            iconBg = Color(0xFFFEF3C7),
            arrowColor = AiV2Green,
            modifier = Modifier
                .weight(1f)
                .testTag("ai_v2_card_health_tips"),
            onClick = onHealthTipsClick
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Eco,
                    contentDescription = "Health Tips",
                    tint = Color(0xFF16A34A),
                    modifier = Modifier.size(22.dp)
                )
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = AiV2OrangeTint,
                    modifier = Modifier
                        .size(11.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 3.dp, y = 2.dp)
                )
            }
        }

        FeatureTopicCard(
            title = "Insurance Guide",
            subtitle = "Plans & coverage",
            containerColor = PureWhite,
            borderColor = Color(0xFFD8E7FB),
            iconBg = AiV2BlueSoft,
            arrowColor = AiV2Blue,
            modifier = Modifier
                .weight(1f)
                .testTag("ai_v2_card_insurance_guide"),
            onClick = onInsuranceGuideClick
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = "Insurance Guide",
                tint = AiV2Blue,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun FeatureTopicCard(
    title: String,
    subtitle: String,
    containerColor: Color,
    borderColor: Color,
    iconBg: Color,
    arrowColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                iconContent()
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = InkPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    lineHeight = 13.sp
                ),
                color = InkSecondary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = arrowColor,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun AiAgentV2UserBubble(
    message: AiAgentMessage,
    onCopy: (String, String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp),
            shadowElevation = 2.dp,
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clickable { onCopy("Question", message.text) }
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF15A356), Color(0xFF0A8A4A))
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                SelectionContainer {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = NotoSansTeluguFamily,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = PureWhite
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(end = 2.dp)
        ) {
            Text(
                text = message.timestampLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = WalkSubLightGreen
            )
            Icon(
                imageVector = Icons.Rounded.DoneAll,
                contentDescription = "Delivered",
                tint = WalkLimeGreen,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAgentV2AssistantCard(
    message: AiAgentMessage,
    liveSteps: Int,
    liveGoal: Int,
    onCopy: (String, String) -> Unit,
    onSpeak: (String) -> Unit,
    onSetFeedback: (Int) -> Unit,
    onViewPlanClick: () -> Unit,
    onActionClick: (AiAgentAction) -> Unit
) {
    var cardMenuOpen by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, AiV2CardBorder),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_v2_assistant_card_${message.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GeminiRobotLeafAvatar(size = 32.dp, showOnlineDot = false)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Gemini AI",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                        GeminiFourPointStarCanvas(color = AiV2GreenVibrant, size = 12.dp)
                    }
                    Text(
                        text = message.timestampLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = InkSecondary
                    )
                }
                Box {
                    IconButton(onClick = { cardMenuOpen = true }) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Message options",
                            tint = InkSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = cardMenuOpen,
                        onDismissRequest = { cardMenuOpen = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Copy Reply") },
                            leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                            onClick = {
                                cardMenuOpen = false
                                onCopy("Gemini Reply", message.text)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Listen (Voice)") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null) },
                            onClick = {
                                cardMenuOpen = false
                                onSpeak(message.teluguText.ifBlank { message.text })
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Main Telugu + English Mix Text
            SelectionContainer {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = NotoSansTeluguFamily,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    ),
                    color = InkPrimary
                )
            }

            // Embedded Today's Steps Progress Card
            if (message.showStepsProgressCard) {
                val stepsVal = message.stepsCountSnapshot ?: liveSteps
                val goalVal = (message.stepGoalSnapshot ?: liveGoal).coerceAtLeast(1000)
                val progressFraction = (stepsVal.toFloat() / goalVal.toFloat()).coerceIn(0f, 1f)
                val percent = (progressFraction * 100).toInt().coerceIn(0, 100)
                val remainingSteps = (goalVal - stepsVal).coerceAtLeast(0)
                val numberFormat = remember { NumberFormat.getIntegerInstance(Locale.US) }

                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AiV2GreenSoft,
                    border = BorderStroke(1.dp, AiV2GreenBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite)
                                    .border(1.dp, Color(0xFFD1FAE5), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                    contentDescription = "Steps",
                                    tint = AiV2Green,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Today's Steps",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                color = InkPrimary,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 18.sp
                                            )
                                        ) {
                                            append(numberFormat.format(stepsVal))
                                        }
                                        withStyle(
                                            SpanStyle(
                                                color = InkSecondary,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.5.sp
                                            )
                                        ) {
                                            append(" / ${numberFormat.format(goalVal)} steps")
                                        }
                                    }
                                )
                            }
                            Surface(
                                color = Color(0xFFD1FAE5),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "$percent%",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = AiV2Green,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Custom Progress Bar with circular thumb & end flag
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(14.dp)
                            ) {
                                val trackHeight = 7.dp.toPx()
                                val trackTop = (size.height - trackHeight) / 2f
                                drawRoundRect(
                                    color = Color(0xFFD8EFE0),
                                    topLeft = Offset(0f, trackTop),
                                    size = Size(size.width, trackHeight),
                                    cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
                                )
                                val fillW = (size.width * progressFraction).coerceAtLeast(trackHeight)
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(
                                        listOf(Color(0xFF4ADE80), Color(0xFF0A8A4A))
                                    ),
                                    topLeft = Offset(0f, trackTop),
                                    size = Size(fillW, trackHeight),
                                    cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
                                )
                                val thumbX = (size.width * progressFraction).coerceIn(6.dp.toPx(), size.width - 6.dp.toPx())
                                drawCircle(
                                    color = PureWhite,
                                    radius = 6.dp.toPx(),
                                    center = Offset(thumbX, size.height / 2f)
                                )
                                drawCircle(
                                    color = AiV2Green,
                                    radius = 6.dp.toPx(),
                                    center = Offset(thumbX, size.height / 2f),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = null,
                                    tint = AiV2Green,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (remainingSteps > 0) {
                                        "${numberFormat.format(remainingSteps)} steps to reach your goal"
                                    } else {
                                        "Daily goal completed!"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = InkSecondary
                                )
                            }
                            Text(
                                text = if (percent >= 65) "Great pace!" else "Keep going!",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = AiV2Green
                            )
                        }
                    }
                }
            }

            // Embedded Diet Suggestion Section
            if (message.dietTipText.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEF3C7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = "Diet Suggestion",
                            tint = Color(0xFFEA580C),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Diet Suggestion",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = message.dietTipText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = NotoSansTeluguFamily,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            ),
                            color = InkSecondary
                        )
                    }
                }
            }

            // Embedded WalkSuraksha Care Insurance Card (Green Border)
            if (message.showWalkSurakshaCareCard) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF6FCF8),
                    border = BorderStroke(1.2.dp, Color(0xFF4ADE80)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_v2_walksuraksha_care_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFDCFCE7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HealthAndSafety,
                                    contentDescription = "WalkSuraksha Care",
                                    tint = AiV2Green,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "WalkSuraksha Care",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Health Insurance • Covers OPD, Hospital & Wellness",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.5.sp,
                                        lineHeight = 14.sp
                                    ),
                                    color = InkSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Surface(
                                    color = AiV2GoldBg,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Best Plan",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.5.sp
                                        ),
                                        color = AiV2GoldText,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                color = AiV2Green,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 18.sp
                                            )
                                        ) {
                                            append("₹299 ")
                                        }
                                        withStyle(
                                            SpanStyle(
                                                color = InkSecondary,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.sp
                                            )
                                        ) {
                                            append("/month")
                                        }
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = onViewPlanClick,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WalkLimeGreen,
                                contentColor = WalkDarkGreenText
                            ),
                            contentPadding = PaddingValues(vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("ai_v2_view_plan_button")
                        ) {
                            Text(
                                text = "View Plan",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = AiV2Green,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Cashless • Family Cover • No Claim Hassle",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = InkSecondary
                            )
                        }
                    }
                }
            }

            // Optional Quick Actions from Gemini
            val extraActions = message.actions.filterNot {
                message.showWalkSurakshaCareCard && it == AiAgentAction.OPEN_INSURANCE
            }
            if (extraActions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    extraActions.forEach { action ->
                        Surface(
                            onClick = { onActionClick(action) },
                            shape = RoundedCornerShape(50),
                            color = AiV2GreenSoft,
                            border = BorderStroke(1.dp, AiV2GreenBorder),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = action.buttonLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = AiV2GreenDark,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = Color(0xFFEDF4EF))

            // Footer Actions Row (48dp touch targets) + General Info Notice
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "General wellness info only",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = InkSecondary.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { onCopy("Gemini Reply", message.text) },
                    modifier = Modifier.testTag("ai_v2_copy_${message.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy reply",
                        tint = InkSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = { onSetFeedback(1) },
                    modifier = Modifier.testTag("ai_v2_like_${message.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ThumbUp,
                        contentDescription = "Helpful",
                        tint = if (message.feedbackVote == 1) AiV2Green else InkSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = { onSetFeedback(-1) },
                    modifier = Modifier.testTag("ai_v2_dislike_${message.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ThumbDown,
                        contentDescription = "Not helpful",
                        tint = if (message.feedbackVote == -1) AccentSosRed else InkSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = { onSpeak(message.teluguText.ifBlank { message.text }) },
                    modifier = Modifier.testTag("ai_v2_speak_${message.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Read aloud",
                        tint = AiV2GreenDark,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AiAgentV2QuickPillsRow(
    isBusy: Boolean,
    onPlanMyWalk: () -> Unit,
    onHealthyDiet: () -> Unit,
    onInsuranceHelp: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        QuickTopicPill(
            label = "Plan my walk",
            iconTint = AiV2Green,
            icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
            enabled = !isBusy,
            testTagName = "ai_v2_pill_plan_walk",
            onClick = onPlanMyWalk
        )
        QuickTopicPill(
            label = "Healthy diet",
            iconTint = Color(0xFFEA580C),
            icon = Icons.Rounded.Restaurant,
            enabled = !isBusy,
            testTagName = "ai_v2_pill_healthy_diet",
            onClick = onHealthyDiet
        )
        QuickTopicPill(
            label = "Insurance help",
            iconTint = AiV2Green,
            icon = Icons.Rounded.VerifiedUser,
            enabled = !isBusy,
            testTagName = "ai_v2_pill_insurance_help",
            onClick = onInsuranceHelp
        )
    }
}

@Composable
private fun QuickTopicPill(
    label: String,
    iconTint: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    testTagName: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        color = PureWhite,
        border = BorderStroke(1.dp, Color(0xFFD5E7DC)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTagName)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp
                ),
                color = InkPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AiAgentV2InputBar(
    draftInput: String,
    onDraftChange: (String) -> Unit,
    isListening: Boolean,
    isBusy: Boolean,
    onPlusClick: () -> Unit,
    onMicClick: () -> Unit,
    onSendClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(30.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Color(0xFFD6E8DC)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPlusClick,
                modifier = Modifier.testTag("ai_v2_plus_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE5F6EC)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Quick prompts & actions",
                        tint = AiV2Green,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (draftInput.isEmpty()) {
                    Text(
                        text = if (isListening) "Listening (Telugu / English)..." else "Ask me anything...",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp),
                        color = InkSecondary.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = draftInput,
                    onValueChange = onDraftChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = InkPrimary,
                        fontSize = 14.5.sp,
                        fontFamily = NotoSansTeluguFamily
                    ),
                    cursorBrush = SolidColor(AiV2Green),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSendClick() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gemini_prompt_input")
                )
            }

            IconButton(
                onClick = onMicClick,
                modifier = Modifier.testTag("voice_mic_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isListening) Color(0xFFFFEDD5) else Color(0xFFE5F6EC)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = if (isListening) "Stop voice input" else "Speak question",
                        tint = if (isListening) Color(0xFFEA580C) else AiV2Green,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            IconButton(
                onClick = onSendClick,
                enabled = draftInput.isNotBlank() && !isBusy,
                modifier = Modifier.testTag("gemini_send_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (draftInput.isNotBlank() && !isBusy) {
                                Brush.linearGradient(listOf(Color(0xFF16A34A), Color(0xFF0A8A4A)))
                            } else {
                                Brush.linearGradient(listOf(Color(0xFF0A8A4A).copy(alpha = 0.72f), Color(0xFF0A8A4A).copy(alpha = 0.72f)))
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = PureWhite
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send to Gemini AI",
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AiAgentV2BottomNavBar(
    onHomeClick: () -> Unit,
    onActivityClick: () -> Unit,
    onAiAgentClick: () -> Unit,
    onInsuranceClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Surface(
        color = PureWhite,
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 6.dp, bottom = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomV2NavItem(
                    label = "Home",
                    icon = Icons.Outlined.Home,
                    selected = false,
                    testTagName = "ai_v2_nav_home",
                    onClick = onHomeClick,
                    modifier = Modifier.weight(1f)
                )
                BottomV2NavItem(
                    label = "Activity",
                    icon = Icons.AutoMirrored.Rounded.DirectionsRun,
                    selected = false,
                    testTagName = "ai_v2_nav_activity",
                    onClick = onActivityClick,
                    modifier = Modifier.weight(1f)
                )
                // Center Elevated AI Agent Active Button
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onAiAgentClick)
                        .testTag("ai_v2_nav_ai_agent")
                ) {
                    Box(
                        modifier = Modifier
                            .offset(y = (-8).dp)
                            .size(48.dp)
                            .shadow(elevation = 8.dp, shape = CircleShape, spotColor = WalkLimeGreen)
                            .clip(CircleShape)
                            .background(WalkLimeGreen)
                            .border(2.5.dp, PureWhite, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        GeminiFourPointStarCanvas(color = WalkDarkGreenText, size = 22.dp)
                    }
                    Text(
                        text = "AI Agent",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        ),
                        color = WalkDarkGreenText,
                        maxLines = 1,
                        modifier = Modifier.offset(y = (-4).dp)
                    )
                }
                BottomV2NavItem(
                    label = "Insurance",
                    icon = Icons.Outlined.Shield,
                    selected = false,
                    testTagName = "ai_v2_nav_insurance",
                    onClick = onInsuranceClick,
                    modifier = Modifier.weight(1f)
                )
                BottomV2NavItem(
                    label = "Profile",
                    icon = Icons.Outlined.PersonOutline,
                    selected = false,
                    testTagName = "ai_v2_nav_profile",
                    onClick = onProfileClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomV2NavItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    testTagName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTagName)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) WalkDarkGreenText else WalkNavInactiveGrey,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) WalkDarkGreenText else WalkNavInactiveGrey,
            maxLines = 1
        )
    }
}
