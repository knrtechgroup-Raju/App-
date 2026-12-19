package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.provider.ContactsContract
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Path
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AppDestination
import com.example.data.EmergencyContact
import com.example.data.SafetyLocationHelper
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

@Composable
fun EmergencyContactsScreen(
    contacts: List<EmergencyContact>,
    locationSharingDuringSos: Boolean = true,
    statusBannerMessage: String? = null,
    onSaveContacts: (List<EmergencyContact>) -> Unit,
    onToggleLocationSharing: (Boolean) -> Unit = {},
    onSosHold3SecondsComplete: () -> Unit = {},
    onDismissBanner: () -> Unit = {},
    onNavigate: (AppDestination) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<EmergencyContact?>(null) }
    var pickedContactName by remember { mutableStateOf<String?>(null) }
    var pickedContactPhone by remember { mutableStateOf<String?>(null) }
    var showSafetyAlertsDialog by remember { mutableStateOf(false) }
    var showSosDispatchedDialog by remember { mutableStateOf(false) }
    var lastSosMapsLink by remember { mutableStateOf("") }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri ->
        if (uri != null) {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIdx = it.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                    val idIdx = it.getColumnIndex(ContactsContract.Contacts._ID)
                    val hasPhoneIdx = it.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER)
                    val name = if (nameIdx >= 0) it.getString(nameIdx).orEmpty() else ""
                    val id = if (idIdx >= 0) it.getString(idIdx).orEmpty() else ""
                    val hasPhone = if (hasPhoneIdx >= 0) it.getInt(hasPhoneIdx) else 0
                    var phone = ""
                    if (hasPhone > 0 && id.isNotBlank()) {
                        val pCur = context.contentResolver.query(
                            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                            null,
                            ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
                            arrayOf(id),
                            null
                        )
                        pCur?.use { pc ->
                            if (pc.moveToFirst()) {
                                val numIdx = pc.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                                if (numIdx >= 0) {
                                    phone = pc.getString(numIdx).filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' }
                                }
                            }
                        }
                    }
                    pickedContactName = name.take(50)
                    pickedContactPhone = phone.take(18)
                }
            }
        }
    }

    val contactPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            contactPickerLauncher.launch(null)
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Contacts permission is optional — you can enter the number manually.")
            }
        }
    }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    val displayContacts = contacts.take(5)

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            EmergencyContactsBottomNavBar(
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onRewardsClick = { onNavigate(AppDestination.Reward) },
                onInsuranceClick = { onNavigate(AppDestination.InsurancePlans) },
                onProfileClick = { onNavigate(AppDestination.Account) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Top Bar: Back, Title "Emergency Contacts" + "Your safety. Our priority.", Bell + Shield
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = CircleShape,
                            color = PureWhite,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("emergency_back_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = ForestGreenDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Emergency Contacts",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = PureWhite,
                                maxLines = 1
                            )
                            Text(
                                text = "Your safety. Our priority.",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                color = LimeAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            // Bell with red dot
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { showSafetyAlertsDialog = true }
                                    .testTag("emergency_bell_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = "SOS Alerts",
                                        tint = PureWhite,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 1.dp, y = (-1).dp)
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEF4444))
                                    )
                                }
                            }

                            // Shield + Icon (opens 24x7 Nearby Hospitals/Police directory)
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { onNavigate(AppDestination.TsApEmergencyDirectory) }
                                    .testTag("emergency_shield_directory_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.HealthAndSafety,
                                    contentDescription = "Nearby Hospitals & Police Directory",
                                    tint = PureWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    // SOS Card with 3s Hold -> SMS + WhatsApp + Google Maps Link + Auto Call Primary
                    EmergencySosHeroCard(
                        locationSharingOn = locationSharingDuringSos,
                        onToggleLocationSharing = onToggleLocationSharing,
                        onSosHold3SecondsComplete = {
                            lastSosMapsLink = SafetyLocationHelper.resolveCurrentGoogleMapsLink(context)
                            showSosDispatchedDialog = true
                            onSosHold3SecondsComplete()
                        },
                        onShortTapHint = {
                            scope.launch {
                                snackbarHostState.showSnackbar("Hold SOS button for 3 seconds to send Live Location & call Primary Contact.")
                            }
                        }
                    )

                    // Quick Emergency Numbers (108, 112, 101)
                    QuickEmergencyNumbersSection(
                        onDialNumber = { number ->
                            SafetyLocationHelper.launchDialIntent(context, number)
                        }
                    )

                    // My Emergency Contacts Section Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "My Emergency Contacts",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = PureWhite
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF14593E),
                            border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "${displayContacts.size} of 5 Added",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = LimeAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // White Rounded Contacts List Card
                    EmergencyContactCardList(
                        contacts = displayContacts,
                        onCallContact = { contact ->
                            SafetyLocationHelper.launchDialIntent(context, contact.phone)
                        },
                        onMessageContact = { contact ->
                            val mapsLink = SafetyLocationHelper.resolveCurrentGoogleMapsLink(context)
                            val msg = SafetyLocationHelper.buildEmergencySosWithGoogleMapsMessage(
                                locationSharingOn = locationSharingDuringSos,
                                googleMapsLink = mapsLink
                            )
                            SafetyLocationHelper.launchDirectWhatsApp(
                                context = context,
                                message = msg,
                                phoneNumber = contact.phone,
                                chooserTitle = "Message ${contact.name}"
                            )
                        },
                        onSetPrimary = { selected ->
                            val updated = displayContacts.map { c ->
                                val isTarget = c.slotIndex == selected.slotIndex && c.name == selected.name
                                val baseRelation = c.relation
                                    .replace(" • Primary Contact", "", ignoreCase = true)
                                    .trim()
                                    .ifBlank { "Family" }
                                c.copy(
                                    isPrimary = isTarget,
                                    relation = if (isTarget) "$baseRelation • Primary Contact" else baseRelation
                                )
                            }
                            onSaveContacts(updated)
                        },
                        onEditContact = { target ->
                            editingContact = target
                            pickedContactName = null
                            pickedContactPhone = null
                            showAddEditDialog = true
                        },
                        onSendSmsToContact = { target ->
                            val mapsLink = SafetyLocationHelper.resolveCurrentGoogleMapsLink(context)
                            val msg = SafetyLocationHelper.buildEmergencySosWithGoogleMapsMessage(
                                locationSharingOn = locationSharingDuringSos,
                                googleMapsLink = mapsLink
                            )
                            SafetyLocationHelper.launchSmsIntent(context, listOf(target), msg)
                        },
                        onDeleteContact = { target ->
                            val remaining = displayContacts
                                .filterNot { it.slotIndex == target.slotIndex && it.name == target.name }
                                .mapIndexed { idx, c -> c.copy(slotIndex = idx + 1) }
                            val withPrimary = if (remaining.isNotEmpty() && remaining.none { it.isPrimary }) {
                                remaining.mapIndexed { idx, c -> if (idx == 0) c.copy(isPrimary = true) else c }
                            } else {
                                remaining
                            }
                            onSaveContacts(withPrimary)
                        }
                    )

                    // Lime Green Button: "+ Add Emergency Contact" + "Add family member or friend" + Arrow >
                    val addBtnShape = RoundedCornerShape(50)
                    Surface(
                        shape = addBtnShape,
                        shadowElevation = 6.dp,
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(addBtnShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFB5E96F), Color(0xFF9AD955), Color(0xFF83CA3F))
                                )
                            )
                            .clickable {
                                if (displayContacts.size >= 5) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Maximum 5 emergency contacts allowed. Tap a contact to edit or remove one.")
                                    }
                                } else {
                                    editingContact = null
                                    pickedContactName = null
                                    pickedContactPhone = null
                                    showAddEditDialog = true
                                }
                            }
                            .testTag("add_emergency_contact_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF3EA748)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Add Emergency Contact",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ForestGreenDeep
                                )
                                Text(
                                    text = "Add family member or friend",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestGreenDeep.copy(alpha = 0.85f)
                                )
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = ForestGreenDeep,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // Light Green Safety Tip Card matching reference image
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFE9F6E5),
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.dp, Color(0xFFCDE7C6)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("emergency_safety_tip_card")
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Canvas(
                                modifier = Modifier
                                    .matchParentSize()
                            ) {
                                val leafPath = Path().apply {
                                    moveTo(size.width * 0.96f, size.height * 0.90f)
                                    cubicTo(
                                        size.width * 0.90f, size.height * 0.88f,
                                        size.width * 0.89f, size.height * 0.68f,
                                        size.width * 0.98f, size.height * 0.62f
                                    )
                                    cubicTo(
                                        size.width * 0.99f, size.height * 0.76f,
                                        size.width * 0.98f, size.height * 0.85f,
                                        size.width * 0.96f, size.height * 0.90f
                                    )
                                    close()
                                }
                                drawPath(leafPath, color = Color(0xFFA7DC92).copy(alpha = 0.52f))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFD6EED4)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.HealthAndSafety,
                                        contentDescription = "Safety Tip",
                                        tint = Color(0xFF1F7A38),
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Safety Tip",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = ForestGreenDeep
                                    )
                                    Text(
                                        text = "Keep at least 2 contacts active and allow location access for faster help.",
                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }

    if (showAddEditDialog) {
        AddEditEmergencyContactDialog(
            initialContact = editingContact,
            onPickPhoneContact = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                    contactPickerLauncher.launch(null)
                } else {
                    contactPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                }
            },
            pickedName = pickedContactName,
            pickedPhone = pickedContactPhone,
            onClearPickedContact = {
                pickedContactName = null
                pickedContactPhone = null
            },
            onSave = { name, relation, phone, isPrimary ->
                val target = editingContact
                val baseList = if (target != null) {
                    displayContacts.map { c ->
                        if (c.slotIndex == target.slotIndex && c.name == target.name) {
                            c.copy(name = name, relation = relation, phone = phone, isPrimary = isPrimary)
                        } else {
                            c
                        }
                    }
                } else {
                    displayContacts + EmergencyContact(
                        slotIndex = displayContacts.size + 1,
                        name = name,
                        phone = phone,
                        relation = relation,
                        isPrimary = isPrimary || displayContacts.isEmpty()
                    )
                }

                // Ensure single primary contact if user marked this one as Primary
                val normalized = if (isPrimary) {
                    val matchIndex = if (target != null) {
                        baseList.indexOfFirst { it.slotIndex == target.slotIndex }
                    } else {
                        baseList.lastIndex
                    }
                    baseList.mapIndexed { idx, item ->
                        if (idx == matchIndex) {
                            item.copy(isPrimary = true)
                        } else {
                            item.copy(
                                isPrimary = false,
                                relation = item.relation.replace(" • Primary Contact", "", ignoreCase = true).trim()
                            )
                        }
                    }
                } else {
                    baseList
                }

                onSaveContacts(normalized.take(5))
                showAddEditDialog = false
                editingContact = null
            },
            onDismiss = {
                showAddEditDialog = false
                editingContact = null
            }
        )
    }

    if (showSafetyAlertsDialog) {
        AlertDialog(
            onDismissRequest = { showSafetyAlertsDialog = false },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "3s SOS Auto-Dispatch Active",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep
                )
            },
            text = {
                Text(
                    text = "Holding the Red SOS button for 3 seconds sends your Google Maps live location via SMS & WhatsApp to all ${displayContacts.size} emergency contacts and calls your primary contact automatically.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = { showSafetyAlertsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDeep, contentColor = PureWhite)
                ) {
                    Text("Got It")
                }
            }
        )
    }

    if (showSosDispatchedDialog) {
        val primary = displayContacts.firstOrNull { it.isPrimary } ?: displayContacts.firstOrNull()
        val sosMessage = SafetyLocationHelper.buildEmergencySosWithGoogleMapsMessage(
            locationSharingOn = locationSharingDuringSos,
            googleMapsLink = lastSosMapsLink.ifBlank { SafetyLocationHelper.resolveCurrentGoogleMapsLink(context) }
        )
        AlertDialog(
            onDismissRequest = { showSosDispatchedDialog = false },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "SOS Alert Triggered",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFFB91C1C)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "SMS & WhatsApp alert prepared for ${displayContacts.size} contacts with your live Google Maps location, and dialing ${primary?.name ?: "Primary Contact"}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary
                    )
                    OutlinedButton(
                        onClick = {
                            if (displayContacts.isNotEmpty()) {
                                SafetyLocationHelper.launchSmsIntent(context, displayContacts, sosMessage)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sos_dialog_sms_all_button")
                    ) {
                        Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Open SMS to All Contacts")
                    }
                    OutlinedButton(
                        onClick = {
                            SafetyLocationHelper.launchDirectWhatsApp(
                                context = context,
                                message = sosMessage,
                                phoneNumber = primary?.phone,
                                chooserTitle = "Send SOS via WhatsApp"
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sos_dialog_whatsapp_button")
                    ) {
                        Text("Open WhatsApp Alert")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        SafetyLocationHelper.launchDialIntent(context, primary?.phone ?: "112")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626), contentColor = PureWhite),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Call Primary")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSosDispatchedDialog = false },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Close")
                }
            }
        )
    }
}
