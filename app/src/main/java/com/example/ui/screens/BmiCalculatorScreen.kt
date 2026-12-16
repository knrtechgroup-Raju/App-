package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AppDestination
import com.example.data.BmiRecord
import com.example.data.FirebaseManager
import com.example.ui.components.WalkingManWithLeavesLogo
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

private val ReferenceDefaultBmiHistory = listOf(
    BmiRecord(
        id = "ref_1",
        heightCm = 172f,
        weightKg = 68f,
        bmiValue = 23.0f,
        category = "Normal",
        adviceTenglish = "Maintain this with daily walking and balanced diet.",
        date = "12 Apr 2025",
        gender = "Male",
        age = 28
    ),
    BmiRecord(
        id = "ref_2",
        heightCm = 171f,
        weightKg = 69f,
        bmiValue = 23.6f,
        category = "Normal",
        adviceTenglish = "Maintain this with daily walking and balanced diet.",
        date = "15 Mar 2025",
        gender = "Male",
        age = 28
    ),
    BmiRecord(
        id = "ref_3",
        heightCm = 170f,
        weightKg = 70f,
        bmiValue = 24.2f,
        category = "Normal",
        adviceTenglish = "Maintain this with daily walking and balanced diet.",
        date = "10 Feb 2025",
        gender = "Male",
        age = 28
    )
)

@Composable
fun BmiCalculatorScreen(
    statusBannerMessage: String?,
    bmiHistory: List<BmiRecord> = emptyList(),
    isSignedIn: Boolean = false,
    onSaveBmiRecord: (Float, Float, Float, String, String, String, Int, Float, Float) -> Unit,
    onAuthUpdated: () -> Unit = {},
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onNavigate: (AppDestination) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedGender by remember { mutableStateOf("Male") }
    var heightInput by remember { mutableStateOf("172") }
    var weightInput by remember { mutableStateOf("68") }
    var ageInput by remember { mutableStateOf("28") }

    var currentBmi by remember { mutableFloatStateOf(23.0f) }
    var goalMin by remember { mutableFloatStateOf(22.0f) }
    var goalMax by remember { mutableFloatStateOf(24.9f) }

    var showAllHistory by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }

    val displayedHistory = remember(bmiHistory) {
        if (bmiHistory.isNotEmpty()) {
            bmiHistory + ReferenceDefaultBmiHistory.filter { ref ->
                bmiHistory.none { it.date == ref.date && it.bmiValue == ref.bmiValue }
            }
        } else {
            ReferenceDefaultBmiHistory
        }
    }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    val bmiMeta = resolveBmiMeta(currentBmi)

    Scaffold(
        containerColor = ForestGreenDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            BmiBottomNavBar(
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onToolsClick = { /* Already on BMI Tools screen */ },
                onRewardsClick = { onNavigate(AppDestination.Reward) },
                onProfileClick = { onNavigate(AppDestination.Account) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ForestGreenDeep, ForestGreenMid, ForestGreenPrimary, ForestGreenDeep)
                    )
                )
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Bar + Walk & Suraksha RevInsure Brand Header
                    BmiTopHeaderBar(
                        onBack = onBack,
                        onInfoClick = { showInfoDialog = true },
                        onSettingsClick = { onNavigate(AppDestination.Settings) },
                        onLogoClick = onOpenDrawer
                    )

                    // White Input Card
                    BmiInputCard(
                        selectedGender = selectedGender,
                        heightInput = heightInput,
                        weightInput = weightInput,
                        ageInput = ageInput,
                        onGenderSelect = { selectedGender = it },
                        onHeightChange = { heightInput = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                        onWeightChange = { weightInput = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                        onAgeChange = { ageInput = it.filter { c -> c.isDigit() }.take(3) },
                        onCalculateClick = {
                            val h = heightInput.toFloatOrNull() ?: 172f
                            val w = weightInput.toFloatOrNull() ?: 68f
                            val age = (ageInput.toIntOrNull() ?: 28).coerceIn(5, 120)
                            if (h in 50f..260f && w in 10f..350f) {
                                val heightM = h / 100f
                                val computed = w / (heightM * heightM)
                                currentBmi = computed
                                val meta = resolveBmiMeta(computed)
                                val categoryToSave = if (meta.shortCategory == "Healthy") "Normal" else meta.shortCategory
                                onSaveBmiRecord(
                                    h,
                                    w,
                                    computed,
                                    categoryToSave,
                                    meta.description,
                                    selectedGender,
                                    age,
                                    goalMin,
                                    goalMax
                                )
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Enter valid height (50-260 cm) and weight (10-350 kg).")
                                }
                            }
                        }
                    )

                    // White Result Card (Circular 4-color Gauge + Healthy Badge + Linear Scale Bar)
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = PureWhite,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bmi_result_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BmiCircularGauge(bmi = currentBmi)

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = bmiMeta.badgeColor
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = PureWhite,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = bmiMeta.shortCategory,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = PureWhite
                                            )
                                        }
                                    }

                                    Text(
                                        text = bmiMeta.headline,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            lineHeight = 19.sp
                                        ),
                                        color = ForestGreenDeep
                                    )

                                    Text(
                                        text = bmiMeta.description,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp
                                        ),
                                        color = InkSecondary
                                    )

                                    Surface(
                                        onClick = { onNavigate(AppDestination.WalkAndRun) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFEDF9EC),
                                        border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.65f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Eco,
                                                contentDescription = null,
                                                tint = BmiNormalGreen,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = bmiMeta.stepMotivation,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = ForestGreenDeep,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = ForestGreenDeep,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            BmiColourScaleBar(bmi = currentBmi)
                        }
                    }

                    // Bottom 2 Cards (Health Tips + Your Goal Couple Walking Card)
                    BmiBottomFeatureRow(
                        goalMin = goalMin,
                        goalMax = goalMax,
                        onSetGoalClick = { showGoalDialog = true }
                    )

                    // BMI History Section (Firebase synced)
                    BmiHistorySection(
                        records = displayedHistory,
                        showAll = showAllHistory,
                        isSignedIn = isSignedIn,
                        onToggleViewAll = { showAllHistory = !showAllHistory },
                        onSignInForSyncClick = {
                            FirebaseManager.onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = {
                                    onAuthUpdated()
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Signed in! Your BMI history now syncs to Firebase.")
                                    }
                                },
                                onAuthError = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }

    if (showGoalDialog) {
        BmiSetGoalDialog(
            currentMin = goalMin,
            currentMax = goalMax,
            onDismiss = { showGoalDialog = false },
            onSaveGoal = { newMin, newMax ->
                goalMin = newMin
                goalMax = newMax
                showGoalDialog = false
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "Goal BMI updated to ${String.format(java.util.Locale.US, "%.1f", newMin)} - ${String.format(java.util.Locale.US, "%.1f", newMax)}"
                    )
                }
            }
        )
    }

    if (showInfoDialog) {
        BmiInfoDialog(onDismiss = { showInfoDialog = false })
    }
}

