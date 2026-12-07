package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaOrange
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class MaleMotionState {
    WALKING,
    RUNNING,
    STANDING
}

private val SkinTone = Color(0xFFF3BA86)
private val SkinShadow = Color(0xFFDD9F6B)
private val HairDark = Color(0xFF2B211C)
private val ShortsNavy = Color(0xFF1E2D3B)
private val ShortsShadow = Color(0xFF14202B)

/**
 * Crisp articulated Male character supporting slow Walking, fast Running, and static Standing modes.
 */
@Composable
fun AnimatedMaleCharacter(
    motionState: MaleMotionState,
    modifier: Modifier = Modifier,
    facingRight: Boolean = true,
    showMapHalo: Boolean = false
) {
    val phase: Float = when (motionState) {
        MaleMotionState.STANDING -> 0f
        MaleMotionState.WALKING -> {
            val transition = rememberInfiniteTransition(label = "maleWalk")
            val animated by transition.animateFloat(
                initialValue = 0f,
                targetValue = (2f * PI).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 920, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "walkPhase"
            )
            animated
        }
        MaleMotionState.RUNNING -> {
            val transition = rememberInfiniteTransition(label = "maleRun")
            val animated by transition.animateFloat(
                initialValue = 0f,
                targetValue = (2f * PI).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 420, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "runPhase"
            )
            animated
        }
    }

    val haloPulse: Float = if (motionState == MaleMotionState.STANDING || !showMapHalo) {
        1f
    } else {
        val pulseTransition = rememberInfiniteTransition(label = "maleHaloPulse")
        val animated by pulseTransition.animateFloat(
            initialValue = 0.9f,
            targetValue = 1.22f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 850),
                repeatMode = RepeatMode.Reverse
            ),
            label = "haloScale"
        )
        animated
    }

    val shirtColor = if (motionState == MaleMotionState.RUNNING) SurakshaOrange else SurakshaGreen
    val shirtShadow = if (motionState == MaleMotionState.RUNNING) Color(0xFFD95600) else SurakshaGreenDark
    val description = when (motionState) {
        MaleMotionState.WALKING -> "Animated man walking"
        MaleMotionState.RUNNING -> "Animated man running"
        MaleMotionState.STANDING -> "Man standing"
    }

    Box(
        modifier = modifier.semantics { contentDescription = description }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = size.minDimension
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f

            val groundY = size.height * 0.90f
            val strideBounce = when (motionState) {
                MaleMotionState.STANDING -> 0f
                MaleMotionState.WALKING -> abs(sin(phase)) * s * 0.032f
                MaleMotionState.RUNNING -> abs(sin(phase)) * s * 0.060f
            }

            // Soft map ring halo + ground shadow beneath shoes
            if (showMapHalo) {
                drawCircle(
                    color = shirtColor.copy(alpha = 0.22f),
                    radius = s * 0.34f * haloPulse,
                    center = Offset(cx, groundY - s * 0.03f)
                )
                drawCircle(
                    color = PureWhite.copy(alpha = 0.85f),
                    radius = s * 0.24f,
                    center = Offset(cx, groundY - s * 0.03f)
                )
            }

            drawOval(
                color = Color.Black.copy(alpha = 0.18f),
                topLeft = Offset(cx - s * 0.18f, groundY - s * 0.035f),
                size = Size(s * 0.36f, s * 0.07f)
            )

            // Kinematics parameters per mode
            val maxThighRad = when (motionState) {
                MaleMotionState.STANDING -> 0.06f
                MaleMotionState.WALKING -> 0.44f
                MaleMotionState.RUNNING -> 0.82f
            }
            val maxKneeBendRad = when (motionState) {
                MaleMotionState.STANDING -> 0.0f
                MaleMotionState.WALKING -> 0.38f
                MaleMotionState.RUNNING -> 1.05f
            }
            val maxArmRad = when (motionState) {
                MaleMotionState.STANDING -> 0.07f
                MaleMotionState.WALKING -> 0.38f
                MaleMotionState.RUNNING -> 0.80f
            }
            val bodyLeanDeg = when (motionState) {
                MaleMotionState.STANDING -> 0f
                MaleMotionState.WALKING -> 5f
                MaleMotionState.RUNNING -> 15f
            }

            val hipY = groundY - s * 0.36f - strideBounce
            val shoulderY = hipY - s * 0.24f
            val headCenterY = shoulderY - s * 0.125f

            val thighLen = s * 0.175f
            val shinLen = s * 0.175f
            val upperArmLen = s * 0.135f
            val forearmLen = s * 0.125f
            val limbStroke = s * 0.072f
            val armStroke = s * 0.060f

            fun drawLeg(legPhase: Float, isFront: Boolean) {
                val thighAngle = if (motionState == MaleMotionState.STANDING) {
                    if (isFront) 0.06f else -0.06f
                } else {
                    sin(legPhase) * maxThighRad
                }
                val kneeBend = if (motionState == MaleMotionState.STANDING) {
                    0f
                } else {
                    ((1f - cos(legPhase - 0.55f)) * 0.5f).coerceIn(0f, 1f) * maxKneeBendRad
                }
                val shinAngle = thighAngle - kneeBend

                val hipPt = Offset(cx, hipY)
                val kneePt = Offset(
                    hipPt.x + sin(thighAngle) * thighLen,
                    hipPt.y + cos(thighAngle) * thighLen
                )
                val anklePt = Offset(
                    kneePt.x + sin(shinAngle) * shinLen,
                    kneePt.y + cos(shinAngle) * shinLen
                )

                val shortColor = if (isFront) ShortsNavy else ShortsShadow
                val legColor = if (isFront) SkinTone else SkinShadow
                val shoeColor = if (isFront) shirtColor else shirtShadow

                // Upper leg (shorts) + knee/calf
                drawLine(
                    color = shortColor,
                    start = hipPt,
                    end = kneePt,
                    strokeWidth = limbStroke * 1.15f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = legColor,
                    start = kneePt,
                    end = anklePt,
                    strokeWidth = limbStroke * 0.88f,
                    cap = StrokeCap.Round
                )
                // Sneaker
                val shoeToe = Offset(anklePt.x + cos(shinAngle) * s * 0.085f, anklePt.y - sin(shinAngle) * s * 0.03f)
                drawLine(
                    color = PureWhite,
                    start = anklePt,
                    end = shoeToe,
                    strokeWidth = limbStroke * 0.92f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = shoeColor,
                    start = Offset(anklePt.x, anklePt.y - s * 0.01f),
                    end = Offset(shoeToe.x - s * 0.01f, shoeToe.y - s * 0.01f),
                    strokeWidth = limbStroke * 0.65f,
                    cap = StrokeCap.Round
                )
            }

            fun drawArm(armPhase: Float, isFront: Boolean) {
                val upperAngle = if (motionState == MaleMotionState.STANDING) {
                    if (isFront) -0.05f else 0.05f
                } else {
                    sin(armPhase) * maxArmRad
                }
                val elbowBend = when (motionState) {
                    MaleMotionState.STANDING -> 0.12f
                    MaleMotionState.WALKING -> 0.48f
                    MaleMotionState.RUNNING -> 1.25f
                }
                val forearmAngle = upperAngle + elbowBend

                val shoulderPt = Offset(cx, shoulderY + s * 0.02f)
                val elbowPt = Offset(
                    shoulderPt.x + sin(upperAngle) * upperArmLen,
                    shoulderPt.y + cos(upperAngle) * upperArmLen
                )
                val handPt = Offset(
                    elbowPt.x + sin(forearmAngle) * forearmLen,
                    elbowPt.y + cos(forearmAngle) * forearmLen
                )

                val sleeveColor = if (isFront) shirtColor else shirtShadow
                val armSkin = if (isFront) SkinTone else SkinShadow

                drawLine(
                    color = sleeveColor,
                    start = shoulderPt,
                    end = Offset(
                        (shoulderPt.x + elbowPt.x) * 0.5f,
                        (shoulderPt.y + elbowPt.y) * 0.5f
                    ),
                    strokeWidth = armStroke * 1.25f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = armSkin,
                    start = Offset(
                        (shoulderPt.x + elbowPt.x) * 0.5f,
                        (shoulderPt.y + elbowPt.y) * 0.5f
                    ),
                    end = elbowPt,
                    strokeWidth = armStroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = armSkin,
                    start = elbowPt,
                    end = handPt,
                    strokeWidth = armStroke * 0.92f,
                    cap = StrokeCap.Round
                )
            }

            withTransform({
                scale(
                    scaleX = if (facingRight) 1f else -1f,
                    scaleY = 1f,
                    pivot = Offset(cx, cy)
                )
            }) {
                // Back limbs first
                drawArm(armPhase = phase, isFront = false)
                drawLeg(legPhase = phase + PI.toFloat(), isFront = false)

                // Leaning torso + head
                withTransform({
                    rotate(degrees = bodyLeanDeg, pivot = Offset(cx, hipY))
                }) {
                    // Torso athletic jersey
                    drawLine(
                        color = shirtColor,
                        start = Offset(cx, shoulderY + s * 0.025f),
                        end = Offset(cx, hipY),
                        strokeWidth = s * 0.145f,
                        cap = StrokeCap.Round
                    )
                    // Sporty chest stripe
                    drawLine(
                        color = PureWhite.copy(alpha = 0.85f),
                        start = Offset(cx - s * 0.03f, shoulderY + s * 0.09f),
                        end = Offset(cx + s * 0.045f, shoulderY + s * 0.09f),
                        strokeWidth = s * 0.025f,
                        cap = StrokeCap.Round
                    )

                    // Neck
                    drawLine(
                        color = SkinShadow,
                        start = Offset(cx, headCenterY + s * 0.05f),
                        end = Offset(cx, shoulderY),
                        strokeWidth = s * 0.055f,
                        cap = StrokeCap.Round
                    )

                    // Head
                    val headRadius = s * 0.095f
                    drawCircle(
                        color = SkinTone,
                        radius = headRadius,
                        center = Offset(cx + s * 0.01f, headCenterY)
                    )
                    // Male hair crown
                    drawArc(
                        color = HairDark,
                        startAngle = 175f,
                        sweepAngle = 195f,
                        useCenter = true,
                        topLeft = Offset(cx + s * 0.01f - headRadius, headCenterY - headRadius * 1.05f),
                        size = Size(headRadius * 2f, headRadius * 1.75f)
                    )
                    // Sporty sweatband
                    drawLine(
                        color = shirtColor,
                        start = Offset(cx - headRadius * 0.78f, headCenterY - headRadius * 0.34f),
                        end = Offset(cx + headRadius * 0.92f, headCenterY - headRadius * 0.34f),
                        strokeWidth = s * 0.024f,
                        cap = StrokeCap.Round
                    )
                }

                // Front leg & front arm in foreground
                drawLeg(legPhase = phase, isFront = true)
                drawArm(armPhase = phase + PI.toFloat(), isFront = true)
            }
        }
    }
}
