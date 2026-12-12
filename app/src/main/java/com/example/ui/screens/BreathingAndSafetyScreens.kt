package com.example.ui.screens

import androidx.activity.compose.BackHandler
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContactEmergency
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BreathingExercise
import com.example.data.EmergencyContact
import com.example.data.WalkSurakshaCatalog
import com.example.ui.components.AccentLeftBorderCard
import com.example.ui.theme.AccentBreathingLightBlue
import com.example.ui.theme.AccentBreathingLightBlueDark
import com.example.ui.theme.AccentBreathingLightBlueSoft
import com.example.ui.theme.AccentSosRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

private enum class BreathPhase(val label: String) {
    IDLE("Ready • Start cheyandi"),
    INHALE("Inhale... (Gaali lopaliki)"),
    HOLD("Hold... (Aapandi)"),
    EXHALE("Exhale... (Gaali bayataki)"),
    POST_HOLD("Hold... (Aapandi)"),
    COMPLETED("Completed! 🎉")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreathingExercisesScreen(
    onExerciseCompleted: (BreathingExercise) -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val exercises = WalkSurakshaCatalog.breathingExercises
    var selectedExercise by remember { mutableStateOf(exercises.first()) }
    var isRunning by remember { mutableStateOf(false) }
    var currentRound by remember { mutableIntStateOf(1) }
    var currentPhase by remember { mutableStateOf(BreathPhase.IDLE) }
    var secondsLeft by remember { mutableIntStateOf(0) }
    var phaseDurationSec by remember { mutableIntStateOf(4) }
    var showCongrats by remember { mutableStateOf(false) }

    val targetScale = when (currentPhase) {
        BreathPhase.INHALE -> 1.0f
        BreathPhase.HOLD -> 1.0f
        BreathPhase.EXHALE -> 0.42f
        BreathPhase.POST_HOLD -> 0.42f
        BreathPhase.COMPLETED -> 0.92f
        BreathPhase.IDLE -> 0.52f
    }

    val circleScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(
            durationMillis = (phaseDurationSec.coerceAtLeast(1)) * 1000,
            easing = LinearEasing
        ),
        label = "breathingCircleScale"
    )

