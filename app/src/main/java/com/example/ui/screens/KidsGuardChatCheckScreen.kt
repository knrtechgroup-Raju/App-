package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDestination
import com.example.data.ChatCheckFilter
import com.example.data.KidsGuardChatCheckUiState
import com.example.data.SafetyActionStatus
import com.example.data.SafetyAlertSource
import com.example.data.SafetyRiskLevel
import com.example.data.SmsCheckFilter
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite

@Composable
fun KidsGuardChatCheckScreen(
    state: KidsGuardChatCheckUiState,
    statusBannerMessage: String? = null,
    onSelectFilter: (ChatCheckFilter) -> Unit,
    onSelectSmsSubFilter: (SmsCheckFilter) -> Unit,
    onOpenAlertDetails: (String?) -> Unit,
    onPerformAction: (String, SafetyActionStatus) -> Unit,
    onToggleAutoProtection: (Boolean) -> Unit,
    onRunOnDeviceScan: () -> Unit,
    onDismissBanner: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit
) {
    val selectedAlert = remember(state.selectedAlertId, state.alerts) {
        state.alerts.firstOrNull { it.id == state.selectedAlertId }
    }

    BackHandler {
        when {
            selectedAlert != null -> onOpenAlertDetails(null)
            state.activeFilter != ChatCheckFilter.ALL_ALERTS -> onSelectFilter(ChatCheckFilter.ALL_ALERTS)
            else -> onBack()
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var showPrivacySettingsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    val displayedAlerts = remember(
        state.alerts,
        state.activeFilter,
        state.activeSmsSubFilter
    ) {
        when (state.activeFilter) {
            ChatCheckFilter.ALL_ALERTS -> state.alerts
            ChatCheckFilter.WHATSAPP -> state.alerts.filter { it.source == SafetyAlertSource.WHATSAPP }
            ChatCheckFilter.SMS -> {
                val smsOnly = state.alerts.filter { it.source == SafetyAlertSource.SMS }
                if (state.activeSmsSubFilter == SmsCheckFilter.ALL) {
                    smsOnly
                } else {
                    smsOnly.filter { state.activeSmsSubFilter in it.smsSubTags }
                }
            }
        }
    }

    val pendingWhatsAppAndAllCount = remember(state.alerts) {
        state.alerts.count { it.source == SafetyAlertSource.WHATSAPP && it.actionStatus == SafetyActionStatus.PENDING }
            .let { waPending ->
                if (state.activeFilter == ChatCheckFilter.WHATSAPP) waPending
                else state.alerts.count { it.riskLevel == SafetyRiskLevel.HIGH && it.actionStatus == SafetyActionStatus.PENDING }
                    .coerceAtLeast(if (state.unreviewedAlertsCount > 0) state.unreviewedAlertsCount.coerceAtMost(3) else 0)
            }
    }

    val smsHighPendingCount = remember(state.alerts) {
        state.alerts.count {
            it.source == SafetyAlertSource.SMS &&
                it.riskLevel == SafetyRiskLevel.HIGH &&
                it.actionStatus == SafetyActionStatus.PENDING
        }.let { highCount ->
            if (highCount > 0) highCount else state.unreviewedSmsCount
        }
    }

    Scaffold(
        containerColor = ForestGreenDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (selectedAlert == null) {
                KidsGuardChatBottomNavBar(onNavigate = onNavigate)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ForestGreenDeep,
                            ForestGreenPrimary,
                            ForestGreenMid
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(LimeAccent.copy(alpha = 0.13f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.10f),
                        radius = size.width * 0.65f
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    when {
                        selectedAlert != null -> {
                            AlertDetailsHeader(
                                onBack = { onOpenAlertDetails(null) },
                                onRunOnDeviceScan = onRunOnDeviceScan,
                                onResetAlertStatus = {
                                    onPerformAction(selectedAlert.id, SafetyActionStatus.PENDING)
                                }
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                AlertDetailsContent(
                                    alert = selectedAlert,
                                    lastOnDeviceScanLabel = state.lastOnDeviceScanLabel,
                                    onBlockContact = {
                                        onPerformAction(selectedAlert.id, SafetyActionStatus.BLOCKED)
                                    },
                                    onReportToSafetyTeam = {
                                        onPerformAction(selectedAlert.id, SafetyActionStatus.REPORTED)
                                    },
                                    onAllowAndContinue = {
                                        onPerformAction(selectedAlert.id, SafetyActionStatus.ALLOWED)
                                    },
                                    onGotIt = { onOpenAlertDetails(null) }
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                        }

                        state.activeFilter == ChatCheckFilter.SMS -> {
                            SmsCheckHeader(
                                onBackToAll = { onSelectFilter(ChatCheckFilter.ALL_ALERTS) },
                                onBellClick = onRunOnDeviceScan
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SmsCheckHeroBanner(newSmsAlertsCount = smsHighPendingCount)

                                SmsSubFilterRow(
                                    activeSubFilter = state.activeSmsSubFilter,
                                    onSelectSubFilter = onSelectSmsSubFilter
                                )

                                if (displayedAlerts.isEmpty()) {
                                    EmptyFilterAlertsCard(
                                        message = "No SMS alerts match '${state.activeSmsSubFilter.label}' right now."
                                    )
                                } else {
                                    displayedAlerts.forEach { alert ->
                                        KidsGuardSafetyAlertCard(
                                            alert = alert,
                                            onPrimaryLeftAction = {
                                                val targetAction = if (alert.useBlockPrimaryAction) {
                                                    SafetyActionStatus.BLOCKED
                                                } else {
                                                    SafetyActionStatus.ALLOWED
                                                }
                                                onPerformAction(alert.id, targetAction)
                                            },
                                            onReportAction = {
                                                onPerformAction(alert.id, SafetyActionStatus.REPORTED)
                                            },
                                            onViewDetails = {
                                                onOpenAlertDetails(alert.id)
                                            }
                                        )
                                    }
                                }

                                AutoProtectionToggleCard(
                                    enabled = state.autoProtectionOn,
                                    onToggle = onToggleAutoProtection
                                )

                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }

                        else -> {
                            WhatsAppChatsCheckHeader(
                                onBack = onBack,
                                onOpenSettings = { showPrivacySettingsDialog = true }
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                WhatsAppChatsHeroBanner(newAlertsCount = pendingWhatsAppAndAllCount)

                                ChatCheckFilterRow(
                                    activeFilter = state.activeFilter,
                                    onSelectFilter = onSelectFilter
                                )

                                displayedAlerts.forEach { alert ->
                                    KidsGuardSafetyAlertCard(
                                        alert = alert,
                                        onPrimaryLeftAction = {
                                            val targetAction = if (alert.useBlockPrimaryAction) {
                                                SafetyActionStatus.BLOCKED
                                            } else {
                                                SafetyActionStatus.ALLOWED
                                            }
                                            onPerformAction(alert.id, targetAction)
                                        },
                                        onReportAction = {
                                            onPerformAction(alert.id, SafetyActionStatus.REPORTED)
                                        },
                                        onViewDetails = {
                                            onOpenAlertDetails(alert.id)
                                        }
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPrivacySettingsDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacySettingsDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = "Privacy First",
                    tint = ForestGreenPrimary
                )
            },
            title = {
                Text(
                    text = "Privacy-First On-Device AI",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Kids Guard evaluates risk signals locally on the device. Full WhatsApp chat texts and SMS bodies are NEVER displayed or stored in the cloud.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ForestGreenSoft,
                        border = BorderStroke(1.dp, EmeraldProgress.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (state.savedToFirebase) Icons.Rounded.CloudDone else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = ForestGreenPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = state.lastOnDeviceScanLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ForestGreenDeep
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPrivacySettingsDialog = false
                        onRunOnDeviceScan()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    ),
                    modifier = Modifier.testTag("dialog_run_on_device_scan_btn")
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Run Local Scan", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPrivacySettingsDialog = false }) {
                    Text("Close", color = InkSecondary)
                }
            }
        )
    }
}

@Composable
private fun EmptyFilterAlertsCard(message: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "No Alerts",
                tint = EmeraldProgress,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = InkSecondary
            )
        }
    }
}
