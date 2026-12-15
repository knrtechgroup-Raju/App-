package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.BpSugarRecord
import com.example.ui.components.BpSugarFoodAndDietSection
import com.example.ui.components.BpSugarTrendChartSection
import com.example.ui.components.HomeBottomNavigationBar
import com.example.ui.theme.AccentWaterBlue
import com.example.ui.theme.AccentWaterBlueSoft
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenBorder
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
import com.example.ui.theme.RefCoralRed
import com.example.ui.theme.RefCoralSoft
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefGoldCardBg
import com.example.ui.theme.RefGoldInk
import com.example.ui.theme.RefOrange
import com.example.ui.theme.RefOrangeDark

private enum class BpSugarTopSection(val label: String) {
    OVERVIEW("BP & Sugar"),
    CHARTS("D/W/M Charts"),
    DIET("Food & Diet")
}

private enum class SugarMealContext(val label: String, val subtitle: String) {
    FASTING("Fasting", "Fasting - Before Breakfast"),
    AFTER_MEAL("After Meal", "After Meal - 2 hrs Post Meal")
}

private data class BpSugarDayPoint(
    val day: String,
    val systolic: Int,
    val diastolic: Int,
    val sugarMgDl: Int
)

@Composable
fun BpSugarTrackerScreen(
    coins: Int = 145,
    statusBannerMessage: String?,
    onSaveBpSugarRecord: (Int, Int, Int, String, String) -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    var selectedSection by remember { mutableStateOf(BpSugarTopSection.OVERVIEW) }
    var systolicInput by remember { mutableStateOf("120") }
    var diastolicInput by remember { mutableStateOf("80") }
    var sugarInput by remember { mutableStateOf("98") }
    var mealContext by remember { mutableStateOf(SugarMealContext.FASTING) }

    var activeSystolic by remember { mutableIntStateOf(120) }
    var activeDiastolic by remember { mutableIntStateOf(80) }
    var activeSugar by remember { mutableIntStateOf(98) }
    var activeMealContext by remember { mutableStateOf(SugarMealContext.FASTING) }

    val savedHistory = remember {
        mutableStateListOf(
            BpSugarRecord("1", 120, 80, 98, "Normal", "Normal", "Today, 8:30 AM"),
            BpSugarRecord("2", 132, 84, 112, "Slightly High", "Normal", "Yesterday, 9:10 PM")
        )
    }

    val weeklyTrend = remember(activeSystolic, activeDiastolic, activeSugar) {
        listOf(
            BpSugarDayPoint("Mon", 118, 78, 94),
            BpSugarDayPoint("Tue", 126, 82, 108),
            BpSugarDayPoint("Wed", 122, 80, 102),
            BpSugarDayPoint("Thu", 116, 76, 92),
            BpSugarDayPoint("Fri", 124, 81, 105),
            BpSugarDayPoint("Sat", 121, 79, 99),
            BpSugarDayPoint("Sun", activeSystolic, activeDiastolic, activeSugar)
        )
    }

    val bpBadge = remember(activeSystolic, activeDiastolic) {
        when {
            activeSystolic < 90 || activeDiastolic < 60 -> "Low" to RefOrangeDark
            activeSystolic <= 129 && activeDiastolic <= 84 -> "Normal" to ForestGreenPrimary
            else -> "High" to RefCoralRed
        }
    }

    val sugarBadge = remember(activeSugar, activeMealContext) {
        val highThreshold = if (activeMealContext == SugarMealContext.FASTING) 100 else 140
        when {
            activeSugar < 70 -> "Low" to RefOrangeDark
            activeSugar <= highThreshold -> "Normal" to ForestGreenPrimary
            else -> "High" to RefCoralRed
        }
    }

    val latestRecord = savedHistory.firstOrNull() ?: BpSugarRecord("default", activeSystolic, activeDiastolic, activeSugar)

    Scaffold(
        containerColor = ForestGreenDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.BpSugarTracker,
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
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ForestGreenDeep, ForestGreenMid, ForestGreenPrimary, ForestGreenDeep)
                    )
                )
                .padding(innerPadding)
        ) {
            // Subtle emerald & lime ambient glow
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(LimeAccent.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.15f),
                        radius = size.width * 0.55f
                    ),
                    center = Offset(size.width * 0.25f, size.height * 0.15f),
                    radius = size.width * 0.55f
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
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Top Bar: "BP & Sugar Tracker" + "Stay in Control, Stay Protected"
                    BpSugarHeaderBar(
                        coins = coins,
                        onBack = onBack,
                        onOpenDrawer = onOpenDrawer
                    )

                    // Sleek Section Switch Pill (BP & Sugar | D/W/M Charts | Food & Diet)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.22f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            BpSugarTopSection.entries.forEach { tab ->
                                val isSelected = selectedSection == tab
                                Surface(
                                    onClick = { selectedSection = tab },
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) LimeAccent else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .testTag("bp_sugar_section_${tab.name.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = if (isSelected) LimeDeepInk else PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    when (selectedSection) {
                        BpSugarTopSection.OVERVIEW -> {
                            // 2. Two Big White Cards Side by Side: BP 120/80 mmHg | Sugar 98 mg/dL
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Card 1: Blood Pressure
                                BpStatusSideCard(
                                    systolic = activeSystolic,
                                    diastolic = activeDiastolic,
                                    statusText = bpBadge.first,
                                    statusColor = bpBadge.second,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("bp_summary_card")
                                )

                                // Card 2: Blood Sugar
                                SugarStatusSideCard(
                                    sugarMgDl = activeSugar,
                                    statusText = sugarBadge.first,
                                    statusColor = sugarBadge.second,
                                    mealSubtitle = activeMealContext.subtitle,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("sugar_summary_card")
                                )
                            }

                            // 3. Add Reading Form Card + Lime Green "Save Reading" Button
                            AddBpSugarReadingCard(
                                systolicInput = systolicInput,
                                diastolicInput = diastolicInput,
                                sugarInput = sugarInput,
                                mealContext = mealContext,
                                onSystolicChange = { systolicInput = it.filter { c -> c.isDigit() }.take(3) },
                                onDiastolicChange = { diastolicInput = it.filter { c -> c.isDigit() }.take(3) },
                                onSugarChange = { sugarInput = it.filter { c -> c.isDigit() }.take(3) },
                                onMealContextChange = { mealContext = it },
                                onSaveClick = {
                                    val sys = (systolicInput.toIntOrNull() ?: 120).coerceIn(70, 220)
                                    val dia = (diastolicInput.toIntOrNull() ?: 80).coerceIn(40, 140)
                                    val sug = (sugarInput.toIntOrNull() ?: 98).coerceIn(45, 450)

                                    activeSystolic = sys
                                    activeDiastolic = dia
                                    activeSugar = sug
                                    activeMealContext = mealContext

                                    val bpStat = when {
                                        sys < 90 || dia < 60 -> "Low"
                                        sys <= 129 && dia <= 84 -> "Normal"
                                        else -> "High"
                                    }
                                    val highSugarLimit = if (mealContext == SugarMealContext.FASTING) 100 else 140
                                    val sugarStat = when {
                                        sug < 70 -> "Low"
                                        sug <= highSugarLimit -> "Normal"
                                        else -> "High"
                                    }

                                    savedHistory.add(
                                        0,
                                        BpSugarRecord(
                                            id = System.currentTimeMillis().toString(),
                                            systolic = sys,
                                            diastolic = dia,
                                            bloodSugarMgDl = sug,
                                            bpStatus = bpStat,
                                            sugarStatus = "$sugarStat (${mealContext.label})",
                                            date = "Just Now"
                                        )
                                    )
                                    onSaveBpSugarRecord(sys, dia, sug, bpStat, sugarStat)
                                }
                            )

                            // 4. 7-Day Trend Graph: BP Red Line, Sugar Orange Line (Mon to Sun)
                            BpSugarSevenDayDualLineChartCard(points = weeklyTrend)

                            // 5. Healthy Tip Card: "Track daily for better control & rewards!"
                            BpSugarHealthyTipCard()

                            // 6. Recent Readings List Card
                            BpSugarRecentReadingsCard(history = savedHistory)
                        }

                        BpSugarTopSection.CHARTS -> {
                            BpSugarTrendChartSection(history = savedHistory)
                        }

                        BpSugarTopSection.DIET -> {
                            BpSugarFoodAndDietSection(
                                latestSystolic = latestRecord.systolic,
                                latestDiastolic = latestRecord.diastolic,
                                latestSugarMgDl = latestRecord.bloodSugarMgDl
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun BpSugarHeaderBar(
    coins: Int,
    onBack: () -> Unit,
    onOpenDrawer: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = PureWhite.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.24f)),
                modifier = Modifier
                    .size(44.dp)
                    .testTag("bp_sugar_back_button")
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

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "BP & Sugar Tracker",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Stay in Control, Stay Protected",
                    style = MaterialTheme.typography.labelMedium,
                    color = LimeAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = PureWhite.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, RefGold.copy(alpha = 0.7f)),
                modifier = Modifier.height(36.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(RefGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stars,
                            contentDescription = null,
                            tint = ForestGreenDeep,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                    Text(
                        text = "$coins",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = PureWhite
                    )
                }
            }

            Surface(
                onClick = onOpenDrawer,
                shape = CircleShape,
                color = PureWhite.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.24f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Menu",
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BpStatusSideCard(
    systolic: Int,
    diastolic: Int,
    statusText: String,
    statusColor: Color,
    modifier: Modifier = Modifier
) {
    val sliderRatio = ((systolic - 80f) / 80f).coerceIn(0.05f, 0.95f)
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.65f)),
        shadowElevation = 5.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(RefCoralSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "Blood Pressure",
                        tint = RefCoralRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "Blood Pressure",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$systolic/$diastolic",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = ForestGreenDeep
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "mmHg",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = InkSecondary,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = statusColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = statusColor
                    )
                }
            }

            Text(
                text = "Systolic $systolic, Diastolic $diastolic",
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            RangeIndicatorSliderBar(
                markerRatio = sliderRatio,
                colors = listOf(RefOrange, EmeraldProgress, RefCoralRed)
            )
        }
    }
}

