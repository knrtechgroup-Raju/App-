package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AppDestination
import com.example.data.FirebaseManager
import com.example.data.LeadSubmissionUiState
import com.example.data.TataAiaPlan
import com.example.data.WalkSurakshaCatalog
import com.example.data.WalkSurakshaUiState
import com.example.ui.components.AccentLeftBorderCard
import com.example.ui.components.HomeBottomNavigationBar
import com.example.ui.theme.AccentInsuranceDarkBlue
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefGreen
import com.example.ui.theme.RefOrange
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.SurakshaOrangeSoft
import com.example.ui.theme.WalkTheme
import com.example.ui.theme.bilingualText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsurancePlansScreen(
    uiState: WalkSurakshaUiState,
    onSubmitQuoteLead: (TataAiaPlan, String, String, String, String) -> Unit,
    onResetLeadState: () -> Unit,
    onAuthUpdated: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val plans = WalkSurakshaCatalog.tataAiaPlans
    val categories = listOf("All", "Term Insurance", "Savings & Income", "Wealth & ULIP", "Child Insurance", "Retirement & Pension", "Health Insurance", "Group Insurance")
    var selectedCategory by remember { mutableStateOf("All") }
    val filteredPlans = if (selectedCategory == "All") plans else plans.filter { it.planCategory == selectedCategory }
    var selectedPlanForQuote by remember { mutableStateOf<TataAiaPlan?>(null) }

    selectedPlanForQuote?.let { plan ->
        GetQuoteLeadDialog(
            plan = plan,
            isSignedIn = uiState.isSignedIn,
            signedInName = uiState.signedInUserName ?: uiState.userName.takeIf { it.isNotBlank() },
            defaultMobile = uiState.userMobile,
            leadSubmissionUiState = uiState.leadSubmissionUiState,
            onAuthSuccess = onAuthUpdated,
            onSubmit = { name, age, phone, city -> onSubmitQuoteLead(plan, name, age, phone, city) },
            onDismiss = {
                selectedPlanForQuote = null
                onResetLeadState()
            }
        )
    }

    val walkPalette = WalkTheme.colors
    val accentForest = if (walkPalette.isDark) walkPalette.limeAccent else ForestGreenPrimary

    Scaffold(
        containerColor = walkPalette.canvasBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(walkPalette.heroTop, walkPalette.heroMid)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = PureWhite.copy(alpha = 0.16f),
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("plans_back_button")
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

                    Text(
                        text = "Insurance Plans",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    onClick = onOpenDrawer,
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.16f),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("plans_menu_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Open menu",
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.InsurancePlans,
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onRewardsClick = { onNavigate(AppDestination.Reward) },
                onInsuranceClick = { onNavigate(AppDestination.InsurancePlans) },
                onProfileClick = { onNavigate(AppDestination.Account) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(walkPalette.canvasBg)
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            // Flagship Family Protection Hero Card matching Reference Phone #6
            item {
                val flagshipPlan = plans.firstOrNull()
                val heroCardBg = if (walkPalette.isDark) walkPalette.cardSurface else PureWhite
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = heroCardBg,
                    border = BorderStroke(1.dp, walkPalette.cardBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top Happy Indian Family Photo + "Protect Your Family / Live Worry Free"
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(262.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_indian_family_insurance_1797363932816),
                                contentDescription = "Happy Indian family",
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.TopCenter,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Soft top sky wash for crisp dark headline contrast
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(126.dp)
                                    .align(Alignment.TopCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0xFFEAF6FF).copy(alpha = 0.92f),
                                                Color(0xFFEAF6FF).copy(alpha = 0.55f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )

                            // Bottom soft blend into card surface
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, heroCardBg)
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                                    .padding(horizontal = 20.dp, vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "Protect Your Family",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = Color(0xFF0A2A1D),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Live Worry Free",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = Color(0xFF1F4D3A),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Centered TATA AIA LIFE INSURANCE Logo Lockup
                            TataAiaLogoLockup(isDark = walkPalette.isDark)

                            // 3 Checklist Highlights with Green Tick Marks
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 260.dp)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                listOf(
                                    "Family Protection",
                                    "Child Education",
                                    "Retirement Planning"
                                ).forEach { highlight ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(RefGreen.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = RefGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = highlight,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = walkPalette.inkPrimary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            if (flagshipPlan != null) {
                                // Big Dark Green CTA Button: "Get Quote ->"
                                Button(
                                    onClick = {
                                        onResetLeadState()
                                        selectedPlanForQuote = flagshipPlan
                                    },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = PureWhite
                                    ),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(ForestGreenDeep, ForestGreenPrimary)
                                            )
                                        )
                                        .testTag("hero_get_quote_button")
                                ) {
                                    Text(
                                        text = "Get Quote",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                AccentLeftBorderCard(
                    accentColor = ForestGreenPrimary,
                    cornerRadius = 18.dp,
                    modifier = Modifier.widthIn(max = 600.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 18.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = accentForest
                        )
                        Column {
                            Text(
                                text = "Gift Voucher Reward Only (NO Premium Discount)",
                                style = MaterialTheme.typography.titleMedium,
                                color = accentForest
                            )
                            Text(
                                text = bilingualText("Mee ${uiState.coins} Coins = Rs ${uiState.coins} FREE Gift Voucher labhistundi! Premium rate fixed untundi."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = walkPalette.inkSecondary
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestGreenPrimary,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
            }

            items(filteredPlans, key = { it.id }) { plan ->
                TataAiaPlanCard(
                    plan = plan,
                    onGetQuoteClick = {
                        onResetLeadState()
                        selectedPlanForQuote = plan
                    },
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                )
            }

            if (uiState.mySubmittedLeads.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Saved Quote Requests (Firebase Leads)",
                            style = MaterialTheme.typography.titleLarge,
                            color = accentForest
                        )
                        uiState.mySubmittedLeads.forEach { lead ->
                            AccentLeftBorderCard(
                                accentColor = ForestGreenPrimary,
                                cornerRadius = 14.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = lead.planName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = walkPalette.inkPrimary
                                        )
                                        Text(
                                            text = "${lead.name} • ${lead.mobileNumber}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = walkPalette.inkSecondary
                                        )
                                    }
                                    Surface(
                                        color = ForestGreenPrimary,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = lead.status.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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

@Composable
private fun TataAiaLogoLockup(isDark: Boolean) {
    val primaryBlue = if (isDark) Color(0xFF93C5FD) else Color(0xFF15459B)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "TATA AIA",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                letterSpacing = 1.2.sp
            ),
            color = primaryBlue
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF0EA5E9), Color(0xFFE11D48))
                        )
                    )
            )
            Text(
                text = "LIFE INSURANCE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp
                ),
                color = if (isDark) Color(0xFFBAE6FD) else Color(0xFF0284C7)
            )
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFF59E0B), Color(0xFF16A34A))
                        )
                    )
            )
        }
    }
}

