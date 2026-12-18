package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDestination
import com.example.data.MedicationDoseStatus
import com.example.data.MedicationItem
import com.example.data.WalkSurakshaUiState
import com.example.ui.WalkSurakshaViewModel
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

private val ScreenCanvasMint = Color(0xFFF4F8F5)

@Composable
fun MedicationReminderScreen(
    uiState: WalkSurakshaUiState,
    viewModel: WalkSurakshaViewModel,
    onNavigate: (AppDestination) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showAddDialog by remember { mutableStateOf(false) }
    var showAlertsDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var selectedMedicineForDetails by remember { mutableStateOf<MedicationItem?>(null) }
    var showAllExpanded by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val statusBanner = uiState.statusBannerMessage
    LaunchedEffect(statusBanner) {
        if (!statusBanner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBanner)
            viewModel.clearStatusMessage()
        }
    }

    val meds = uiState.medications
    val takenCount = meds.count { it.status == MedicationDoseStatus.TAKEN }
    val missedCount = meds.count { it.status == MedicationDoseStatus.MISSED }
    val nextUpcomingMed = meds.firstOrNull { it.status == MedicationDoseStatus.UPCOMING }
        ?: meds.firstOrNull { it.status == MedicationDoseStatus.MISSED }
    val nextDoseLabel = nextUpcomingMed?.time ?: "All Done"
    val nextAlarmMed = meds.firstOrNull { it.status == MedicationDoseStatus.UPCOMING && it.alarmEnabled }
        ?: nextUpcomingMed
    val displayedMeds = if (showAllExpanded || meds.size <= 4) meds else meds.take(4)
    val todayDateLabel = remember { formatMedicineHeaderDate() }
    val nextRemainingLabel = remember(nextAlarmMed?.time) {
        computeTimeRemainingForNextDose(nextAlarmMed?.time)
    }

    Scaffold(
        containerColor = ScreenCanvasMint,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            MedicationBottomNavBar(onNavigate = onNavigate)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ScreenCanvasMint)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Dark Green Top Hero + Overlapping Stats Card
                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(276.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(ForestGreenDeep, ForestGreenPrimary)
                                    )
                                )
                        ) {
                            MedicationBackgroundDecorOverlay()
                        }

                        Column(modifier = Modifier.fillMaxWidth()) {
                            MedicationReminderTopBar(
                                hasUnreadAlerts = missedCount > 0,
                                onBack = onBack,
                                onAlertsClick = { showAlertsDialog = true },
                                onSettingsClick = { showSettingsDialog = true }
                            )

                            MedicationHeroHeader(
                                dateLabel = todayDateLabel,
                                takenCount = takenCount,
                                totalCount = meds.size
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            MedicationStatsRowCard(
                                takenCount = takenCount,
                                missedCount = missedCount,
                                nextDoseTime = nextDoseLabel
                            )
                        }
                    }
                }

                // Doctor Prescription Safety Disclaimer (strict medical safety)
                item {
                    MedicationDoctorDisclaimerStrip()
                }

                // Section Title Row: Today's Medicines + See All >
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Medicines",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            ),
                            color = InkPrimary
                        )

                        Row(
                            modifier = Modifier
                                .clickable { showAllExpanded = !showAllExpanded }
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                .testTag("medicine_see_all_btn"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (showAllExpanded && meds.size > 4) "Show Less" else "See All",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                ),
                                color = Color(0xFF2E8B57)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color(0xFF2E8B57),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (meds.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, Color(0xFFE1ECE4))
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "No medicines added yet",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Tap '+ Add Medicine' below to add the schedule prescribed by your doctor.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(displayedMeds, key = { it.id }) { med ->
                        MedicationScheduleCard(
                            medication = med,
                            onActionClick = { viewModel.toggleMedication(med.id) },
                            onBellToggle = { viewModel.toggleMedicationAlarm(med.id) },
                            onCardClick = { selectedMedicineForDetails = med }
                        )
                    }
                }

                // Next Alarm Dark Green Gradient Card
                item {
                    Spacer(modifier = Modifier.height(2.dp))
                    MedicationNextAlarmCard(
                        nextMedicine = nextAlarmMed,
                        timeRemainingText = nextRemainingLabel,
                        masterAlarmEnabled = uiState.medicineAlarmMasterEnabled,
                        onToggleMasterAlarm = { enabled ->
                            viewModel.toggleMedicineAlarmMaster(enabled)
                        }
                    )
                }

                // Big Lime Green "+ Add Medicine" CTA
                item {
                    Spacer(modifier = Modifier.height(2.dp))
                    AddMedicineCtaSection(onAddClick = { showAddDialog = true })
                }
            }
        }
    }

    if (showAddDialog) {
        AddPrescribedMedicineDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, dose, quantity, time, foodTiming, frequency, alarmOn ->
                viewModel.addMedication(
                    medicineName = name,
                    dosage = dose,
                    quantity = quantity,
                    time = time,
                    foodTiming = foodTiming,
                    frequency = frequency,
                    alarmEnabled = alarmOn
                )
                showAddDialog = false
            }
        )
    }

    if (showAlertsDialog) {
        val missedList = meds.filter { it.status == MedicationDoseStatus.MISSED }
        AlertDialog(
            onDismissRequest = { showAlertsDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = if (missedList.isNotEmpty()) RefCoralRed else ForestGreenPrimary
                    )
                    Text("Medicine Alerts & Follow-ups")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (missedList.isEmpty()) {
                        Text(
                            text = "No missed doses right now! Keep following your doctor's schedule to earn +10 Coins per taken dose.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        missedList.forEach { missed ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RefCoralSoft,
                                border = BorderStroke(1.dp, RefCoralRed.copy(alpha = 0.25f))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${missed.medicineName} (${missed.time})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = RefCoralRed
                                    )
                                    Text(
                                        text = "${missed.dosage} • ${missed.quantity} • ${missed.foodTiming}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                viewModel.toggleMedication(missed.id)
                                                showAlertsDialog = false
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = LimeBright,
                                                contentColor = LimeDeepInk
                                            )
                                        ) {
                                            Text("Take Now (+10 Coins)", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                viewModel.triggerMissedMedicine15MinReminder(missed, notifyNow = true)
                                                showAlertsDialog = false
                                            }
                                        ) {
                                            Text("Remind 15m")
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Text(
                        text = "Take medicines only as prescribed by your doctor.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForestGreenPrimary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAlertsDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Medicine Reminder Settings") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Master Alarm Notifications",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Alert at exact dose time & after 15 mins if missed",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        Switch(
                            checked = uiState.medicineAlarmMasterEnabled,
                            onCheckedChange = { viewModel.toggleMedicineAlarmMaster(it) }
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.triggerMissedMedicine15MinReminder(notifyNow = true)
                            showSettingsDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Schedule & Test 15-Min Missed Alert")
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ForestGreenSoft
                    ) {
                        Text(
                            text = "Take medicines only as prescribed by your doctor. WalkSuraksha never suggests medicines or dosages.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForestGreenDeep,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Done")
                }
            }
        )
    }

    selectedMedicineForDetails?.let { detailMed ->
        val liveMed = meds.firstOrNull { it.id == detailMed.id } ?: detailMed
        AlertDialog(
            onDismissRequest = { selectedMedicineForDetails = null },
            title = { Text(liveMed.medicineName, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${liveMed.dosage} • ${liveMed.quantity}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = ForestGreenPrimary
                    )
                    Text(
                        text = "Time: ${liveMed.time} • ${liveMed.foodTiming}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Schedule: ${liveMed.frequency} • Status: ${liveMed.status.label}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Take medicines only as prescribed by your doctor.",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
            },
            confirmButton = {
                if (liveMed.status != MedicationDoseStatus.TAKEN) {
                    Button(
                        onClick = {
                            viewModel.toggleMedication(liveMed.id)
                            selectedMedicineForDetails = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LimeBright,
                            contentColor = LimeDeepInk
                        )
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mark Taken (+10 Coins)", fontWeight = FontWeight.Bold)
                    }
                } else {
                    TextButton(onClick = { selectedMedicineForDetails = null }) {
                        Text("Done")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteMedication(liveMed.id)
                        selectedMedicineForDetails = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = RefCoralRed)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Remove")
                }
            }
        )
    }
}