@Composable
private fun SugarStatusSideCard(
    sugarMgDl: Int,
    statusText: String,
    statusColor: Color,
    mealSubtitle: String,
    modifier: Modifier = Modifier
) {
    val sliderRatio = ((sugarMgDl - 55f) / 145f).coerceIn(0.05f, 0.95f)
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.65f)),
        shadowElevation = 5.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AccentWaterBlueSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = "Blood Sugar",
                        tint = AccentWaterBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "Blood Sugar",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$sugarMgDl",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = ForestGreenDeep
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "mg/dL",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = InkSecondary,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = statusColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = statusColor
                    )
                }
            }

            Text(
                text = mealSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            RangeIndicatorSliderBar(
                markerRatio = sliderRatio,
                colors = listOf(AccentWaterBlue, EmeraldProgress, RefOrange)
            )
        }
    }
}

@Composable
private fun RangeIndicatorSliderBar(
    markerRatio: Float,
    colors: List<Color>
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
        ) {
            val barHeight = 5.dp.toPx()
            val yCenter = size.height / 2f
            drawRoundRect(
                brush = Brush.horizontalGradient(colors),
                topLeft = Offset(0f, yCenter - barHeight / 2f),
                size = Size(size.width, barHeight),
                cornerRadius = CornerRadius(barHeight, barHeight)
            )
            val markerX = (size.width * markerRatio).coerceIn(6.dp.toPx(), size.width - 6.dp.toPx())
            drawCircle(
                color = ForestGreenDeep,
                radius = 5.5.dp.toPx(),
                center = Offset(markerX, yCenter)
            )
            drawCircle(
                color = PureWhite,
                radius = 2.6.dp.toPx(),
                center = Offset(markerX, yCenter)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("Low", "Normal", "High").forEach { lbl ->
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                    color = InkSecondary
                )
            }
        }
    }
}

