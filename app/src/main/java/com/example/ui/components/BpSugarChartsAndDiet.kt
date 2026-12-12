package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BpSugarRecord
import com.example.ui.theme.AccentTipsTeal
import com.example.ui.theme.AccentTipsTealDark
import com.example.ui.theme.AccentTipsTealSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefBlue
import com.example.ui.theme.RefBlueBorder
import com.example.ui.theme.RefBlueDark
import com.example.ui.theme.RefBlueSoft
import com.example.ui.theme.RefCoralRed
import com.example.ui.theme.RefCoralSoft
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.SurakshaOrangeDark
import com.example.ui.theme.SurakshaOrangeSoft
import java.util.Locale
import kotlin.math.roundToInt

enum class BpSugarTrendPeriod(val label: String, val subtitle: String) {
    DAILY("Daily", "Today's Readings (Roju)"),
    WEEKLY("Weekly", "Last 7 Days (Vaaram)"),
    MONTHLY("Monthly", "4 Weeks Trend (Nela)")
}

@Immutable
data class BpSugarChartPoint(
    val shortLabel: String,
    val detailLabel: String,
    val systolic: Int,
    val diastolic: Int,
    val sugarMgDl: Int
)

@Composable
fun BpSugarTrendChartSection(
    history: List<BpSugarRecord>,
    modifier: Modifier = Modifier
) {
    var selectedPeriod by remember { mutableStateOf(BpSugarTrendPeriod.DAILY) }

    val latestRecord = history.firstOrNull() ?: BpSugarRecord(
        id = "default",
        systolic = 120,
        diastolic = 80,
        bloodSugarMgDl = 100
    )

    val chartPoints = remember(selectedPeriod, history.size, latestRecord.systolic, latestRecord.diastolic, latestRecord.bloodSugarMgDl) {
        buildChartPoints(selectedPeriod, latestRecord, history)
    }

    var selectedPointIndex by remember(selectedPeriod, chartPoints.size) {
        mutableIntStateOf(chartPoints.lastIndex.coerceAtLeast(0))
    }
    val activePoint = chartPoints.getOrElse(selectedPointIndex) { chartPoints.last() }

    val avgSys = chartPoints.map { it.systolic }.average().roundToInt()
    val avgDia = chartPoints.map { it.diastolic }.average().roundToInt()
    val avgSugar = chartPoints.map { it.sugarMgDl }.average().roundToInt()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Period Selector Card (Daily / Weekly / Monthly)
        AccentLeftBorderCard(
            accentColor = RefBlue,
            cornerRadius = 18.dp,
            modifier = Modifier.testTag("bp_sugar_chart_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(RefBlueSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonitorHeart,
                            contentDescription = "BP and Sugar Trends",
                            tint = RefBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "BP & Sugar Trend Chart",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                        Text(
                            text = selectedPeriod.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }

                // Daily / Weekly / Monthly Selector Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BpSugarTrendPeriod.entries.forEach { period ->
                        val isSelected = selectedPeriod == period
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedPeriod = period },
                            label = {
                                Text(
                                    text = period.label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RefBlue,
                                selectedLabelColor = PureWhite,
                                containerColor = RefBlueSoft,
                                labelColor = RefBlueDark
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = RefBlueBorder,
                                selectedBorderColor = RefBlue
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("bp_sugar_tab_${period.name.lowercase(Locale.US)}")
                        )
                    }
                }

                // Average KPI Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMetricTile(
                        title = "Avg BP",
                        value = "$avgSys/$avgDia",
                        unit = "mmHg",
                        accent = if (avgSys >= 130 || avgDia >= 85) RefCoralRed else SurakshaGreenDark,
                        containerColor = if (avgSys >= 130 || avgDia >= 85) RefCoralSoft else SurakshaGreenSoft,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricTile(
                        title = "Avg Sugar",
                        value = "$avgSugar",
                        unit = "mg/dL",
                        accent = if (avgSugar >= 126) SurakshaOrangeDark else RefBlueDark,
                        containerColor = if (avgSugar >= 126) SurakshaOrangeSoft else RefBlueSoft,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Selected Point Inspector Banner
                Surface(
                    color = SurakshaGreenSoft,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SurakshaGreenBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Selected: ${activePoint.detailLabel}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = SurakshaGreenDark
                        )
                        Text(
                            text = "BP: ${activePoint.systolic}/${activePoint.diastolic} mmHg  •  Sugar: ${activePoint.sugarMgDl} mg/dL",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = InkPrimary
                        )
                    }
                }

                // Blood Pressure Chart (Systolic & Diastolic Range Bars)
                Text(
                    text = "Blood Pressure (mmHg) • Target <120/80",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )

                BpDualRangeChart(
                    points = chartPoints,
                    selectedIndex = selectedPointIndex,
                    onSelectIndex = { selectedPointIndex = it }
                )

                HorizontalDivider(color = RefBlueBorder, thickness = 1.dp)

                // Blood Sugar Line + Area Chart
                Text(
                    text = "Blood Sugar (mg/dL) • Fasting Target <100",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )

                SugarTrendLineChart(
                    points = chartPoints,
                    selectedIndex = selectedPointIndex,
                    onSelectIndex = { selectedPointIndex = it }
                )

                // Legend Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(color = RefCoralRed, label = "Systolic BP")
                    LegendDot(color = RefBlue, label = "Diastolic BP")
                    LegendDot(color = SurakshaOrange, label = "Blood Sugar")
                }
            }
        }
    }
}

