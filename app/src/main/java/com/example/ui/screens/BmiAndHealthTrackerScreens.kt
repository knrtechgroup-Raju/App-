package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BmiRecord
import com.example.data.BpSugarRecord
import com.example.data.LocalizedStrings
import com.example.ui.components.AccentLeftBorderCard
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BmiCalculatorScreen(
    statusBannerMessage: String?,
    onSaveBmiRecord: (Float, Float, Float, String, String) -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val snackbarHostState = remember { SnackbarHostState() }
    var heightInput by remember { mutableStateOf("170") }
    var weightInput by remember { mutableStateOf("70") }

    var lastBmi by remember { mutableStateOf(24.2f) }
    var lastCategory by remember { mutableStateOf("Normal Weight (Arogyamga unnaru)") }
    var lastAdvice by remember { mutableStateOf("Mee BMI normal range lo undi. Roju 30 mins walk & healthy food continue cheyandi!") }
    var hasCalculated by remember { mutableStateOf(false) }

    val savedHistory = remember {
        mutableStateListOf(
            BmiRecord("1", 170f, 70f, 24.2f, "Normal Weight", "Arogyamga unnaru!", "Yesterday"),
            BmiRecord("2", 168f, 72f, 25.5f, "Overweight", "Konchem weight thagginchali.", "3 Days Ago")
        )
    }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = "BMI Calculator", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        Text(text = "Body Mass Index • +5 Coins Reward", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.9f))
                    }
                },
                navigationIcon = {
                    Row {
                        IconButton(onClick = onOpenDrawer) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Menu", tint = PureWhite)
                        }
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = PureWhite)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurakshaGreen)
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
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Input Card
                AccentLeftBorderCard(
                    accentColor = SurakshaGreen,
                    cornerRadius = 18.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Scale, contentDescription = null, tint = SurakshaGreen)
                            Text(
                                text = "Enter Height & Weight (Mee Enthu & Bhaarsh)",
                                style = MaterialTheme.typography.titleMedium,
                                color = SurakshaGreenDark
                            )
                        }

                        OutlinedTextField(
                            value = heightInput,
                            onValueChange = { heightInput = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Height in cm (Ex: 170)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bmi_height_input")
                        )

                        OutlinedTextField(
                            value = weightInput,
                            onValueChange = { weightInput = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Weight in kg (Ex: 70)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bmi_weight_input")
                        )

                        Button(
                            onClick = {
                                val h = heightInput.toFloatOrNull() ?: 170f
                                val w = weightInput.toFloatOrNull() ?: 70f
                                if (h > 50f && w > 10f) {
                                    val heightM = h / 100f
                                    val bmi = w / (heightM * heightM)
                                    val cat = when {
                                        bmi < 18.5f -> "Underweight (Bhaaram Takkuva)"
                                        bmi < 25f -> "Normal Weight (Arogyamga Unnaru)"
                                        bmi < 30f -> "Overweight (Konchem Bhaaram Ekkuva)"
                                        else -> "Obese (Bhaaram Chala Ekkuva)"
                                    }
                                    val adv = when {
                                        bmi < 18.5f -> "Pushtikarana aahara tinnandi. Healthy proteins & dry fruits add cheyandi!"
                                        bmi < 25f -> "Super! Mee BMI normal range lo undi. Roju walk & proper diet continue cheyandi."
                                        bmi < 30f -> "Roju 45 mins brisk walk cheyandi & fast food tagginchandi."
                                        else -> "Doctor ki chupinchandi, regular walk & strict diet follow avvandi."
                                    }
                                    lastBmi = bmi
                                    lastCategory = cat
                                    lastAdvice = adv
                                    hasCalculated = true
                                    savedHistory.add(0, BmiRecord(System.currentTimeMillis().toString(), h, w, bmi, cat, adv, "Just Now"))
                                    onSaveBmiRecord(h, w, bmi, cat, adv)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("calculate_bmi_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite)
                        ) {
                            Icon(Icons.Rounded.Calculate, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Calculate BMI & Earn +5 Coins",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                // Result Card
                if (hasCalculated || lastBmi > 0f) {
                    val badgeColor = when {
                        lastBmi in 18.5f..24.9f -> SurakshaGreen
                        lastBmi < 18.5f -> SurakshaOrange
                        else -> Color(0xFFE53935)
                    }
                    AccentLeftBorderCard(
                        accentColor = badgeColor,
                        cornerRadius = 18.dp,
                        modifier = Modifier.testTag("bmi_result_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = badgeColor.copy(alpha = 0.15f),
                                    shape = CircleShape
                                ) {
                                    Box(modifier = Modifier.size(54.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            text = String.format("%.1f", lastBmi),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = badgeColor
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "BMI Result: ${String.format("%.1f", lastBmi)}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = badgeColor
                                    )
                                    Text(
                                        text = lastCategory,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Text(
                                text = lastAdvice,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // History Section
                Text(
                    text = "Previous BMI History",
                    style = MaterialTheme.typography.titleSmall,
                    color = SurakshaOrange,
                    modifier = Modifier.padding(top = 8.dp)
                )

                savedHistory.forEach { rec ->
                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SurakshaGreenSoft),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "BMI ${String.format("%.1f", rec.bmiValue)} • ${rec.category}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SurakshaGreenDark
                                )
                                Text(
                                    text = "Height: ${rec.heightCm.toInt()} cm, Weight: ${rec.weightKg.toInt()} kg • ${rec.date}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SurakshaGreen)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BpSugarTrackerScreen(
    statusBannerMessage: String?,
    onSaveBpSugarRecord: (Int, Int, Int, String, String) -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val snackbarHostState = remember { SnackbarHostState() }
    var systolicInput by remember { mutableStateOf("120") }
    var diastolicInput by remember { mutableStateOf("80") }
    var sugarInput by remember { mutableStateOf("100") }

    var lastBpStatus by remember { mutableStateOf("Normal BP (120/80 mmHg)") }
    var lastSugarStatus by remember { mutableStateOf("Normal Blood Sugar (100 mg/dL)") }
    var hasLogged by remember { mutableStateOf(false) }

    val savedHistory = remember {
        mutableStateListOf(
            BpSugarRecord("1", 120, 80, 98, "Normal BP", "Normal Sugar", "Yesterday"),
            BpSugarRecord("2", 132, 86, 115, "Prehypertension (High)", "Prediabetes", "3 Days Ago")
        )
    }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = "BP & Sugar Tracker", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        Text(text = "Blood Pressure & Blood Sugar • +5 Coins", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.9f))
                    }
                },
                navigationIcon = {
                    Row {
                        IconButton(onClick = onOpenDrawer) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Menu", tint = PureWhite)
                        }
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = PureWhite)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurakshaGreen)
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
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Input Form Card
                AccentLeftBorderCard(
                    accentColor = SurakshaOrange,
                    cornerRadius = 18.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.MonitorHeart, contentDescription = null, tint = SurakshaOrange)
                            Text(
                                text = "Log BP & Blood Sugar (Rakta Potu & Sarkaru)",
                                style = MaterialTheme.typography.titleMedium,
                                color = SurakshaGreenDark
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = systolicInput,
                                onValueChange = { systolicInput = it.filter { c -> c.isDigit() } },
                                label = { Text("Systolic (Ex: 120)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("bp_systolic_input")
                            )
                            OutlinedTextField(
                                value = diastolicInput,
                                onValueChange = { diastolicInput = it.filter { c -> c.isDigit() } },
                                label = { Text("Diastolic (Ex: 80)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("bp_diastolic_input")
                            )
                        }

                        OutlinedTextField(
                            value = sugarInput,
                            onValueChange = { sugarInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Blood Sugar mg/dL (Ex: 100)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sugar_input")
                        )

                        Button(
                            onClick = {
                                val sys = systolicInput.toIntOrNull() ?: 120
                                val dia = diastolicInput.toIntOrNull() ?: 80
                                val sug = sugarInput.toIntOrNull() ?: 100

                                val bpStat = when {
                                    sys < 120 && dia < 80 -> "Normal BP (Sureshtam)"
                                    sys in 120..129 && dia < 80 -> "Elevated BP (Konchem Jagratha)"
                                    sys in 130..139 || dia in 80..89 -> "High Stage 1 BP (Doctor ki chupinchandi)"
                                    else -> "High Stage 2 BP / Urgent (Aarogyam Meduku)"
                                }

                                val sugarStat = when {
                                    sug < 100 -> "Normal Fasting Sugar"
                                    sug in 100..125 -> "Prediabetes (Sugar Konchem Ekkuva)"
                                    else -> "Diabetes / High Sugar (Sugar Jagratha)"
                                }

                                lastBpStatus = bpStat
                                lastSugarStatus = sugarStat
                                hasLogged = true
                                savedHistory.add(0, BpSugarRecord(System.currentTimeMillis().toString(), sys, dia, sug, bpStat, sugarStat, "Just Now"))
                                onSaveBpSugarRecord(sys, dia, sug, bpStat, sugarStat)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("save_bp_sugar_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite)
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Save Record & Earn +5 Coins",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                // Result Card
                if (hasLogged) {
                    AccentLeftBorderCard(
                        accentColor = SurakshaGreen,
                        cornerRadius = 18.dp,
                        modifier = Modifier.testTag("bp_sugar_result_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Latest Check Evaluation",
                                style = MaterialTheme.typography.titleSmall,
                                color = SurakshaGreenDark
                            )
                            Text(
                                text = "• Blood Pressure: $lastBpStatus",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "• Blood Sugar: $lastSugarStatus",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Roju walk chesthe BP & Sugar control lo untayi!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // History List
                Text(
                    text = "BP & Sugar History Logs",
                    style = MaterialTheme.typography.titleSmall,
                    color = SurakshaOrange,
                    modifier = Modifier.padding(top = 8.dp)
                )

                savedHistory.forEach { rec ->
                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SurakshaGreenSoft),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "BP: ${rec.systolic}/${rec.diastolic} mmHg • Sugar: ${rec.bloodSugarMgDl} mg/dL",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SurakshaGreenDark
                                )
                                Text(
                                    text = "${rec.bpStatus} | ${rec.sugarStatus} • ${rec.date}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SurakshaGreen)
                        }
                    }
                }
            }
        }
    }
}