@Composable
private fun AddBpSugarReadingCard(
    systolicInput: String,
    diastolicInput: String,
    sugarInput: String,
    mealContext: SugarMealContext,
    onSystolicChange: (String) -> Unit,
    onDiastolicChange: (String) -> Unit,
    onSugarChange: (String) -> Unit,
    onMealContextChange: (SugarMealContext) -> Unit,
    onSaveClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.65f)),
        shadowElevation = 5.dp,
        modifier = Modifier.fillMaxWidth()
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
                    Icon(
                        imageVector = Icons.Rounded.MonitorHeart,
                        contentDescription = null,
                        tint = ForestGreenPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Add Reading",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = RefGoldCardBg
                ) {
                    Text(
                        text = "+5 Coins",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = RefGoldInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Systolic + Diastolic inputs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = systolicInput,
                    onValueChange = onSystolicChange,
                    label = { Text("Systolic (mmHg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestGreenPrimary,
                        unfocusedBorderColor = ForestGreenBorder,
                        focusedLabelColor = ForestGreenPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bp_systolic_input")
                )

                OutlinedTextField(
                    value = diastolicInput,
                    onValueChange = onDiastolicChange,
                    label = { Text("Diastolic (mmHg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestGreenPrimary,
                        unfocusedBorderColor = ForestGreenBorder,
                        focusedLabelColor = ForestGreenPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bp_diastolic_input")
                )
            }

            // Blood Sugar input
            OutlinedTextField(
                value = sugarInput,
                onValueChange = onSugarChange,
                label = { Text("Blood Sugar (mg/dL)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ForestGreenPrimary,
                    unfocusedBorderColor = ForestGreenBorder,
                    focusedLabelColor = ForestGreenPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sugar_input")
            )

            // Fasting / After Meal Toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ForestGreenSoft,
                border = BorderStroke(1.dp, ForestGreenBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sugar_meal_toggle")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SugarMealContext.entries.forEach { option ->
                        val isSelected = mealContext == option
                        Surface(
                            onClick = { onMealContextChange(option) },
                            shape = RoundedCornerShape(11.dp),
                            color = if (isSelected) ForestGreenPrimary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalDining,
                                    contentDescription = null,
                                    tint = if (isSelected) LimeAccent else InkSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) PureWhite else ForestGreenDeep
                                )
                            }
                        }
                    }
                }
            }

            // Lime Green Button: "Save Reading"
            Surface(
                shape = RoundedCornerShape(50),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(listOf(LimeAccent, LimeBright))
                    )
                    .clickable(onClick = onSaveClick)
                    .testTag("save_bp_sugar_button"),
                color = Color.Transparent
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = LimeDeepInk,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save Reading",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = LimeDeepInk
                    )
                }
            }
        }
    }
}

