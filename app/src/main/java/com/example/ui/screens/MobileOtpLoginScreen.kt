package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenBorder
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefGold
import com.example.ui.theme.WalkDarkGreenText
import com.example.ui.theme.WalkLimeGreen
import com.example.ui.theme.WalkSurakshaBackgroundBrush
import com.example.ui.theme.WalkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val EmblemGoldHighlight = Color(0xFFFFEA8A)
private val EmblemGoldRich = Color(0xFFFFC107)
private val EmblemGoldDeep = Color(0xFFC57B00)
private val EmblemGoldStroke = Color(0xFFFFD54F)
private val IndiaFlagSaffron = Color(0xFFFF9933)
private val IndiaFlagGreen = Color(0xFF138808)
private val IndiaFlagChakra = Color(0xFF000080)

private enum class LoginAccountRole(val label: String) {
    STANDARD("Standard"),
    PARENT("Parent"),
    CHILD("Child")
}

private data class FallingParticleSpec(
    val xFraction: Float,
    val phaseOffset: Float,
    val speedFactor: Float,
    val sizeDp: Float,
    val swayPx: Float,
    val isCoin: Boolean,
    val spinSpeed: Float
)

@Composable
fun MobileOtpLoginScreen(
    initialName: String = "",
    initialMobile: String = "",
    onLoginSuccess: (String, String) -> Unit,
    onRegisterSuccess: ((String, String, String) -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    val walkPalette = WalkTheme.colors
    val mobileFocusRequester = remember { FocusRequester() }

    var startEntrance by remember { mutableStateOf(false) }
    var isRegisterMode by remember { mutableStateOf(false) }
    var step by remember { mutableIntStateOf(1) } // 1 = Mobile / Register Input, 2 = OTP Verify
    val userNameSeed = remember(initialName) {
        if (initialName.isNotBlank() && initialName != "Sai") initialName else ""
    }
    var fullNameInput by remember { mutableStateOf(userNameSeed) }
    var birthdayInput by remember { mutableStateOf("") }
    var mobileInput by remember { mutableStateOf(initialMobile.filter { it.isDigit() }.take(10)) }
    var selectedRole by remember { mutableStateOf(LoginAccountRole.STANDARD) }
    var otpInput by remember { mutableStateOf("") }
    var generatedOtp by remember { mutableStateOf("1234") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var roleHintMessage by remember { mutableStateOf<String?>(null) }
    var isSendingOtp by remember { mutableStateOf(false) }
    var isVerifyingSuccess by remember { mutableStateOf(false) }
    var resendSeconds by remember { mutableIntStateOf(30) }
    var resendTrigger by remember { mutableIntStateOf(0) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = (step == 2 || isRegisterMode) && !isVerifyingSuccess) {
        if (step == 2) {
            step = 1
            otpInput = ""
            errorMessage = null
        } else {
            isRegisterMode = false
            errorMessage = null
            roleHintMessage = null
        }
    }

    LaunchedEffect(Unit) {
        delay(60L)
        startEntrance = true
    }

    LaunchedEffect(step, resendTrigger) {
        if (step == 2) {
            resendSeconds = 30
            while (resendSeconds > 0) {
                delay(1000L)
                resendSeconds--
            }
        }
    }

    fun dispatchOtpAndProceed(roleOverride: LoginAccountRole? = null) {
        if (roleOverride != null) {
            selectedRole = roleOverride
        }
        if (isRegisterMode && fullNameInput.trim().length < 2) {
            errorMessage = "Please enter your full name (at least 2 letters). పూర్తి పేరు నమోదు చేయండి."
            return
        }
        if (!mobileInput.matches(Regex("^[6-9][0-9]{9}$"))) {
            errorMessage = "Please enter a valid 10-digit mobile number starting with 6-9."
            return
        }
        val cleanBirthday = birthdayInput.trim()
        if (isRegisterMode && cleanBirthday.isNotEmpty()) {
            val match = Regex("^(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])$").matches(cleanBirthday)
            if (!match) {
                errorMessage = "Birthday format must be MM-DD (example: 05-14) or leave empty."
                return
            }
        }
        errorMessage = null
        roleHintMessage = null
        isSendingOtp = true
        scope.launch {
            delay(360L)
            generatedOtp = Random.nextInt(1000, 9999).toString()
            otpInput = ""
            isSendingOtp = false
            step = 2
            resendTrigger++
        }
    }

    fun handleRoleLoginClick(role: LoginAccountRole) {
        selectedRole = role
        errorMessage = null
        if (isRegisterMode) {
            roleHintMessage = "${role.label} account selected • ${role.label} ఖాతా ఎంచుకోబడింది."
            return
        }
        if (mobileInput.matches(Regex("^[6-9][0-9]{9}$"))) {
            dispatchOtpAndProceed(role)
        } else {
            roleHintMessage = "${role.label} Login selected — enter 10-digit mobile number below."
            mobileFocusRequester.requestFocus()
        }
    }

    fun verifyOtpAndLogin() {
        val cleanOtp = otpInput.trim()
        if (cleanOtp.length < 4 || (cleanOtp != generatedOtp && cleanOtp != "1234")) {
            errorMessage = "Invalid OTP. Please enter $generatedOtp (or test OTP 1234)."
            return
        }
        errorMessage = null
        isVerifyingSuccess = true
        scope.launch {
            delay(650L)
            val defaultLabel = when (selectedRole) {
                LoginAccountRole.PARENT -> "Parent ${mobileInput.takeLast(4)}"
                LoginAccountRole.CHILD -> "Child ${mobileInput.takeLast(4)}"
                LoginAccountRole.STANDARD -> "User ${mobileInput.takeLast(4)}"
            }
            if (isRegisterMode) {
                val finalName = fullNameInput.trim().ifBlank { defaultLabel }
                if (onRegisterSuccess != null) {
                    onRegisterSuccess(finalName, mobileInput.trim(), birthdayInput.trim())
                } else {
                    onLoginSuccess(finalName, mobileInput.trim())
                }
            } else {
                val finalName = userNameSeed.trim().ifBlank { defaultLabel }
                onLoginSuccess(finalName, mobileInput.trim())
            }
        }
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "Terms & Privacy Policy",
                    style = MaterialTheme.typography.titleLarge,
                    color = ForestGreenDeep
                )
            },
            text = {
                Text(
                    text = "WalkSuraksha secures your mobile login via OTP verification. Your step counts, wellness logs, and family safety preferences are used only to power rewards, health tracking, and protection benefits.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text(
                        text = "Close",
                        color = ForestGreenPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            containerColor = Color(0xFF0A3D38),
            title = {
                Text(
                    text = "Need Help? సహాయం కావాలా?",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Enter your 10-digit Indian mobile number starting with 6–9 and tap Send OTP. For any login assistance, contact WalkSuraksha Support at support@walksuraksha.in.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCDE5DF)
                )
            },
            confirmButton = {
                TextButton(onClick = { showSupportDialog = false }) {
                    Text(
                        text = "Close",
                        color = Color(0xFF8EF0A4),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    val loginDeepTealBg = Brush.verticalGradient(
        colors = listOf(Color(0xFF062E2B), Color(0xFF083F3B), Color(0xFF0B4F4A))
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(loginDeepTealBg)
    ) {
        val logoSize: Dp = when {
            maxHeight < 680.dp -> 124.dp
            maxHeight < 780.dp -> 142.dp
            else -> 158.dp
        }

        // Ambient silk glow, falling coins & floating leaves background
        FallingCoinsAndLeavesBackground(modifier = Modifier.fillMaxSize())

        // Direct No-Card layout on Deep Teal #062E2B -> #0B4F4A
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // 1. TOP CENTER: Official Gold Shield Logo + WalkSuraksha + Telugu/English Tagline
            AnimatedVisibility(
                visible = startEntrance,
                enter = fadeIn(tween(460)) + scaleIn(
                    initialScale = 0.85f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    WalkSurakshaGoldEmblem(
                        modifier = Modifier
                            .size(logoSize)
                            .testTag("walksuraksha_gold_logo")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // "Walk" White + "Suraksha" Gold
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.testTag("walksuraksha_brand_title")
                    ) {
                        Text(
                            text = "Walk",
                            fontSize = 33.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "Suraksha",
                            fontSize = 33.sp,
                            fontWeight = FontWeight.Bold,
                            color = com.example.ui.theme.WalkGoldCoin,
                            letterSpacing = (-0.5).sp
                        )
                    }

                    // Gold subtle divider with tiny green leaf feel
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .width(156.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(com.example.ui.theme.WalkGoldCoin.copy(alpha = 0.55f))
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF7BE89A))
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(com.example.ui.theme.WalkGoldCoin.copy(alpha = 0.55f))
                        )
                    }

                    Text(
                        text = "నడవండి • రక్షణ పొందండి",
                        fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = PureWhite.copy(alpha = 0.94f),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Walk Safe • Stay Protected",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFFC2DDD7),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 2. DIRECT NO-CARD CONTENT (Step 1 Mobile Login | Step 2 OTP | Verified Done)
            AnimatedContent(
                targetState = Triple(step, isVerifyingSuccess, Unit),
                transitionSpec = {
                    if (targetState.second) {
                        (fadeIn(tween(240)) + scaleIn(initialScale = 0.88f))
                            .togetherWith(fadeOut(tween(180)))
                    } else if (targetState.first > initialState.first) {
                        (slideInHorizontally { it / 2 } + fadeIn(tween(260)))
                            .togetherWith(slideOutHorizontally { -it / 2 } + fadeOut(tween(200)))
                    } else {
                        (slideInHorizontally { -it / 2 } + fadeIn(tween(260)))
                            .togetherWith(slideOutHorizontally { it / 2 } + fadeOut(tween(200)))
                    }
                },
                label = "otpStepTransition",
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
            ) { (currentStep, verifiedDone, _) ->
                if (verifiedDone) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF7BE89A).copy(alpha = 0.20f))
                                .border(2.dp, Color(0xFF7BE89A), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "OTP Verified",
                                tint = Color(0xFF7BE89A),
                                modifier = Modifier.size(52.dp)
                            )
                        }
                        Text(
                            text = if (isRegisterMode) "Account Created!" else "OTP Verified!",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = PureWhite
                        )
                        Text(
                            text = if (isRegisterMode) {
                                "Welcome ${fullNameInput.trim()} • Opening WalkSuraksha..."
                            } else {
                                "Welcome to WalkSuraksha • Opening Home..."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCDE5DF),
                            textAlign = TextAlign.Center
                        )
                    }
                } else if (currentStep == 1) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Sleek Glass Mode Toggle: Login | New User Register
                        AnimatedVisibility(
                            visible = startEntrance,
                            enter = fadeIn(tween(380, delayMillis = 60))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 14.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(PureWhite.copy(alpha = 0.09f))
                                    .border(1.dp, Color(0xFF7BE89A).copy(alpha = 0.32f), RoundedCornerShape(50))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                AuthModePillTab(
                                    selected = !isRegisterMode,
                                    labelEn = "Login",
                                    labelTe = "లాగిన్",
                                    testTag = "auth_mode_login_tab",
                                    onClick = {
                                        isRegisterMode = false
                                        errorMessage = null
                                        roleHintMessage = null
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                AuthModePillTab(
                                    selected = isRegisterMode,
                                    labelEn = "Register",
                                    labelTe = "కొత్త ఖాతా",
                                    testTag = "auth_mode_register_tab",
                                    onClick = {
                                        isRegisterMode = true
                                        errorMessage = null
                                        roleHintMessage = null
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Title (Bold White) + Telugu Mint Lime + Subtitle Normal White
                        AnimatedVisibility(
                            visible = startEntrance,
                            enter = fadeIn(tween(420, delayMillis = 90)) + slideInVertically(
                                initialOffsetY = { it / 4 },
                                animationSpec = tween(420, delayMillis = 90)
                            )
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isRegisterMode) "Register" else "Login",
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 38.sp
                                )
                                Text(
                                    text = if (isRegisterMode) "కొత్త ఖాతా నమోదు" else "లాగిన్ చేయండి",
                                    fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF8EF0A4),
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .padding(vertical = 6.dp)
                                        .width(120.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(1.dp)
                                            .background(com.example.ui.theme.WalkGoldCoin.copy(alpha = 0.45f))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 5.dp)
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF8EF0A4))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(1.dp)
                                            .background(com.example.ui.theme.WalkGoldCoin.copy(alpha = 0.45f))
                                    )
                                }
                                Text(
                                    text = roleHintMessage ?: if (isRegisterMode) {
                                        "Create your free WalkSuraksha account"
                                    } else {
                                        "Enter your mobile number to continue"
                                    },
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = if (roleHintMessage != null) Color(0xFF9EEAB8) else PureWhite.copy(alpha = 0.90f),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (isRegisterMode) {
                                        "మీ వివరాలు నమోదు చేసి కొత్త ఖాతా తెరవండి"
                                    } else {
                                        "మీ మొబైల్ నంబర్ నమోదు చేయండి"
                                    },
                                    fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color(0xFFC2DDD7),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Full Name (Register Mode Only) + Mobile Number Label + White Rounded Inputs Only
                        AnimatedVisibility(
                            visible = startEntrance,
                            enter = fadeIn(tween(420, delayMillis = 150)) + slideInVertically(
                                initialOffsetY = { it / 4 },
                                animationSpec = tween(420, delayMillis = 150)
                            )
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                AnimatedVisibility(visible = isRegisterMode) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFD8F7DE))
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PersonAdd,
                                                    contentDescription = null,
                                                    tint = Color(0xFF0A4D41),
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                            Text(
                                                text = "Full Name",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PureWhite
                                            )
                                            Text(
                                                text = "పూర్తి పేరు",
                                                fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                                fontSize = 13.5.sp,
                                                color = Color(0xFFCDE5DF)
                                            )
                                        }

                                        Surface(
                                            color = Color(0xFFF9FCF9),
                                            shape = RoundedCornerShape(16.dp),
                                            shadowElevation = 4.dp,
                                            border = BorderStroke(1.dp, Color(0xFFE0ECE5)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(58.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(Color(0xFFDCF6EC))
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Person,
                                                        contentDescription = null,
                                                        tint = Color(0xFF0B6E5B),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Box(
                                                    modifier = Modifier.weight(1f),
                                                    contentAlignment = Alignment.CenterStart
                                                ) {
                                                    if (fullNameInput.isEmpty()) {
                                                        Column {
                                                            Text(
                                                                text = "Enter your full name",
                                                                fontSize = 13.5.sp,
                                                                fontWeight = FontWeight.Medium,
                                                                color = Color(0xFF6B8580),
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                lineHeight = 15.sp
                                                            )
                                                            Text(
                                                                text = "మీ పూర్తి పేరు ఇక్కడ నమోదు చేయండి",
                                                                fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                                                fontSize = 10.sp,
                                                                color = Color(0xFF7D9590),
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                lineHeight = 12.sp
                                                            )
                                                        }
                                                    }
                                                    BasicTextField(
                                                        value = fullNameInput,
                                                        onValueChange = { raw ->
                                                            fullNameInput = raw.take(60)
                                                            errorMessage = null
                                                        },
                                                        singleLine = true,
                                                        textStyle = MaterialTheme.typography.titleMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF083B35)
                                                        ),
                                                        cursorBrush = SolidColor(Color(0xFF0B6E5B)),
                                                        keyboardOptions = KeyboardOptions(
                                                            keyboardType = KeyboardType.Text,
                                                            imeAction = ImeAction.Next
                                                        ),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("register_name_input")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFD8F7DE))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = null,
                                            tint = Color(0xFF0A4D41),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = "Mobile Number",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "మొబైల్ నంబర్",
                                        fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = Color(0xFFCDE5DF)
                                    )
                                }

                                // ONLY this input box is white rounded!
                                Surface(
                                    color = Color(0xFFF9FCF9),
                                    shape = RoundedCornerShape(16.dp),
                                    shadowElevation = 4.dp,
                                    border = if (!errorMessage.isNullOrBlank()) {
                                        BorderStroke(1.8.dp, Color(0xFFFF6B6B))
                                    } else {
                                        BorderStroke(1.dp, Color(0xFFE0ECE5))
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(60.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFFDCF6EC))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Phone,
                                                contentDescription = null,
                                                tint = Color(0xFF0B6E5B),
                                                modifier = Modifier.size(21.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "+91",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF083B35)
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                                contentDescription = null,
                                                tint = Color(0xFF3E6F67),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 8.dp)
                                                .width(1.dp)
                                                .height(28.dp)
                                                .background(Color(0xFFD5E0DC))
                                        )
                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            if (mobileInput.isEmpty()) {
                                                Column {
                                                    Text(
                                                        text = "Enter mobile number",
                                                        fontSize = 13.5.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = Color(0xFF6B8580),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        lineHeight = 15.sp
                                                    )
                                                    Text(
                                                        text = "మీ 10 అంకెల నంబర్ ఇక్కడ నమోదు చేయండి",
                                                        fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                                        fontSize = 10.sp,
                                                        color = Color(0xFF7D9590),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        lineHeight = 12.sp
                                                    )
                                                }
                                            }
                                            BasicTextField(
                                                value = mobileInput,
                                                onValueChange = { raw ->
                                                    mobileInput = raw.filter { it.isDigit() }.take(10)
                                                    errorMessage = null
                                                },
                                                singleLine = true,
                                                textStyle = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF083B35),
                                                    letterSpacing = 0.8.sp
                                                ),
                                                cursorBrush = SolidColor(Color(0xFF0B6E5B)),
                                                keyboardOptions = KeyboardOptions(
                                                    keyboardType = KeyboardType.Phone,
                                                    imeAction = ImeAction.Done
                                                ),
                                                keyboardActions = KeyboardActions(
                                                    onDone = { dispatchOtpAndProceed() }
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .focusRequester(mobileFocusRequester)
                                                    .testTag("login_mobile_input")
                                            )
                                        }
                                    }
                                }

                                // Optional Birthday (MM-DD) for Birthday Gift celebration — Register Mode Only
                                AnimatedVisibility(visible = isRegisterMode) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFFFF3C4))
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Cake,
                                                    contentDescription = null,
                                                    tint = Color(0xFF8A6200),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Text(
                                                text = "Birthday (Optional)",
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PureWhite
                                            )
                                            Text(
                                                text = "పుట్టినరోజు (MM-DD)",
                                                fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                                fontSize = 12.5.sp,
                                                color = Color(0xFFCDE5DF)
                                            )
                                        }

                                        Surface(
                                            color = Color(0xFFF9FCF9),
                                            shape = RoundedCornerShape(16.dp),
                                            shadowElevation = 4.dp,
                                            border = BorderStroke(1.dp, Color(0xFFE0ECE5)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(54.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Cake,
                                                    contentDescription = null,
                                                    tint = Color(0xFFD49B0A),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Box(
                                                    modifier = Modifier.weight(1f),
                                                    contentAlignment = Alignment.CenterStart
                                                ) {
                                                    if (birthdayInput.isEmpty()) {
                                                        Text(
                                                            text = "MM-DD (e.g., 05-14) for Birthday Gift",
                                                            fontSize = 13.sp,
                                                            color = Color(0xFF6B8580),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    BasicTextField(
                                                        value = birthdayInput,
                                                        onValueChange = { raw ->
                                                            val digits = raw.filter { it.isDigit() }.take(4)
                                                            birthdayInput = if (digits.length > 2) {
                                                                "${digits.take(2)}-${digits.drop(2)}"
                                                            } else {
                                                                digits
                                                            }
                                                            errorMessage = null
                                                        },
                                                        singleLine = true,
                                                        textStyle = MaterialTheme.typography.titleMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF083B35),
                                                            letterSpacing = 1.sp
                                                        ),
                                                        cursorBrush = SolidColor(Color(0xFF0B6E5B)),
                                                        keyboardOptions = KeyboardOptions(
                                                            keyboardType = KeyboardType.Number,
                                                            imeAction = ImeAction.Done
                                                        ),
                                                        keyboardActions = KeyboardActions(
                                                            onDone = { dispatchOtpAndProceed() }
                                                        ),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("register_birthday_input")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
                                    Surface(
                                        color = Color(0xFFD32F2F).copy(alpha = 0.24f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, Color(0xFFFF7A7A).copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                    ) {
                                        Text(
                                            text = errorMessage.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = Color(0xFFFFD6D6),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Send OTP — Primary Mint Lime Gradient Button with Arrow + Tap Scale 0.97 + Hover Lift Glow
                        AnimatedVisibility(
                            visible = startEntrance,
                            enter = fadeIn(tween(420, delayMillis = 210)) + slideInVertically(
                                initialOffsetY = { it / 4 },
                                animationSpec = tween(420, delayMillis = 210)
                            )
                        ) {
                            val otpInteraction = remember { MutableInteractionSource() }
                            val otpPressed by otpInteraction.collectIsPressedAsState()
                            val otpHovered by otpInteraction.collectIsHoveredAsState()
                            val otpScale by animateFloatAsState(
                                targetValue = when {
                                    otpPressed -> 0.97f
                                    otpHovered -> 1.02f
                                    else -> 1f
                                },
                                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
                                label = "send_otp_scale"
                            )

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.Transparent,
                                shadowElevation = if (otpHovered) 14.dp else 8.dp,
                                border = BorderStroke(1.dp, Color(0xFFDFF9C8)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp)
                                    .scale(otpScale)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xFFB3F3A2),
                                                Color(0xFF7CD98D),
                                                Color(0xFFCCF69E)
                                            )
                                        )
                                    )
                                    .clickable(
                                        enabled = !isSendingOtp,
                                        interactionSource = otpInteraction,
                                        indication = null,
                                        onClick = { dispatchOtpAndProceed() }
                                    )
                                    .testTag("send_otp_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSendingOtp) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(
                                                color = Color(0xFF06322C),
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "Sending OTP...",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFF06322C)
                                            )
                                        }
                                    } else {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = if (isRegisterMode) "Register & Send OTP" else "Send OTP",
                                                fontSize = if (isRegisterMode) 17.5.sp else 20.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFF06322C),
                                                lineHeight = 22.sp
                                            )
                                            Text(
                                                text = if (isRegisterMode) "రిజిస్టర్ చేసి OTP పంపండి" else "OTP పంపండి",
                                                fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF0A473E),
                                                lineHeight = 14.sp
                                            )
                                        }
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .align(Alignment.CenterEnd)
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF086357))
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = "Send OTP",
                                                tint = PureWhite,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Divider "or / లేదా"
                        AnimatedVisibility(
                            visible = startEntrance,
                            enter = fadeIn(tween(420, delayMillis = 260))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(1.dp)
                                        .background(PureWhite.copy(alpha = 0.22f))
                                )
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Text(
                                        text = "or",
                                        fontSize = 12.sp,
                                        color = PureWhite.copy(alpha = 0.85f),
                                        lineHeight = 13.sp
                                    )
                                    Text(
                                        text = "లేదా",
                                        fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                        fontSize = 11.sp,
                                        color = Color(0xFFCDE5DF),
                                        lineHeight = 13.sp
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(1.dp)
                                        .background(PureWhite.copy(alpha = 0.22f))
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Parent Login & Child Login Glass Transparent Options with Gold Tick
                        AnimatedVisibility(
                            visible = startEntrance,
                            enter = fadeIn(tween(420, delayMillis = 310)) + slideInVertically(
                                initialOffsetY = { it / 4 },
                                animationSpec = tween(420, delayMillis = 310)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val isParentSelected = selectedRole == LoginAccountRole.PARENT
                                val isChildSelected = selectedRole == LoginAccountRole.CHILD

                                RoleGlassLoginTile(
                                    selected = isParentSelected,
                                    titleEn = "Parent Login",
                                    titleTe = "పేరెంట్ లాగిన్",
                                    pillText = "For Parents",
                                    iconContent = {
                                        ParentAndChildIcon(
                                            tint = Color(0xFF0A4D41),
                                            modifier = Modifier.size(32.dp)
                                        )
                                    },
                                    onClick = { handleRoleLoginClick(LoginAccountRole.PARENT) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("parent_login_button")
                                )

                                RoleGlassLoginTile(
                                    selected = isChildSelected,
                                    titleEn = "Child Login",
                                    titleTe = "చైల్డ్ లాగిన్",
                                    pillText = "For Children",
                                    iconContent = {
                                        TwoKidsIcon(
                                            tint = Color(0xFF0A4D41),
                                            modifier = Modifier.size(32.dp)
                                        )
                                    },
                                    onClick = { handleRoleLoginClick(LoginAccountRole.CHILD) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("child_login_button")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Switch Link: New User Register / Existing User Login
                        AnimatedVisibility(
                            visible = startEntrance,
                            enter = fadeIn(tween(420, delayMillis = 340))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        1.dp,
                                        if (isRegisterMode) PureWhite.copy(alpha = 0.20f) else Color(0xFF8EF0A4).copy(alpha = 0.42f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .background(PureWhite.copy(alpha = 0.06f))
                                    .clickable {
                                        isRegisterMode = !isRegisterMode
                                        errorMessage = null
                                        roleHintMessage = null
                                    }
                                    .testTag("toggle_register_mode_link"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (isRegisterMode) "Already have an account?" else "New to WalkSuraksha?",
                                            fontSize = 12.5.sp,
                                            color = PureWhite.copy(alpha = 0.88f)
                                        )
                                        Text(
                                            text = if (isRegisterMode) "Login" else "Register Now",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF8EF0A4)
                                        )
                                    }
                                    Text(
                                        text = if (isRegisterMode) "ఇప్పటికే ఖాతా ఉందా? లాగిన్ చేయండి" else "కొత్త యూజర్? ఇప్పుడే రిజిస్టర్ అవ్వండి",
                                        fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                        fontSize = 10.5.sp,
                                        color = Color(0xFFCDE5DF)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Safe & Secure + Terms + Need Help / Contact Support directly on background
                        AnimatedVisibility(
                            visible = startEntrance,
                            enter = fadeIn(tween(450, delayMillis = 360))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = PureWhite.copy(alpha = 0.88f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "Your number is safe & secure",
                                            fontSize = 11.5.sp,
                                            color = PureWhite.copy(alpha = 0.90f),
                                            lineHeight = 13.sp
                                        )
                                        Text(
                                            text = "మీ నంబర్ సురక్షితంగా ఉంటుంది",
                                            fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                            fontSize = 10.5.sp,
                                            color = Color(0xFFC2DDD7),
                                            lineHeight = 13.sp
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { showTermsDialog = true }
                                        .testTag("terms_privacy_link"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "By continuing, you agree to our",
                                            fontSize = 11.sp,
                                            color = Color(0xFFC2DDD7),
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "Terms of Service",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = com.example.ui.theme.WalkGoldCoin,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "మీరు కొనసాగడం ద్వారా మా నిబంధనలు మరియు గోప్యతా విధానాన్ని అంగీకరిస్తున్నట్లు",
                                            fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                            fontSize = 9.5.sp,
                                            color = Color(0xFFA7CBC4),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                                // Need Help? | Contact Support
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clickable { showSupportDialog = true }
                                        .testTag("login_contact_support_button"),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, PureWhite.copy(alpha = 0.55f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.HeadsetMic,
                                            contentDescription = "Support",
                                            tint = PureWhite,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Need Help?",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PureWhite,
                                            lineHeight = 13.sp
                                        )
                                        Text(
                                            text = "సహాయం కావాలా?",
                                            fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                            fontSize = 9.5.sp,
                                            color = Color(0xFFC2DDD7),
                                            lineHeight = 12.sp
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 12.dp)
                                            .width(1.dp)
                                            .height(24.dp)
                                            .background(com.example.ui.theme.WalkGoldCoin.copy(alpha = 0.50f))
                                    )
                                    Column {
                                        Text(
                                            text = "Contact Support",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = com.example.ui.theme.WalkGoldCoin,
                                            lineHeight = 13.sp
                                        )
                                        Text(
                                            text = "మద్దతును సంప్రదించండి",
                                            fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                                            fontSize = 9.5.sp,
                                            color = Color(0xFFE7CE8A),
                                            lineHeight = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Step 2: 4-Digit OTP Verification — Direct No-Card on Deep Teal!
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        step = 1
                                        otpInput = ""
                                        errorMessage = null
                                    },
                                    modifier = Modifier.testTag("change_mobile_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Change mobile number",
                                        tint = PureWhite
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Verify OTP",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = PureWhite
                                    )
                                    Text(
                                        text = (if (isRegisterMode && fullNameInput.isNotBlank()) "${fullNameInput.trim()} • " else "") +
                                            "Sent to +91 $mobileInput" +
                                            if (selectedRole != LoginAccountRole.STANDARD) {
                                                " (${selectedRole.label})"
                                            } else {
                                                ""
                                            },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF8EF0A4)
                                    )
                                }
                            }

                            TextButton(
                                onClick = {
                                    step = 1
                                    otpInput = ""
                                    errorMessage = null
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit mobile number",
                                    tint = com.example.ui.theme.WalkGoldCoin,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Edit",
                                    color = com.example.ui.theme.WalkGoldCoin,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            color = PureWhite.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFF7BE89A).copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Sms,
                                        contentDescription = null,
                                        tint = Color(0xFF8EF0A4),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Your OTP Code: $generatedOtp",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = PureWhite
                                        )
                                        Text(
                                            text = "Test OTP 1234 also works",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFCDE5DF)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            otpInput = generatedOtp
                                            errorMessage = null
                                        }
                                        .testTag("autofill_otp_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        color = Color(0xFF8EF0A4),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = "Auto-fill",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color(0xFF06322C),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Enter 4-Digit OTP • 4 అంకెల OTP నమోదు చేయండి",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFCDE5DF)
                        )

                        BasicTextField(
                            value = otpInput,
                            onValueChange = { raw ->
                                otpInput = raw.filter { it.isDigit() }.take(4)
                                errorMessage = null
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.NumberPassword,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { verifyOtpAndLogin() }
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_otp_input"),
                            decorationBox = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(
                                        12.dp,
                                        Alignment.CenterHorizontally
                                    )
                                ) {
                                    for (index in 0 until 4) {
                                        val digitChar = otpInput.getOrNull(index)?.toString() ?: ""
                                        val isFilled = digitChar.isNotEmpty()
                                        val isActiveSlot = otpInput.length == index
                                        val boxScale by animateFloatAsState(
                                            targetValue = if (isFilled) 1.06f else 1f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            ),
                                            label = "otpDigitScale_$index"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(width = 58.dp, height = 62.dp)
                                                .scale(boxScale)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    when {
                                                        isFilled -> PureWhite
                                                        isActiveSlot -> PureWhite.copy(alpha = 0.22f)
                                                        else -> PureWhite.copy(alpha = 0.10f)
                                                    }
                                                )
                                                .border(
                                                    width = if (isActiveSlot || isFilled) 2.dp else 1.dp,
                                                    color = when {
                                                        isFilled -> Color(0xFF8EF0A4)
                                                        isActiveSlot -> com.example.ui.theme.WalkGoldCoin
                                                        else -> PureWhite.copy(alpha = 0.35f)
                                                    },
                                                    shape = RoundedCornerShape(16.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (isFilled) digitChar else "•",
                                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (isFilled) Color(0xFF06322C) else PureWhite.copy(alpha = 0.65f)
                                            )
                                        }
                                    }
                                }
                            }
                        )

                        AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
                            Surface(
                                color = Color(0xFFD32F2F).copy(alpha = 0.24f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = Color(0xFFFFD6D6),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { verifyOtpAndLogin() },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF8EF0A4),
                                contentColor = Color(0xFF06322C)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("verify_otp_button")
                        ) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color(0xFF06322C))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isRegisterMode) "Verify & Create Account" else "Verify & Login",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (resendSeconds > 0) {
                                Text(
                                    text = "Resend OTP in ${resendSeconds}s",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFCDE5DF)
                                )
                            } else {
                                TextButton(
                                    onClick = {
                                        generatedOtp = Random.nextInt(1000, 9999).toString()
                                        otpInput = ""
                                        errorMessage = null
                                        resendTrigger++
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = com.example.ui.theme.WalkGoldCoin,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Resend OTP",
                                        color = com.example.ui.theme.WalkGoldCoin,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthModePillTab(
    selected: Boolean,
    labelEn: String,
    labelTe: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) Color(0xFF8EF0A4) else Color.Transparent,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = labelEn,
                fontSize = 13.5.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (selected) Color(0xFF06322C) else PureWhite.copy(alpha = 0.85f),
                maxLines = 1
            )
            Text(
                text = labelTe,
                fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                fontSize = 10.sp,
                color = if (selected) Color(0xFF0A473E) else Color(0xFFCDE5DF),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RoleGlassLoginTile(
    selected: Boolean,
    titleEn: String,
    titleTe: String,
    pillText: String,
    iconContent: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "role_tile_scale"
    )

    Box(
        modifier = modifier
            .height(142.dp)
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (selected) {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF4CD3A2).copy(alpha = 0.34f),
                            Color(0xFF0E685B).copy(alpha = 0.56f)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            PureWhite.copy(alpha = 0.14f),
                            PureWhite.copy(alpha = 0.06f)
                        )
                    )
                }
            )
            .border(
                width = if (selected) 1.8.dp else 1.dp,
                color = if (selected) Color(0xFF91F5B7) else PureWhite.copy(alpha = 0.34f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(10.dp)
    ) {
        if (selected) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(com.example.ui.theme.WalkGoldCoin)
                    .border(1.5.dp, PureWhite.copy(alpha = 0.90f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = PureWhite,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) Color(0xFF9EE8CF).copy(alpha = 0.85f)
                        else Color(0xFFD6F3B8).copy(alpha = 0.88f)
                    )
            ) {
                iconContent()
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = titleEn,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite,
                    maxLines = 1
                )
                Text(
                    text = titleTe,
                    fontFamily = com.example.ui.theme.NotoSansTeluguFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFFCDE5DF),
                    maxLines = 1
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFDCEEE8)
            ) {
                Text(
                    text = pillText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0A473E),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun FallingCoinsAndLeavesBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "fallingCoinsLeaves")
    val fallProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fallProgress"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    val particles = remember {
        listOf(
            FallingParticleSpec(0.08f, 0.05f, 1.0f, 18f, 14f, isCoin = true, spinSpeed = 1f),
            FallingParticleSpec(0.18f, 0.42f, 1.0f, 16f, 18f, isCoin = false, spinSpeed = 1f),
            FallingParticleSpec(0.28f, 0.78f, 1.0f, 15f, 12f, isCoin = true, spinSpeed = 2f),
            FallingParticleSpec(0.41f, 0.22f, 1.0f, 14f, 16f, isCoin = false, spinSpeed = -1f),
            FallingParticleSpec(0.56f, 0.60f, 1.0f, 17f, 14f, isCoin = true, spinSpeed = 1f),
            FallingParticleSpec(0.68f, 0.14f, 1.0f, 16f, 18f, isCoin = false, spinSpeed = 1f),
            FallingParticleSpec(0.79f, 0.50f, 1.0f, 20f, 12f, isCoin = true, spinSpeed = -1f),
            FallingParticleSpec(0.90f, 0.86f, 1.0f, 15f, 16f, isCoin = false, spinSpeed = 1f),
            FallingParticleSpec(0.14f, 0.66f, 1.0f, 14f, 15f, isCoin = true, spinSpeed = 2f),
            FallingParticleSpec(0.84f, 0.28f, 1.0f, 14f, 15f, isCoin = true, spinSpeed = 1f),
            FallingParticleSpec(0.35f, 0.92f, 1.0f, 15f, 12f, isCoin = false, spinSpeed = -1f),
            FallingParticleSpec(0.62f, 0.36f, 1.0f, 13f, 14f, isCoin = false, spinSpeed = 1f)
        )
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Subtle golden-lime radiance behind the top logo area
        val topCenter = Offset(w * 0.5f, h * 0.22f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    RefGold.copy(alpha = 0.20f),
                    LimeAccent.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = topCenter,
                radius = w * 0.58f * glowPulse
            ),
            radius = w * 0.58f * glowPulse,
            center = topCenter
        )

        particles.forEach { p ->
            val t = (fallProgress * p.speedFactor + p.phaseOffset) % 1f
            val y = -40f + t * (h + 80f)
            val sway = sin(t * 2f * PI.toFloat() + p.phaseOffset * 6f) * p.swayPx * density
            val x = (w * p.xFraction + sway).coerceIn(12f, w - 12f)
            val r = p.sizeDp * density * 0.5f
            val angle = t * 360f * p.spinSpeed
            val alpha = when {
                t < 0.1f -> t / 0.1f
                t > 0.88f -> (1f - t) / 0.12f
                else -> 1f
            }.coerceIn(0f, 1f) * 0.78f

            if (p.isCoin) {
                rotate(degrees = angle * 0.35f, pivot = Offset(x, y)) {
                    // Gold coin outer disc
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                EmblemGoldHighlight.copy(alpha = alpha),
                                RefGold.copy(alpha = alpha),
                                EmblemGoldDeep.copy(alpha = alpha)
                            ),
                            start = Offset(x - r, y - r),
                            end = Offset(x + r, y + r)
                        ),
                        radius = r,
                        center = Offset(x, y)
                    )
                    // Inner rim
                    drawCircle(
                        color = EmblemGoldHighlight.copy(alpha = alpha * 0.85f),
                        radius = r * 0.72f,
                        center = Offset(x, y),
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                    // Shine dot
                    drawCircle(
                        color = PureWhite.copy(alpha = alpha * 0.6f),
                        radius = r * 0.18f,
                        center = Offset(x - r * 0.28f, y - r * 0.28f)
                    )
                }
            } else {
                rotate(degrees = angle * 0.45f, pivot = Offset(x, y)) {
                    val leafPath = Path().apply {
                        moveTo(x, y - r * 1.15f)
                        quadraticTo(x + r * 1.1f, y - r * 0.1f, x, y + r * 1.15f)
                        quadraticTo(x - r * 1.1f, y - r * 0.1f, x, y - r * 1.15f)
                        close()
                    }
                    drawPath(
                        path = leafPath,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                LimeBright.copy(alpha = alpha * 0.9f),
                                EmeraldProgress.copy(alpha = alpha * 0.85f)
                            ),
                            start = Offset(x, y - r),
                            end = Offset(x, y + r)
                        )
                    )
                    drawLine(
                        color = PureWhite.copy(alpha = alpha * 0.45f),
                        start = Offset(x, y - r * 0.8f),
                        end = Offset(x, y + r * 0.85f),
                        strokeWidth = 1.1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
private fun WalkSurakshaGoldEmblem(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.app_logo),
        contentDescription = "WalkSuraksha Logo",
        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
        modifier = modifier
    )
}

