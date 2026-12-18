package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.HealthTipV2Article
import com.example.data.HealthTipV2Category
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

internal object HealthV2Colors {
    val BgCanvas = Color(0xFFF7FBF9)
    val CardWhite = Color(0xFFFFFFFF)
    val MintSoft = Color(0xFFE7F7F0)
    val MintBannerStart = Color(0xFFF1FBF6)
    val MintBannerEnd = Color(0xFFDCF3E9)
    val TealPrimary = Color(0xFF0A8A6A)
    val TealDark = Color(0xFF0B5D47)
    val TextPrimary = Color(0xFF132A24)
    val TextMuted = Color(0xFF566E67)
    val BorderMint = Color(0xFFE0EFE9)
    val WaterBlue = Color(0xFF2F9BFF)
    val WaterBlueSoft = Color(0xFFE5F2FF)
    val SleepPurple = Color(0xFF8B5CF6)
    val SleepPurpleSoft = Color(0xFFF0E9FF)
    val StepsGreen = Color(0xFF1CB879)
    val StepsGreenSoft = Color(0xFFE3F8EE)
    val FeaturedOrange = Color(0xFFF97316)
    val NutritionOrange = Color(0xFFEA580C)
    val MindPink = Color(0xFFEC4899)
}

internal fun defaultHealthTipsV2Catalog(): List<HealthTipV2Article> = listOf(
    HealthTipV2Article(
        tipKey = "v2_featured_healthy_breakfast",
        titleEn = "Healthy Breakfast",
        titleTe = "ఆరోగ్యకరమైన అల్పాహారం",
        summaryEn = "Start your day with energy & nutrients.",
        summaryTe = "ఉదయాన్ని శక్తితో ప్రారంభించండి.",
        detailGuide = "Begin your morning with whole-grain oats or idli, fresh seasonal fruits, nuts/chia seeds, and protein. A balanced breakfast stabilizes blood sugar, improves concentration, and fuels your morning walk.\n\nఉదయం అల్పాహారంలో ఓట్స్ లేదా ఇడ్లీ, తాజా పండ్లు, నానబెట్టిన బాదం/చియా సీడ్స్ మరియు ప్రోటీన్ తీసుకోవడం వల్ల రోజంతా శక్తిగా ఉంటారు.",
        readMinutes = 4,
        category = HealthTipV2Category.NUTRITION,
        imageRes = R.drawable.img_healthy_breakfast_1797594272459,
        isFeatured = true
    ),
    HealthTipV2Article(
        tipKey = "v2_morning_walk",
        titleEn = "Morning Walk",
        titleTe = "ఉదయం నడక",
        summaryEn = "Boost energy, mood & heart health.",
        summaryTe = "శక్తి, మనస్సు & గుండె ఆరోగ్యానికి.",
        detailGuide = "Walk briskly for 30 minutes between 6:00 AM and 7:30 AM in fresh air. Morning sunlight activates Vitamin D, improves insulin sensitivity, lowers stress, and keeps your heart strong.\n\nప్రతిరోజూ ఉదయం 30 నిమిషాలు త్వరగా నడవడం వల్ల విటమిన్ D అందుతుంది, గుండె బలపడుతుంది & ఒత్తిడి తగ్గుతుంది.",
        readMinutes = 5,
        category = HealthTipV2Category.FITNESS,
        imageRes = R.drawable.img_splash_joggers_1797356541223,
        isFeatured = true
    ),
    HealthTipV2Article(
        tipKey = "v2_drink_water",
        titleEn = "Drink Water",
        titleTe = "నీరు తాగండి",
        summaryEn = "Stay hydrated, improve focus & skin.",
        summaryTe = "హైడ్రేట్ గా ఉండండి, దృష్టి మెరుగు.",
        detailGuide = "Drink at least 8 glasses (2 to 2.5 Liters) of clean water spaced across the day. Start with 1–2 glasses after waking up to flush toxins, boost digestion, and prevent fatigue.\n\nరోజుకు కనీసం 8 గ్లాసుల (2–2.5 లీటర్లు) నీరు తాగడం వల్ల శరీరం హైడ్రేటెడ్ గా ఉండి జీర్ణక్రియ & చర్మ ఆరోగ్యం మెరుగుపడుతుంది.",
        readMinutes = 2,
        category = HealthTipV2Category.HYDRATION,
        imageRes = R.drawable.img_drink_water_1797594272620
    ),
    HealthTipV2Article(
        tipKey = "v2_eat_fruits",
        titleEn = "Eat Fruits",
        titleTe = "పండ్లు తినండి",
        summaryEn = "Vitamins, fiber & immunity in every bite.",
        summaryTe = "ప్రతి కాటులో విటమిన్లు & రోగనిరోధకత.",
        detailGuide = "Include 2 servings of colorful fresh fruits (berries, banana, papaya, guava, or apple) every day. Natural fiber and antioxidants support gut health and build natural immunity.\n\nప్రతిరోజూ తాజా పండ్లు తినడం వల్ల ఫైబర్, విటమిన్ C & యాంటీ ఆక్సిడెంట్లు అంది రోగనిరోధక శక్తి పెరుగుతుంది.",
        readMinutes = 3,
        category = HealthTipV2Category.NUTRITION,
        imageRes = R.drawable.img_eat_fruits_1797594273331,
        isFeatured = true
    ),
    HealthTipV2Article(
        tipKey = "v2_meditation_breathing",
        titleEn = "Meditation & Breathing",
        titleTe = "ధ్యానం & శ్వాస",
        summaryEn = "Reduce stress, calm your mind in 4-7-8.",
        summaryTe = "ఒత్తిడి తగ్గించండి, మనశ్శాంతి పొందండి.",
        detailGuide = "Practice 4-7-8 mindful breathing: inhale quietly for 4 seconds, hold gently for 7 seconds, and exhale slowly for 8 seconds. Just 5 minutes daily calms your nervous system and lowers BP.\n\n4-7-8 శ్వాస వ్యాయామం & 5 నిమిషాల ధ్యానం చేయడం వల్ల మనస్సు ప్రశాంతంగా ఉండి BP & ఆందోళన తగ్గుతాయి.",
        readMinutes = 4,
        category = HealthTipV2Category.MINDFULNESS,
        imageRes = R.drawable.img_meditation_lake_1797594272582
    ),
    HealthTipV2Article(
        tipKey = "v2_sleep_early",
        titleEn = "Sleep Early",
        titleTe = "త్వరగా నిద్రపోండి",
        summaryEn = "7-8 hours for better recovery & memory.",
        summaryTe = "మంచి రికవరీ & జ్ఞాపకశక్తి కోసం.",
        detailGuide = "Keep a consistent 10:00 PM bedtime and put phones away 30 minutes before sleep. 7–8 hours of deep sleep restores muscle tissue, sharpens memory, and balances hormones.\n\nరాత్రి 10 గంటలకే నిద్రపోవడం & రోజుకు 7–8 గంటలు గాఢ నిద్ర పోవడం వల్ల శరీర రికవరీ, జ్ఞాపకశక్తి అద్భుతంగా ఉంటాయి.",
        readMinutes = 3,
        category = HealthTipV2Category.SLEEP,
        imageRes = R.drawable.img_sleep_early_1797594269409
    )
)