@Composable
private fun BpSugarSevenDayDualLineChartCard(
    points: List<BpSugarDayPoint>
) {
    var selectedIdx by remember { mutableIntStateOf(points.lastIndex.coerceAtLeast(0)) }
    val activePoint = points.getOrElse(selectedIdx) { points.last() }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.65f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bp_sugar_7day_trend_card")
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
                    Icon(
                        imageVector = Icons.Rounded.ShowChart,
                        contentDescription = null,
                        tint = ForestGreenPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "7-Day Trend Graph",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ForestGreenSoft,
                    border = BorderStroke(1.dp, ForestGreenBorder)
                ) {
                    Text(
                        text = "${activePoint.day}: ${activePoint.systolic}/${activePoint.diastolic} • ${activePoint.sugarMgDl}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = ForestGreenDeep,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Legend: BP Red line & Sugar Orange line
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(RefCoralRed)
                    )
                    Text(
                        text = "BP (Red Line)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = RefCoralRed
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(RefOrange)
                    )
                    Text(
                        text = "Sugar (Orange Line)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = RefOrangeDark
                    )
                }
            }

            // Dual Line Canvas Graph (Mon to Sun)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .semantics {
                            contentDescription = "7-Day trend graph showing Blood Pressure in red and Sugar in orange from Mon to Sun"
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val minVal = 70f
                    val maxVal = 160f

                    fun mapY(v: Int): Float {
                        val norm = ((v - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                        return h - (norm * h)
                    }

                    // Horizontal dashed reference grid lines
                    listOf(80, 110, 140).forEach { gridVal ->
                        val gy = mapY(gridVal)
                        drawLine(
                            color = ForestGreenBorder.copy(alpha = 0.6f),
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        )
                    }

                    if (points.size > 1) {
                        val bpCoords = points.mapIndexed { idx, p ->
                            Offset((idx / (points.size - 1).toFloat()) * w, mapY(p.systolic))
                        }
                        val sugarCoords = points.mapIndexed { idx, p ->
                            Offset((idx / (points.size - 1).toFloat()) * w, mapY(p.sugarMgDl))
                        }

                        // Sugar Orange Curve + Soft Fill
                        val sugarCurve = Path()
                        val sugarFill = Path()
                        sugarCoords.forEachIndexed { idx, pt ->
                            if (idx == 0) {
                                sugarCurve.moveTo(pt.x, pt.y)
                                sugarFill.moveTo(pt.x, h)
                                sugarFill.lineTo(pt.x, pt.y)
                            } else {
                                val prev = sugarCoords[idx - 1]
                                val midX = (prev.x + pt.x) / 2f
                                sugarCurve.cubicTo(midX, prev.y, midX, pt.y, pt.x, pt.y)
                                sugarFill.cubicTo(midX, prev.y, midX, pt.y, pt.x, pt.y)
                            }
                        }
                        sugarFill.lineTo(w, h)
                        sugarFill.close()

                        drawPath(
                            path = sugarFill,
                            brush = Brush.verticalGradient(listOf(RefOrange.copy(alpha = 0.22f), Color.Transparent))
                        )
                        drawPath(
                            path = sugarCurve,
                            color = RefOrange,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )

                        // BP Red Curve + Soft Fill
                        val bpCurve = Path()
                        val bpFill = Path()
                        bpCoords.forEachIndexed { idx, pt ->
                            if (idx == 0) {
                                bpCurve.moveTo(pt.x, pt.y)
                                bpFill.moveTo(pt.x, h)
                                bpFill.lineTo(pt.x, pt.y)
                            } else {
                                val prev = bpCoords[idx - 1]
                                val midX = (prev.x + pt.x) / 2f
                                bpCurve.cubicTo(midX, prev.y, midX, pt.y, pt.x, pt.y)
                                bpFill.cubicTo(midX, prev.y, midX, pt.y, pt.x, pt.y)
                            }
                        }
                        bpFill.lineTo(w, h)
                        bpFill.close()

                        drawPath(
                            path = bpFill,
                            brush = Brush.verticalGradient(listOf(RefCoralRed.copy(alpha = 0.22f), Color.Transparent))
                        )
                        drawPath(
                            path = bpCurve,
                            color = RefCoralRed,
                            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )

                        // Data dots
                        bpCoords.forEachIndexed { idx, pt ->
                            val r = if (idx == selectedIdx) 5.5.dp.toPx() else 3.8.dp.toPx()
                            drawCircle(color = PureWhite, radius = r + 1.5.dp.toPx(), center = pt)
                            drawCircle(color = RefCoralRed, radius = r, center = pt)
                        }
                        sugarCoords.forEachIndexed { idx, pt ->
                            val r = if (idx == selectedIdx) 5.5.dp.toPx() else 3.8.dp.toPx()
                            drawCircle(color = PureWhite, radius = r + 1.5.dp.toPx(), center = pt)
                            drawCircle(color = RefOrange, radius = r, center = pt)
                        }
                    }
                }
            }

            // Day labels Mon to Sun (clickable to inspect each day)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEachIndexed { idx, pt ->
                    val isSelected = idx == selectedIdx
                    Surface(
                        onClick = { selectedIdx = idx },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) ForestGreenSoft else Color.Transparent
                    ) {
                        Text(
                            text = pt.day,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = if (isSelected) ForestGreenDeep else InkSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BpSugarHealthyTipCard() {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.45f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(ForestGreenDeep, ForestGreenPrimary, ForestGreenMid)
                )
            )
            .testTag("bp_sugar_healthy_tip_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(LimeBright),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = "Healthy Tip",
                    tint = LimeDeepInk,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Healthy Tip",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = LimeAccent
                )
                Text(
                    text = "Track daily for better control & rewards!",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = PureWhite
                )
                Text(
                    text = "Check BP & Sugar regularly and enjoy a 30-min daily walk.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.86f)
                )
            }
        }
    }
}

@Composable
private fun BpSugarRecentReadingsCard(
    history: List<BpSugarRecord>
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.65f)),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Recent Readings",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = ForestGreenDeep
            )

            history.take(4).forEachIndexed { idx, rec ->
                if (idx > 0) {
                    HorizontalDivider(color = ForestGreenSoft)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(RefCoralSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = RefCoralRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BP ${rec.systolic}/${rec.diastolic} mmHg • Sugar ${rec.bloodSugarMgDl} mg/dL",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = ForestGreenDeep
                        )
                        Text(
                            text = rec.date,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    val isNormal = rec.bpStatus.contains("Normal", ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isNormal) ForestGreenSoft else RefGoldCardBg
                    ) {
                        Text(
                            text = if (isNormal) "Normal" else rec.bpStatus,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isNormal) ForestGreenPrimary else RefGoldInk,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