@Composable
private fun BpDualRangeChart(
    points: List<BpSugarChartPoint>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit
) {
    val maxBp = (points.maxOfOrNull { it.systolic } ?: 140).coerceAtLeast(150).toFloat()
    val minBp = 50f

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(RefBlueSoft.copy(alpha = 0.45f))
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
            ) {
                val width = size.width
                val height = size.height
                val slotWidth = width / points.size.coerceAtLeast(1)

                fun yFor(value: Int): Float {
                    val norm = ((value - minBp) / (maxBp - minBp)).coerceIn(0.04f, 0.98f)
                    return height * (1f - norm)
                }

                // Target 120 & 80 horizontal guide lines
                val y120 = yFor(120)
                val y80 = yFor(80)
                drawLine(
                    color = SurakshaGreen.copy(alpha = 0.45f),
                    start = Offset(0f, y120),
                    end = Offset(width, y120),
                    strokeWidth = 2f
                )
                drawLine(
                    color = RefBlue.copy(alpha = 0.35f),
                    start = Offset(0f, y80),
                    end = Offset(width, y80),
                    strokeWidth = 2f
                )

                points.forEachIndexed { idx, pt ->
                    val cx = slotWidth * idx + slotWidth / 2f
                    val topY = yFor(pt.systolic)
                    val bottomY = yFor(pt.diastolic)
                    val isSelected = idx == selectedIndex
                    val barW = if (isSelected) 18.dp.toPx() else 12.dp.toPx()

                    // Selected column highlight
                    if (isSelected) {
                        drawRoundRect(
                            color = RefBlue.copy(alpha = 0.12f),
                            topLeft = Offset(cx - barW, 0f),
                            size = Size(barW * 2f, height),
                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                        )
                    }

                    // Range bar connecting Diastolic to Systolic
                    drawRoundRect(
                        color = if (pt.systolic >= 130) RefCoralRed.copy(alpha = 0.35f) else SurakshaGreen.copy(alpha = 0.35f),
                        topLeft = Offset(cx - barW / 2f, topY),
                        size = Size(barW, (bottomY - topY).coerceAtLeast(8f)),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )

                    // Systolic dot
                    drawCircle(
                        color = RefCoralRed,
                        radius = if (isSelected) 6.dp.toPx() else 4.5.dp.toPx(),
                        center = Offset(cx, topY)
                    )
                    // Diastolic dot
                    drawCircle(
                        color = RefBlue,
                        radius = if (isSelected) 6.dp.toPx() else 4.5.dp.toPx(),
                        center = Offset(cx, bottomY)
                    )
                }
            }
        }

        // Tappable slot labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectIndex(idx) }
                        .background(if (isSelected) RefBlueSoft else Color.Transparent)
                        .padding(vertical = 6.dp)
                        .semantics {
                            contentDescription = "${pt.detailLabel}: BP ${pt.systolic}/${pt.diastolic}"
                        }
                        .testTag("bp_slot_$idx"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${pt.systolic}/${pt.diastolic}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                        ),
                        color = if (isSelected) RefBlueDark else InkSecondary,
                        maxLines = 1
                    )
                    Text(
                        text = pt.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (isSelected) RefBlue else InkSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun SugarTrendLineChart(
    points: List<BpSugarChartPoint>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit
) {
    val maxSugar = (points.maxOfOrNull { it.sugarMgDl } ?: 160).coerceAtLeast(180).toFloat()
    val minSugar = 65f

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(SurakshaOrangeSoft.copy(alpha = 0.65f))
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                val width = size.width
                val height = size.height
                val slotWidth = width / points.size.coerceAtLeast(1)

                fun yFor(value: Int): Float {
                    val norm = ((value - minSugar) / (maxSugar - minSugar)).coerceIn(0.05f, 0.96f)
                    return height * (1f - norm)
                }

                // Target lines: 100 fasting & 140 PP
                val y100 = yFor(100)
                val y140 = yFor(140)
                drawLine(
                    color = SurakshaGreen.copy(alpha = 0.45f),
                    start = Offset(0f, y100),
                    end = Offset(width, y100),
                    strokeWidth = 2f
                )
                drawLine(
                    color = SurakshaOrange.copy(alpha = 0.45f),
                    start = Offset(0f, y140),
                    end = Offset(width, y140),
                    strokeWidth = 2f
                )

                val linePath = Path()
                points.forEachIndexed { idx, pt ->
                    val cx = slotWidth * idx + slotWidth / 2f
                    val cy = yFor(pt.sugarMgDl)
                    if (idx == 0) linePath.moveTo(cx, cy) else linePath.lineTo(cx, cy)
                }

                drawPath(
                    path = linePath,
                    color = SurakshaOrange,
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                points.forEachIndexed { idx, pt ->
                    val cx = slotWidth * idx + slotWidth / 2f
                    val cy = yFor(pt.sugarMgDl)
                    val isSelected = idx == selectedIndex
                    val dotColor = when {
                        pt.sugarMgDl >= 140 -> RefCoralRed
                        pt.sugarMgDl >= 100 -> SurakshaOrange
                        else -> SurakshaGreen
                    }
                    if (isSelected) {
                        drawCircle(
                            color = dotColor.copy(alpha = 0.25f),
                            radius = 12.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                    }
                    drawCircle(
                        color = PureWhite,
                        radius = if (isSelected) 7.dp.toPx() else 5.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = dotColor,
                        radius = if (isSelected) 5.dp.toPx() else 3.5.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }
            }
        }

        // Tappable Sugar slot row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectIndex(idx) }
                        .background(if (isSelected) SurakshaOrangeSoft else Color.Transparent)
                        .padding(vertical = 6.dp)
                        .testTag("sugar_slot_$idx"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${pt.sugarMgDl}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                        ),
                        color = if (isSelected) SurakshaOrangeDark else InkSecondary,
                        maxLines = 1
                    )
                    Text(
                        text = pt.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (isSelected) SurakshaOrange else InkSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricTile(
    title: String,
    value: String,
    unit: String,
    accent: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = InkSecondary
            )
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary
        )
    }
}