@Composable
private fun BmiTopHeaderBar(
    onBack: () -> Unit,
    onInfoClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = PureWhite.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .testTag("bmi_back_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "BMI Calculator",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = PureWhite,
                    maxLines = 1
                )
                Text(
                    text = "Know Your Health. Know Your Status.",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = LimeAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onInfoClick,
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .testTag("bmi_info_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "BMI Information",
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Surface(
                    onClick = onSettingsClick,
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .testTag("bmi_settings_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings",
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Compact Walk & Suraksha RevInsure row + "Every Step. More Rewards." badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onLogoClick)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WalkingManWithLeavesLogo(modifier = Modifier.size(34.dp))
                Column {
                    Text(
                        text = "Walk & Suraksha",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = PureWhite
                    )
                    Text(
                        text = "RevInsure",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                        color = LimeAccent
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp, topEnd = 6.dp, bottomEnd = 6.dp),
                color = LimeAccent,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Every Step.",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
                        color = LimeDeepInk
                    )
                    Text(
                        text = "More Rewards.",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
                        color = LimeDeepInk
                    )
                }
            }
        }
    }
}

@Composable
private fun BmiInputCard(
    selectedGender: String,
    heightInput: String,
    weightInput: String,
    ageInput: String,
    onGenderSelect: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onCalculateClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Segmented Male / Female Toggle
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFF1F5F2),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val isMale = selectedGender == "Male"
                    Surface(
                        onClick = { onGenderSelect("Male") },
                        shape = RoundedCornerShape(50),
                        color = if (isMale) ForestGreenDeep else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("bmi_gender_male")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Male,
                                contentDescription = null,
                                tint = if (isMale) PureWhite else ForestGreenDeep,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Male",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isMale) PureWhite else ForestGreenDeep
                            )
                        }
                    }

                    val isFemale = selectedGender == "Female"
                    Surface(
                        onClick = { onGenderSelect("Female") },
                        shape = RoundedCornerShape(50),
                        color = if (isFemale) ForestGreenDeep else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("bmi_gender_female")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Female,
                                contentDescription = null,
                                tint = Color(0xFFEC4899),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Female",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isFemale) PureWhite else InkPrimary
                            )
                        }
                    }
                }
            }

            // 2 Boxes side-by-side: Height & Weight
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricBoxInput(
                    icon = Icons.Rounded.Straighten,
                    label = "Height",
                    unit = "cm",
                    value = heightInput,
                    onValueChange = onHeightChange,
                    testTagName = "bmi_height_input",
                    modifier = Modifier.weight(1f)
                )
                MetricBoxInput(
                    icon = Icons.Rounded.MonitorWeight,
                    label = "Weight",
                    unit = "kg",
                    value = weightInput,
                    onValueChange = onWeightChange,
                    testTagName = "bmi_weight_input",
                    modifier = Modifier.weight(1f)
                )
            }

            // Age Row
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF8FBF9),
                border = BorderStroke(1.dp, Color(0xFFDCE8E0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = ForestGreenDeep,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Age",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = InkPrimary
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BasicTextField(
                            value = ageInput,
                            onValueChange = onAgeChange,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            cursorBrush = SolidColor(ForestGreenDeep),
                            textStyle = TextStyle(
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ForestGreenDeep,
                                textAlign = TextAlign.End
                            ),
                            modifier = Modifier
                                .width(54.dp)
                                .testTag("bmi_age_input")
                        )
                        Text(
                            text = "Years",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }
            }

            // Big Lime Green Gradient Button "Calculate BMI ->"
            val btnShape = RoundedCornerShape(50)
            Surface(
                shape = btnShape,
                shadowElevation = 4.dp,
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(btnShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(LimeAccent, LimeBright, Color(0xFF7FD14C))
                        )
                    )
                    .clickable(onClick = onCalculateClick)
                    .testTag("calculate_bmi_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Calculate,
                            contentDescription = null,
                            tint = ForestGreenDeep,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Calculate BMI",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = ForestGreenDeep
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(ForestGreenDeep),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Calculate",
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBoxInput(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    unit: String,
    value: String,
    onValueChange: (String) -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF8FBF9),
        border = BorderStroke(1.dp, Color(0xFFDCE8E0)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                        tint = ForestGreenDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                }
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    cursorBrush = SolidColor(ForestGreenDeep),
                    textStyle = TextStyle(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ForestGreenDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag(testTagName)
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = InkSecondary,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }

            HorizontalDivider(color = Color(0xFFCEE0D4), thickness = 1.dp)
        }
    }
}