@Composable
private fun getCategoryColor(category: String): Color {
    val isDark = WalkTheme.colors.isDark
    return if (isDark) {
        when (category) {
            "Term Insurance" -> Color(0xFF93C5FD)
            "Savings & Income" -> LimeAccent
            "Wealth & ULIP" -> Color(0xFFD8B4FE)
            "Child Insurance" -> Color(0xFFFDBA74)
            "Retirement & Pension" -> Color(0xFFA7F3D0)
            "Health Insurance" -> Color(0xFF5EEAD4)
            "Group Insurance" -> Color(0xFFF9A8D4)
            else -> LimeAccent
        }
    } else {
        when (category) {
            "Term Insurance" -> Color(0xFF0F2C59)
            "Savings & Income" -> ForestGreenPrimary
            "Wealth & ULIP" -> Color(0xFF4A148C)
            "Child Insurance" -> Color(0xFFE65100)
            "Retirement & Pension" -> Color(0xFF263238)
            "Health Insurance" -> Color(0xFF00695C)
            "Group Insurance" -> Color(0xFF880E4F)
            else -> AccentInsuranceDarkBlue
        }
    }
}

@Composable
private fun TataAiaPlanCard(
    plan: TataAiaPlan,
    onGetQuoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val walkPalette = WalkTheme.colors
    val planColor = getCategoryColor(plan.planCategory)
    val planSoftColor = planColor.copy(alpha = if (walkPalette.isDark) 0.16f else 0.10f)
    val planBorderColor = planColor.copy(alpha = 0.35f)
    val buttonColor = if (walkPalette.isDark) ForestGreenPrimary else planColor

    AccentLeftBorderCard(
        accentColor = planColor,
        cornerRadius = 20.dp,
        leftBorderWidth = if (plan.isFlagship) 6.dp else 5.dp,
        modifier = modifier.testTag("plan_card_${plan.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = planColor
                    )
                    Column {
                        Text(
                            text = plan.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = planColor
                        )
                        Text(
                            text = plan.planCategory,
                            style = MaterialTheme.typography.labelSmall,
                            color = planColor
                        )
                    }
                }

                Surface(
                    color = planSoftColor,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, planBorderColor)
                ) {
                    Text(
                        text = plan.premiumLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = planColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Surface(
                color = planSoftColor,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = plan.coverOrIncomeLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = planColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = bilingualText(plan.featuresEnglish),
                    style = MaterialTheme.typography.bodyMedium,
                    color = walkPalette.inkPrimary
                )
                Text(
                    text = bilingualText(plan.featuresTelugu),
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoSansTeluguFamily),
                    color = walkPalette.inkSecondary
                )
            }

            Surface(
                color = planSoftColor,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, planBorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = planColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = plan.rewardVoucherLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = planColor
                    )
                }
            }

            Button(
                onClick = onGetQuoteClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("get_quote_${plan.id}"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor,
                    contentColor = PureWhite
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Phone,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Get Quote",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun GetQuoteLeadDialog(
    plan: TataAiaPlan,
    isSignedIn: Boolean,
    signedInName: String?,
    defaultMobile: String = "",
    leadSubmissionUiState: LeadSubmissionUiState,
    onAuthSuccess: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val walkPalette = WalkTheme.colors

    var name by remember(signedInName) { mutableStateOf(signedInName.orEmpty()) }
    var age by remember { mutableStateOf("") }
    var mobileNumber by remember(defaultMobile) {
        mutableStateOf(defaultMobile.filter { it.isDigit() }.takeLast(10))
    }
    var city by remember { mutableStateOf("") }
    var cityExpanded by remember { mutableStateOf(false) }
    val citySuggestions = listOf("Kothagudem", "Hyderabad", "Khammam", "Warangal", "Vijayawada", "Karimnagar", "Others")

    var authLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = walkPalette.cardSurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Get Quote • ${plan.name}",
                    style = MaterialTheme.typography.titleLarge,
                    color = walkPalette.inkPrimary
                )
                Text(
                    text = "${plan.premiumLabel} • ${plan.coverOrIncomeLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = RefOrange
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (leadSubmissionUiState) {
                    is LeadSubmissionUiState.Success -> {
                        Surface(
                            color = SurakshaGreenSoft,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SurakshaGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Submitted",
                                    tint = SurakshaGreen,
                                    modifier = Modifier.size(40.dp)
                                )
                                Text(
                                    text = "Dhanyavadhalu! Mee Quote Request Received! 🎉",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SurakshaGreenDark,
                                    modifier = Modifier.testTag("lead_thank_you_text")
                                )
                                Text(
                                    text = "RevInsure Agent Meeku 24 Hours Lo Call Chestharu. Mee ${plan.name} request Firebase lo save aindi!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = "Fill all required details for Free Quote & Gift Voucher:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // 5. Plan Name - Auto Fill (Read-only)
                        OutlinedTextField(
                            value = plan.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Plan Name (Auto Fill)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lead_plan_name_input")
                        )

                        // 1. Full Name
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name (Mee Full Name)") },
                            placeholder = { Text("Mee Full Name - Ex: Easam Revathi") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lead_name_input")
                        )

                        // 2. Age
                        OutlinedTextField(
                            value = age,
                            onValueChange = { input -> age = input.filter { it.isDigit() }.take(2) },
                            label = { Text("Age (18 to 65 Only)") },
                            placeholder = { Text("Mee Age - Ex: 30") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lead_age_input")
                        )

                        // 3. Mobile Number
                        OutlinedTextField(
                            value = mobileNumber,
                            onValueChange = { input -> mobileNumber = input.filter { it.isDigit() }.take(10) },
                            label = { Text("Mobile Number (10 Digits)") },
                            placeholder = { Text("Mobile Number - Ex: 95XXXXXXXX") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lead_phone_input")
                        )

                        // 4. City with Suggestions Dropdown
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it },
                                label = { Text("City") },
                                placeholder = { Text("Mee City - Ex: Kothagudem") },
                                singleLine = true,
                                trailingIcon = {
                                    IconButton(onClick = { cityExpanded = !cityExpanded }) {
                                        Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Select City")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lead_city_input")
                            )
                            DropdownMenu(
                                expanded = cityExpanded,
                                onDismissRequest = { cityExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.8f)
                            ) {
                                citySuggestions.forEach { suggestion ->
                                    DropdownMenuItem(
                                        text = { Text(suggestion) },
                                        onClick = {
                                            city = suggestion
                                            cityExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        if (!isSignedIn) {
                            Surface(
                                color = SurakshaOrangeSoft,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SurakshaOrangeBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Cloud Firebase lo safe ga save cheyadaniki Google Sign-In cheyandi:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SurakshaOrange
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            authLoading = true
                                            authError = null
                                            FirebaseManager.onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = {
                                                    authLoading = false
                                                    onAuthSuccess()
                                                },
                                                onAuthError = { err ->
                                                    authLoading = false
                                                    authError = err
                                                },
                                                scope = scope,
                                                onAuthCancelled = {
                                                    authLoading = false
                                                }
                                            )
                                        },
                                        enabled = !authLoading,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("google_sign_in_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, SurakshaGreen)
                                    ) {
                                        if (authLoading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp,
                                                color = SurakshaGreen
                                            )
                                        } else {
                                            Text(
                                                text = "Sign in with Google",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = SurakshaGreenDark
                                            )
                                        }
                                    }
                                    if (!authError.isNullOrBlank()) {
                                        Text(
                                            text = authError.orEmpty(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SurakshaOrange
                                        )
                                    }
                                }
                            }
                        }

                        if (leadSubmissionUiState is LeadSubmissionUiState.Error) {
                            Text(
                                text = leadSubmissionUiState.message,
                                style = MaterialTheme.typography.labelMedium,
                                color = SurakshaOrange
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (leadSubmissionUiState is LeadSubmissionUiState.Success) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SurakshaGreen,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier.testTag("lead_done_button")
                ) {
                    Text("Done")
                }
            } else {
                Button(
                    onClick = { onSubmit(name, age, mobileNumber, city) },
                    enabled = leadSubmissionUiState !is LeadSubmissionUiState.Submitting && isSignedIn,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SurakshaGreen,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(15.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("lead_submit_button")
                ) {
                    if (leadSubmissionUiState is LeadSubmissionUiState.Submitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = PureWhite
                        )
                    } else {
                        Text(
                            text = "Get Free Quote",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite
                        )
                    }
                }
            }
        },
        dismissButton = {
            if (leadSubmissionUiState !is LeadSubmissionUiState.Success) {
                TextButton(onClick = onDismiss) {
                    Text("Close", color = SurakshaOrange)
                }
            }
        }
    )
}