    LaunchedEffect(isRunning, selectedExercise.id) {
        if (!isRunning) return@LaunchedEffect
        showCongrats = false

        for (round in 1..selectedExercise.totalRounds) {
            if (!isRunning) break
            currentRound = round

            // 1. Inhale
            currentPhase = BreathPhase.INHALE
            phaseDurationSec = selectedExercise.inhaleSec
            for (sec in selectedExercise.inhaleSec downTo 1) {
                if (!isRunning) break
                secondsLeft = sec
                delay(1000L)
            }

            // 2. Hold (if > 0)
            if (selectedExercise.holdSec > 0 && isRunning) {
                currentPhase = BreathPhase.HOLD
                phaseDurationSec = selectedExercise.holdSec
                for (sec in selectedExercise.holdSec downTo 1) {
                    if (!isRunning) break
                    secondsLeft = sec
                    delay(1000L)
                }
            }

            // 3. Exhale
            if (isRunning) {
                currentPhase = BreathPhase.EXHALE
                phaseDurationSec = selectedExercise.exhaleSec
                for (sec in selectedExercise.exhaleSec downTo 1) {
                    if (!isRunning) break
                    secondsLeft = sec
                    delay(1000L)
                }
            }

            // 4. Post-Exhale Hold (Box Breathing)
            if (selectedExercise.postHoldSec > 0 && isRunning) {
                currentPhase = BreathPhase.POST_HOLD
                phaseDurationSec = selectedExercise.postHoldSec
                for (sec in selectedExercise.postHoldSec downTo 1) {
                    if (!isRunning) break
                    secondsLeft = sec
                    delay(1000L)
                }
            }
        }

        if (isRunning) {
            isRunning = false
            currentPhase = BreathPhase.COMPLETED
            secondsLeft = 0
            showCongrats = true
            onExerciseCompleted(selectedExercise)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Breathing - Pranayama",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Text(
                            text = "Complete chesi +5 Coins FREE gelavandi",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                    }
                },
                navigationIcon = {
                    Row {
                        IconButton(onClick = onOpenDrawer) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Open menu", tint = PureWhite)
                        }
                        IconButton(onClick = onBack) {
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 3 Exercise Selector Chips/Cards
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        exercises.forEach { exercise ->
                            val isSelected = selectedExercise.id == exercise.id
                            AccentLeftBorderCard(
                                accentColor = AccentBreathingLightBlue,
                                cornerRadius = 16.dp,
                                leftBorderWidth = if (isSelected) 6.dp else 4.dp,
                                onClick = {
                                    isRunning = false
                                    selectedExercise = exercise
                                    currentRound = 1
                                    currentPhase = BreathPhase.IDLE
                                    secondsLeft = 0
                                    showCongrats = false
                                },
                                modifier = Modifier.testTag("breathing_option_${exercise.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 18.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Air,
                                        contentDescription = null,
                                        tint = AccentBreathingLightBlue
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = exercise.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSelected) AccentBreathingLightBlueDark else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = exercise.subtitleTenglish,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            isRunning = false
                                            selectedExercise = exercise
                                            currentRound = 1
                                            currentPhase = BreathPhase.IDLE
                                            secondsLeft = 0
                                            showCongrats = false
                                        },
                                        label = { Text("+5 Coins") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AccentBreathingLightBlue,
                                            selectedLabelColor = PureWhite,
                                            containerColor = AccentBreathingLightBlueSoft,
                                            labelColor = AccentBreathingLightBlueDark
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Animated Breathing Circle Card
                    AccentLeftBorderCard(
                        accentColor = AccentBreathingLightBlue,
                        cornerRadius = 24.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Round $currentRound / ${selectedExercise.totalRounds}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AccentBreathingLightBlueDark
                            )

                            Box(
                                modifier = Modifier
                                    .size(210.dp)
                                    .testTag("breathing_animated_circle"),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val maxR = size.minDimension / 2f
                                    // Outer guide ring
                                    drawCircle(
                                        color = AccentBreathingLightBlueSoft,
                                        radius = maxR * 0.96f
                                    )
                                    // Animated breathing sphere (Inhale = Big, Exhale = Small)
                                    val activeRadius = (maxR * 0.92f) * circleScale
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = if (currentPhase == BreathPhase.EXHALE) {
                                                listOf(AccentBreathingLightBlueDark, AccentBreathingLightBlue)
                                            } else {
                                                listOf(AccentBreathingLightBlue, Color(0xFF4FC3F7))
                                            }
                                        ),
                                        radius = activeRadius
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (isRunning) "${secondsLeft}s" else "${selectedExercise.inhaleSec}s",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = currentPhase.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite
                                    )
                                }
                            }

                            Text(
                                text = "Inhale... Hold... Exhale... follow cheyandi",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Button(
                                onClick = {
                                    if (isRunning) {
                                        isRunning = false
                                        currentPhase = BreathPhase.IDLE
                                        secondsLeft = 0
                                    } else {
                                        showCongrats = false
                                        currentRound = 1
                                        isRunning = true
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("breathing_start_stop_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isRunning) AccentBreathingLightBlueDark else AccentBreathingLightBlue,
                                    contentColor = PureWhite
                                )
                            ) {
                                Icon(
                                    imageVector = if (isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isRunning) "Stop Exercise" else "Start ${selectedExercise.title}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = showCongrats,
                        enter = fadeIn() + scaleIn()
                    ) {
                        AccentLeftBorderCard(
                            accentColor = AccentBreathingLightBlue,
                            cornerRadius = 20.dp,
                            modifier = Modifier.testTag("breathing_congrats_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(AccentBreathingLightBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Congrats! +5 Coins Vachayi 🎉",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AccentBreathingLightBlueDark
                                    )
                                    Text(
                                        text = "${selectedExercise.title} complete! Manasu & body fresh ga undi.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showCongrats) {
                PranayamaConfettiOverlay(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun PranayamaConfettiOverlay(modifier: Modifier = Modifier) {
    val colors = remember {
        listOf(SurakshaGreen, SurakshaOrange, Color(0xFFFFC107), Color(0xFF00C864))
    }
    val items = remember {
        val rng = Random(99)
        List(36) {
            Triple(
                rng.nextFloat(),
                0.45f + rng.nextFloat() * 0.6f,
                colors[it % colors.size]
            )
        }
    }
    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        for (i in 1..75) {
            progress = i / 75f
            delay(28L)
        }
    }
    if (progress < 1f) {
        Canvas(modifier = modifier) {
            val alpha = (1f - progress).coerceIn(0f, 1f)
            items.forEachIndexed { idx, (startX, speed, color) ->
                val x = (startX + 0.04f * sin(progress * 9f + idx)) * size.width
                val y = (speed * progress) * size.height
                val s = 8.dp.toPx()
                rotate(degrees = progress * 240f + idx * 15f, pivot = Offset(x, y)) {
                    drawRect(
                        color = color.copy(alpha = alpha),
                        topLeft = Offset(x, y),
                        size = Size(s, s * 0.65f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyContactsScreen(
    contacts: List<EmergencyContact>,
    statusBannerMessage: String?,
    onSaveContacts: (List<EmergencyContact>) -> Unit,
    initialTabIndex: Int = 0,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember(initialTabIndex) { mutableIntStateOf(initialTabIndex.coerceIn(0, 1)) }
    val snackbarHostState = remember { SnackbarHostState() }
    val draftContacts = remember(contacts) {
        mutableStateListOf<EmergencyContact>().apply {
            val mapped = (1..3).map { slot ->
                contacts.firstOrNull { it.slotIndex == slot } ?: EmergencyContact(slot, "", "")
            }
            addAll(mapped)
        }
    }

    val context = LocalContext.current
    var activePickingSlot by remember { mutableStateOf<Int?>(null) }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri ->
        if (uri != null && activePickingSlot != null) {
            val slot = activePickingSlot!!
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIdx = it.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                    val idIdx = it.getColumnIndex(ContactsContract.Contacts._ID)
                    val hasPhoneIdx = it.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER)

                    val name = if (nameIdx >= 0) it.getString(nameIdx) else ""
                    val id = if (idIdx >= 0) it.getString(idIdx) else ""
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
                                    phone = pc.getString(numIdx).filter { it.isDigit() || it == '+' }
                                }
                            }
                        }
                    }

                    val targetIndex = draftContacts.indexOfFirst { c -> c.slotIndex == slot }
                    if (targetIndex >= 0) {
                        draftContacts[targetIndex] = draftContacts[targetIndex].copy(
                            name = name.take(60),
                            phone = phone.take(13)
                        )
                    }
                }
            }
        }
    }

    val contactPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && activePickingSlot != null) {
            contactPickerLauncher.launch(null)
        }
    }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (selectedTab == 0) "Emergency Contacts" else "TS & AP Emergency",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Text(
                            text = "3 Family SOS • Hospitals • Police • Fire • ACB",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    Row {
                        IconButton(onClick = onOpenDrawer) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Open menu", tint = PureWhite)
                        }
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = PureWhite
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (selectedTab == 0) SurakshaGreen else AccentSosRed
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Unified Tab Switcher: Family 3 SOS Contacts vs TS & AP Nearby Directory
            Surface(
                color = PureWhite,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SurakshaGreenBorder.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            EmergencyUnifiedTabButton(
                                selected = selectedTab == 0,
                                label = "3 Family SOS",
                                icon = Icons.Rounded.ContactEmergency,
                                activeColor = SurakshaGreen,
                                inactiveContainerColor = SurakshaGreenSoft,
                                inactiveContentColor = SurakshaGreenDark,
                                inactiveBorderColor = SurakshaGreenBorder,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_family_sos"),
                                onClick = { selectedTab = 0 }
                            )
                            EmergencyUnifiedTabButton(
                                selected = selectedTab == 1,
                                label = "TS & AP Nearby",
                                icon = Icons.Rounded.Shield,
                                activeColor = AccentSosRed,
                                inactiveContainerColor = AccentSosRed,
                                inactiveContentColor = PureWhite,
                                inactiveBorderColor = AccentSosRed,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_ts_ap_nearby"),
                                onClick = { selectedTab = 1 }
                            )
                        }
                    }
                }
            }

            if (selectedTab == 1) {
                TsApEmergencyDirectoryContent(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AccentLeftBorderCard(
                            accentColor = AccentSosRed,
                            cornerRadius = 16.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 18.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContactEmergency,
                                    contentDescription = null,
                                    tint = AccentSosRed
                                )
                                Text(
                                    text = "SOS press chesinappudu leda phone 3 times shake chesinappudu ee 3 numbers ki location message & AI Telugu call veltundi.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                draftContacts.forEachIndexed { idx, contact ->
                    AccentLeftBorderCard(
                        accentColor = if (contact.phone.length >= 10) SurakshaGreen else AccentSosRed,
                        cornerRadius = 18.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (contact.phone.length >= 10) SurakshaGreen else SurakshaOrange,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Emergency Contact ${contact.slotIndex}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SurakshaGreenDark
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        activePickingSlot = contact.slotIndex
                                        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                                            contactPickerLauncher.launch(null)
                                        } else {
                                            contactPermissionLauncher.launch(android.Manifest.permission.READ_CONTACTS)
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Contacts,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = SurakshaGreenDark
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Google Contacts", style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            OutlinedTextField(
                                value = contact.name,
                                onValueChange = { newName ->
                                    draftContacts[idx] = contact.copy(name = newName)
                                },
                                label = { Text("Name (Peru)") },
                                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("contact_name_${contact.slotIndex}")
                            )

                            OutlinedTextField(
                                value = contact.phone,
                                onValueChange = { newPhone ->
                                    draftContacts[idx] = contact.copy(
                                        phone = newPhone.filter { it.isDigit() || it == '+' }.take(13)
                                    )
                                },
                                label = { Text("Mobile Number") },
                                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("contact_phone_${contact.slotIndex}")
                            )
                        }
                    }
                }

                    Button(
                        onClick = { onSaveContacts(draftContacts.toList()) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_contacts_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurakshaGreen,
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Save 3 Emergency Contacts",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmergencyUnifiedTabButton(
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    activeColor: Color,
    inactiveContainerColor: Color,
    inactiveContentColor: Color,
    inactiveBorderColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) activeColor else inactiveContainerColor,
        shape = RoundedCornerShape(10.dp),
        border = if (selected) null else BorderStroke(1.dp, inactiveBorderColor),
        shadowElevation = if (selected) 3.dp else 0.dp,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) PureWhite else inactiveContentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (selected) PureWhite else inactiveContentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