internal fun drawableForCategory(category: HealthTipV2Category): Int = when (category) {
    HealthTipV2Category.ALL -> R.drawable.img_healthy_breakfast_1797594272459
    HealthTipV2Category.NUTRITION -> R.drawable.img_eat_fruits_1797594273331
    HealthTipV2Category.FITNESS -> R.drawable.img_splash_joggers_1797356541223
    HealthTipV2Category.SLEEP -> R.drawable.img_sleep_early_1797594269409
    HealthTipV2Category.MINDFULNESS -> R.drawable.img_meditation_lake_1797594272582
    HealthTipV2Category.HYDRATION -> R.drawable.img_drink_water_1797594272620
}

@Composable
fun HealthTipsV2TopSection(
    searchVisible: Boolean,
    searchQuery: String,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onNotificationClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEAF7F1),
                        HealthV2Colors.BgCanvas
                    )
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Brand + Search + Notification row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WalkSurakshaV2Emblem(modifier = Modifier.size(40.dp))
                    Column {
                        Text(
                            text = "WalkSuraksha",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HealthV2Colors.TealPrimary
                        )
                        Text(
                            text = "Walk • Health • Safety",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = HealthV2Colors.TextMuted
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = HealthV2Colors.CardWhite,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, HealthV2Colors.BorderMint)
                    ) {
                        IconButton(
                            onClick = onToggleSearch,
                            modifier = Modifier.testTag("health_v2_search_btn")
                        ) {
                            Icon(
                                imageVector = if (searchVisible) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = "Search Health Tips",
                                tint = HealthV2Colors.TextPrimary
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = HealthV2Colors.CardWhite,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, HealthV2Colors.BorderMint)
                    ) {
                        IconButton(
                            onClick = onNotificationClick,
                            modifier = Modifier.testTag("health_v2_bell_btn")
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "6 AM Health Tip Reminder",
                                    tint = HealthV2Colors.TextPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(HealthV2Colors.TealPrimary)
                                )
                            }
                        }
                    }
                }
            }

            if (searchVisible) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = "Search tips... (e.g., Water, Sleep, నడక)",
                            fontSize = 13.sp,
                            color = HealthV2Colors.TextMuted
                        )
                    },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = HealthV2Colors.TealPrimary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = HealthV2Colors.TextMuted
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = HealthV2Colors.CardWhite,
                        unfocusedContainerColor = HealthV2Colors.CardWhite,
                        focusedBorderColor = HealthV2Colors.TealPrimary,
                        unfocusedBorderColor = HealthV2Colors.BorderMint
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("health_v2_search_input")
                )
            }

            // Title + Telugu Title + Greeting + Wellness Avatar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Health Tips",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HealthV2Colors.TextPrimary
                        )
                        Text(
                            text = "ఆరోగ్య చిట్కాలు",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = HealthV2Colors.TealPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Rounded.Eco,
                            contentDescription = null,
                            tint = HealthV2Colors.TealPrimary.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "నమస్తే 🙏 ఆరోగ్యంగా ఉండండి!",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = HealthV2Colors.TextMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFCFF2E3), Color(0xFFE7F7F0))
                            )
                        )
                        .border(2.dp, HealthV2Colors.CardWhite, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_priya_avatar_1797412124877),
                        contentDescription = "Wellness Guide Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun WalkSurakshaV2Emblem(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0A8A6A), Color(0xFF28C392))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.DirectionsWalk,
            contentDescription = "WalkSuraksha Emblem",
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun HealthTipsV2DailyGoalsCard(
    waterGlasses: Int,
    waterGoal: Int,
    sleepHours: Float,
    sleepGoalHours: Float,
    todaySteps: Int,
    stepGoal: Int,
    onViewAllClick: () -> Unit,
    onWaterClick: () -> Unit,
    onSleepClick: () -> Unit,
    onStepsClick: () -> Unit
) {
    val safeWaterGoal = waterGoal.coerceAtLeast(1)
    val safeSleepGoal = sleepGoalHours.coerceAtLeast(1f)
    val safeStepGoal = stepGoal.coerceAtLeast(1000)

    val waterProgress = (waterGlasses.toFloat() / safeWaterGoal).coerceIn(0f, 1f)
    val sleepProgress = (sleepHours / safeSleepGoal).coerceIn(0f, 1f)
    val stepsProgress = (todaySteps.toFloat() / safeStepGoal).coerceIn(0f, 1f)
    val overallPercent = (((waterProgress + sleepProgress + stepsProgress) / 3f) * 100f)
        .toInt()
        .coerceIn(0, 100)

    val formattedSleep = if (sleepHours % 1f < 0.05f) {
        sleepHours.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", sleepHours)
    }
    val sleepGoalInt = safeSleepGoal.toInt()
    val numberFmt = NumberFormat.getNumberInstance(Locale.US)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("health_v2_daily_goals_card"),
        shape = RoundedCornerShape(22.dp),
        color = HealthV2Colors.CardWhite,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, HealthV2Colors.BorderMint)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Today's Daily Goals",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = HealthV2Colors.TextPrimary
                    )
                    Text(
                        text = "ఈరోజు లక్ష్యాలు",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HealthV2Colors.TealPrimary
                    )
                }

                Surface(
                    onClick = onViewAllClick,
                    shape = RoundedCornerShape(20.dp),
                    color = HealthV2Colors.MintSoft,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("health_v2_view_all_goals_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "View All",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HealthV2Colors.TealPrimary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = HealthV2Colors.TealPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 3 Concentric Colour Rings
                Box(
                    modifier = Modifier.size(104.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val strokeW = 7.5.dp.toPx()
                        val ringGap = 11.dp.toPx()

                        fun drawMetricRing(radius: Float, trackColor: Color, progressColor: Color, progress: Float) {
                            val topLeft = Offset(center.x - radius, center.y - radius)
                            val arcSize = Size(radius * 2f, radius * 2f)
                            drawArc(
                                color = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = progressColor,
                                startAngle = -90f,
                                sweepAngle = 360f * progress.coerceIn(0.05f, 1f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }

                        val outerR = (size.minDimension / 2f) - strokeW
                        drawMetricRing(outerR, Color(0xFFE1F6EC), HealthV2Colors.StepsGreen, stepsProgress)
                        drawMetricRing(outerR - ringGap, Color(0xFFE1F0FF), HealthV2Colors.WaterBlue, waterProgress)
                        drawMetricRing(outerR - ringGap * 2f, Color(0xFFEDE6FF), HealthV2Colors.SleepPurple, sleepProgress)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$overallPercent%",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HealthV2Colors.TextPrimary
                        )
                        Text(
                            text = "Completed",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = HealthV2Colors.TextMuted
                        )
                    }
                }

                // Water, Sleep, Steps 3 cards
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DailyGoalMiniMetricCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.WaterDrop,
                        iconTint = HealthV2Colors.WaterBlue,
                        iconBg = HealthV2Colors.WaterBlueSoft,
                        titleEn = "Water",
                        valueText = "$waterGlasses / $safeWaterGoal",
                        unitShort = "Glasses",
                        titleTe = "నీరు",
                        progress = waterProgress,
                        barColor = HealthV2Colors.WaterBlue,
                        testTag = "goal_card_water",
                        onClick = onWaterClick
                    )
                    DailyGoalMiniMetricCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.NightsStay,
                        iconTint = HealthV2Colors.SleepPurple,
                        iconBg = HealthV2Colors.SleepPurpleSoft,
                        titleEn = "Sleep",
                        valueText = "$formattedSleep / $sleepGoalInt",
                        unitShort = "hrs",
                        titleTe = "నిద్ర",
                        progress = sleepProgress,
                        barColor = HealthV2Colors.SleepPurple,
                        testTag = "goal_card_sleep",
                        onClick = onSleepClick
                    )
                    DailyGoalMiniMetricCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.DirectionsWalk,
                        iconTint = HealthV2Colors.TealPrimary,
                        iconBg = HealthV2Colors.StepsGreenSoft,
                        titleEn = "Steps",
                        valueText = numberFmt.format(todaySteps),
                        unitShort = "/ ${numberFmt.format(safeStepGoal)}",
                        titleTe = "అడుగులు",
                        progress = stepsProgress,
                        barColor = HealthV2Colors.StepsGreen,
                        testTag = "goal_card_steps",
                        onClick = onStepsClick
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyGoalMiniMetricCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    titleEn: String,
    valueText: String,
    unitShort: String,
    titleTe: String,
    progress: Float,
    barColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 104.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFBFDFC),
        border = BorderStroke(1.dp, HealthV2Colors.BorderMint)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = titleEn,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = titleEn,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = HealthV2Colors.TextPrimary,
                maxLines = 1
            )
            Text(
                text = "$valueText $unitShort",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = HealthV2Colors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = titleTe,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = HealthV2Colors.TextMuted,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(iconBg)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0.06f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(barColor)
                )
            }
        }
    }
}

