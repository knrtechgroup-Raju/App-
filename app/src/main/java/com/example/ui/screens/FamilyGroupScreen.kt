package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppDestination
import com.example.data.FamilySafetyStatus
import com.example.data.LocalizedStrings
import com.example.data.SafetyLocationHelper
import com.example.data.WalkSurakshaUiState
import com.example.ui.components.FamilyMapMarker
import com.example.ui.components.HomeBottomNavigationBar
import com.example.ui.components.LeafletOsmMapView
import com.example.ui.components.SosHoldEmergencyCard
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefBlue
import com.example.ui.theme.RefCanvasBg
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.SurakshaOrangeSoft
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyGroupScreen(
    uiState: WalkSurakshaUiState,
    strings: LocalizedStrings,
    onCreateOrUpdateGroup: (String, String) -> Unit,
    onAddMember: (String, String, String) -> Unit,
    onRemoveMember: (String) -> Unit,
    onToggleFallDetection: (Boolean) -> Unit,
    onTestFallDetection: () -> Unit,
    onTestMissingDetection: () -> Unit,
    onTriggerEmergencyAlertPreview: () -> Unit,
    onMarkAllSafe: () -> Unit,
    onPreviewBirthday: () -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit = {},
    onSosClick: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var groupCodeInput by remember(uiState.familyGroupCode) { mutableStateOf(uiState.familyGroupCode) }
    var groupNameInput by remember(uiState.familyGroupName) { mutableStateOf(uiState.familyGroupName) }
    var memberNameInput by remember { mutableStateOf("") }
    var memberPhoneInput by remember { mutableStateOf("") }
    var memberRelationInput by remember { mutableStateOf("Family") }
    var selectedFamilyTab by remember { mutableStateOf("Live Location") }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    Scaffold(
        containerColor = RefCanvasBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.navigationBarsPadding()) },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = onOpenDrawer,
                        shape = CircleShape,
                        color = SurfaceMuted,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Open menu", tint = InkPrimary, modifier = Modifier.size(20.dp))
                        }
                    }

                    Text(
                        text = "Family",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )

                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = SurfaceMuted,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = InkPrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                // Live Location | Safe Journey Tabs matching reference
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Live Location", "Safe Journey").forEach { tab ->
                        val isSelected = selectedFamilyTab == tab
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedFamilyTab = tab }
                                .padding(top = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) RefBlue else InkSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.5.dp)
                                    .background(if (isSelected) RefBlue else Color(0xFFEDF0F5))
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.FamilyGroup,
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
                .background(RefCanvasBg)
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
                val primaryFamilyOrEmergencyPhone = uiState.familyMembers.firstOrNull { it.phone.isNotBlank() }?.phone
                    ?: uiState.emergencyContacts.firstOrNull { it.phone.isNotBlank() }?.phone

                // 1. Family Live Tracking Map & 30-Min Inactivity Auto-Alert ("Meeru ok na?")
                FamilyLiveTrackingMapCard(
                    members = uiState.familyMembers,
                    familyGroupCode = uiState.familyGroupCode,
                    primaryContactPhone = primaryFamilyOrEmergencyPhone,
                    onTest30MinInactivity = onTestMissingDetection
                )

                // 1b. Hold 3-Second SOS Alert Card
                SosHoldEmergencyCard(
                    onSosTriggered = onSosClick
                )

                // 2. Group Code Card (Create / Share Code Ex FAM1234)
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
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = SurakshaGreen)
                                Text(
                                    text = "Create Family Group",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SurakshaGreenDark
                                )
                            }
                            Surface(color = SurakshaOrangeSoft, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "${uiState.familyMembers.size} / 6 Members",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SurakshaOrange,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = groupCodeInput,
                                onValueChange = { groupCodeInput = it.uppercase().take(12) },
                                label = { Text("Group Code (Ex: FAM1234)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = groupNameInput,
                                onValueChange = { groupNameInput = it.take(40) },
                                label = { Text("Group Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1.2f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onCreateOrUpdateGroup(groupCodeInput, groupNameInput) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("save_family_group_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite)
                            ) {
                                Text("Create / Save Group")
                            }
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(uiState.familyGroupCode))
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Group Code ${uiState.familyGroupCode} copied!")
                                    }
                                    SafetyLocationHelper.launchDirectWhatsApp(
                                        context = context,
                                        message = "Join my Walk & Suraksha Family Safety Group! Code: ${uiState.familyGroupCode}",
                                        phoneNumber = primaryFamilyOrEmergencyPhone,
                                        chooserTitle = "Share Group Code"
                                    )
                                },
                                modifier = Modifier.height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, SurakshaOrange)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = SurakshaOrange, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Share", color = SurakshaOrange)
                            }
                        }
                    }
                }

                // 2. Add Members by Mobile (Max 6)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SurakshaOrangeBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = SurakshaOrange)
                            Text(
                                text = "Add Family Member by Mobile (Max 6)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = memberNameInput,
                                onValueChange = { memberNameInput = it },
                                label = { Text("Name (Ex: Nanna)") },
                                singleLine = true,
                                modifier = Modifier.weight(1.1f)
                            )
                            OutlinedTextField(
                                value = memberRelationInput,
                                onValueChange = { memberRelationInput = it },
                                label = { Text("Relation") },
                                singleLine = true,
                                modifier = Modifier.weight(0.9f)
                            )
                        }

                        OutlinedTextField(
                            value = memberPhoneInput,
                            onValueChange = { memberPhoneInput = it.filter { ch -> ch.isDigit() }.take(10) },
                            label = { Text("10-Digit Mobile Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                onAddMember(memberNameInput, memberPhoneInput, memberRelationInput)
                                if (memberNameInput.trim().length >= 2 && memberPhoneInput.length == 10 && uiState.familyMembers.size < 6) {
                                    memberNameInput = ""
                                    memberPhoneInput = ""
                                }
                            },
                            enabled = uiState.familyMembers.size < 6,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("add_family_member_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (uiState.familyMembers.size >= 6) "Max 6 Members Reached" else "Add Member (${uiState.familyMembers.size}/6)"
                            )
                        }
                    }
                }

                // 3. Family Members Live Status List (Green Dot = Safe, Red Dot = Emergency)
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
                            Text(
                                text = "Family Live Location & Status",
                                style = MaterialTheme.typography.titleMedium,
                                color = SurakshaGreenDark
                            )
                            Text(
                                text = "🟢 Safe  🔴 Emergency",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (uiState.familyMembers.isEmpty()) {
                            Text(
                                text = "Inka members leru. Paina form tho family members add cheyandi.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            uiState.familyMembers.forEach { member ->
                                val isSafe = member.status == FamilySafetyStatus.SAFE
                                val dotColor = if (isSafe) SurakshaGreen else Color(0xFFD32F2F)
                                Surface(
                                    color = if (isSafe) SurakshaGreenSoft else Color(0xFFFFEBEE),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, dotColor.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${member.name} • ${member.relation}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${if (isSafe) "SAFE" else "EMERGENCY"} • ${member.lastUpdatedText}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = dotColor
                                            )
                                            Text(
                                                text = "📱 ${member.phone} • GPS: ${String.format("%.4f", member.latitude)}, ${String.format("%.4f", member.longitude)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { SafetyLocationHelper.launchDialIntent(context, member.phone) }) {
                                            Icon(Icons.Rounded.Call, contentDescription = "Call ${member.name}", tint = SurakshaGreenDark)
                                        }
                                        IconButton(
                                            onClick = {
                                                SafetyLocationHelper.launchDirectWhatsApp(
                                                    context = context,
                                                    message = "${member.name} Live Location: ${member.mapLink}",
                                                    phoneNumber = member.phone,
                                                    chooserTitle = "Member Location"
                                                )
                                            }
                                        ) {
                                            Icon(Icons.Rounded.LocationOn, contentDescription = "Share Location", tint = SurakshaOrange)
                                        }
                                        IconButton(onClick = { onRemoveMember(member.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }

                            if (uiState.familyMembers.any { it.status == FamilySafetyStatus.EMERGENCY }) {
                                OutlinedButton(
                                    onClick = onMarkAllSafe,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, SurakshaGreen)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SurakshaGreen, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reset All to Safe (Green Dot)", color = SurakshaGreenDark)
                                }
                            }
                        }
                    }
                }

                // 4. Fall Detection, Missing Detection, Loud Siren Alert & Birthday Special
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
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = SurakshaGreen)
                                Column {
                                    Text("Fall Detection (10s Timer)", style = MaterialTheme.typography.titleSmall)
                                    Text("Sudden fall detect ayithe 10s tarvata Auto SOS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked = uiState.fallDetectionEnabled,
                                onCheckedChange = onToggleFallDetection,
                                colors = SwitchDefaults.colors(checkedTrackColor = SurakshaGreen)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onTestFallDetection,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("test_fall_detection_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SurakshaOrange)
                            ) {
                                Text("Test Fall 10s", color = SurakshaOrange, style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = onTestMissingDetection,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("test_missing_detection_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SurakshaGreen)
                            ) {
                                Text("2h Missing Check", color = SurakshaGreenDark, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Button(
                            onClick = onTriggerEmergencyAlertPreview,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("test_full_screen_siren_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F), contentColor = PureWhite)
                        ) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Test Loud Siren + Red Alert")
                        }

                        Button(
                            onClick = onPreviewBirthday,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("preview_birthday_gift_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite)
                        ) {
                            Icon(Icons.Rounded.Cake, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Birthday Special: 500 Coins Gift 🎂")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FamilyLiveTrackingMapCard(
    members: List<com.example.data.FamilyMemberUi>,
    familyGroupCode: String,
    primaryContactPhone: String?,
    onTest30MinInactivity: () -> Unit
) {
    val context = LocalContext.current
    var hasLocationPermission by remember {
        mutableStateOf(SafetyLocationHelper.hasLocationPermission(context))
    }
    var geoPermissionDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            SafetyLocationHelper.hasLocationPermission(context)
        hasLocationPermission = granted
        geoPermissionDenied = !granted
    }

    val familyMarkers = remember(members) {
        members.mapIndexed { idx, member ->
            val inIndia = member.latitude in 6.0..38.0 && member.longitude in 68.0..98.0
            val offsetLat = if (idx % 2 == 0) 0.0043 else -0.0039
            val offsetLng = if (idx % 2 == 0) -0.0043 else 0.0053
            val safeLat = if (inIndia) member.latitude else SafetyLocationHelper.KOTHAGUDEM_LAT + offsetLat
            val safeLng = if (inIndia) member.longitude else SafetyLocationHelper.KOTHAGUDEM_LNG + offsetLng
            FamilyMapMarker(
                id = member.id,
                name = member.name,
                relation = member.relation,
                statusLabel = "${member.status.label} • ${member.lastUpdatedText}",
                isEmergency = member.status == FamilySafetyStatus.EMERGENCY,
                latitude = safeLat,
                longitude = safeLng
            )
        }
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.5.dp, SurakshaGreen)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = SurakshaGreen)
                    Text(
                        text = "Family Live Tracking • Kothagudem",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = SurakshaGreenDark
                    )
                }
                Surface(color = SurakshaGreenSoft, shape = RoundedCornerShape(50)) {
                    Text(
                        text = "OSM LIVE 🟢",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SurakshaGreenDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "Bhadradri Kothagudem (${SafetyLocationHelper.KOTHAGUDEM_LAT}, ${SafetyLocationHelper.KOTHAGUDEM_LNG}) lo family members Indu & Sathish live location chudachu!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!hasLocationPermission || geoPermissionDenied) {
                Surface(
                    color = SurakshaOrangeSoft,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SurakshaOrangeBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("family_location_denied_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Location allow cheyandi (Showing Kothagudem map)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Allow", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Interactive Leaflet + OpenStreetMap centered on Bhadradri Kothagudem with family markers
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFEAF4EC))
            ) {
                LeafletOsmMapView(
                    centerLat = SafetyLocationHelper.KOTHAGUDEM_LAT,
                    centerLng = SafetyLocationHelper.KOTHAGUDEM_LNG,
                    defaultZoom = SafetyLocationHelper.KOTHAGUDEM_ZOOM,
                    familyMarkers = familyMarkers,
                    hasLocationPermission = hasLocationPermission,
                    enableWatchPosition = true,
                    autoFollowUser = false,
                    onLocationPermissionDenied = {
                        geoPermissionDenied = true
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("family_leaflet_map")
                )

                Surface(
                    color = PureWhite.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(10.dp),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "🟢 ${members.size} Members • Bhadradri Kothagudem",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SurakshaGreenDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Surface(
                color = SurakshaGreenSoft,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SurakshaGreen.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Group: $familyGroupCode • Dual-Device Siren Sync ON",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SurakshaGreenDark,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Button(
                onClick = {
                    val mapLink = SafetyLocationHelper.resolveCurrentMapLink(context)
                    val msg = SafetyLocationHelper.buildSafeLocationMessage(mapLink)
                    SafetyLocationHelper.launchDirectWhatsApp(
                        context = context,
                        message = msg,
                        phoneNumber = primaryContactPhone,
                        chooserTitle = "Direct WhatsApp Live Location"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("family_direct_whatsapp_location_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Direct WhatsApp Live Location", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }

            // 30-Min Inactivity Auto-Alert Guard
            Surface(
                color = SurakshaOrangeSoft,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SurakshaOrangeBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = SurakshaOrange)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "30-Min Inactivity Guard",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SurakshaOrange
                        )
                        Text(
                            text = "30 min move avvakapothe auto alert: \"Meeru ok na?\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onTest30MinInactivity,
                        colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Test 30m", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