@Composable
private fun AddPrescribedMedicineDialog(
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        dose: String,
        quantity: String,
        time: String,
        foodTiming: String,
        frequency: String,
        alarmEnabled: Boolean
    ) -> Unit
) {
    var medName by remember { mutableStateOf("") }
    var medDose by remember { mutableStateOf("") }
    var medQuantity by remember { mutableStateOf("1 Tablet") }
    var medTime by remember { mutableStateOf("8:00 AM") }
    var foodTiming by remember { mutableStateOf("After Food") }
    var daysFrequency by remember { mutableStateOf("Daily") }
    var alarmEnabled by remember { mutableStateOf(true) }

    val quantityChoices = listOf("1 Tablet", "1 Capsule", "2 Tablets", "5 ml")
    val timeChoices = listOf("8:00 AM", "9:00 AM", "2:00 PM", "8:00 PM")
    val foodChoices = listOf("Before Food", "After Food", "With Water", "After Breakfast", "After Dinner")
    val dayChoices = listOf("Daily", "Weekly")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MedicalServices,
                    contentDescription = null,
                    tint = ForestGreenPrimary
                )
                Text("Add Prescribed Medicine", fontWeight = FontWeight.ExtraBold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ForestGreenSoft,
                    border = BorderStroke(1.dp, Color(0xFFB7DEC4))
                ) {
                    Text(
                        text = "Take medicines only as prescribed by your doctor. Enter exact prescribed details only.",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ForestGreenDeep,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                OutlinedTextField(
                    value = medName,
                    onValueChange = { medName = it },
                    label = { Text("Medicine Name (as prescribed)") },
                    placeholder = { Text("Enter prescribed medicine") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_med_name_input")
                )

                OutlinedTextField(
                    value = medDose,
                    onValueChange = { medDose = it },
                    label = { Text("Dose (as on prescription)") },
                    placeholder = { Text("e.g., 500 mg, 10 mg") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_med_dose_input")
                )

                Text("Quantity", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quantityChoices.forEach { qty ->
                        FilterChip(
                            selected = medQuantity == qty,
                            onClick = { medQuantity = qty },
                            label = { Text(qty) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LimeBright,
                                selectedLabelColor = LimeDeepInk
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = medTime,
                    onValueChange = { medTime = it },
                    label = { Text("Reminder Time") },
                    leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    timeChoices.forEach { t ->
                        FilterChip(
                            selected = medTime == t,
                            onClick = { medTime = t },
                            label = { Text(t) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestGreenSoft,
                                selectedLabelColor = ForestGreenDeep
                            )
                        )
                    }
                }

                Text("Before / After Food", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    foodChoices.forEach { option ->
                        FilterChip(
                            selected = foodTiming == option,
                            onClick = { foodTiming = option },
                            label = { Text(option) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LimeBright,
                                selectedLabelColor = LimeDeepInk
                            )
                        )
                    }
                }

                Text("Days", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    dayChoices.forEach { freq ->
                        FilterChip(
                            selected = daysFrequency == freq,
                            onClick = { daysFrequency = freq },
                            label = { Text(freq) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestGreenPrimary,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Alarm ON / OFF", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = if (alarmEnabled) "Alarm & 15m missed alert active" else "Alarm muted",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    Switch(
                        checked = alarmEnabled,
                        onCheckedChange = { alarmEnabled = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = ForestGreenPrimary)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (medName.isNotBlank()) {
                        onSave(
                            medName,
                            medDose.ifBlank { "As prescribed" },
                            medQuantity,
                            medTime,
                            foodTiming,
                            daysFrequency,
                            alarmEnabled
                        )
                    }
                },
                enabled = medName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LimeBright,
                    contentColor = LimeDeepInk
                ),
                modifier = Modifier.testTag("save_medicine_btn")
            ) {
                Text("Save", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