@Composable
fun HealthTipsV2CategoriesRow(
    selectedCategory: HealthTipV2Category,
    onSelectCategory: (HealthTipV2Category) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HealthTipV2Category.entries.forEach { cat ->
            val isSelected = selectedCategory == cat
            val bgColor = if (isSelected) HealthV2Colors.TealPrimary else HealthV2Colors.CardWhite
            val borderColor = if (isSelected) HealthV2Colors.TealPrimary else HealthV2Colors.BorderMint
            val catIcon: ImageVector = when (cat) {
                HealthTipV2Category.ALL -> Icons.Rounded.GridView
                HealthTipV2Category.NUTRITION -> Icons.Rounded.Restaurant
                HealthTipV2Category.FITNESS -> Icons.Rounded.FitnessCenter
                HealthTipV2Category.SLEEP -> Icons.Rounded.NightsStay
                HealthTipV2Category.MINDFULNESS -> Icons.Rounded.Spa
                HealthTipV2Category.HYDRATION -> Icons.Rounded.WaterDrop
            }
            val iconColor = if (isSelected) Color.White else when (cat) {
                HealthTipV2Category.ALL -> HealthV2Colors.TealPrimary
                HealthTipV2Category.NUTRITION -> HealthV2Colors.NutritionOrange
                HealthTipV2Category.FITNESS -> HealthV2Colors.TealPrimary
                HealthTipV2Category.SLEEP -> HealthV2Colors.SleepPurple
                HealthTipV2Category.MINDFULNESS -> HealthV2Colors.MindPink
                HealthTipV2Category.HYDRATION -> HealthV2Colors.WaterBlue
            }

            Surface(
                onClick = { onSelectCategory(cat) },
                shape = RoundedCornerShape(22.dp),
                color = bgColor,
                border = BorderStroke(1.dp, borderColor),
                shadowElevation = if (isSelected) 3.dp else 1.dp,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("category_pill_${cat.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = catIcon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(16.dp)
                    )
                    if (cat == HealthTipV2Category.ALL) {
                        Text(
                            text = "All",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else HealthV2Colors.TextPrimary
                        )
                    } else {
                        Column {
                            Text(
                                text = cat.labelEn,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else HealthV2Colors.TextPrimary,
                                lineHeight = 13.sp
                            )
                            Text(
                                text = cat.labelTe,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isSelected) Color.White.copy(alpha = 0.9f) else HealthV2Colors.TextMuted,
                                lineHeight = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HealthTipsV2FeaturedCarousel(
    featuredArticles: List<HealthTipV2Article>,
    onReadArticle: (HealthTipV2Article) -> Unit
) {
    val safeList = featuredArticles.ifEmpty { defaultHealthTipsV2Catalog().take(3) }
    val pagerState = rememberPagerState(pageCount = { safeList.size })
    val coroutineScope = rememberCoroutineScope()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val article = safeList[page]
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("featured_card_$page"),
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, HealthV2Colors.BorderMint)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    HealthV2Colors.MintBannerStart,
                                    HealthV2Colors.MintBannerEnd
                                )
                            )
                        )
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1.15f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = HealthV2Colors.FeaturedOrange
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "FEATURED ఫీచర్డ్",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            Text(
                                text = article.titleEn,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = HealthV2Colors.TextPrimary,
                                maxLines = 2,
                                lineHeight = 22.sp
                            )
                            Text(
                                text = article.titleTe,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = HealthV2Colors.TealPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${article.summaryEn}\n${article.summaryTe}",
                                fontSize = 11.sp,
                                color = HealthV2Colors.TextMuted,
                                lineHeight = 14.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                onClick = { onReadArticle(article) },
                                shape = RoundedCornerShape(24.dp),
                                color = HealthV2Colors.CardWhite,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("featured_read_now_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Read Now",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HealthV2Colors.TextPrimary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(HealthV2Colors.TealPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(0.9f)
                                .height(148.dp)
                        ) {
                            Image(
                                painter = painterResource(id = article.imageRes),
                                contentDescription = article.titleEn,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(18.dp))
                            )
                            Surface(
                                shape = CircleShape,
                                color = HealthV2Colors.CardWhite.copy(alpha = 0.92f),
                                shadowElevation = 3.dp,
                                modifier = Modifier.align(Alignment.CenterEnd)
                            ) {
                                IconButton(
                                    onClick = {
                                        val nextPage = (pagerState.currentPage + 1) % safeList.size
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(nextPage)
                                        }
                                    },
                                    modifier = Modifier.testTag("featured_next_slide_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "Next Featured Tip",
                                        tint = HealthV2Colors.TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pager dots indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(safeList.size) { index ->
                val selected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .width(if (selected) 20.dp else 7.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (selected) HealthV2Colors.TealPrimary
                            else HealthV2Colors.TealPrimary.copy(alpha = 0.25f)
                        )
                )
            }
        }
    }
}

@Composable
fun HealthTipsV2TipRowCard(
    article: HealthTipV2Article,
    isBookmarked: Boolean,
    isRead: Boolean,
    onCardClick: () -> Unit,
    onBookmarkToggle: () -> Unit
) {
    Surface(
        onClick = onCardClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tip_row_${article.tipKey}"),
        shape = RoundedCornerShape(18.dp),
        color = HealthV2Colors.CardWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, HealthV2Colors.BorderMint)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left Real Photo with time overlay
            Box(
                modifier = Modifier
                    .width(106.dp)
                    .height(82.dp)
                    .clip(RoundedCornerShape(13.dp))
            ) {
                Image(
                    painter = painterResource(id = article.imageRes),
                    contentDescription = article.titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = HealthV2Colors.CardWhite.copy(alpha = 0.90f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(5.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = HealthV2Colors.TealPrimary,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "${article.readMinutes} min read",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HealthV2Colors.TextPrimary
                        )
                    }
                }
            }

            // Middle Bilingual Info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = article.titleEn,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = HealthV2Colors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (article.titleTe.isNotBlank()) {
                    Text(
                        text = article.titleTe,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = HealthV2Colors.TealPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = article.summaryEn,
                    fontSize = 11.sp,
                    color = HealthV2Colors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (article.summaryTe.isNotBlank() && article.summaryTe != article.summaryEn) {
                    Text(
                        text = article.summaryTe,
                        fontSize = 10.5.sp,
                        color = HealthV2Colors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = HealthV2Colors.MintSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = HealthV2Colors.TealPrimary,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "${article.readMinutes} min read",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = HealthV2Colors.TealPrimary
                            )
                        }
                    }
                    if (isRead) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFE0F7EA)
                        ) {
                            Text(
                                text = "Read ✓",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = HealthV2Colors.TealPrimary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    } else if (article.isFromFirestore) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = HealthV2Colors.WaterBlueSoft
                        ) {
                            Text(
                                text = "New Tip",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = HealthV2Colors.WaterBlue,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Right Bookmark Icon Button (48.dp touch target)
            IconButton(
                onClick = onBookmarkToggle,
                modifier = Modifier.testTag("bookmark_btn_${article.tipKey}")
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (isBookmarked) "Remove Bookmark" else "Bookmark Tip",
                    tint = if (isBookmarked) HealthV2Colors.TealPrimary else HealthV2Colors.TextMuted
                )
            }
        }
    }
}

