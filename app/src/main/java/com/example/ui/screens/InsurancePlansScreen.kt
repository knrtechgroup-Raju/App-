package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import com.example.ui.theme.RefCoralSoft
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefGoldCardBg
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.SurakshaOrangeSoft
import kotlinx.coroutines.launch

private enum class InsuranceSortOrder(val label: String) {
    RECOMMENDED("Most Popular First"),
    LOWEST_PREMIUM("Lowest Monthly Premium"),
    HIGHEST_COVER("Highest Protection")
}

private val SheetMintCanvas = Color(0xFFF3F8F5)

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

    val allPlans = remember { defaultInsuranceProductPlans() }
    var selectedFilter by remember { mutableStateOf(InsurancePlanFilter.ALL) }
    var sortOrder by remember { mutableStateOf(InsuranceSortOrder.RECOMMENDED) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showPromiseDialog by remember { mutableStateOf(false) }
    var showAlertsDialog by remember { mutableStateOf(false) }
    var showCompareModal by remember { mutableStateOf(false) }
    var selectedPlanForQuote by remember { mutableStateOf<InsuranceProductPlan?>(null) }

    val selectedCompareIds = remember { mutableStateListOf<String>() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val filteredPlans = remember(allPlans, selectedFilter, sortOrder) {
        val base = allPlans.filter { selectedFilter in it.categories }
        when (sortOrder) {
            InsuranceSortOrder.RECOMMENDED -> base
            InsuranceSortOrder.LOWEST_PREMIUM -> base.sortedBy { it.monthlyPremiumNumeric }
            InsuranceSortOrder.HIGHEST_COVER -> base.sortedByDescending {
                when (it.id) {
                    "suraksha_term_life" -> 100
                    "family_protector_life" -> 50
                    "senior_suraksha_plan" -> 10
                    else -> 5
                }
            }
        }
    }

    val selectedComparePlans = remember(allPlans, selectedCompareIds.toList()) {
        selectedCompareIds.mapNotNull { cid -> allPlans.firstOrNull { it.id == cid } }
    }

    fun toggleComparePlan(plan: InsuranceProductPlan) {
        if (plan.id in selectedCompareIds) {
            selectedCompareIds.remove(plan.id)
        } else {
            if (selectedCompareIds.size >= 2) {
                selectedCompareIds.removeAt(0)
            }
            selectedCompareIds.add(plan.id)
        }
    }

    Scaffold(
        containerColor = SheetMintCanvas,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (selectedComparePlans.isNotEmpty()) {
                    InsuranceCompareFloatingBar(
                        selectedPlans = selectedComparePlans,
                        onClearCompare = { selectedCompareIds.clear() },
                        onCompareNow = {
                            if (selectedComparePlans.size == 1) {
                                val fallbackSecond = allPlans.firstOrNull { it.id != selectedComparePlans.first().id }
                                if (fallbackSecond != null) {
                                    selectedCompareIds.add(fallbackSecond.id)
                                }
                            }
                            showCompareModal = true
                        }
                    )
                }
                InsuranceBottomNavBar(onNavigate = onNavigate)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(SheetMintCanvas)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Dark Green Gradient Header + Hero Family Banner + Filters
                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(280.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(ForestGreenDeep, ForestGreenPrimary, Color(0xFF146C46))
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InsuranceTopHeaderBar(
                                hasAlerts = uiState.mySubmittedLeads.isNotEmpty() || selectedComparePlans.isNotEmpty(),
                                onBack = onBack,
                                onShieldClick = { showPromiseDialog = true },
                                onBellClick = { showAlertsDialog = true }
                            )

                            InsuranceHeroFamilyBanner(
                                onPromiseClick = { showPromiseDialog = true }
                            )

                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }

                // Filters Row
                item {
                    InsuranceFiltersBar(
                        selectedFilter = selectedFilter,
                        onSelectFilter = { selectedFilter = it },
                        onSortClick = { showSortDialog = true }
                    )
                }

                // Plan Cards
                items(filteredPlans, key = { it.id }) { plan ->
                    InsurancePlanProductCard(
                        plan = plan,
                        isSelectedForCompare = plan.id in selectedCompareIds,
                        onToggleCompare = {
                            toggleComparePlan(plan)
                            if (plan.id in selectedCompareIds && selectedCompareIds.size == 1) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Added ${plan.title}. Select 1 more plan or tap Compare Now!")
                                }
                            }
                        },
                        onGetQuote = {
                            onResetLeadState()
                            selectedPlanForQuote = plan
                        }
                    )
                }

                // Saved Leads Section (when user submitted quotes)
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
                                    text = "Your Saved Quote Requests (${uiState.mySubmittedLeads.size})",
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
                                                text = "${lead.name} • ${lead.mobileNumber}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkSecondary
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = ForestGreenSoft
                                        ) {
                                            Text(
                                                text = lead.status.uppercase(),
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
            }
        }
    }

    // 1. Get Quote Form Dialog with Firebase Lead Save + WhatsApp Button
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

    // 2. Compare 2 Plans Side-by-Side Screen Modal
    if (showCompareModal && selectedComparePlans.size >= 2) {
        CompareInsurancePlansModal(
            planA = selectedComparePlans[0],
            planB = selectedComparePlans[1],
            onGetQuotePlan = { chosenPlan ->
                showCompareModal = false
                onResetLeadState()
                selectedPlanForQuote = chosenPlan
            },
            onDismiss = { showCompareModal = false }
        )
    }

    // 3. Sort Dialog
    if (showSortDialog) {
        AlertDialog(
            onDismissRequest = { showSortDialog = false },
            title = { Text("Sort Insurance Plans", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InsuranceSortOrder.entries.forEach { order ->
                        Surface(
                            onClick = {
                                sortOrder = order
                                showSortDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (sortOrder == order) ForestGreenSoft else PureWhite,
                            border = BorderStroke(
                                1.dp,
                                if (sortOrder == order) ForestGreenPrimary else Color(0xFFE0EAE4)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(order.label, fontWeight = FontWeight.SemiBold)
                                if (sortOrder == order) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ForestGreenPrimary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSortDialog = false }) { Text("Close") }
            }
        )
    }

    // 4. WalkSuraksha Promise Dialog
    if (showPromiseDialog) {
        AlertDialog(
            onDismissRequest = { showPromiseDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = ForestGreenPrimary)
                    Text("WalkSuraksha Promise", fontWeight = FontWeight.ExtraBold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Transparent Life, Health & Term comparisons with zero hidden charges.")
                    Text("• Dedicated 24-hour advisor callback & WhatsApp quote assistance.")
                    Text("• Earn +145 Bonus Coins toward Gift Vouchers on quote verification.")
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPromiseDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = LimeBright, contentColor = LimeDeepInk)
                ) {
                    Text("Got It", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // 5. Alerts Dialog
    if (showAlertsDialog) {
        AlertDialog(
            onDismissRequest = { showAlertsDialog = false },
            title = { Text("Advisor & Quote Updates", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (uiState.mySubmittedLeads.isEmpty()) {
                        Text("Tap 'Get Quote ->' on any plan to request a free personalized callback and save your quote in Firebase.")
                    } else {
                        Text("You have ${uiState.mySubmittedLeads.size} saved quote request(s). An advisor will contact you shortly!")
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
private fun CompareInsurancePlansModal(
    planA: InsuranceProductPlan,
    planB: InsuranceProductPlan,
    onGetQuotePlan: (InsuranceProductPlan) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 22.dp)
                .testTag("compare_plans_modal"),
            shape = RoundedCornerShape(24.dp),
            color = SheetMintCanvas
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(ForestGreenDeep, ForestGreenPrimary)))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CompareArrows,
                            contentDescription = null,
                            tint = LimeBright
                        )
                        Text(
                            text = "Compare Plans Side by Side",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = PureWhite
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp).testTag("close_compare_modal_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close compare", tint = PureWhite)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Plan Titles Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ComparePlanHeaderBox(plan = planA, modifier = Modifier.weight(1f))
                        ComparePlanHeaderBox(plan = planB, modifier = Modifier.weight(1f))
                    }

                    // Cover
                    CompareSectionCard(
                        sectionTitle = "Cover",
                        leftValue = planA.coverAmountLabel,
                        rightValue = planB.coverAmountLabel,
                        highlightColor = ForestGreenPrimary
                    )

                    // Premium
                    CompareSectionCard(
                        sectionTitle = "Premium",
                        leftValue = "${planA.stat2.value}\n(${planA.stat3.value} ${planA.stat3.label})",
                        rightValue = "${planB.stat2.value}\n(${planB.stat3.value} ${planB.stat3.label})",
                        highlightColor = Color(0xFF1D4ED8)
                    )

                    // Benefits
                    CompareBulletSectionCard(
                        sectionTitle = "Benefits",
                        leftItems = planA.keyBenefits,
                        rightItems = planB.keyBenefits,
                        isExclusion = false
                    )

                    // Exclusions
                    CompareBulletSectionCard(
                        sectionTitle = "Exclusions",
                        leftItems = planA.exclusions,
                        rightItems = planB.exclusions,
                        isExclusion = true
                    )

                    // Quote CTA Row inside Compare Screen
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onGetQuotePlan(planA) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LimeBright,
                                contentColor = LimeDeepInk
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Quote Plan 1", fontWeight = FontWeight.ExtraBold)
                        }
                        Button(
                            onClick = { onGetQuotePlan(planB) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreenPrimary,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Quote Plan 2", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparePlanHeaderBox(plan: InsuranceProductPlan, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(
            width = if (plan.isMostPopular) 1.6.dp else 1.dp,
            color = if (plan.isMostPopular) RefGold else Color(0xFFD5E4DA)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (plan.isMostPopular) RefGoldCardBg else ForestGreenSoft
            ) {
                Text(
                    text = plan.badgeTag,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (plan.isMostPopular) Color(0xFF92400E) else ForestGreenDeep,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Text(
                text = plan.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = InkPrimary
            )
        }
    }
}

@Composable
private fun CompareSectionCard(
    sectionTitle: String,
    leftValue: String,
    rightValue: String,
    highlightColor: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Color(0xFFE0EAE4))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = sectionTitle,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = highlightColor
            )
            HorizontalDivider(color = Color(0xFFE8F0EC))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = leftValue,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = rightValue,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CompareBulletSectionCard(
    sectionTitle: String,
    leftItems: List<String>,
    rightItems: List<String>,
    isExclusion: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (isExclusion) RefCoralSoft.copy(alpha = 0.55f) else PureWhite,
        border = BorderStroke(1.dp, if (isExclusion) RefCoralRed.copy(alpha = 0.25f) else Color(0xFFE0EAE4))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = sectionTitle,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = if (isExclusion) RefCoralRed else ForestGreenDeep
            )
            HorizontalDivider(color = Color(0xFFE8F0EC))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    leftItems.forEach { point ->
                        CompareBulletRow(text = point, isExclusion = isExclusion)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    rightItems.forEach { point ->
                        CompareBulletRow(text = point, isExclusion = isExclusion)
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareBulletRow(text: String, isExclusion: Boolean) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = if (isExclusion) Icons.Rounded.Cancel else Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = if (isExclusion) RefCoralRed else ForestGreenPrimary,
            modifier = Modifier.size(14.dp).padding(top = 2.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 15.sp),
            color = InkSecondary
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Get Free Quote",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkPrimary
                )
                Text(
                    text = "${plan.title} • ${plan.stat1.value} • ${plan.stat2.value}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenPrimary
                )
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
                                    text = "Your quote request for ${plan.title} is saved safely in Firebase. Tap below to chat instantly on WhatsApp.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )

                                Button(
                                    onClick = {
                                        val msg = Uri.encode(
                                            "Hi WalkSuraksha Advisor, I submitted a quote request for ${plan.title} (${plan.stat1.value}, ${plan.stat2.value}). Name: ${name.ifBlank { "Customer" }}, City: $city."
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
                            value = plan.title,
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
                                        text = "Sign in with Google to save your quote lead in Firebase:",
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
                        Text("Submit", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        },
        dismissButton = {
            if (leadSubmissionUiState !is LeadSubmissionUiState.Success) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = InkSecondary)
                }
            }
        }
    )
}
