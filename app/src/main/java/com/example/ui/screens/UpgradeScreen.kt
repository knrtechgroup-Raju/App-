package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AppDestination
import com.example.data.FirebaseManager
import com.example.data.LocalizedStrings
import com.example.data.NetBankingBank
import com.example.data.PaymentMethodOption
import com.example.data.PaymentUiState
import com.example.data.RazorpayKeyMode
import com.example.data.RazorpayPaymentHelper
import com.example.data.UpgradePlanOption
import com.example.ui.components.HomeBottomNavigationBar
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.SurakshaOrangeSoft
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UpgradeScreen(
    isPremiumZeroAds: Boolean,
    activePlanId: String = "",
    freeTrialUsed: Boolean = false,
    trialExpiresAtMs: Long = 0L,
    isSignedIn: Boolean,
    userName: String,
    userMobile: String,
    paymentUiState: PaymentUiState,
    strings: LocalizedStrings,
    onSelectPlan: (UpgradePlanOption) -> Unit = {},
    onActivateFreeTrial: () -> Unit = {},
    onSelectPaymentMode: (RazorpayKeyMode) -> Unit,
    onSelectPaymentMethod: (PaymentMethodOption) -> Unit,
    onBeginProcessing: (PaymentMethodOption) -> Unit,
    onOpenTestSandbox: (PaymentMethodOption) -> Unit,
    onDismissTestSandbox: () -> Unit,
    onPaymentSuccess: (paymentId: String, methodLabel: String?) -> Unit,
    onPaymentFailed: (String?) -> Unit,
    onDismissCelebration: () -> Unit,
    onAuthUpdated: () -> Unit,
    onExplorePlans: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit = {},
    onSosClick: () -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val selectedPlan = paymentUiState.selectedPlan
    var upiIdInput by remember { mutableStateOf("") }
    var selectedUpiApp by remember { mutableStateOf("Google Pay") }
    var cardNumberInput by remember { mutableStateOf("") }
    var cardExpiryInput by remember { mutableStateOf("") }
    var cardCvvInput by remember { mutableStateOf("") }
    var selectedBank by remember { mutableStateOf(NetBankingBank.HDFC) }
    var localValidationError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            cardNumberInput = ""
            cardExpiryInput = ""
            cardCvvInput = ""
        }
    }

    LaunchedEffect(paymentUiState.selectedMethod) {
        localValidationError = null
        if (paymentUiState.selectedMethod != PaymentMethodOption.CARD) {
            cardNumberInput = ""
            cardExpiryInput = ""
            cardCvvInput = ""
        }
    }

    val upiIntentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK &&
            RazorpayPaymentHelper.isUpiActivityResultSuccess(result.data)
        ) {
            onPaymentSuccess("upi_${System.currentTimeMillis()}", paymentUiState.selectedMethod.title)
        } else {
            onPaymentFailed("Payment Failed - Try Again")
        }
    }

    fun startRazorpayOrFallback(method: PaymentMethodOption, upiId: String = "", bankCode: String = "") {
        localValidationError = null
        val payablePlan = if (selectedPlan.isFreeTrial) UpgradePlanOption.MONTHLY else selectedPlan
        val mode = paymentUiState.selectedMode
        if (RazorpayPaymentHelper.isKeyConfigured(mode) && activity != null) {
            onBeginProcessing(method)
            RazorpayPaymentHelper.launchRazorpayCheckout(
                activity = activity,
                mode = mode,
                method = method,
                plan = payablePlan,
                upiId = upiId,
                bankCode = bankCode,
                userName = userName,
                userMobile = userMobile,
                userEmail = null
            ).onFailure { err ->
                onPaymentFailed(err.localizedMessage ?: "Payment Failed - Try Again")
            }
            return
        }

        if ((method == PaymentMethodOption.UPI || method == PaymentMethodOption.QR_CODE) &&
            RazorpayPaymentHelper.canLaunchUpiApp(context)
        ) {
            onBeginProcessing(method)
            upiIntentLauncher.launch(
                RazorpayPaymentHelper.buildUpiAppIntent(
                    payeeVpa = RazorpayPaymentHelper.MERCHANT_VPA,
                    amountInr = payablePlan.priceInr,
                    planNote = "${payablePlan.title} (${payablePlan.durationLabel})"
                )
            )
            return
        }

        if (mode == RazorpayKeyMode.TEST) {
            onOpenTestSandbox(method)
        } else {
            onPaymentFailed("Payment Failed - Try Again")
            scope.launch {
                snackbarHostState.showSnackbar("Live Key not configured in AI Studio Secrets.")
            }
        }
    }

    paymentUiState.testSandboxPrompt?.let { sandboxMethod ->
        TestSandboxPaymentDialog(
            plan = if (selectedPlan.isFreeTrial) UpgradePlanOption.MONTHLY else selectedPlan,
            method = sandboxMethod,
            onSuccess = {
                onPaymentSuccess("pay_test_${System.currentTimeMillis()}", sandboxMethod.title)
            },
            onFail = { onPaymentFailed("Payment Failed - Try Again") },
            onDismiss = onDismissTestSandbox
        )
    }

    if (paymentUiState.showSuccessCelebration) {
        PremiumSuccessCelebrationDialog(
            planTitle = paymentUiState.lastPlanTitle.ifBlank { selectedPlan.title },
            paymentId = paymentUiState.lastPaymentId,
            methodLabel = paymentUiState.lastMethodLabel,
            isSignedIn = isSignedIn,
            onDismiss = onDismissCelebration
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState, modifier = Modifier.navigationBarsPadding())
        },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "WalkSuraksha Pro Plans",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                        Text(
                            text = strings.upgradeZeroAdsTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                    }
                },
                navigationIcon = {
                    Row {
                        IconButton(onClick = onOpenDrawer) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Open menu", tint = PureWhite)
                        }
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = PureWhite
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurakshaGreen)
            )
        },
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.Upgrade,
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onReportsClick = { onNavigate(AppDestination.Challenges) },
                onFriendsClick = { onNavigate(AppDestination.FamilyGroup) },
                onStoreClick = { onNavigate(AppDestination.Reward) },
                onProClick = { onNavigate(AppDestination.Upgrade) },
                onWalkClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onSosClick = onSosClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Card + 4 Benefits
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isPremiumZeroAds) SurakshaGreenSoft else PureWhite
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        if (isPremiumZeroAds) SurakshaGreen else SurakshaOrange
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isPremiumZeroAds) SurakshaGreen else SurakshaOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = PureWhite)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                val activePlanLabel = when {
                                    isPremiumZeroAds && activePlanId == UpgradePlanOption.FREE_TRIAL.id -> {
                                        val daysLeft = ((trialExpiresAtMs - System.currentTimeMillis()) / (24L * 60L * 60L * 1000L) + 1L).coerceIn(1L, 3L)
                                        "3-Day Free Trial Active ($daysLeft days left)"
                                    }
                                    isPremiumZeroAds && activePlanId == UpgradePlanOption.YEARLY.id -> "Yearly Pro Offer Active ✓"
                                    isPremiumZeroAds -> "Monthly Pro Active ✓"
                                    else -> "Upgrade to WalkSuraksha Pro"
                                }
                                Text(
                                    text = activePlanLabel,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isPremiumZeroAds) {
                                        "Active ✓ • 0 Ads + Double Coins Started"
                                    } else {
                                        "3 Days Free Trial • Monthly ₹199 • Yearly ₹999 Offer!"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isPremiumZeroAds) SurakshaGreenDark else SurakshaOrange
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BenefitBadgeChip(Icons.Rounded.MonetizationOn, "Double Coins", SurakshaOrange)
                            BenefitBadgeChip(Icons.Rounded.Block, "0 Ads", SurakshaGreenDark)
                            BenefitBadgeChip(Icons.Rounded.SupportAgent, "Priority Support", SurakshaOrange)
                            BenefitBadgeChip(Icons.Rounded.HealthAndSafety, "Extra Health Tips", SurakshaGreenDark)
                        }

                        Surface(
                            color = if (isSignedIn) SurakshaGreenSoft else SurakshaOrangeSoft,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isSignedIn) SurakshaGreenBorder else SurakshaOrangeBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Rounded.CloudDone,
                                        contentDescription = null,
                                        tint = if (isSignedIn) SurakshaGreenDark else SurakshaOrange,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = when {
                                            isSignedIn && isPremiumZeroAds -> "Firebase: Premium = True ✓"
                                            isSignedIn -> "Signed in • Payment auto-saves Premium = True"
                                            else -> "Optional: Sign in to sync Premium to Firebase"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (!isSignedIn) {
                                    TextButton(
                                        onClick = {
                                            FirebaseManager.onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = onAuthUpdated,
                                                onAuthError = { msg ->
                                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                                },
                                                scope = scope
                                            )
                                        },
                                        modifier = Modifier.testTag("upgrade_google_signin_button")
                                    ) {
                                        Text("Sign In", color = SurakshaOrange)
                                    }
                                }
                            }
                        }
                    }
                }

                // Pro Benefits Highlights Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SurakshaGreenBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "WalkSuraksha Pro Benefits (అన్ని ప్రయోజనాలు):",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SurakshaGreenDark
                        )
                        val benefits = listOf(
                            "0 Ads / No Advertisements (యాడ్-ఫ్రీ అనుభవం)",
                            "2x Walk Coins on every walk & run (డబుల్ కాయిన్స్)",
                            "Unlimited AI Voice Assistant in Telugu & English",
                            "Advanced Family Fall Guard & 3-Contact SOS Alert",
                            "Auto-Sync with All Brand Smartwatches (boAt, Noise, Apple, Samsung...)",
                            "TATA AIA Insurance Gift Voucher Rewards & Priority Support"
                        )
                        benefits.forEach { b ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SurakshaGreen, modifier = Modifier.size(16.dp))
                                Text(text = b, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                // Upgrade Plans Section: 3 Days Free Trial, Monthly ₹199, Yearly Offer ₹999
                Text(
                    text = "Choose Your Upgrade Plan",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UpgradePlanOption.entries.forEach { plan ->
                        val isSelected = selectedPlan == plan
                        val isCurrentActive = isPremiumZeroAds && activePlanId == plan.id
                        UpgradePlanCard(
                            plan = plan,
                            isSelected = isSelected,
                            isCurrentActive = isCurrentActive,
                            freeTrialUsed = freeTrialUsed,
                            onClick = { onSelectPlan(plan) }
                        )
                    }
                }

                // Error Banner
                val activeError = localValidationError ?: paymentUiState.errorMessage
                AnimatedVisibility(visible = !activeError.isNullOrBlank()) {
                    Surface(
                        color = Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFD32F2F)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = Color(0xFFD32F2F))
                            Text(
                                text = activeError.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFB71C1C),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (selectedPlan.isFreeTrial) {
                    // 3 Days Free Trial Activation Card
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.5.dp, SurakshaGreenBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "3 Days Free Trial • ₹0 Today",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = SurakshaGreenDark
                            )
                            Text(
                                text = if (freeTrialUsed) {
                                    "Mee 3-Day Free Trial already used/active. Continue enjoying Pro with Monthly ₹199 or Yearly Offer ₹999!"
                                } else {
                                    "No payment needed today! Enjoy 0 Ads, 2x Walk Coins, and Extra Health Tips FREE for 3 days."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (freeTrialUsed) {
                                Button(
                                    onClick = { onSelectPlan(UpgradePlanOption.YEARLY) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("switch_yearly_offer_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SurakshaOrange,
                                        contentColor = PureWhite
                                    )
                                ) {
                                    Text("Switch to Yearly Offer (₹999/yr)", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = onActivateFreeTrial,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("start_free_trial_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SurakshaGreen,
                                        contentColor = PureWhite
                                    )
                                ) {
                                    Text("Start 3 Days Free Trial (₹0)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    // Razorpay Gateway Free — Test Key + Live Key Mode
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, SurakshaGreenBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = SurakshaGreenDark, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Razorpay Checkout • ${selectedPlan.title} (₹${selectedPlan.priceInr})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SurakshaGreenDark
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                RazorpayKeyMode.entries.forEach { mode ->
                                    val selected = paymentUiState.selectedMode == mode
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectPaymentMode(mode) },
                                        label = { Text(mode.label) },
                                        modifier = Modifier.testTag("mode_chip_${mode.name.lowercase()}"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SurakshaGreen,
                                            selectedLabelColor = PureWhite
                                        )
                                    )
                                }
                            }
                            Text(
                                text = RazorpayPaymentHelper.keyStatusLabel(paymentUiState.selectedMode),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // 4 Payment Methods Selector
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.2.dp, SurakshaGreenBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Pay ₹${selectedPlan.priceInr} (${selectedPlan.durationLabel})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                PaymentMethodOption.entries.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { option ->
                                            val isSelected = paymentUiState.selectedMethod == option
                                            val icon = when (option) {
                                                PaymentMethodOption.UPI -> Icons.Rounded.AccountBalanceWallet
                                                PaymentMethodOption.QR_CODE -> Icons.Rounded.QrCode2
                                                PaymentMethodOption.CARD -> Icons.Rounded.CreditCard
                                                PaymentMethodOption.NET_BANKING -> Icons.Rounded.AccountBalance
                                            }
                                            Surface(
                                                onClick = { onSelectPaymentMethod(option) },
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (isSelected) SurakshaGreenSoft else Color(0xFFF7F9F8),
                                                border = BorderStroke(
                                                    width = if (isSelected) 1.5.dp else 1.dp,
                                                    color = if (isSelected) SurakshaGreen else Color(0xFFE0E5E2)
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(64.dp)
                                                    .testTag("payment_method_${option.name.lowercase()}")
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(horizontal = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        icon,
                                                        contentDescription = option.title,
                                                        tint = if (isSelected) SurakshaGreenDark else SurakshaOrange,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                    Column {
                                                        Text(
                                                            text = option.title,
                                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Text(
                                                            text = if (option == PaymentMethodOption.QR_CODE) {
                                                                "Scan ₹${selectedPlan.priceInr} QR"
                                                            } else {
                                                                option.subtitle
                                                            },
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Method-specific Interactive Panel
                            when (paymentUiState.selectedMethod) {
                                PaymentMethodOption.UPI -> {
                                    UpiPaymentPanel(
                                        amountInr = selectedPlan.priceInr,
                                        selectedUpiApp = selectedUpiApp,
                                        onSelectUpiApp = { selectedUpiApp = it },
                                        upiIdInput = upiIdInput,
                                        onUpiIdChange = {
                                            upiIdInput = it
                                            localValidationError = null
                                        },
                                        isProcessing = paymentUiState.isProcessing,
                                        onPayClick = {
                                            if (upiIdInput.isNotBlank() && !RazorpayPaymentHelper.isValidUpiId(upiIdInput)) {
                                                localValidationError = "Valid UPI ID enter cheyandi (ex: name@okicici)"
                                            } else {
                                                startRazorpayOrFallback(
                                                    method = PaymentMethodOption.UPI,
                                                    upiId = upiIdInput.trim()
                                                )
                                            }
                                        }
                                    )
                                }

                                PaymentMethodOption.QR_CODE -> {
                                    QrCodePaymentPanel(
                                        plan = selectedPlan,
                                        isProcessing = paymentUiState.isProcessing,
                                        onOpenUpiApp = {
                                            startRazorpayOrFallback(PaymentMethodOption.QR_CODE)
                                        },
                                        onPaymentDone = {
                                            val mode = paymentUiState.selectedMode
                                            if (RazorpayPaymentHelper.isKeyConfigured(mode)) {
                                                startRazorpayOrFallback(PaymentMethodOption.QR_CODE)
                                            } else if (mode == RazorpayKeyMode.TEST) {
                                                onOpenTestSandbox(PaymentMethodOption.QR_CODE)
                                            } else {
                                                onPaymentFailed("Payment Failed - Try Again")
                                            }
                                        }
                                    )
                                }

                                PaymentMethodOption.CARD -> {
                                    CardPaymentPanel(
                                        amountInr = selectedPlan.priceInr,
                                        cardNumber = cardNumberInput,
                                        onCardNumberChange = { raw ->
                                            cardNumberInput = raw.filter { it.isDigit() }.take(19)
                                            localValidationError = null
                                        },
                                        expiry = cardExpiryInput,
                                        onExpiryChange = { raw ->
                                            val digits = raw.filter { it.isDigit() }.take(4)
                                            cardExpiryInput = if (digits.length > 2) {
                                                "${digits.take(2)}/${digits.drop(2)}"
                                            } else {
                                                digits
                                            }
                                            localValidationError = null
                                        },
                                        cvv = cardCvvInput,
                                        onCvvChange = { raw ->
                                            cardCvvInput = raw.filter { it.isDigit() }.take(4)
                                            localValidationError = null
                                        },
                                        isProcessing = paymentUiState.isProcessing,
                                        onPayClick = {
                                            when {
                                                !RazorpayPaymentHelper.isValidCardNumber(cardNumberInput) ->
                                                    localValidationError = "Valid Debit / Credit Card Number enter cheyandi."
                                                !RazorpayPaymentHelper.isValidExpiryMmYy(cardExpiryInput) ->
                                                    localValidationError = "Valid Expiry MM/YY enter cheyandi."
                                                !RazorpayPaymentHelper.isValidCvv(cardCvvInput) ->
                                                    localValidationError = "Valid 3 or 4 digit CVV enter cheyandi."
                                                else -> {
                                                    cardNumberInput = ""
                                                    cardExpiryInput = ""
                                                    cardCvvInput = ""
                                                    startRazorpayOrFallback(PaymentMethodOption.CARD)
                                                }
                                            }
                                        }
                                    )
                                }

                                PaymentMethodOption.NET_BANKING -> {
                                    NetBankingPaymentPanel(
                                        amountInr = selectedPlan.priceInr,
                                        selectedBank = selectedBank,
                                        onSelectBank = { selectedBank = it },
                                        isProcessing = paymentUiState.isProcessing,
                                        onPayClick = {
                                            startRazorpayOrFallback(
                                                method = PaymentMethodOption.NET_BANKING,
                                                bankCode = selectedBank.razorpayCode
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onExplorePlans,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("upgrade_explore_plans_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SurakshaGreen)
                ) {
                    Text("Explore 5 TATA AIA Plans", color = SurakshaGreenDark)
                }
            }
        }
    }
}

@Composable
private fun UpgradePlanCard(
    plan: UpgradePlanOption,
    isSelected: Boolean,
    isCurrentActive: Boolean,
    freeTrialUsed: Boolean,
    onClick: () -> Unit
) {
    val highlightColor = when (plan) {
        UpgradePlanOption.FREE_TRIAL -> SurakshaGreen
        UpgradePlanOption.MONTHLY -> Color(0xFF0284C7)
        UpgradePlanOption.YEARLY -> SurakshaOrange
    }
    val containerColor = when {
        isSelected && plan == UpgradePlanOption.YEARLY -> SurakshaOrangeSoft
        isSelected -> SurakshaGreenSoft
        else -> PureWhite
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) highlightColor else Color(0xFFE0E5E2)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("upgrade_plan_${plan.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = highlightColor,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (isCurrentActive) "ACTIVE ✓" else if (plan.isFreeTrial && freeTrialUsed) "TRIAL USED" else plan.badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = plan.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = plan.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                if (plan.originalPriceInr != null) {
                    Text(
                        text = "₹${plan.originalPriceInr}",
                        style = MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.LineThrough),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (plan.isFreeTrial) "FREE" else "₹${plan.priceInr}",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = highlightColor
                )
                Text(
                    text = when (plan) {
                        UpgradePlanOption.FREE_TRIAL -> "for 3 days"
                        UpgradePlanOption.MONTHLY -> "per month"
                        UpgradePlanOption.YEARLY -> "offer price"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BenefitBadgeChip(icon: ImageVector, label: String, tint: Color) {
    Surface(
        color = if (tint == SurakshaOrange) SurakshaOrangeSoft else SurakshaGreenSoft,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UpiPaymentPanel(
    amountInr: Int,
    selectedUpiApp: String,
    onSelectUpiApp: (String) -> Unit,
    upiIdInput: String,
    onUpiIdChange: (String) -> Unit,
    isProcessing: Boolean,
    onPayClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Google Pay", "PhonePe", "Paytm").forEach { appName ->
                FilterChip(
                    selected = selectedUpiApp == appName,
                    onClick = { onSelectUpiApp(appName) },
                    label = { Text(appName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SurakshaOrangeSoft,
                        selectedLabelColor = SurakshaOrange
                    )
                )
            }
        }

        OutlinedTextField(
            value = upiIdInput,
            onValueChange = onUpiIdChange,
            label = { Text("UPI ID (Optional if opening $selectedUpiApp)") },
            placeholder = { Text("name@okicici") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("upi_id_input")
        )

        PayAmountButton(
            label = "Pay ₹$amountInr via $selectedUpiApp",
            isProcessing = isProcessing,
            testTag = "upi_pay_button",
            onClick = onPayClick
        )
    }
}

@Composable
private fun QrCodePaymentPanel(
    plan: UpgradePlanOption,
    isProcessing: Boolean,
    onOpenUpiApp: () -> Unit,
    onPaymentDone: () -> Unit
) {
    val upiUri = remember(plan) {
        RazorpayPaymentHelper.buildQrUpiUri(
            amountInr = plan.priceInr,
            planNote = "${plan.title} ${plan.durationLabel}"
        )
    }
    val qrMatrix = remember(upiUri) { RazorpayPaymentHelper.generateQrMatrix(upiUri) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Scan ₹${plan.priceInr} QR Code with Any UPI App",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = SurakshaGreenDark
        )
        Surface(
            color = PureWhite,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, SurakshaGreenBorder),
            shadowElevation = 2.dp
        ) {
            Box(
                modifier = Modifier
                    .padding(14.dp)
                    .size(180.dp)
                    .testTag("razorpay_qr_canvas"),
                contentAlignment = Alignment.Center
            ) {
                if (qrMatrix != null) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val rows = qrMatrix.size
                        val cols = qrMatrix.firstOrNull()?.size ?: 0
                        if (rows > 0 && cols > 0) {
                            val cellW = size.width / cols
                            val cellH = size.height / rows
                            for (y in 0 until rows) {
                                for (x in 0 until cols) {
                                    if (qrMatrix[y][x]) {
                                        drawRect(
                                            color = Color.Black,
                                            topLeft = Offset(x * cellW, y * cellH),
                                            size = Size(cellW + 0.5f, cellH + 0.5f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Icon(Icons.Rounded.QrCode2, contentDescription = "QR Code", modifier = Modifier.size(120.dp))
                }
            }
        }
        Text(
            text = "UPI ID: ${RazorpayPaymentHelper.MERCHANT_VPA} • Amount: ₹${plan.priceInr}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onOpenUpiApp,
                enabled = !isProcessing,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("qr_open_upi_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SurakshaGreen)
            ) {
                Text("Open UPI App", color = SurakshaGreenDark)
            }
            Button(
                onClick = onPaymentDone,
                enabled = !isProcessing,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("qr_payment_done_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite)
            ) {
                Text("Payment Done")
            }
        }
    }
}

@Composable
private fun CardPaymentPanel(
    amountInr: Int,
    cardNumber: String,
    onCardNumberChange: (String) -> Unit,
    expiry: String,
    onExpiryChange: (String) -> Unit,
    cvv: String,
    onCvvChange: (String) -> Unit,
    isProcessing: Boolean,
    onPayClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = cardNumber,
            onValueChange = onCardNumberChange,
            label = { Text("Card Number (Debit / Credit)") },
            placeholder = { Text("16-digit card number") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_number_input")
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = expiry,
                onValueChange = onExpiryChange,
                label = { Text("Expiry (MM/YY)") },
                placeholder = { Text("08/28") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_expiry_input")
            )
            OutlinedTextField(
                value = cvv,
                onValueChange = onCvvChange,
                label = { Text("CVV") },
                placeholder = { Text("***") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_cvv_input")
            )
        }
        PayAmountButton(
            label = "Pay ₹$amountInr by Card",
            isProcessing = isProcessing,
            testTag = "card_pay_button",
            onClick = onPayClick
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NetBankingPaymentPanel(
    amountInr: Int,
    selectedBank: NetBankingBank,
    onSelectBank: (NetBankingBank) -> Unit,
    isProcessing: Boolean,
    onPayClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Select Bank:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NetBankingBank.entries.forEach { bank ->
                FilterChip(
                    selected = selectedBank == bank,
                    onClick = { onSelectBank(bank) },
                    label = { Text(bank.displayName) },
                    modifier = Modifier.testTag("bank_chip_${bank.name.lowercase()}"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SurakshaGreen,
                        selectedLabelColor = PureWhite
                    )
                )
            }
        }
        PayAmountButton(
            label = "Pay ₹$amountInr via ${selectedBank.displayName} NetBanking",
            isProcessing = isProcessing,
            testTag = "netbanking_pay_button",
            onClick = onPayClick
        )
    }
}

@Composable
private fun PayAmountButton(
    label: String,
    isProcessing: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !isProcessing,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SurakshaOrange,
            contentColor = PureWhite
        )
    ) {
        if (isProcessing) {
            CircularProgressIndicator(
                color = PureWhite,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Opening Razorpay...")
        } else {
            Text(label, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TestSandboxPaymentDialog(
    plan: UpgradePlanOption,
    method: PaymentMethodOption,
    onSuccess: () -> Unit,
    onFail: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = "Razorpay Test Sandbox",
                style = MaterialTheme.typography.titleLarge,
                color = SurakshaGreenDark
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Plan: ${plan.title} - ${plan.durationLabel}\nMethod: ${method.title} (${method.subtitle})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Test Key mode simulation: Success click cheste Firebase Premium = True, 0 Ads & Double Coins start avuthayi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onSuccess,
                colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite),
                modifier = Modifier.testTag("sandbox_success_button")
            ) {
                Text("Pay ₹${plan.priceInr} (Success)")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onFail,
                    border = BorderStroke(1.dp, Color(0xFFD32F2F)),
                    modifier = Modifier.testTag("sandbox_fail_button")
                ) {
                    Text("Simulate Fail", color = Color(0xFFD32F2F))
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
private fun PremiumSuccessCelebrationDialog(
    planTitle: String,
    paymentId: String,
    methodLabel: String,
    isSignedIn: Boolean,
    onDismiss: () -> Unit
) {
    val confettiTransition = rememberInfiniteTransition(label = "premiumConfetti")
    val fallProgress by confettiTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Restart),
        label = "confettiFall"
    )
    val confettiParticles = remember {
        val rnd = Random(2026)
        List(28) {
            Triple(
                rnd.nextFloat(),
                rnd.nextFloat(),
                listOf(SurakshaGreen, SurakshaOrange, Color(0xFFFFC107), Color(0xFF00C864))[it % 4]
            )
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn()) {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(2.dp, SurakshaGreen)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    ) {
                        confettiParticles.forEach { (xRatio, offset, color) ->
                            val y = ((fallProgress + offset) % 1f) * size.height
                            drawCircle(
                                color = color.copy(alpha = 0.72f),
                                radius = 7f,
                                center = Offset(xRatio * size.width, y)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(SurakshaGreenSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = SurakshaGreen,
                                modifier = Modifier.size(44.dp)
                            )
                        }

                        Text(
                            text = "Congrats! You are Premium Member! 🎉",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = SurakshaGreenDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("premium_success_headline")
                        )

                        Text(
                            text = "Plan: $planTitle\n0 Ads Activated • Double Coins Started ✓\nMethod: ${methodLabel.ifBlank { "Razorpay" }}\nRef ID: ${paymentId.ifBlank { "Verified" }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Surface(
                            color = SurakshaOrangeSoft,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SurakshaOrangeBorder)
                        ) {
                            Text(
                                text = if (isSignedIn) "Firebase Premium = True Saved ✓" else "Local Premium Active ✓",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = SurakshaOrange,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        Button(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("premium_celebration_done_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SurakshaGreen,
                                contentColor = PureWhite
                            )
                        ) {
                            Text("Awesome! Start Earning 2x Coins")
                        }
                    }
                }
            }
        }
    }
}
