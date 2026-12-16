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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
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
    onLoginSuccess: (String, String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val walkPalette = WalkTheme.colors
    val mobileFocusRequester = remember { FocusRequester() }

    var startEntrance by remember { mutableStateOf(false) }
    var step by remember { mutableIntStateOf(1) } // 1 = Mobile Input, 2 = OTP Verify
    val userNameSeed = remember(initialName) {
        if (initialName.isNotBlank() && initialName != "Sai") initialName else ""
    }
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

    fun dispatchOtpAndProceed(roleOverride: LoginAccountRole? = null) {
        if (roleOverride != null) {
            selectedRole = roleOverride
        }
        if (!mobileInput.matches(Regex("^[6-9][0-9]{9}$"))) {
            errorMessage = "Please enter a valid 10-digit mobile number starting with 6-9."
            return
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
            val finalName = userNameSeed.trim().ifBlank { defaultLabel }
            onLoginSuccess(finalName, mobileInput.trim())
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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ForestGreenDeep,
                        ForestGreenMid,
                        ForestGreenPrimary
                    )
                )
            )
    ) {
        val logoSize: Dp = when {
            maxHeight < 660.dp -> 148.dp
            maxHeight < 760.dp -> 168.dp
            else -> 186.dp
        }

        // Animated background: falling gold coins & floating green leaves
        FallingCoinsAndLeavesBackground(modifier = Modifier.fillMaxSize())

        // Strict Top-to-Bottom Order:
        // 1. TOP - Big Gold Logo (biggest element)
        // 2. MIDDLE - "WalkSuraksha" in BIG Bold Dark Green with Gold outline
        // 3. BOTTOM - White Rounded Login Card
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP + MIDDLE HERO SECTION
            AnimatedVisibility(
                visible = startEntrance,
                enter = fadeIn(tween(450)) + scaleIn(
                    initialScale = 0.84f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 1. TOP: Big Gold Logo (largest hero element)
                    WalkSurakshaGoldEmblem(
                        modifier = Modifier
                            .size(logoSize)
                            .testTag("walksuraksha_gold_logo")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2. SECOND ELEMENT: "WalkSuraksha" in BIG Bold Dark Green letters with Gold outline
                    WalkSurakshaOutlinedBrandText(
                        modifier = Modifier.testTag("walksuraksha_brand_title")
                    )
                }
            }

            // 3. BOTTOM: White Rounded Login Card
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
                    color = PureWhite,
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 18.dp,
                    border = BorderStroke(1.2.dp, EmblemGoldStroke.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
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
                                    .padding(horizontal = 24.dp, vertical = 38.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape)
                                        .background(ForestGreenSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "OTP Verified",
                                        tint = EmeraldProgress,
                                        modifier = Modifier.size(54.dp)
                                    )
                                }
                                Text(
                                    text = "OTP Verified!",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = ForestGreenDeep
                                )
                                Text(
                                    text = "Welcome to WalkSuraksha • Opening Home...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else if (currentStep == 1) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Heading: "Mobile Number Login" in Dark Green bold
                                Text(
                                    text = "Mobile Number Login",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 22.sp
                                    ),
                                    color = ForestGreenDeep,
                                    textAlign = TextAlign.Center
                                )

                                // Sub-text: "Enter your mobile number to continue securely"
                                Text(
                                    text = roleHintMessage ?: "Enter your mobile number to continue securely",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (roleHintMessage != null) ForestGreenPrimary else InkSecondary,
                                    textAlign = TextAlign.Center
                                )

                                // Input Box: Left India Flag + "+91" in dark pill, Right placeholder
                                Surface(
                                    color = PureWhite,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(
                                        width = 1.5.dp,
                                        color = if (!errorMessage.isNullOrBlank()) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            ForestGreenBorder
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(58.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Dark pill with India Flag + "+91"
                                        Surface(
                                            color = ForestGreenDeep,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.height(42.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                IndiaFlagBadge(
                                                    modifier = Modifier.size(width = 24.dp, height = 16.dp)
                                                )
                                                Text(
                                                    text = "+91",
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 15.sp
                                                    ),
                                                    color = PureWhite
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            if (mobileInput.isEmpty()) {
                                                Text(
                                                    text = "Enter 10-digit mobile number",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = InkMuted,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            BasicTextField(
                                                value = mobileInput,
                                                onValueChange = { raw ->
                                                    mobileInput = raw.filter { it.isDigit() }.take(10)
                                                    errorMessage = null
                                                },
                                                singleLine = true,
                                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = ForestGreenDeep
                                                ),
                                                cursorBrush = SolidColor(ForestGreenPrimary),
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

                                AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = errorMessage.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                // Big Lime Green #A8E063 Button "Send OTP"
                                Button(
                                    onClick = { dispatchOtpAndProceed() },
                                    enabled = !isSendingOtp,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LimeBright,
                                        contentColor = LimeDeepInk,
                                        disabledContainerColor = LimeBright.copy(alpha = 0.65f),
                                        disabledContentColor = LimeDeepInk
                                    ),
                                    elevation = ButtonDefaults.buttonElevation(
                                        defaultElevation = 4.dp,
                                        pressedElevation = 1.dp
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("send_otp_button")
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
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        )
                                    } else {
                                        Text(
                                            text = "Send OTP",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 17.sp
                                            )
                                        )
                                    }
                                }

                                // 2 Small Buttons: Parent Login (Parent + Child icon), Child Login (2 Kids icon)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val isParentSelected = selectedRole == LoginAccountRole.PARENT
                                    val isChildSelected = selectedRole == LoginAccountRole.CHILD

                                    OutlinedButton(
                                        onClick = { handleRoleLoginClick(LoginAccountRole.PARENT) },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(
                                            width = if (isParentSelected) 1.8.dp else 1.2.dp,
                                            color = if (isParentSelected) ForestGreenPrimary else ForestGreenBorder
                                        ),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (isParentSelected) LimeSoft else ForestGreenSoft.copy(alpha = 0.55f),
                                            contentColor = ForestGreenDeep
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("parent_login_button")
                                    ) {
                                        ParentAndChildIcon(
                                            tint = ForestGreenDeep,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Parent Login",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { handleRoleLoginClick(LoginAccountRole.CHILD) },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(
                                            width = if (isChildSelected) 1.8.dp else 1.2.dp,
                                            color = if (isChildSelected) ForestGreenPrimary else ForestGreenBorder
                                        ),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (isChildSelected) LimeSoft else ForestGreenSoft.copy(alpha = 0.55f),
                                            contentColor = ForestGreenDeep
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("child_login_button")
                                    ) {
                                        TwoKidsIcon(
                                            tint = ForestGreenDeep,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Child Login",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // Bottom: "By continuing, you agree to our Terms & Privacy Policy" in grey
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { showTermsDialog = true }
                                        .testTag("terms_privacy_link"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "By continuing, you agree to our Terms & Privacy Policy",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 12.sp
                                        ),
                                        color = InkMuted,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            // Step 2: 4-Digit OTP Verification
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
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
                                                tint = ForestGreenDeep
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = "Verify OTP",
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    fontWeight = FontWeight.ExtraBold
                                                ),
                                                color = ForestGreenDeep
                                            )
                                            Text(
                                                text = "Sent to +91 $mobileInput" +
                                                    if (selectedRole != LoginAccountRole.STANDARD) {
                                                        " (${selectedRole.label})"
                                                    } else {
                                                        ""
                                                    },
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
                                            contentDescription = "Edit mobile number",
                                            tint = ForestGreenPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Edit",
                                            color = ForestGreenPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Surface(
                                    color = ForestGreenSoft,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, ForestGreenBorder),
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
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = ForestGreenDeep
                                                )
                                                Text(
                                                    text = "Test OTP 1234 also works",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = InkSecondary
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
                                                color = LimeBright,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = "Auto-fill",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = LimeDeepInk,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = "Enter 4-Digit OTP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkSecondary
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
                                                        .size(width = 56.dp, height = 60.dp)
                                                        .scale(boxScale)
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(
                                                            when {
                                                                isFilled -> ForestGreenSoft
                                                                isActiveSlot -> LimeSoft
                                                                else -> walkPalette.cardMuted
                                                            }
                                                        )
                                                        .border(
                                                            width = if (isActiveSlot || isFilled) 2.dp else 1.dp,
                                                            color = when {
                                                                isFilled -> ForestGreenPrimary
                                                                isActiveSlot -> LimeBright
                                                                else -> ForestGreenBorder
                                                            },
                                                            shape = RoundedCornerShape(16.dp)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = if (isFilled) digitChar else "•",
                                                        style = MaterialTheme.typography.headlineMedium,
                                                        color = if (isFilled) ForestGreenDeep else InkSecondary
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
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                Button(
                                    onClick = { verifyOtpAndLogin() },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LimeBright,
                                        contentColor = LimeDeepInk
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("verify_otp_button")
                                ) {
                                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = LimeDeepInk)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Verify & Login",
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
                                            color = InkSecondary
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
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val baseRadius = size.minDimension * 0.48f

        // 1. Gold Laurel Wreath Border around the emblem
        val laurelRadius = baseRadius * 0.92f
        val leafCountPerSide = 9
        for (i in 0 until leafCountPerSide) {
            val fraction = i.toFloat() / (leafCountPerSide - 1)
            // Left arc: bottom (112 deg) -> top-left (235 deg)
            val leftDeg = 114f + fraction * 118f
            drawLaurelLeaf(
                center = Offset(cx, cy),
                orbitRadius = laurelRadius,
                angleDeg = leftDeg,
                leafLength = baseRadius * 0.19f,
                leafWidth = baseRadius * 0.095f,
                tiltOffsetDeg = -28f
            )
            // Right arc: bottom (66 deg) -> top-right (-55 deg)
            val rightDeg = 66f - fraction * 118f
            drawLaurelLeaf(
                center = Offset(cx, cy),
                orbitRadius = laurelRadius,
                angleDeg = rightDeg,
                leafLength = baseRadius * 0.19f,
                leafWidth = baseRadius * 0.095f,
                tiltOffsetDeg = 28f
            )
        }
        // Bottom jewel accent tying the laurel wreath
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(EmblemGoldHighlight, RefGold, EmblemGoldDeep),
                center = Offset(cx, cy + laurelRadius * 0.96f),
                radius = baseRadius * 0.08f
            ),
            radius = baseRadius * 0.075f,
            center = Offset(cx, cy + laurelRadius * 0.96f)
        )

        // 2. Gold Circle outer ring + inner dark forest disc
        val circleRadius = baseRadius * 0.77f
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(EmblemGoldHighlight, EmblemGoldRich, EmblemGoldDeep),
                start = Offset(cx - circleRadius, cy - circleRadius),
                end = Offset(cx + circleRadius, cy + circleRadius)
            ),
            radius = circleRadius,
            center = Offset(cx, cy)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ForestGreenPrimary, ForestGreenDeep),
                center = Offset(cx, cy),
                radius = circleRadius * 0.87f
            ),
            radius = circleRadius * 0.87f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = EmblemGoldHighlight.copy(alpha = 0.75f),
            radius = circleRadius * 0.84f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.6.dp.toPx())
        )

        // 3. Gold Shield inside the circle
        val shieldW = circleRadius * 0.96f
        val shieldH = circleRadius * 1.12f
        val shieldTop = cy - shieldH * 0.48f
        val shieldBottom = cy + shieldH * 0.52f
        val shieldPath = Path().apply {
            moveTo(cx, shieldTop)
            lineTo(cx + shieldW * 0.50f, shieldTop + shieldH * 0.16f)
            cubicTo(
                cx + shieldW * 0.50f, shieldTop + shieldH * 0.58f,
                cx + shieldW * 0.28f, shieldBottom - shieldH * 0.14f,
                cx, shieldBottom
            )
            cubicTo(
                cx - shieldW * 0.28f, shieldBottom - shieldH * 0.14f,
                cx - shieldW * 0.50f, shieldTop + shieldH * 0.58f,
                cx - shieldW * 0.50f, shieldTop + shieldH * 0.16f
            )
            close()
        }
        drawPath(
            path = shieldPath,
            brush = Brush.verticalGradient(
                colors = listOf(EmblemGoldHighlight, RefGold, EmblemGoldDeep),
                startY = shieldTop,
                endY = shieldBottom
            )
        )
        drawPath(
            path = shieldPath,
            color = EmblemGoldHighlight,
            style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round)
        )

        // 4. Footprint Icon in the middle of the Gold Shield
        drawFootprintInShield(
            center = Offset(cx, cy + shieldH * 0.03f),
            scale = circleRadius * 0.42f,
            color = ForestGreenDeep
        )

        // 5. Green Leaf on top right of the Gold Circle
        val leafAnchor = Offset(cx + circleRadius * 0.72f, cy - circleRadius * 0.70f)
        rotate(degrees = 34f, pivot = leafAnchor) {
            val lw = baseRadius * 0.26f
            val lh = baseRadius * 0.42f
            val greenLeaf = Path().apply {
                moveTo(leafAnchor.x, leafAnchor.y - lh * 0.55f)
                cubicTo(
                    leafAnchor.x + lw * 0.95f, leafAnchor.y - lh * 0.15f,
                    leafAnchor.x + lw * 0.78f, leafAnchor.y + lh * 0.42f,
                    leafAnchor.x, leafAnchor.y + lh * 0.55f
                )
                cubicTo(
                    leafAnchor.x - lw * 0.78f, leafAnchor.y + lh * 0.42f,
                    leafAnchor.x - lw * 0.95f, leafAnchor.y - lh * 0.15f,
                    leafAnchor.x, leafAnchor.y - lh * 0.55f
                )
                close()
            }
            // Gold rim around the green leaf for crisp separation
            drawPath(
                path = greenLeaf,
                color = EmblemGoldHighlight,
                style = Stroke(width = 3.2.dp.toPx(), join = StrokeJoin.Round)
            )
            drawPath(
                path = greenLeaf,
                brush = Brush.linearGradient(
                    colors = listOf(LimeAccent, EmeraldProgress, ForestGreenPrimary),
                    start = Offset(leafAnchor.x, leafAnchor.y - lh * 0.5f),
                    end = Offset(leafAnchor.x, leafAnchor.y + lh * 0.5f)
                )
            )
            drawLine(
                color = PureWhite.copy(alpha = 0.85f),
                start = Offset(leafAnchor.x, leafAnchor.y - lh * 0.34f),
                end = Offset(leafAnchor.x, leafAnchor.y + lh * 0.52f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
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
