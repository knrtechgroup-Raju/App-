package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefOrangeDark
import kotlinx.coroutines.delay

@Composable
fun ClosingScreen(
    onBack: () -> Unit,
    onContinueHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var entranceVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(60L)
        entranceVisible = true
    }

    val infiniteTransition = rememberInfiniteTransition(label = "closingAmbientGlow")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.52f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmerAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ForestGreenDeep,
                        ForestGreenMid,
                        ForestGreenPrimary,
                        ForestGreenDeep
                    )
                )
            )
    ) {
        // Middle: Silhouette photo of father and 2 children walking towards sunset
        Image(
            painter = painterResource(id = R.drawable.img_closing_family_sunset_1797410161262),
            contentDescription = stringResource(R.string.cd_closing_family_sunset_photo),
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 148.dp, bottom = 84.dp)
                .testTag("closing_sunset_family_photo")
        )

        // Seamless dark green top & bottom gradient scrims so the sunset photo blends cleanly into #0A3D2A -> #0F5C3F
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ForestGreenDeep,
                        0.23f to ForestGreenDeep,
                        0.34f to ForestGreenMid.copy(alpha = 0.90f),
                        0.45f to Color.Transparent,
                        0.69f to Color.Transparent,
                        0.80f to ForestGreenPrimary.copy(alpha = 0.78f),
                        0.90f to ForestGreenDeep.copy(alpha = 0.96f),
                        1.0f to ForestGreenDeep
                    )
                )
        )

        // Ambient emerald + warm gold radial glow behind the top shield crest
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .align(Alignment.TopCenter)
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        RefGold.copy(alpha = shimmerAlpha * 0.45f),
                        LimeBright.copy(alpha = 0.18f),
                        ForestGreenPrimary.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.36f),
                    radius = size.width * 0.46f * glowPulse
                ),
                radius = size.width * 0.46f * glowPulse,
                center = Offset(size.width * 0.5f, size.height * 0.36f)
            )
        }

        // Top-left back button with full 48.dp touch target
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 12.dp, top = 8.dp)
                .size(48.dp)
                .testTag("closing_top_back_button")
        ) {
            Surface(
                shape = CircleShape,
                color = PureWhite.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.35f)),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Foreground vertical composition: Top Shield + Brand Text, Open Middle Photo, Bottom Quote + CTA
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // TOP: Shield with tick icon + "Walk & Suraksha RevInsure" + "Healthy Steps... Secure Life..."
            AnimatedVisibility(
                visible = entranceVisible,
                enter = fadeIn(tween(420)) + scaleIn(
                    initialScale = 0.86f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ClosingShieldTickEmblem(
                        glowPulse = glowPulse,
                        modifier = Modifier
                            .size(82.dp)
                            .testTag("closing_shield_icon")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = PureWhite, fontWeight = FontWeight.ExtraBold)) {
                                append("Walk ")
                            }
                            withStyle(SpanStyle(color = LimeAccent, fontWeight = FontWeight.ExtraBold)) {
                                append("&")
                            }
                            withStyle(SpanStyle(color = PureWhite, fontWeight = FontWeight.ExtraBold)) {
                                append(" Suraksha")
                            }
                            append("\n")
                            withStyle(
                                SpanStyle(
                                    color = RefGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp,
                                    letterSpacing = 0.5.sp
                                )
                            ) {
                                append("RevInsure")
                            }
                        },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 28.sp,
                            lineHeight = 32.sp,
                            letterSpacing = (-0.4).sp
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("closing_brand_title")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite.copy(alpha = 0.11f),
                        border = BorderStroke(1.dp, RefGold.copy(alpha = 0.42f))
                    ) {
                        Text(
                            text = "Healthy Steps... Secure Life...",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                letterSpacing = 0.3.sp
                            ),
                            color = PureWhite.copy(alpha = 0.96f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 18.dp, vertical = 7.dp)
                                .testTag("closing_subtitle")
                        )
                    }
                }
            }

            // MIDDLE: Open space showcasing the father & 2 children walking towards the golden sunset
            Spacer(modifier = Modifier.weight(1f))

            // BOTTOM: "Walk Today... Live Secure Tomorrow..." + subtle Return Home pill
            AnimatedVisibility(
                visible = entranceVisible,
                enter = fadeIn(tween(480, delayMillis = 120)) + slideInVertically(
                    initialOffsetY = { it / 3 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 440.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Gold-lime luminous hairline accent
                    Box(
                        modifier = Modifier
                            .width(88.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, RefGold, LimeAccent, Color.Transparent)
                                )
                            )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = PureWhite, fontWeight = FontWeight.Bold)) {
                                append("Walk Today...")
                            }
                            append("\n")
                            withStyle(SpanStyle(color = LimeAccent, fontWeight = FontWeight.ExtraBold)) {
                                append("Live Secure Tomorrow...")
                            }
                        },
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 21.sp,
                            lineHeight = 28.sp,
                            letterSpacing = 0.15.sp
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("closing_bottom_quote")
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    val pillShape = RoundedCornerShape(50)
                    Surface(
                        shape = pillShape,
                        shadowElevation = 10.dp,
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(pillShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(LimeBright, LimeAccent)
                                )
                            )
                            .clickable(onClick = onContinueHome)
                            .testTag("closing_back_home_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = LimeDeepInk,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.closing_back_home),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                ),
                                color = LimeDeepInk
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClosingShieldTickEmblem(
    glowPulse: Float,
    modifier: Modifier = Modifier
) {
    val shieldDescription = stringResource(R.string.cd_closing_shield_tick)
    Canvas(
        modifier = modifier.semantics {
            contentDescription = shieldDescription
        }
    ) {
        val w = size.width
        val h = size.height
        val center = Offset(w * 0.5f, h * 0.5f)

        // Outer subtle golden aura ring
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    RefGold.copy(alpha = 0.38f),
                    LimeAccent.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = center,
                radius = w * 0.56f * glowPulse
            ),
            radius = w * 0.56f * glowPulse,
            center = center
        )

        // Outer metallic gold shield path
        val shieldPath = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            lineTo(w * 0.86f, h * 0.21f)
            cubicTo(
                w * 0.86f, h * 0.54f,
                w * 0.72f, h * 0.78f,
                w * 0.50f, h * 0.92f
            )
            cubicTo(
                w * 0.28f, h * 0.78f,
                w * 0.14f, h * 0.54f,
                w * 0.14f, h * 0.21f
            )
            close()
        }

        // Shield body gradient (rich emerald deep core)
        drawPath(
            path = shieldPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    ForestGreenPrimary,
                    ForestGreenMid,
                    ForestGreenDeep
                )
            )
        )

        // Metallic gold shield border
        drawPath(
            path = shieldPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFE58F),
                    RefGold,
                    RefOrangeDark,
                    RefGold
                ),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            style = Stroke(width = w * 0.065f, join = StrokeJoin.Round)
        )

        // Inner fine lime highlight ring inside shield
        val innerShield = Path().apply {
            moveTo(w * 0.50f, h * 0.16f)
            lineTo(w * 0.78f, h * 0.26f)
            cubicTo(
                w * 0.78f, h * 0.53f,
                w * 0.67f, h * 0.73f,
                w * 0.50f, h * 0.84f
            )
            cubicTo(
                w * 0.33f, h * 0.73f,
                w * 0.22f, h * 0.53f,
                w * 0.22f, h * 0.26f
            )
            close()
        }
        drawPath(
            path = innerShield,
            color = LimeAccent.copy(alpha = 0.42f),
            style = Stroke(width = w * 0.02f, join = StrokeJoin.Round)
        )

        // Crisp glowing checkmark (tick) inside shield
        val tickPath = Path().apply {
            moveTo(w * 0.34f, h * 0.50f)
            lineTo(w * 0.455f, h * 0.625f)
            lineTo(w * 0.68f, h * 0.37f)
        }

        // Soft glow behind tick
        drawPath(
            path = tickPath,
            color = LimeAccent.copy(alpha = 0.38f),
            style = Stroke(
                width = w * 0.145f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
        // Bright white-lime tick foreground
        drawPath(
            path = tickPath,
            brush = Brush.linearGradient(
                colors = listOf(PureWhite, LimeAccent)
            ),
            style = Stroke(
                width = w * 0.088f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}