private fun buildChartPoints(
    period: BpSugarTrendPeriod,
    latest: BpSugarRecord,
    history: List<BpSugarRecord>
): List<BpSugarChartPoint> {
    val prev = history.getOrNull(1)
    return when (period) {
        BpSugarTrendPeriod.DAILY -> listOf(
            BpSugarChartPoint("6AM", "6:00 AM • Fasting", 116, 76, 94),
            BpSugarChartPoint("9AM", "9:00 AM • Post Breakfast", 122, 80, 128),
            BpSugarChartPoint("1PM", "1:00 PM • Pre Lunch", 120, 79, 102),
            BpSugarChartPoint("5PM", "5:00 PM • Evening", prev?.systolic ?: 124, prev?.diastolic ?: 82, prev?.bloodSugarMgDl ?: 118),
            BpSugarChartPoint("Now", "Latest Logged Reading", latest.systolic, latest.diastolic, latest.bloodSugarMgDl)
        )
        BpSugarTrendPeriod.WEEKLY -> listOf(
            BpSugarChartPoint("Mon", "Monday", 124, 82, 106),
            BpSugarChartPoint("Tue", "Tuesday", 122, 80, 102),
            BpSugarChartPoint("Wed", "Wednesday", 128, 84, 118),
            BpSugarChartPoint("Thu", "Thursday", prev?.systolic ?: 121, prev?.diastolic ?: 79, prev?.bloodSugarMgDl ?: 104),
            BpSugarChartPoint("Fri", "Friday", 119, 78, 98),
            BpSugarChartPoint("Sat", "Saturday", 123, 81, 108),
            BpSugarChartPoint("Today", "Today (Latest)", latest.systolic, latest.diastolic, latest.bloodSugarMgDl)
        )
        BpSugarTrendPeriod.MONTHLY -> listOf(
            BpSugarChartPoint("Wk 1", "Week 1 Avg", 132, 86, 124),
            BpSugarChartPoint("Wk 2", "Week 2 Avg", 128, 84, 116),
            BpSugarChartPoint("Wk 3", "Week 3 Avg", 124, 81, 108),
            BpSugarChartPoint("Wk 4", "Week 4 (Current)", latest.systolic, latest.diastolic, latest.bloodSugarMgDl)
        )
    }
}

