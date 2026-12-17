package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CarCrash
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.PersonalInjury
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.data.AppDestination
import com.example.data.FallAlertState
import com.example.data.FallCrashDetectionUiState
import com.example.data.FallCrashSensitivity
import com.example.data.SafetyLocationHelper
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

@Composable
fun FallCrashDetectionScreen(
    state: FallCrashDetectionUiState,
    fallAlertState: FallAlertState,
    statusBannerMessage: String? = null,
    onToggleProtection: (Boolean) -> Unit,
    onToggleFallDetection: (Boolean) -> Unit,
    onToggleCrashDetection: (Boolean) -> Unit,
    onSelectSensitivity: (FallCrashSensitivity) -> Unit,
    onRefreshLocation: () -> Unit,
    onAddContact: (name: String, relation: String, phone: String, isPrimary: Boolean) -> Unit,
    onTestFallDetection: () -> Unit,
    onTestCrashDetection: () -> Unit,
    onHoldSos3Sec: () -> Unit,
    onDismissBanner: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSensorSettingsDialog by remember { mutableStateOf(false) }
    var showAddContactDialog by remember { mutableStateOf(false) }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = { FallCrashBottomNavBar(onNavigate = onNavigate) },
        containerColor = ForestGreenDeep
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(ForestGreenDeep, ForestGreenPrimary, ForestGreenMid, ForestGreenDeep)
                    )
                )
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
            ) {
                FallCrashHeader(
                    onBack = onBack,
                    onSettingsClick = { showSensorSettingsDialog = true }
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProtectionActiveCard(
                        protectionActive = state.protectionActive,
                        allSensorsOn = state.allSensorsOn,
                        onToggleProtection = onToggleProtection
                    )

                    FallAndCrashToggleRow(
                        fallEnabled = state.fallDetectionEnabled,
                        crashEnabled = state.crashDetectionEnabled,
                        onToggleFall = onToggleFallDetection,
                        onToggleCrash = onToggleCrashDetection
                    )

                    SosAutoAlertCard(
                        fallAlertState = fallAlertState,
                        autoAlertSeconds = state.autoAlertSeconds,
                        onPreviewAutoAlert = onTestFallDetection
                    )

                    DetectionSensitivityCard(
                        selectedSensitivity = state.sensitivity,
                        onSelectSensitivity = onSelectSensitivity
                    )

                    FallCrashLiveLocationCard(
                        state = state,
                        onRefreshLocation = onRefreshLocation,
                        onShareLocation = {
                            val mapsLink = SafetyLocationHelper.buildGoogleMapsLocationLink(
                                latitude = state.liveLatitude,
                                longitude = state.liveLongitude
                            )
                            val msg = "📍 WalkSuraksha Live Location (${state.liveLocationLabel}):\n$mapsLink\n24x7 Fall & Crash Protection is active."
                            SafetyLocationHelper.launchWhatsAppOrShare(
                                context = context,
                                message = msg,
                                chooserTitle = "Share Live Location"
                            )
                        }
                    )

                    FallCrashEmergencyContactsCard(
                        contacts = state.contacts,
                        onCallContact = { contact ->
                            SafetyLocationHelper.launchDialIntent(context, contact.phone)
                        },
                        onMessageContact = { contact ->
                            val mapsLink = SafetyLocationHelper.buildGoogleMapsLocationLink(
                                latitude = state.liveLatitude,
                                longitude = state.liveLongitude
                            )
                            val msg = "Hi ${contact.name}, I'm sharing my live safety location from WalkSuraksha (${state.liveLocationLabel}):\n$mapsLink"
                            SafetyLocationHelper.launchDirectWhatsApp(
                                context = context,
                                message = msg,
                                phoneNumber = contact.phone,
                                chooserTitle = "Message ${contact.name}"
                            )
                        },
                        onManageContacts = { onNavigate(AppDestination.EmergencyContacts) },
                        onAddContactClick = { showAddContactDialog = true }
                    )

                    HoldForSosBottomButton(
                        onHoldSos3Sec = onHoldSos3Sec,
                        onShortTapHint = {
                            scope.launch {
                                snackbarHostState.showSnackbar("Hold SOS button for 3 seconds to send Instant Alert.")
                            }
                        }
                    )

                    SideSafetyFeatureInfoCardsSection(
                        recentEvents = state.recentEvents,
                        savedToFirebase = state.savedToFirebase
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }

    if (showSensorSettingsDialog) {
        SensorDiagnosticsAndTestDialog(
            state = state,
            onTestFall = {
                showSensorSettingsDialog = false
                onTestFallDetection()
            },
            onTestCrash = {
                showSensorSettingsDialog = false
                onTestCrashDetection()
            },
            onDismiss = { showSensorSettingsDialog = false }
        )
    }

    if (showAddContactDialog) {
        AddFallCrashContactDialog(
            onConfirmAdd = { name, relation, phone, isPrimary ->
                showAddContactDialog = false
                onAddContact(name, relation, phone, isPrimary)
            },
            onDismiss = { showAddContactDialog = false }
        )
    }
}

@Composable
private fun SensorDiagnosticsAndTestDialog(
    state: FallCrashDetectionUiState,
    onTestFall: () -> Unit,
    onTestCrash: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Sensors,
                    contentDescription = null,
                    tint = ForestGreenPrimary
                )
                Text(
                    text = "Sensors & 30s SOS Test",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Live hardware sensors continuously monitor sudden free-falls, hard impacts, and vehicle crashes using Accelerometer + Gyroscope + GPS.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ForestGreenSoft,
                    border = BorderStroke(1.dp, EmeraldProgress.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SensorStatusRow("Accelerometer", state.hasAccelerometer)
                        SensorStatusRow("Gyroscope", state.hasGyroscope)
                        SensorStatusRow("Live GPS Link", state.gpsActive, icon = Icons.Rounded.GpsFixed)
                    }
                }

                Text(
                    text = "Test the 30-second Vibration + Loud Alarm + 'Are You OK?' popup:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )

                Button(
                    onClick = onTestFall,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dialog_test_fall_button")
                ) {
                    Icon(Icons.Rounded.PersonalInjury, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simulate Sudden Fall (30s SOS)", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onTestCrash,
                    border = BorderStroke(1.2.dp, Color(0xFFF97316)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC2410C)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dialog_test_crash_button")
                ) {
                    Icon(Icons.Rounded.CarCrash, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simulate Vehicle Crash (30s SOS)", fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = ForestGreenPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun SensorStatusRow(
    label: String,
    active: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Rounded.CheckCircle
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) EmeraldProgress else InkSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = InkPrimary
            )
        }
        Text(
            text = if (active) "Active" else "Fallback Ready",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = ForestGreenPrimary
        )
    }
}

@Composable
private fun AddFallCrashContactDialog(
    onConfirmAdd: (name: String, relation: String, phone: String, isPrimary: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("Family") }
    var phone by remember { mutableStateOf("") }
    var isPrimary by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = "Add Emergency Contact",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_fall_contact_name_input")
                )
                OutlinedTextField(
                    value = relation,
                    onValueChange = { relation = it },
                    label = { Text("Relation (e.g. Wife, Son, Mother)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_fall_contact_relation_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Mobile Number (+91...)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_fall_contact_phone_input")
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isPrimary,
                        onCheckedChange = { isPrimary = it }
                    )
                    Text(
                        text = "Set as Primary Auto-Call Contact",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmAdd(name, relation, phone, isPrimary) },
                enabled = name.isNotBlank() && phone.filter { it.isDigit() }.length >= 6,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LimeBright,
                    contentColor = LimeDeepInk
                ),
                modifier = Modifier.testTag("confirm_add_fall_contact_button")
            ) {
                Text("Save Contact", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = InkSecondary)
            }
        }
    )
}