@Composable
fun HealthTipsV2DailyQuizBanner(
    completedCount: Int,
    totalCount: Int,
    onPlayNowClick: () -> Unit
) {
    Surface(
        onClick = onPlayNowClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("health_v2_daily_quiz_banner"),
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF0A8869),
                            Color(0xFF1BB78B)
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Left Question Circle
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, Color(0xFFA7F3D0), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "?",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = HealthV2Colors.SleepPurple
                    )
                }

                // Middle Copy + Play Button
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Daily Quiz",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "రోజువారీ క్విజ్ • $completedCount/$totalCount Done",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFD8FFF1)
                    )
                    Text(
                        text = "How much water should you drink daily?\nరోజుకు ఎంత నీరు తాగాలి?",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.94f),
                        lineHeight = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        onClick = onPlayNowClick,
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("health_v2_play_quiz_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Play Now",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = HealthV2Colors.TextPrimary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = HealthV2Colors.TealPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Right Clipboard + Pencil + Gift Illustration
                QuizChecklistIllustration(modifier = Modifier.size(width = 78.dp, height = 84.dp))
            }
        }
    }
}

@Composable
private fun QuizChecklistIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Clipboard board
        drawRoundRect(
            color = Color(0xFFE9FBF3),
            topLeft = Offset(w * 0.08f, h * 0.12f),
            size = Size(w * 0.56f, h * 0.78f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        // Clip top
        drawRoundRect(
            color = Color(0xFF81D8BE),
            topLeft = Offset(w * 0.24f, h * 0.05f),
            size = Size(w * 0.24f, h * 0.12f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // 3 checklist lines
        val checkYPositions = listOf(0.30f, 0.48f, 0.66f)
        checkYPositions.forEach { yRatio ->
            drawCircle(
                color = Color(0xFF10B981),
                radius = 5f,
                center = Offset(w * 0.20f, h * yRatio)
            )
            drawLine(
                color = Color(0xFF0A8A6A),
                start = Offset(w * 0.29f, h * yRatio),
                end = Offset(w * 0.54f, h * yRatio),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
        }
        // Pencil tilted
        val pencilPath = Path().apply {
            moveTo(w * 0.78f, h * 0.14f)
            lineTo(w * 0.88f, h * 0.20f)
            lineTo(w * 0.62f, h * 0.66f)
            lineTo(w * 0.52f, h * 0.60f)
            close()
        }
        drawPath(pencilPath, color = Color(0xFFFCD34D))

        // Gift box bottom right
        drawRoundRect(
            color = Color(0xFFA7F3D0),
            topLeft = Offset(w * 0.56f, h * 0.62f),
            size = Size(w * 0.36f, h * 0.30f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawLine(
            color = Color(0xFF059669),
            start = Offset(w * 0.74f, h * 0.62f),
            end = Offset(w * 0.74f, h * 0.92f),
            strokeWidth = 4f
        )
    }
}

@Composable
fun HealthTipsV2BottomNavBar(
    onNavigate: (AppDestination) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = HealthV2Colors.CardWhite,
        shadowElevation = 10.dp
    ) {
        Column {
            HorizontalDivider(color = HealthV2Colors.BorderMint)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItemV2(
                    label = "Walk",
                    icon = Icons.Rounded.DirectionsWalk,
                    selected = false,
                    testTag = "health_v2_nav_walk",
                    onClick = { onNavigate(AppDestination.WalkAndRun) }
                )
                BottomNavItemV2(
                    label = "Health",
                    icon = Icons.Rounded.Favorite,
                    selected = true,
                    testTag = "health_v2_nav_health",
                    onClick = { }
                )
                BottomNavItemV2(
                    label = "AI",
                    icon = Icons.Rounded.Psychology,
                    selected = false,
                    testTag = "health_v2_nav_ai",
                    onClick = { onNavigate(AppDestination.VoiceControl) }
                )
                BottomNavItemV2(
                    label = "Safety",
                    icon = Icons.Outlined.Shield,
                    selected = false,
                    testTag = "health_v2_nav_safety",
                    onClick = { onNavigate(AppDestination.FamilyGroup) }
                )
                BottomNavItemV2(
                    label = "Profile",
                    icon = Icons.Outlined.Person,
                    selected = false,
                    testTag = "health_v2_nav_profile",
                    onClick = { onNavigate(AppDestination.Account) }
                )
            }
        }
    }
}

@Composable
private fun BottomNavItemV2(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Color(0xFFDDF6EC) else Color.Transparent,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) HealthV2Colors.TealPrimary else HealthV2Colors.TextMuted,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) HealthV2Colors.TealPrimary else HealthV2Colors.TextMuted
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthTipV2DetailSheet(
    article: HealthTipV2Article,
    isBookmarked: Boolean,
    isRead: Boolean,
    onDismiss: () -> Unit,
    onMarkRead: () -> Unit,
    onToggleBookmark: () -> Unit,
    onShareWhatsApp: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = HealthV2Colors.CardWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = article.imageRes),
                contentDescription = article.titleEn,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(18.dp))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HealthV2Colors.MintSoft
                ) {
                    Text(
                        text = "${article.category.labelEn} • ${article.category.labelTe} • ${article.readMinutes} min",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HealthV2Colors.TealPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove Bookmark" else "Save Bookmark",
                        tint = if (isBookmarked) HealthV2Colors.TealPrimary else HealthV2Colors.TextMuted
                    )
                }
            }

            Text(
                text = article.titleEn,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = HealthV2Colors.TextPrimary
            )
            if (article.titleTe.isNotBlank()) {
                Text(
                    text = article.titleTe,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = HealthV2Colors.TealPrimary
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = HealthV2Colors.BgCanvas,
                border = BorderStroke(1.dp, HealthV2Colors.BorderMint)
            ) {
                Text(
                    text = article.detailGuide,
                    fontSize = 13.5.sp,
                    color = HealthV2Colors.TextPrimary,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFFF8EB),
                border = BorderStroke(1.dp, Color(0xFFFDE68A))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "General health info only — consult a doctor for medical diagnosis or treatment.",
                        fontSize = 11.sp,
                        color = Color(0xFF92400E)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onMarkRead,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRead) Color(0xFFE0F7EA) else HealthV2Colors.TealPrimary,
                        contentColor = if (isRead) HealthV2Colors.TealPrimary else Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRead) "Read ✓" else "Read (+2 Coins)",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onShareWhatsApp,
                    border = BorderStroke(1.dp, HealthV2Colors.TealPrimary),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = HealthV2Colors.TealPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Share (+2)",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = HealthV2Colors.TealPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
