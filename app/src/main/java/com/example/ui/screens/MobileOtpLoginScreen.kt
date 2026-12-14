package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.theme.WalkTheme
import com.example.ui.theme.bilingualText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun MobileOtpLoginScreen(
    initialName: String = "",
    initialMobile: String = "",
    onLoginSuccess: (String, String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val walkPalette = WalkTheme.colors

    var startEntrance by remember { mutableStateOf(false) }
    var step by remember { mutableIntStateOf(1) } // 1 = Mobile Input, 2 = OTP Verify
    var nameInput by remember {
        mutableStateOf(
            if (initialName.isNotBlank() && initialName != "Sai") initialName else ""
        )
    }
    var mobileInput by remember { mutableStateOf(initialMobile.filter { it.isDigit() }.take(10)) }
    var otpInput by remember { mutableStateOf("") }
    var generatedOtp by remember { mutableStateOf("1234") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSendingOtp by remember { mutableStateOf(false) }
    var isVerifyingSuccess by remember { mutableStateOf(false) }
    var resendSeconds by remember { mutableIntStateOf(30) }
    var resendTrigger by remember { mutableIntStateOf(0) }

    BackHandler(enabled = step == 2 && !isVerifyingSuccess) {
        step = 1
        otpInput = ""
        errorMessage = null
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

    val infiniteTransition = rememberInfiniteTransition(label = "loginBgMotion")
    val orbPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbPhase"
    )
    val haloScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloScale"
    )
    val haloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.48f,
        targetValue = 0.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloAlpha"
    )

    fun dispatchOtpAndProceed() {
        if (!mobileInput.matches(Regex("^[6-9][0-9]{9}$"))) {
            errorMessage = "Valid 10-digit Mobile Number enter cheyandi (6/7/8/9 tho start avvali)."
            return
        }
        errorMessage = null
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

    fun verifyOtpAndLogin() {
        val cleanOtp = otpInput.trim()
        if (cleanOtp.length < 4 || (cleanOtp != generatedOtp && cleanOtp != "1234")) {
            errorMessage = "Wrong OTP! Correct OTP ($generatedOtp or 1234) enter cheyandi."
            return
        }
        errorMessage = null
        isVerifyingSuccess = true
        scope.launch {
            delay(650L)
            val finalName = nameInput.trim().ifBlank { "User ${mobileInput.takeLast(4)}" }
            onLoginSuccess(finalName, mobileInput.trim())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ForestGreenMid,
                        ForestGreenPrimary,
                        ForestGreenDeep,
                        Color(0xFF041D11)
                    )
                )
            )
    ) {
        // Ambient Forest + Lime sunrise aura & curved running-park hills backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val orb1Center = Offset(
                x = w * 0.5f + cos(orbPhase) * 24f,
                y = h * 0.18f + sin(orbPhase) * 18f
            )
            val orb2Center = Offset(
                x = w * 0.85f + sin(orbPhase) * 28f,
                y = h * 0.82f + cos(orbPhase) * 24f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LimeAccent.copy(alpha = 0.28f), Color.Transparent),
                    center = orb1Center,
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = orb1Center
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LimeBright.copy(alpha = 0.18f), Color.Transparent),
                    center = orb2Center,
                    radius = w * 0.48f
                ),
                radius = w * 0.48f,
                center = orb2Center
            )

            // Stylized gentle green hills at bottom edge
            val hillPath = Path().apply {
                moveTo(0f, h * 0.86f)
                quadraticTo(w * 0.28f, h * 0.78f, w * 0.58f, h * 0.84f)
                quadraticTo(w * 0.82f, h * 0.89f, w, h * 0.82f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = hillPath,
                color = LimeBright.copy(alpha = 0.10f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animated Brand Crest + Tagline
            AnimatedVisibility(
                visible = startEntrance,
                enter = fadeIn(tween(450)) + scaleIn(
                    initialScale = 0.78f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier.size(104.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(98.dp)
                                .scale(haloScale)
                                .alpha(haloAlpha)
                                .clip(CircleShape)
                                .background(LimeAccent)
                        )
                        Surface(
                            shape = CircleShape,
                            color = PureWhite,
                            shadowElevation = 12.dp,
                            border = BorderStroke(3.dp, LimeAccent),
                            modifier = Modifier.size(80.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Image(
                                    painter = painterResource(R.drawable.app_logo),
                                    contentDescription = "Walk & Suraksha Logo",
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Walk & Suraksha",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        color = PureWhite.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "RevInsure • Every Step. More Rewards.",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = LimeAccent,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = bilingualText("నడకతో ఆరోగ్యం • ఫ్యామిలీ సురక్షా గార్డ్"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Adaptive Auth Card
            AnimatedVisibility(
                visible = startEntrance,
                enter = fadeIn(tween(500, delayMillis = 120)) + slideInVertically(
                    initialOffsetY = { it / 3 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            ) {
                Surface(
                    color = walkPalette.cardSurface,
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 18.dp,
                    border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                ) {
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
                        label = "otpStepTransition"
                    ) { (currentStep, verifiedDone, _) ->
                        if (verifiedDone) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(CircleShape)
                                        .background(walkPalette.emeraldSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "OTP Verified",
                                        tint = walkPalette.emerald,
                                        modifier = Modifier.size(56.dp)
                                    )
                                }
                                Text(
                                    text = "OTP Verified!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = walkPalette.inkPrimary
                                )
                                Text(
                                    text = "Welcome to Walk & Suraksha • Opening Home...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = walkPalette.inkSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else if (currentStep == 1) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = walkPalette.limeSoft,
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.PhoneAndroid,
                                                contentDescription = null,
                                                tint = ForestGreenPrimary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "Get Started with Mobile",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = walkPalette.inkPrimary
                                        )
                                        Text(
                                            text = "Walk • Earn • Stay Healthy • Stay Protected",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = walkPalette.inkSecondary
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it.take(40) },
                                    label = { Text("Your Name (Ex: Ramesh / Sai)") },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Person, contentDescription = null, tint = ForestGreenPrimary)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words,
                                        imeAction = ImeAction.Next
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ForestGreenPrimary,
                                        focusedLabelColor = ForestGreenPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_name_input")
                                )

                                OutlinedTextField(
                                    value = mobileInput,
                                    onValueChange = {
                                        mobileInput = it.filter { ch -> ch.isDigit() }.take(10)
                                        errorMessage = null
                                    },
                                    label = { Text("10-Digit Mobile Number") },
                                    prefix = {
                                        Text(
                                            text = "+91 ",
                                            fontWeight = FontWeight.Bold,
                                            color = ForestGreenPrimary
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = ForestGreenPrimary)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Phone,
                                        imeAction = ImeAction.Done
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ForestGreenPrimary,
                                        focusedLabelColor = ForestGreenPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_mobile_input")
                                )

                                AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = errorMessage.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                Button(
                                    onClick = { dispatchOtpAndProceed() },
                                    enabled = !isSendingOtp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("send_otp_button"),
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LimeAccent,
                                        contentColor = LimeDeepInk
                                    )
                                ) {
                                    if (isSendingOtp) {
                                        CircularProgressIndicator(
                                            color = LimeDeepInk,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Sending OTP...",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    } else {
                                        Text(
                                            text = "Get Started • Send OTP",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = ForestGreenPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Healthy India • Secure India",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = walkPalette.inkSecondary
                                    )
                                }
                            }
                        } else {
                            // Step 2: 4-Digit Animated OTP Verification
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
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
                                                tint = walkPalette.inkPrimary
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = "Verify OTP",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = walkPalette.inkPrimary
                                            )
                                            Text(
                                                text = "Sent to +91 $mobileInput",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = ForestGreenPrimary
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
                                            contentDescription = null,
                                            tint = ForestGreenPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Edit", color = ForestGreenPrimary, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Surface(
                                    color = walkPalette.emeraldSoft,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, walkPalette.cardBorder),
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
                                                tint = ForestGreenPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "Your OTP Code: $generatedOtp",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = walkPalette.inkPrimary
                                                )
                                                Text(
                                                    text = "Test OTP 1234 kuda pani chestundi",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = walkPalette.inkSecondary
                                                )
                                            }
                                        }

                                        Surface(
                                            color = LimeAccent,
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable {
                                                    otpInput = generatedOtp
                                                    errorMessage = null
                                                }
                                                .testTag("autofill_otp_button")
                                        ) {
                                            Text(
                                                text = "Auto-fill",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = LimeDeepInk,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "Enter 4-Digit OTP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = walkPalette.inkSecondary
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
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_otp_input"),
                                    decorationBox = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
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
                                                                isFilled -> walkPalette.emeraldSoft
                                                                isActiveSlot -> walkPalette.limeSoft
                                                                else -> walkPalette.cardMuted
                                                            }
                                                        )
                                                        .border(
                                                            width = if (isActiveSlot || isFilled) 2.dp else 1.dp,
                                                            color = when {
                                                                isFilled -> ForestGreenPrimary
                                                                isActiveSlot -> LimeBright
                                                                else -> walkPalette.cardBorder
                                                            },
                                                            shape = RoundedCornerShape(16.dp)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = if (isFilled) digitChar else "•",
                                                        style = MaterialTheme.typography.headlineMedium,
                                                        color = if (isFilled) walkPalette.inkPrimary else walkPalette.inkSecondary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                )

                                AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = errorMessage.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                Button(
                                    onClick = { verifyOtpAndLogin() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("verify_otp_button"),
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ForestGreenPrimary,
                                        contentColor = PureWhite
                                    )
                                ) {
                                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = LimeAccent)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Verify & Login",
                                        style = MaterialTheme.typography.labelLarge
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
                                            color = walkPalette.inkSecondary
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
                                                tint = ForestGreenPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Resend OTP",
                                                color = ForestGreenPrimary,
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
    }
}