private fun DrawScope.drawLaurelLeaf(
    center: Offset,
    orbitRadius: Float,
    angleDeg: Float,
    leafLength: Float,
    leafWidth: Float,
    tiltOffsetDeg: Float
) {
    val rad = angleDeg * (PI / 180.0)
    val lx = center.x + (cos(rad) * orbitRadius).toFloat()
    val ly = center.y + (sin(rad) * orbitRadius).toFloat()
    rotate(degrees = angleDeg + tiltOffsetDeg, pivot = Offset(lx, ly)) {
        val path = Path().apply {
            moveTo(lx, ly - leafLength * 0.5f)
            quadraticTo(lx + leafWidth, ly, lx, ly + leafLength * 0.5f)
            quadraticTo(lx - leafWidth, ly, lx, ly - leafLength * 0.5f)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(EmblemGoldHighlight, RefGold, EmblemGoldDeep),
                start = Offset(lx - leafWidth, ly - leafLength * 0.5f),
                end = Offset(lx + leafWidth, ly + leafLength * 0.5f)
            )
        )
    }
}

private fun DrawScope.drawFootprintInShield(
    center: Offset,
    scale: Float,
    color: Color
) {
    // Sole (forefoot + arch + heel)
    val solePath = Path().apply {
        moveTo(center.x - scale * 0.14f, center.y - scale * 0.36f)
        cubicTo(
            center.x + scale * 0.42f, center.y - scale * 0.40f,
            center.x + scale * 0.44f, center.y + scale * 0.04f,
            center.x + scale * 0.20f, center.y + scale * 0.20f
        )
        cubicTo(
            center.x + scale * 0.12f, center.y + scale * 0.34f,
            center.x + scale * 0.24f, center.y + scale * 0.54f,
            center.x + scale * 0.16f, center.y + scale * 0.72f
        )
        cubicTo(
            center.x + scale * 0.06f, center.y + scale * 0.88f,
            center.x - scale * 0.28f, center.y + scale * 0.84f,
            center.x - scale * 0.30f, center.y + scale * 0.60f
        )
        cubicTo(
            center.x - scale * 0.32f, center.y + scale * 0.36f,
            center.x - scale * 0.22f, center.y + scale * 0.14f,
            center.x - scale * 0.36f, center.y - scale * 0.08f
        )
        cubicTo(
            center.x - scale * 0.44f, center.y - scale * 0.26f,
            center.x - scale * 0.30f, center.y - scale * 0.34f,
            center.x - scale * 0.14f, center.y - scale * 0.36f
        )
        close()
    }
    drawPath(path = solePath, color = color)

    // 5 toes above sole (big toe on left, tapering right)
    val toes = listOf(
        Triple(-0.28f, -0.58f, 0.15f),
        Triple(-0.08f, -0.63f, 0.115f),
        Triple(0.11f, -0.60f, 0.10f),
        Triple(0.28f, -0.52f, 0.09f),
        Triple(0.41f, -0.40f, 0.078f)
    )
    toes.forEach { (dx, dy, rFactor) ->
        drawOval(
            color = color,
            topLeft = Offset(
                center.x + scale * (dx - rFactor * 0.85f),
                center.y + scale * (dy - rFactor * 1.15f)
            ),
            size = Size(scale * rFactor * 1.7f, scale * rFactor * 2.3f)
        )
    }
}

