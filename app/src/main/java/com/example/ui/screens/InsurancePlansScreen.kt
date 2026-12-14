package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.FirebaseManager
import com.example.data.LeadSubmissionUiState
import com.example.data.TataAiaPlan
import com.example.data.WalkSurakshaCatalog
import com.example.data.WalkSurakshaUiState
import com.example.ui.components.AccentLeftBorderCard
import com.example.ui.theme.AccentInsuranceDarkBlue
import com.example.ui.theme.AccentInsuranceDarkBlueSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.SurakshaOrangeSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsurancePlansScreen(
    uiState: WalkSurakshaUiState,
    onSubmitQuoteLead: (TataAiaPlan, String, String, String, String) -> Unit,
    onResetLeadState: () -> Unit,
    onAuthUpdated: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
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
            signedInName = uiState.signedInUserName,
            leadSubmissionUiState = uiState.leadSubmissionUiState,
            onAuthSuccess = onAuthUpdated,
            onSubmit = { name, age, phone, city -> onSubmitQuoteLead(plan, name, age, phone, city) },
            onDismiss = {
                selectedPlanForQuote = null
                onResetLeadState()
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "TATA AIA Insurance Plans",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Text(
                            text = "Gift Voucher Only • Telugu & English Benefits",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                    }
                },
                navigationIcon = {
                    Row {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier.testTag("plans_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open menu",
                                tint = PureWhite
                            )
                        }
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("plans_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = PureWhite
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurakshaGreen)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
        ) {
            item {
                AccentLeftBorderCard(
                    accentColor = AccentInsuranceDarkBlue,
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
                            tint = AccentInsuranceDarkBlue
                        )
                        Column {
                            Text(
                                text = "Gift Voucher Reward Only (NO Premium Discount)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AccentInsuranceDarkBlue
                            )
                            Text(
                                text = "Mee ${uiState.coins} Coins = Rs ${uiState.coins} FREE Gift Voucher labhistundi! Premium rate fixed untundi.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                selectedContainerColor = AccentInsuranceDarkBlue,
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
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AccentInsuranceDarkBlue
                        )
                        uiState.mySubmittedLeads.forEach { lead ->
                            AccentLeftBorderCard(
                                accentColor = AccentInsuranceDarkBlue,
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
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = AccentInsuranceDarkBlue
                                        )
                                        Text(
                                            text = "${lead.name} • ${lead.mobileNumber}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = AccentInsuranceDarkBlue,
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
private fun getCategoryColor(category: String): Color {
    return when (category) {
        "Term Insurance" -> Color(0xFF0F2C59)      // Navy Blue
        "Savings & Income" -> Color(0xFF0A5C36)    // Emerald Green
        "Wealth & ULIP" -> Color(0xFF4A148C)       // Royal Purple
        "Child Insurance" -> Color(0xFFE65100)     // Warm Amber/Orange
        "Retirement & Pension" -> Color(0xFF263238) // Slate Dark
        "Health Insurance" -> Color(0xFF00695C)    // Teal
        "Group Insurance" -> Color(0xFF880E4F)     // Corporate Burgundy
        else -> AccentInsuranceDarkBlue
    }
}

@Composable
private fun TataAiaPlanCard(
    plan: TataAiaPlan,
    onGetQuoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val planColor = getCategoryColor(plan.planCategory)
    val planSoftColor = planColor.copy(alpha = 0.12f)
    val planBorderColor = planColor.copy(alpha = 0.3f)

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
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = planColor
                        )
                        Text(
                            text = plan.planCategory,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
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

            // Cover / Income Highlight Row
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

            // Bilingual English + Telugu features
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = plan.featuresEnglish,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = plan.featuresTelugu,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Gift Voucher Badge + Get Quote Button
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
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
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
                    containerColor = planColor,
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
    leadSubmissionUiState: LeadSubmissionUiState,
    onAuthSuccess: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var name by remember(signedInName) { mutableStateOf(signedInName.orEmpty()) }
    var age by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var cityExpanded by remember { mutableStateOf(false) }
    val citySuggestions = listOf("Kothagudem", "Hyderabad", "Khammam", "Warangal", "Vijayawada", "Karimnagar", "Others")

    var authLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Get Quote • ${plan.name}",
                    style = MaterialTheme.typography.titleLarge,
                    color = SurakshaGreenDark
                )
                Text(
                    text = "${plan.premiumLabel} • ${plan.coverOrIncomeLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SurakshaOrange
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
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
