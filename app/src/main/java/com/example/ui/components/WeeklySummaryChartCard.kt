package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyFitnessMetric
import com.example.ui.theme.AccentWalkGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreenDark
import java.text.NumberFormat
import java.util.Locale

enum class WeeklySummaryMetricType(val label: String) {
    STEPS("Steps"),
    DISTANCE("Distance"),
    CALORIES("Calories")
}

@Composable
fun WeeklySummaryChartCard(
    metrics: List<DailyFitnessMetric>,
    totalSteps: Int,
    totalDistanceKm: Float,
    totalCalories: Int,
    modifier: Modifier = Modifier,
    accentColor: Color = AccentWalkGreen
) {
    if (metrics.isEmpty()) return

    val formatter = remember { NumberFormat.getIntegerInstance(Locale("en", "IN")) }
    var selectedMetric by remember { mutableStateOf(WeeklySummaryMetricType.STEPS) }
    var selectedDayIndex by remember(metrics.size) { mutableIntStateOf(metrics.lastIndex) }

    val activeDay = metrics.getOrElse(selectedDayIndex) { metrics.last() }

    val values: List<Float> = remember(metrics, selectedMetric) {
        metrics.map { day ->
            when (selectedMetric) {
                WeeklySummaryMetricType.STEPS -> day.steps.toFloat()
                WeeklySummaryMetricType.DISTANCE -> day.distanceKm
                WeeklySummaryMetricType.CALORIES -> day.caloriesKcal.toFloat()
            }
        }
    }
    val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)

    AccentLeftBorderCard(
        accentColor = accentColor,
        cornerRadius = 22.dp,
        modifier = modifier.testTag("weekly_bar_chart_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accentColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BarChart,
                            contentDescription = "Weekly Fitness Summary",
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Weekly Summary • Last 7 Days",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "7 Rojula Steps, Distance & Calories",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 7-Day Aggregate KPI Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WeeklyKpiMiniTile(
                    icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    label = "7d Steps",
                    value = formatter.format(totalSteps),
                    accentColor = accentColor,
                    modifier = Modifier.weight(1f)
                )
                WeeklyKpiMiniTile(
                    icon = Icons.Rounded.Route,
                    label = "Distance",
                    value = String.format(Locale.US, "%.1f km", totalDistanceKm),
                    accentColor = accentColor,
                    modifier = Modifier.weight(1f)
                )
                WeeklyKpiMiniTile(
                    icon = Icons.Rounded.LocalFireDepartment,
                    label = "Burned",
                    value = "${formatter.format(totalCalories)} kcal",
                    accentColor = accentColor,
                    modifier = Modifier.weight(1f)
                )
            }

            // Metric Selector Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WeeklySummaryMetricType.entries.forEach { metric ->
                    val isSelected = selectedMetric == metric
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedMetric = metric },
                        label = {
                            Text(
                                text = metric.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor,
                            selectedLabelColor = PureWhite,
                            containerColor = accentColor.copy(alpha = 0.08f),
                            labelColor = accentColor
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = accentColor.copy(alpha = 0.25f),
                            selectedBorderColor = accentColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("weekly_metric_${metric.name.lowercase(Locale.US)}")
                    )
                }
            }

            // Selected Day Inspector Pill
            Surface(
                color = accentColor.copy(alpha = 0.08f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${activeDay.dayShortLabel} (${activeDay.isoDate.takeLast(5)})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (accentColor == AccentWalkGreen) SurakshaGreenDark else accentColor
                    )
                    Text(
                        text = "${formatter.format(activeDay.steps)} steps • ${String.format(Locale.US, "%.2f", activeDay.distanceKm)} km • ${activeDay.caloriesKcal} kcal",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // 7-Day Animated Bar Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .padding(top = 4.dp)
            ) {
                // Subtle horizontal guide lines
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 26.dp, top = 20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    HorizontalDivider(color = accentColor.copy(alpha = 0.12f), thickness = 1.dp)
                    HorizontalDivider(color = accentColor.copy(alpha = 0.12f), thickness = 1.dp)
                    HorizontalDivider(color = accentColor.copy(alpha = 0.22f), thickness = 1.dp)
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    metrics.forEachIndexed { index, day ->
                        val rawVal = values[index]
                        val fraction = (rawVal / maxVal).coerceIn(0.08f, 1f)
                        val animatedFraction by animateFloatAsState(
                            targetValue = fraction,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "weeklyBar_$index"
                        )
                        val isSelected = index == selectedDayIndex
                        val isToday = index == metrics.lastIndex

                        val formattedBarValue = when (selectedMetric) {
                            WeeklySummaryMetricType.STEPS -> {
                                if (day.steps >= 1000) String.format(Locale.US, "%.1fk", day.steps / 1000f)
                                else "${day.steps}"
                            }
                            WeeklySummaryMetricType.DISTANCE -> String.format(Locale.US, "%.1f", day.distanceKm)
                            WeeklySummaryMetricType.CALORIES -> "${day.caloriesKcal}"
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedDayIndex = index }
                                .semantics {
                                    contentDescription = "${day.dayShortLabel}: ${day.steps} steps, ${String.format(Locale.US, "%.1f", day.distanceKm)} km, ${day.caloriesKcal} kcal"
                                }
                                .testTag("weekly_bar_day_$index"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            // Compact value label above bar
                            Text(
                                text = formattedBarValue,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Bar area
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(if (isSelected) 24.dp else 20.dp)
                                        .fillMaxHeight(animatedFraction)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                        .background(
                                            when {
                                                isSelected -> accentColor
                                                isToday -> accentColor.copy(alpha = 0.65f)
                                                else -> accentColor.copy(alpha = 0.28f)
                                            }
                                        )
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = day.dayShortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (isSelected || isToday) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyKpiMiniTile(
    icon: ImageVector,
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = accentColor.copy(alpha = 0.08f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.18f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
