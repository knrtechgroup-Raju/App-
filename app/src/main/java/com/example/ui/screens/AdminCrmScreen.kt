package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AppRemoteControlConfig
import com.example.data.FirebaseManager
import com.example.data.SafetyLocationHelper
import com.example.data.WalkSurakshaUiState
import com.example.data.WalkUserRecord
import com.example.ui.components.WalkForestTopBar
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.SurakshaOrangeSoft
import com.example.ui.theme.WalkTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCrmScreen(
    uiState: WalkSurakshaUiState,
    onRefreshCrm: () -> Unit,
    onApproveRedeem: (requestId: String, voucherType: String) -> Unit,
    onRejectRedeem: (requestId: String) -> Unit,
    onToggleLeadCallStatus: (leadId: String, markDone: Boolean) -> Unit,
    onToggleSosStatus: (alertId: String, markResolved: Boolean) -> Unit,
    onSaveRemoteControl: (AppRemoteControlConfig) -> Unit = {},
    onAuthUpdated: () -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var inspectedUser by remember { mutableStateOf<WalkUserRecord?>(null) }

    LaunchedEffect(Unit) {
        onRefreshCrm()
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    inspectedUser?.let { user ->
        AlertDialog(
            onDismissRequest = { inspectedUser = null },
            containerColor = PureWhite,
            title = { Text("${user.name} • User Profile", color = SurakshaGreenDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Mobile: ${user.mobile.ifBlank { "Not registered" }}")
                    Text("Steps Today: ${user.steps}")
                    Text("Coins Balance: ${user.coins}")
                    if (user.heartRateBpm > 0) {
                        Text("Heart Rate: ${user.heartRateBpm} BPM")
                    }
                    Text("Sleep: ${user.sleepHours} hrs")
                    Text("Last Active: ${user.lastActiveDate.ifBlank { "Today" }}")
                }
            },
            confirmButton = {
                if (user.mobile.isNotBlank()) {
                    TextButton(onClick = { SafetyLocationHelper.launchDialIntent(context, user.mobile) }) {
                        Text("Call Now", color = SurakshaOrange)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { inspectedUser = null }) {
                    Text("Close", color = SurakshaGreenDark)
                }
            }
        )
    }

    val crm = uiState.crmDashboard
    val totalUsers = crm.users.size
    val activeToday = crm.users.count { it.steps > 0 }
    val totalCoins = crm.users.sumOf { it.coins }
    val redeemPending = crm.redeemRequests.count { it.status == "Pending" }
    val newLeadsToday = crm.leads.size
    val sosToday = crm.sosAlerts.size

    val walkPalette = WalkTheme.colors

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.navigationBarsPadding()) },
        topBar = {
            WalkForestTopBar(
                title = "Walk & Suraksha CRM",
                subtitle = "www.revinsure.co.in/walk-crm",
                onBack = onBack,
                onOpenDrawer = onOpenDrawer,
                trailingActions = {
                    IconButton(onClick = onRefreshCrm, modifier = Modifier.testTag("crm_refresh_button")) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh CRM", tint = PureWhite)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // RevInsure CRM Auth / Portal Banner
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SurakshaGreenBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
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
                                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = SurakshaGreenDark)
                                Column {
                                    Text(
                                        text = "RevInsure Walk CRM • Live Firestore",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SurakshaGreenDark
                                    )
                                    Text(
                                        text = "Same Login as RevInsure CRM • ${crm.lastRefreshedLabel.ifBlank { "Live Sync" }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (crm.isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = SurakshaGreen)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.revinsure.co.in/walk-crm"))
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f).height(44.dp),
                                border = BorderStroke(1.dp, SurakshaGreen),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp), tint = SurakshaGreenDark)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open Web CRM", color = SurakshaGreenDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (!uiState.isSignedIn) {
                                Button(
                                    onClick = {
                                        FirebaseManager.onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = {
                                                onAuthUpdated()
                                                onRefreshCrm()
                                            },
                                            onAuthError = { err -> scope.launch { snackbarHostState.showSnackbar(err) } },
                                            scope = scope
                                        )
                                    },
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("CRM Sign-In", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                // 6 Dashboard KPI Cards
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CrmKpiCard("Total Users", totalUsers.toString(), SurakshaGreen, Modifier.weight(1f))
                    CrmKpiCard("Today Active", activeToday.toString(), SurakshaGreenDark, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CrmKpiCard("Total Coins Given", totalCoins.toString(), SurakshaOrange, Modifier.weight(1f))
                    CrmKpiCard("Redeem Pending", redeemPending.toString(), SurakshaOrange, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CrmKpiCard("New Leads Today", newLeadsToday.toString(), SurakshaGreen, Modifier.weight(1f))
                    CrmKpiCard("SOS Alerts Today", sosToday.toString(), Color(0xFFD32F2F), Modifier.weight(1f))
                }

                // Graph: Daily Active Users Last 30 Days
                DailyActiveUsers30DaysChartCard(series = crm.dailyActive30Days)

                // Collections Summary Pills
                Surface(
                    color = PureWhite,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SurakshaGreenBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Connected Firestore Collections (7)",
                            style = MaterialTheme.typography.labelLarge,
                            color = SurakshaGreenDark
                        )
                        Text(
                            text = "walk_users • walk_leads • redeem_requests • family_groups • quiz_results (${crm.quizResultsCount}) • sos_alerts • health_tips (${crm.healthTips.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 6 Tabs including Live Web Control Panel
                val tabs = listOf("Web Control", "Users", "Redeem", "Leads", "SOS Alerts", "Family Groups")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            label = { Text(label, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = com.example.ui.theme.LimeAccent,
                                selectedLabelColor = com.example.ui.theme.ForestGreenDeep,
                                containerColor = PureWhite,
                                labelColor = com.example.ui.theme.InkPrimary
                            ),
                            modifier = Modifier.testTag("crm_tab_$idx")
                        )
                    }
                }

                when (selectedTab) {
                    0 -> {
                        AdminWebControlTabContent(
                            currentConfig = uiState.remoteControlConfig,
                            isAdminUser = uiState.isAdminUser,
                            isSignedIn = uiState.isSignedIn,
                            onSaveConfig = onSaveRemoteControl
                        )
                    }

                    1 -> {
                        // Users Table: Name, Mobile, Steps, Coins, Last Active - View & Call
                        if (crm.users.isEmpty()) {
                            CrmEmptyNotice("Inka Walk Users sync avvaledu. Refresh click cheyandi.")
                        } else {
                            crm.users.forEach { u ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                                    border = BorderStroke(1.dp, SurakshaGreenBorder)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(u.name, style = MaterialTheme.typography.titleSmall, color = SurakshaGreenDark)
                                                Text(
                                                    text = "Mobile: ${u.mobile.ifBlank { "Unregistered" }} • Active: ${u.lastActiveDate.ifBlank { "Today" }}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Surface(color = SurakshaOrangeSoft, shape = RoundedCornerShape(8.dp)) {
                                                Text(
                                                    text = "${u.coins} Coins",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = SurakshaOrange,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Steps: ${u.steps} • Heart Rate: ${if (u.heartRateBpm > 0) "${u.heartRateBpm} BPM" else "Watch Sync"}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { inspectedUser = u },
                                                modifier = Modifier.weight(1f).height(44.dp),
                                                border = BorderStroke(1.dp, SurakshaGreen)
                                            ) {
                                                Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp), tint = SurakshaGreenDark)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("View", color = SurakshaGreenDark)
                                            }
                                            Button(
                                                onClick = { SafetyLocationHelper.launchDialIntent(context, u.mobile.ifBlank { "112" }) },
                                                modifier = Modifier.weight(1f).height(44.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite)
                                            ) {
                                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Call")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Redeem Requests: Name, Coins, Voucher Type, Status Pending/Done - Approve/Reject
                        if (crm.redeemRequests.isEmpty()) {
                            CrmEmptyNotice("No voucher redeem requests yet. Reward page lo redeem cheste ikkada live ga vasthundi.")
                        } else {
                            crm.redeemRequests.forEach { req ->
                                val isDone = req.status == "Done"
                                val isRejected = req.status == "Rejected"
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                                    border = BorderStroke(1.dp, SurakshaOrangeBorder)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${req.userName} • ${req.voucherType}", style = MaterialTheme.typography.titleSmall)
                                                Text("${req.coins} Coins • Status: ${req.status}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Surface(
                                                color = if (isDone) SurakshaGreenSoft else SurakshaOrangeSoft,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = req.status,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (isDone) SurakshaGreenDark else SurakshaOrange,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        if (req.voucherCode.isNotBlank()) {
                                            Text(
                                                text = "Generated Voucher Code: ${req.voucherCode}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = SurakshaGreenDark
                                            )
                                        }
                                        if (!isDone && !isRejected && req.id.isNotBlank()) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { onApproveRedeem(req.id, req.voucherType) },
                                                    modifier = Modifier.weight(1f).height(44.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite)
                                                ) {
                                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Approve & Code")
                                                }
                                                OutlinedButton(
                                                    onClick = { onRejectRedeem(req.id) },
                                                    modifier = Modifier.weight(1f).height(44.dp),
                                                    border = BorderStroke(1.dp, SurakshaOrange)
                                                ) {
                                                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = SurakshaOrange)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Reject", color = SurakshaOrange)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        // Leads Table: Name, Mobile, Plan Name, Date, Status Call Done/Pending
                        if (crm.leads.isEmpty()) {
                            CrmEmptyNotice("No TATA AIA insurance leads yet. Plans page lo Get Quote submit cheyandi.")
                        } else {
                            crm.leads.forEach { lead ->
                                val callDone = lead.status == "Call Done"
                                val displayStatus = if (callDone) "Call Done" else lead.status.ifBlank { "New" }
                                val displayCompany = lead.company.ifBlank { "TATA AIA Life" }
                                val displaySource = lead.source.ifBlank { "WalkSuraksha App" }
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                                    border = BorderStroke(1.dp, SurakshaGreenBorder)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text("${lead.name} (${lead.mobileNumber})", style = MaterialTheme.typography.titleSmall)
                                                Text("Plan: ${lead.planName}", style = MaterialTheme.typography.bodySmall, color = SurakshaGreenDark)
                                                val metaParts = buildList {
                                                    add(displayCompany)
                                                    add(displaySource)
                                                    if (lead.age > 0) add("Age ${lead.age}")
                                                    if (lead.city.isNotBlank()) add(lead.city)
                                                    if (lead.date.isNotBlank()) add(lead.date)
                                                }
                                                Text(
                                                    text = metaParts.joinToString(" • "),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Surface(
                                                color = if (callDone) SurakshaGreenSoft else SurakshaOrangeSoft,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = displayStatus,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (callDone) SurakshaGreenDark else SurakshaOrange,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { onToggleLeadCallStatus(lead.id, !callDone) },
                                                modifier = Modifier.weight(1f).height(44.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (callDone) SurakshaOrange else SurakshaGreen,
                                                    contentColor = PureWhite
                                                )
                                            ) {
                                                Text(if (callDone) "Mark New" else "Mark Call Done")
                                            }
                                            OutlinedButton(
                                                onClick = { SafetyLocationHelper.launchDialIntent(context, lead.mobileNumber) },
                                                modifier = Modifier.weight(0.8f).height(44.dp),
                                                border = BorderStroke(1.dp, SurakshaGreen)
                                            ) {
                                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp), tint = SurakshaGreenDark)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Call", color = SurakshaGreenDark)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    4 -> {
                        // SOS Alerts: Name, Location Map Link, Time, Status Resolved/Pending
                        if (crm.sosAlerts.isEmpty()) {
                            CrmEmptyNotice("Zero SOS alerts logged today. Home SOS / Fall Detection trigger aithe ikkada vastundi.")
                        } else {
                            crm.sosAlerts.forEach { sos ->
                                val resolved = sos.status == "Resolved"
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                                    border = BorderStroke(1.dp, if (resolved) SurakshaGreenBorder else Color(0xFFD32F2F))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = if (resolved) SurakshaGreen else Color(0xFFD32F2F))
                                                Column {
                                                    Text("${sos.userName} • ${sos.timeLabel}", style = MaterialTheme.typography.titleSmall)
                                                    Text(sos.locationMapLink, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                            Surface(
                                                color = if (resolved) SurakshaGreenSoft else Color(0xFFFFEBEE),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = sos.status,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (resolved) SurakshaGreenDark else Color(0xFFD32F2F),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = {
                                                    runCatching {
                                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(sos.locationMapLink)))
                                                    }
                                                },
                                                modifier = Modifier.weight(1f).height(44.dp),
                                                border = BorderStroke(1.dp, SurakshaOrange)
                                            ) {
                                                Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = SurakshaOrange)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Map Link", color = SurakshaOrange)
                                            }
                                            Button(
                                                onClick = { onToggleSosStatus(sos.id, !resolved) },
                                                modifier = Modifier.weight(1f).height(44.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (resolved) SurakshaOrange else SurakshaGreen,
                                                    contentColor = PureWhite
                                                )
                                            ) {
                                                Text(if (resolved) "Reopen" else "Mark Resolved")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    5 -> {
                        // Family Groups: Group Name, Members Count, Emergency Contacts
                        if (crm.familyGroups.isEmpty()) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, SurakshaGreenBorder)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = SurakshaGreenDark)
                                        Text("${uiState.familyGroupName} (${uiState.familyGroupCode})", style = MaterialTheme.typography.titleSmall)
                                    }
                                    Text("Members Count: ${uiState.familyMembers.size} / 6", style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = "Emergency Contacts: " + uiState.emergencyContacts.filter { it.phone.isNotBlank() }
                                            .joinToString(", ") { "${it.name} (${it.phone})" }.ifBlank { "Add in Family / Emergency Contacts" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SurakshaGreenDark
                                    )
                                }
                            }
                        } else {
                            crm.familyGroups.forEach { grp ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                                    border = BorderStroke(1.dp, SurakshaGreenBorder)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Rounded.Group, contentDescription = null, tint = SurakshaGreenDark)
                                            Text("${grp.groupName} (${grp.groupCode})", style = MaterialTheme.typography.titleSmall)
                                        }
                                        Text("Members Count: ${grp.memberCount} / 6", style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            text = "Emergency Contacts: ${grp.emergencyContactsSummary.ifBlank { "Synced" }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SurakshaGreenDark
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
private fun CrmKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SurakshaGreenBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = accent)
        }
    }
}

@Composable
private fun DailyActiveUsers30DaysChartCard(series: List<Int>) {
    val points = if (series.size >= 2) series else List(30) { 1 }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SurakshaGreenBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Daily Active Users (Last 30 Days)", style = MaterialTheme.typography.titleSmall, color = SurakshaGreenDark)
                Surface(color = SurakshaGreenSoft, shape = RoundedCornerShape(50)) {
                    Text(
                        text = "Today: ${points.lastOrNull() ?: 0}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SurakshaGreenDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .testTag("crm_dau_chart")
            ) {
                val maxVal = (points.maxOrNull() ?: 1).coerceAtLeast(1).toFloat()
                val stepX = size.width / (points.size - 1).coerceAtLeast(1)
                val linePath = Path()
                val fillPath = Path()
                points.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = size.height - ((v / maxVal) * (size.height - 20f)) - 10f
                    if (idx == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, size.height)
                        fillPath.lineTo(x, y)
                    } else {
                        linePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                    if (idx == points.lastIndex) {
                        fillPath.lineTo(x, size.height)
                        fillPath.close()
                    }
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(listOf(SurakshaGreen.copy(alpha = 0.28f), Color.Transparent))
                )
                drawPath(
                    path = linePath,
                    color = SurakshaGreen,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                val lastY = size.height - (((points.lastOrNull() ?: 0) / maxVal) * (size.height - 20f)) - 10f
                drawCircle(color = SurakshaOrange, radius = 5.dp.toPx(), center = Offset(size.width, lastY))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("30 Days Ago", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("15 Days Ago", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Today", style = MaterialTheme.typography.labelSmall, color = SurakshaOrange)
            }
        }
    }
}

@Composable
private fun CrmEmptyNotice(message: String) {
    Surface(
        color = SurakshaOrangeSoft,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SurakshaOrangeBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = SurakshaOrange,
            modifier = Modifier.padding(14.dp)
        )
    }
}