@Immutable
private data class DietMealItem(
    val time: String,
    val titleEn: String,
    val titleTe: String,
    val foodDetails: String,
    val benefitTip: String
)

@Composable
fun BpSugarFoodAndDietSection(
    latestSystolic: Int,
    latestDiastolic: Int,
    latestSugarMgDl: Int,
    modifier: Modifier = Modifier
) {
    val isHighBp = latestSystolic >= 130 || latestDiastolic >= 85
    val isHighSugar = latestSugarMgDl >= 126 || latestSugarMgDl in 100..125

    val focusTitle = when {
        isHighBp && isHighSugar -> "DASH + Low-GI Sugar Diet Plan"
        isHighBp -> "Low-Salt DASH BP Control Diet"
        isHighSugar -> "Low-GI Diabetic Care Diet"
        else -> "Balanced Heart & Sugar Maintenance Diet"
    }
    val focusTelugu = when {
        isHighBp && isHighSugar -> "ఉప్పు & చక్కెర తగ్గించి, ఫైబర్ & మిల్లెట్స్ ఎక్కువ తీసుకోండి"
        isHighBp -> "రోజుకి ఉప్పు <5g, కూరగాయలు, పొటాషియం ఫుడ్స్ తీసుకోండి"
        isHighSugar -> "తెల్ల అన్నం తగ్గించి, రాగులు/జొన్నలు, ఆకుకూరలు తినండి"
        else -> "మీ BP & Sugar బాగుంది! ఇదే సమతుల్య ఆహారం & నడక కొనసాగించండి"
    }

    val meals = remember {
        listOf(
            DietMealItem(
                time = "6:30 AM",
                titleEn = "Early Morning Detox",
                titleTe = "ఉదయం పరగడుపున",
                foodDetails = "1 glass warm Fenugreek (Methi) soaked water + 4 soaked Almonds + 2 Walnuts",
                benefitTip = "Helps lower fasting blood sugar & relaxes blood vessels."
            ),
            DietMealItem(
                time = "8:30 AM",
                titleEn = "Healthy Breakfast",
                titleTe = "అల్పాహారం (తక్కువ ఉప్పు)",
                foodDetails = "2 Moong Dal Pesarattu OR Ragi Malt (Raagi Java) / Oats Upma + 2 Boiled Egg Whites",
                benefitTip = "High protein + slow-release carbs keep BP & sugar steady."
            ),
            DietMealItem(
                time = "11:00 AM",
                titleEn = "Mid-Morning Fruit",
                titleTe = "మధ్యలో పండు / మజ్జిగ",
                foodDetails = "1 Guava (Jaama) OR Half Apple OR 1 glass plain Buttermilk (zero salt)",
                benefitTip = "Rich in potassium & fiber without spiking glucose."
            ),
            DietMealItem(
                time = "1:30 PM",
                titleEn = "Smart Balanced Lunch",
                titleTe = "మధ్యాహ్న భోజనం",
                foodDetails = "2 Jowar/Ragi Rotis (or 1 small cup Brown Rice) + Palakura/Dal + Cucumber Salad + Curd",
                benefitTip = "Fill 50% plate with leafy greens & salad first before carbs."
            ),
            DietMealItem(
                time = "5:00 PM",
                titleEn = "Evening Snack",
                titleTe = "సాయంత్రం స్నాక్స్",
                foodDetails = "Handful Roasted Chana (Senagalu) or Foxnuts (Makhana) + Unsweetened Green Tea",
                benefitTip = "Replaces sugary biscuits, samosa, and pakoda cravings."
            ),
            DietMealItem(
                time = "8:00 PM",
                titleEn = "Light Early Dinner",
                titleTe = "రాత్రి భోజనం (తేలికపాటి)",
                foodDetails = "2 Phulkas or Millet Khichdi + Bitter Gourd (Kakarakaya) / Ridge Gourd Curry",
                benefitTip = "Finish dinner 2 hrs before sleep & walk 15 mins gently."
            )
        )
    }

    val foodsToEat = remember {
        listOf(
            "Leafy Greens (Palakura, Thotakura, Methi)",
            "Millets: Ragi, Jowar (Jonnalu), Korralu",
            "Bitter Gourd (Kakarakaya) & Lady Finger",
            "Garlic, Turmeric, Cinnamon & Methi Seeds",
            "Low-GI Fruits: Guava, Jamun, Apple, Papaya",
            "Moong Dal, Roasted Chana, Walnuts & Flaxseeds"
        )
    }

    val foodsToAvoid = remember {
        listOf(
            "Extra Table Salt, Pickles (Avakaya) & Papad",
            "White Sugar, Sweets, Bakery Cakes & Biscuits",
            "Polished White Rice excess & Maida items",
            "Deep-fried snacks (Bajji, Punugulu, Samosa)",
            "Packaged Fruit Juices, Cold Drinks & Sodas",
            "Processed / Salty chips & Red Meat"
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bp_sugar_food_diet_section"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Personalized Diet Header Card
        AccentLeftBorderCard(
            accentColor = AccentTipsTeal,
            cornerRadius = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AccentTipsTealSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalDining,
                            contentDescription = "Food and Diet Chart",
                            tint = AccentTipsTealDark,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Food & Diet Chart (ఆహార పట్టిక)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = NotoSansTeluguFamily
                            ),
                            color = InkPrimary
                        )
                        Text(
                            text = focusTitle,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = AccentTipsTealDark
                        )
                    }
                }

                Surface(
                    color = AccentTipsTealSoft.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = focusTelugu,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = NotoSansTeluguFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = AccentTipsTealDark,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                // Daily Meal Schedule
                meals.forEachIndexed { idx, meal ->
                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SurakshaGreenBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = SurakshaOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${meal.time} • ${meal.titleEn}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = InkPrimary
                                    )
                                }
                                Text(
                                    text = meal.titleTe,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = NotoSansTeluguFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = SurakshaGreenDark
                                )
                            }
                            Text(
                                text = meal.foodDetails,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary
                            )
                            Text(
                                text = "Tip: ${meal.benefitTip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                    if (idx < meals.lastIndex) {
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }

        // Foods to Eat Card (Green)
        AccentLeftBorderCard(
            accentColor = SurakshaGreen,
            cornerRadius = 18.dp,
            modifier = Modifier.testTag("foods_to_eat_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = SurakshaGreenDark)
                    Text(
                        text = "Foods to Eat ✓ (తినాల్సిన ఆహారం)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = NotoSansTeluguFamily
                        ),
                        color = SurakshaGreenDark
                    )
                }
                foodsToEat.forEach { item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = SurakshaGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary
                        )
                    }
                }
            }
        }

        // Foods to Avoid Card (Red)
        AccentLeftBorderCard(
            accentColor = RefCoralRed,
            cornerRadius = 18.dp,
            modifier = Modifier.testTag("foods_to_avoid_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Block, contentDescription = null, tint = RefCoralRed)
                    Text(
                        text = "Foods to Avoid ✗ (తినకూడనివి)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = NotoSansTeluguFamily
                        ),
                        color = RefCoralRed
                    )
                }
                foodsToAvoid.forEach { item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Block,
                            contentDescription = null,
                            tint = RefCoralRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary
                        )
                    }
                }
            }
        }

        // Daily Hydration & Walking Golden Rule Card
        Surface(
            color = RefBlueSoft,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, RefBlueBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(RefBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                        contentDescription = null,
                        tint = PureWhite
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Daily Golden Rule: Walk + Water",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = RefBlueDark
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = RefBlue, modifier = Modifier.size(14.dp))
                        Text(
                            text = "30-40 mins brisk walk + 2.5L water + <5g salt daily keeps BP & Sugar naturally balanced.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkPrimary
                        )
                    }
                }
            }
        }
    }
}
