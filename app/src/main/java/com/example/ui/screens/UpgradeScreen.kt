package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.components.WalkingManWithLeavesLogo
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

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

    val selectedPlan = if (paymentUiState.selectedPlan.isFreeTrial) {
        UpgradePlanOption.QUARTERLY
    } else {
        paymentUiState.selectedPlan
    }
    var selectedBank by remember { mutableStateOf(NetBankingBank.HDFC) }

    LaunchedEffect(paymentUiState.selectedPlan) {
        if (paymentUiState.selectedPlan.isFreeTrial) {
            onSelectPlan(UpgradePlanOption.QUARTERLY)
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

    fun startUpgradeCheckout() {
        val method = paymentUiState.selectedMethod
        val mode = paymentUiState.selectedMode
        val bankCode = if (method == PaymentMethodOption.NET_BANKING) selectedBank.razorpayCode else ""

        if (RazorpayPaymentHelper.isKeyConfigured(mode) && activity != null) {
            onBeginProcessing(method)
            RazorpayPaymentHelper.launchRazorpayCheckout(
                activity = activity,
                mode = mode,
                method = method,
                plan = selectedPlan,
                upiId = "",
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
                    amountInr = selectedPlan.priceInr,
                    planNote = "${selectedPlan.title} (${selectedPlan.durationLabel})"
                )
            )
            return
        }

        if (mode == RazorpayKeyMode.TEST) {
            onOpenTestSandbox(method)
        } else {
            onPaymentFailed("Live Razorpay key not configured in Secrets.")
            scope.launch {
                snackbarHostState.showSnackbar("Live Key not configured in AI Studio Secrets.")
            }
        }
    }

    paymentUiState.testSandboxPrompt?.let { sandboxMethod ->
        UpgradeTestSandboxDialog(
            plan = selectedPlan,
            method = sandboxMethod,
            onSuccess = {
                onDismissTestSandbox()
                onPaymentSuccess("rzp_test_${System.currentTimeMillis()}", sandboxMethod.title)
            },
            onFail = {
                onDismissTestSandbox()
                onPaymentFailed("Payment Failed - Try Again")
            },
            onDismiss = onDismissTestSandbox
        )
    }

    if (paymentUiState.showSuccessCelebration) {
        UpgradeSuccessCelebrationDialog(
            planTitle = paymentUiState.lastPlanTitle.ifBlank { selectedPlan.title },
            paymentId = paymentUiState.lastPaymentId,
            methodLabel = paymentUiState.lastMethodLabel,
            isSignedIn = isSignedIn,
            onDismiss = onDismissCelebration
        )
    }

    Scaffold(
        containerColor = ForestGreenDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ForestGreenDeep, ForestGreenMid, ForestGreenPrimary, ForestGreenDeep)
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Top Bar: Back left, WalkSuraksha logo center, Gold PREMIUM outline right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = CircleShape,
                            color = PureWhite.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .testTag("upgrade_back_button")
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

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenDrawer)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WalkingManWithLeavesLogo(modifier = Modifier.size(30.dp))
                            Text(
                                text = "WalkSuraksha",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                ),
                                color = PureWhite
                            )
                        }

                        Surface(
                            onClick = {
                                if (!isSignedIn) {
                                    FirebaseManager.onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onAuthSuccess = {
                                            onAuthUpdated()
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Signed in! Premium status will sync to Firebase.")
                                            }
                                        },
                                        onAuthError = { msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                    )
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (isPremiumZeroAds) "WalkSuraksha PREMIUM is Active!"
                                            else "Select Quarterly Best Value or Monthly/Yearly plan below."
                                        )
                                    }
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isPremiumZeroAds) PremiumGoldMain.copy(alpha = 0.22f) else Color.Transparent,
                            border = BorderStroke(1.2.dp, PremiumGoldLight),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(36.dp)
                                .testTag("upgrade_top_premium_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = PremiumGoldLight,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isPremiumZeroAds) "ACTIVE" else "PREMIUM",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = PremiumGoldLight
                                )
                            }
                        }
                    }

                    // Hero Banner with Gold Crown on Gold Coins + 3 Bottom Pills
                    UpgradeHeroBannerCard()

                    // White Vertical List Benefits Card (NO side-by-side Free vs Premium comparison)
                    UpgradeBenefitsVerticalCard()

                    // Error banner if payment failed or needs retry
                    AnimatedVisibility(visible = !paymentUiState.errorMessage.isNullOrBlank()) {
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
                                    text = paymentUiState.errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color(0xFFB71C1C),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Choose Your Plan: Monthly ₹99 | Quarterly ₹249 BEST VALUE | Yearly ₹799 Save 33%
                    UpgradeChoosePlanSection(
                        selectedPlan = selectedPlan,
                        onSelectPlan = onSelectPlan
                    )

                    // White Payment Method Card: UPI, Card, Paytm Wallet, More + Total Payable Bar
                    UpgradePaymentMethodCard(
                        selectedPlan = selectedPlan,
                        selectedMethod = paymentUiState.selectedMethod,
                        selectedMode = paymentUiState.selectedMode,
                        selectedBank = selectedBank,
                        onSelectMethod = onSelectPaymentMethod,
                        onSelectMode = onSelectPaymentMode,
                        onSelectBank = { selectedBank = it }
                    )

                    // Big Lime Green Gradient CTA Button: "Upgrade Now ->" with Crown
                    val ctaShape = RoundedCornerShape(50)
                    Surface(
                        shape = ctaShape,
                        shadowElevation = 6.dp,
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(ctaShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(LimeAccent, LimeBright, Color(0xFF7FD14C))
                                )
                            )
                            .clickable(enabled = !paymentUiState.isProcessing) {
                                startUpgradeCheckout()
                            }
                            .testTag("upgrade_now_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (paymentUiState.isProcessing) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = ForestGreenDeep,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Processing...",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = ForestGreenDeep
                                    )
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = "Upgrade Now",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 17.sp
                                        ),
                                        color = ForestGreenDeep
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(ForestGreenDeep),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Proceed to upgrade",
                                        tint = PureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 7-Day Money-Back Guarantee divider line
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(
                            color = PureWhite.copy(alpha = 0.22f),
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = LimeAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "7-Day Money-Back Guarantee",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = PureWhite
                            )
                        }
                        HorizontalDivider(
                            color = PureWhite.copy(alpha = 0.22f),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // White Verified User Testimonial Card (Priya Sharma)
                    UpgradeTestimonialCard()

                    // Bottom Brand Tagline
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WalkingManWithLeavesLogo(modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Every Step. More Rewards.",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