@Composable
private fun WalkSurakshaOutlinedBrandText(modifier: Modifier = Modifier) {
    val baseStyle = TextStyle(
        fontSize = 35.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.5.sp
    )
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Outer thick gold outline
        Text(
            text = "WalkSuraksha",
            style = baseStyle.copy(
                color = EmblemGoldStroke,
                drawStyle = Stroke(
                    width = 11f,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                ),
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.42f),
                    offset = Offset(0f, 4f),
                    blurRadius = 8f
                )
            ),
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        // Inner dark green bold fill
        Text(
            text = "WalkSuraksha",
            style = baseStyle.copy(
                color = ForestGreenDeep
            ),
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun IndiaFlagBadge(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(3.dp))
    ) {
        val w = size.width
        val h = size.height
        val stripeH = h / 3f

        drawRect(
            color = IndiaFlagSaffron,
            topLeft = Offset.Zero,
            size = Size(w, stripeH)
        )
        drawRect(
            color = PureWhite,
            topLeft = Offset(0f, stripeH),
            size = Size(w, stripeH)
        )
        drawRect(
            color = IndiaFlagGreen,
            topLeft = Offset(0f, stripeH * 2f),
            size = Size(w, stripeH)
        )
        drawCircle(
            color = IndiaFlagChakra,
            radius = stripeH * 0.36f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = IndiaFlagChakra,
            radius = stripeH * 0.12f,
            center = Offset(w * 0.5f, h * 0.5f)
        )
    }
}

@Composable
private fun ParentAndChildIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Tall Parent silhouette on left
        drawCircle(
            color = tint,
            radius = w * 0.14f,
            center = Offset(w * 0.34f, h * 0.23f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.19f, h * 0.40f),
            size = Size(w * 0.30f, h * 0.48f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )

        // Smaller Child silhouette on right
        drawCircle(
            color = tint,
            radius = w * 0.11f,
            center = Offset(w * 0.72f, h * 0.42f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.60f, h * 0.56f),
            size = Size(w * 0.24f, h * 0.32f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
    }
}

@Composable
private fun TwoKidsIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Kid 1 (left)
        drawCircle(
            color = tint,
            radius = w * 0.12f,
            center = Offset(w * 0.31f, h * 0.34f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.18f, h * 0.50f),
            size = Size(w * 0.26f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )

        // Kid 2 (right)
        drawCircle(
            color = tint,
            radius = w * 0.12f,
            center = Offset(w * 0.69f, h * 0.34f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.56f, h * 0.50f),
            size = Size(w * 0.26f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
    }
}
