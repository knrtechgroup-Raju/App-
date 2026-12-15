package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.WalkingManWithLeavesLogo
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier
) {
    var entranceVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(50L)
        entranceVisible = true
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splashLogoGlow")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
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
        // Middle real photo of a man and woman jogging in a park road
        Image(
            painter = painterResource(id = R.drawable.img_splash_joggers_1797356541223),
            contentDescription = stringResource(R.string.cd_splash_joggers_photo),
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 128.dp, bottom = 52.dp)
        )

        // Seamless dark green top & bottom gradient scrims so photo blends into #0A3D2A -> #0F5C3F
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ForestGreenDeep,
                        0.23f to ForestGreenDeep,
                        0.32f to ForestGreenMid.copy(alpha = 0.90f),
                        0.43f to Color.Transparent,
                        0.68f to Color.Transparent,
                        0.79f to ForestGreenPrimary.copy(alpha = 0.78f),
                        0.89f to ForestGreenDeep.copy(alpha = 0.96f),
                        1.0f to ForestGreenDeep
                    )
                )
        )

        // Subtle emerald/lime ambient halo behind top logo
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .align(Alignment.TopCenter)
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LimeBright.copy(alpha = 0.24f),
                        ForestGreenPrimary.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.42f),
                    radius = size.width * 0.44f * glowPulse
                ),
                radius = size.width * 0.44f * glowPulse,
                center = Offset(size.width * 0.5f, size.height * 0.42f)
            )
        }

        // Foreground layout: Top Logo, Open Middle Photo, Bottom Tagline + Get Started + Footer
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top: Walk & Suraksha RevInsure logo with walking man icon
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
                    WalkingManWithLeavesLogo(
                        modifier = Modifier
                            .size(76.dp)
                            .testTag("splash_brand_logo")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = PureWhite, fontWeight = FontWeight.ExtraBold)) {
                                append(stringResource(R.string.splash_title_walk))
                            }
                            withStyle(SpanStyle(color = LimeAccent, fontWeight = FontWeight.ExtraBold)) {
                                append(" &")
                            }
                            append("\n")
                            withStyle(SpanStyle(color = PureWhite, fontWeight = FontWeight.ExtraBold)) {
                                append(stringResource(R.string.splash_title_suraksha))
                            }
                        },
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 31.sp,
                            lineHeight = 35.sp,
                            letterSpacing = (-0.6).sp
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = stringResource(R.string.brand_partner),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            letterSpacing = 0.2.sp
                        ),
                        color = LimeAccent,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Middle space left completely clear to showcase the jogging couple photo
            Spacer(modifier = Modifier.weight(1f))

            // Bottom: Tagline + Big Light Green "Get Started ->" Button + Footer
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
                        .widthIn(max = 420.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.splash_tagline),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp,
                            letterSpacing = 0.1.sp
                        ),
                        color = PureWhite,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val pillShape = RoundedCornerShape(50)
                    Surface(
                        shape = pillShape,
                        shadowElevation = 10.dp,
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(pillShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(LimeBright, LimeAccent)
                                )
                            )
                            .clickable(onClick = onGetStarted)
                            .testTag("splash_get_started_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.splash_get_started),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                ),
                                color = LimeDeepInk
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = LimeDeepInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.splash_footer),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            letterSpacing = 0.35.sp
                        ),
                        color = PureWhite.copy(alpha = 0.90f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
