package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.AppDestination
import com.example.data.FirebaseManager
import com.example.data.InsurancePlanFilter
import com.example.data.InsuranceProductPlan
import com.example.data.LeadSubmissionUiState
import com.example.data.TataAiaPlan
import com.example.data.WalkSurakshaUiState
import com.example.data.defaultInsuranceProductPlans
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefCoralRed
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.SurakshaOrangeSoft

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

    val context = LocalContext.current
    val allPlans = remember { defaultInsuranceProductPlans() }

    // Initial null filter displays all 5 TATA AIA Life plans matching the reference while highlighting Term pill
    var activeFilter by remember { mutableStateOf<InsurancePlanFilter?>(null) }
    var selectedPlanForQuote by remember { mutableStateOf<InsuranceProductPlan?>(null) }
    var showAlertsDialog by remember { mutableStateOf(false) }
    var showTataAiaInfoDialog by remember { mutableStateOf(false) }

    val filteredPlans = remember(allPlans, activeFilter) {
        val f = activeFilter
        if (f == null) allPlans else allPlans.filter { f in it.categories }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            TataAiaBottomNavBar(onNavigate = onNavigate)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("tata_aia_plans_list"),
                contentPadding = PaddingValues(bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    TataAiaTopBar(
                        hasAlerts = uiState.mySubmittedLeads.isNotEmpty(),
                        onLogoClick = onOpenDrawer,
                        onBellClick = { showAlertsDialog = true },
                        onProfileClick = { onNavigate(AppDestination.Account) }
                    )
                }

                item {
                    TataAiaHeroSection(
                        onBadgeClick = { showTataAiaInfoDialog = true }
                    )
                }

                item {
                    TataAiaCategoriesRow(
                        activeFilter = activeFilter,
                        onSelectFilter = { clicked ->
                            activeFilter = if (activeFilter == clicked) null else clicked
                        }
                    )
                }

                if (activeFilter != null) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Showing ${activeFilter?.label} Plans (${filteredPlans.size}) • ${activeFilter?.labelTe}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LimeBright
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PureWhite.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .clickable { activeFilter = null }
                                    .testTag("reset_category_filter_btn")
                            ) {
                                Text(
                                    text = "Show All 5 Plans",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                items(filteredPlans, key = { it.id }) { plan ->
                    TataAiaPlanCard(
                        plan = plan,
                        onCardClick = {
                            onResetLeadState()
                            selectedPlanForQuote = plan
                        },
                        onGetQuote = {
                            onResetLeadState()
                            selectedPlanForQuote = plan
                        }
                    )
                }

                if (uiState.mySubmittedLeads.isNotEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, Color(0xFFD5E4DA))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Your TATA AIA Quote Requests (${uiState.mySubmittedLeads.size})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ForestGreenDeep
                                )
                                uiState.mySubmittedLeads.take(3).forEach { lead ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = lead.planName,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = InkPrimary
                                            )
                                            Text(
                                                text = "${lead.name} • ${lead.mobileNumber} • ${lead.company.ifBlank { "TATA AIA Life" }}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkSecondary
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = ForestGreenSoft
                                        ) {
                                            Text(
                                                text = lead.status.ifBlank { "New" },
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ForestGreenPrimary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    TataAiaAdvisorFooter(
                        onTalkToAdvisorClick = {
                            val msg = Uri.encode(
                                "Namaste WalkSuraksha Advisor! I want details & quote for TATA AIA Life Insurance Plans."
                            )
                            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=$msg"))
                            runCatching { context.startActivity(waIntent) }
                        }
                    )
                }
            }
        }
    }

    // Get Quote Dialog -> Saves lead to Firestore (source="WalkSuraksha App", company="TATA AIA Life", status="New")
    selectedPlanForQuote?.let { plan ->
        GetQuoteLeadModalDialog(
            plan = plan,
            isSignedIn = uiState.isSignedIn,
            signedInName = uiState.signedInUserName ?: uiState.userName.takeIf { it.isNotBlank() },
            defaultMobile = uiState.userMobile,
            leadSubmissionUiState = uiState.leadSubmissionUiState,
            onAuthSuccess = onAuthUpdated,
            onSubmit = { name, age, phone, city ->
                onSubmitQuoteLead(plan.toTataAiaPlan(), name, age, phone, city)
            },
            onDismiss = {
                selectedPlanForQuote = null
                onResetLeadState()
            }
        )
    }

    if (showTataAiaInfoDialog) {
        AlertDialog(
            onDismissRequest = { showTataAiaInfoDialog = false },
            containerColor = PureWhite,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = ForestGreenPrimary)
                    Text("Only TATA AIA Life Plans", fontWeight = FontWeight.ExtraBold, color = InkPrimary)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Exclusively curated TATA AIA Life Insurance protection, wealth, guaranteed income & pension plans.")
                    Text("• Tap any plan card or 'Get Quote' to submit your request directly to our TATA AIA advisor CRM.")
                    Text("• కేవలం TATA AIA లైఫ్ ఇన్సూరెన్స్ ప్లాన్లు మాత్రమే.")
                }
            },
            confirmButton = {
                Button(
                    onClick = { showTataAiaInfoDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = LimeBright, contentColor = LimeDeepInk)
                ) {
                    Text("Got It", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showAlertsDialog) {
        AlertDialog(
            onDismissRequest = { showAlertsDialog = false },
            containerColor = PureWhite,
            title = { Text("TATA AIA Quote Updates", fontWeight = FontWeight.ExtraBold, color = InkPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (uiState.mySubmittedLeads.isEmpty()) {
                        Text("Tap any TATA AIA plan card or 'Get Quote' to get a free personalized callback.")
                    } else {
                        Text("You have ${uiState.mySubmittedLeads.size} TATA AIA quote request(s) synced with our Admin CRM. Advisor will contact you soon!")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAlertsDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun GetQuoteLeadModalDialog(
    plan: InsuranceProductPlan,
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

    var name by remember(signedInName) { mutableStateOf(signedInName.orEmpty()) }
    var age by remember { mutableStateOf("") }
    var mobileNumber by remember(defaultMobile) {
        mutableStateOf(defaultMobile.filter { it.isDigit() }.takeLast(10))
    }
    var city by remember { mutableStateOf("Hyderabad") }
    var cityExpanded by remember { mutableStateOf(false) }
    val citySuggestions = listOf("Hyderabad", "Bengaluru", "Chennai", "Kothagudem", "Warangal", "Vijayawada", "Others")

    var authLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Get Free TATA AIA Quote",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary
                    )
                    Text(
                        text = "${plan.fullTitle} • ${plan.titleTelugu}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ForestGreenPrimary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = InkSecondary)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (leadSubmissionUiState) {
                    is LeadSubmissionUiState.Success -> {
                        Surface(
                            color = SurakshaGreenSoft,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, SurakshaGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Submitted",
                                    tint = SurakshaGreen,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "Thank You! Advisor will call you",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = SurakshaGreenDark,
                                    modifier = Modifier.testTag("lead_thank_you_text")
                                )
                                Text(
                                    text = "Your TATA AIA quote request for ${plan.fullTitle} is saved in Firestore CRM (Status: New). Tap below for WhatsApp guidance.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )

                                Button(
                                    onClick = {
                                        val msg = Uri.encode(
                                            "Hi WalkSuraksha Advisor, I submitted a TATA AIA Life quote request for ${plan.fullTitle}. Name: ${name.ifBlank { "Customer" }}, City: $city."
                                        )
                                        val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=$msg"))
                                        runCatching { context.startActivity(waIntent) }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF16A34A),
                                        contentColor = PureWhite
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("lead_whatsapp_button")
                                ) {
                                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("WhatsApp Advisor", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    else -> {
                        OutlinedTextField(
                            value = "TATA AIA ${plan.fullTitle}",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Plan Name (Auto-filled)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lead_plan_name_input")
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name") },
                            placeholder = { Text("Enter your full name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lead_name_input")
                        )

                        OutlinedTextField(
                            value = age,
                            onValueChange = { input -> age = input.filter { it.isDigit() }.take(2) },
                            label = { Text("Age (18 to 65)") },
                            placeholder = { Text("e.g., 32") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lead_age_input")
                        )

                        OutlinedTextField(
                            value = mobileNumber,
                            onValueChange = { input -> mobileNumber = input.filter { it.isDigit() }.take(10) },
                            label = { Text("Mobile Number") },
                            placeholder = { Text("10-digit mobile number") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lead_phone_input")
                        )

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it },
                                label = { Text("City") },
                                placeholder = { Text("e.g., Hyderabad") },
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
                                onDismissRequest = { cityExpanded = false }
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
                                        text = "Sign in with Google to save your TATA AIA quote lead:",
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
                                                onAuthCancelled = { authLoading = false }
                                            )
                                        },
                                        enabled = !authLoading,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("google_sign_in_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        if (authLoading) {
                                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                        } else {
                                            Text("Sign in with Google", fontWeight = FontWeight.Bold, color = ForestGreenDeep)
                                        }
                                    }
                                    if (!authError.isNullOrBlank()) {
                                        Text(authError.orEmpty(), style = MaterialTheme.typography.labelSmall, color = RefCoralRed)
                                    }
                                }
                            }
                        }

                        if (leadSubmissionUiState is LeadSubmissionUiState.Error) {
                            Text(
                                text = leadSubmissionUiState.message,
                                style = MaterialTheme.typography.labelMedium,
                                color = RefCoralRed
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
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    ),
                    modifier = Modifier.testTag("lead_done_button")
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = { onSubmit(name, age, mobileNumber, city) },
                    enabled = leadSubmissionUiState !is LeadSubmissionUiState.Submitting && isSignedIn,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("lead_submit_button")
                ) {
                    if (leadSubmissionUiState is LeadSubmissionUiState.Submitting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = LimeDeepInk)
                    } else {
                        Text("Submit Quote Request", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    )
}
