package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AppDestination
import com.example.data.DietFoodCategory
import com.example.data.DietMealPlanItem
import com.example.data.DietMealSlot
import com.example.data.FoodDietUiState
import com.example.data.IndianFoodItem
import com.example.data.LoggedCustomFoodItem
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import java.text.NumberFormat
import java.util.Locale

internal val ProteinBlue = Color(0xFF2563EB)
internal val ProteinBlueSoft = Color(0xFFDBEAFE)
internal val CarbsOrange = Color(0xFFF59E0B)
internal val CarbsOrangeSoft = Color(0xFFFEF3C7)
internal val FatYellowGreen = Color(0xFFA3B818)
internal val FatYellowSoft = Color(0xFFFEF9C3)
internal val WaterCardStart = Color(0xFFEBF7FF)
internal val WaterCardEnd = Color(0xFFD6EEFF)
internal val WaterBlueAccent = Color(0xFF1D7AFC)
internal val WaterBlueFill = Color(0xFF2997FF)
internal val HealthyTipBg = Color(0xFFE7F7D8)
internal val HealthyTipAccent = Color(0xFF2E7D32)

@Composable
internal fun FoodDietTopHeader(
    selectedCity: String,
    greetingText: String,
    onSelectCity: (String) -> Unit,
    onBack: () -> Unit,
    onBellClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val cities = remember { listOf("Hyderabad", "Bengaluru", "Chennai", "Vijayawada", "Warangal") }
    var cityMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Brand Strip: WalkSuraksha logo + "Food Diet - Healthy Eating UI/UX" Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("food_diet_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF165B3F),
                    border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.7f)),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = stringResource(R.string.brand_title),
                            tint = LimeBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column {
                    Text(
                        text = stringResource(R.string.brand_title),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        ),
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Every Step. More Rewards.",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = LimeAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFD6F487),
                border = BorderStroke(1.dp, LimeBright),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Food Diet",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            ),
                            color = ForestGreenDeep
                        )
                        Icon(
                            imageVector = Icons.Rounded.Eco,
                            contentDescription = null,
                            tint = EmeraldProgress,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = "Healthy Eating UI/UX",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp
                        ),
                        color = ForestGreenDeep.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Inside App Header: Location Hyderabad + Good Morning! + Eat Healthy, Live Better + Bell + Profile
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { cityMenuExpanded = true }
                            .padding(horizontal = 2.dp, vertical = 4.dp)
                            .testTag("food_diet_location_pill")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "City Location",
                            tint = LimeBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = selectedCity,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = PureWhite
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Change city",
                            tint = PureWhite.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = cityMenuExpanded,
                        onDismissRequest = { cityMenuExpanded = false }
                    ) {
                        cities.forEach { city ->
                            DropdownMenuItem(
                                text = { Text(city, fontWeight = if (city == selectedCity) FontWeight.Bold else FontWeight.Normal) },
                                onClick = {
                                    onSelectCity(city)
                                    cityMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Text(
                    text = greetingText,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp
                    ),
                    color = PureWhite
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Eat Healthy, Live Better",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = LimeBright
                    )
                    Icon(
                        imageVector = Icons.Rounded.Eco,
                        contentDescription = null,
                        tint = LimeAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onBellClick,
                    shape = CircleShape,
                    color = Color(0xFF145038),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("food_diet_bell_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "Nutrition reminders",
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 10.dp, end = 10.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444))
                                .border(1.dp, PureWhite, CircleShape)
                        )
                    }
                }

                Surface(
                    onClick = onProfileClick,
                    shape = CircleShape,
                    color = PureWhite,
                    border = BorderStroke(2.dp, LimeBright),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("food_diet_profile_avatar")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ramesh_avatar_1797412449484),
                        contentDescription = "User profile",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
internal fun DailyMacrosCalorieCard(
    foodDiet: FoodDietUiState,
    onViewPlanClick: () -> Unit
) {
    val formatter = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val animatedSweepProgress by animateFloatAsState(
        targetValue = foodDiet.calorieProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dietCalorieRingProgress"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = PureWhite,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("food_diet_daily_macros_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Green Ring with Fork + Leaf icon, "1,240 / 2,000 Kcal", "760 Kcal left", "62% Completed"
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.width(136.dp)
                ) {
                    Box(
                        modifier = Modifier.size(128.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 10.dp.toPx()
                            val inset = strokeWidth / 2f
                            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                            drawArc(
                                color = Color(0xFFE2E8F0),
                                startAngle = 135f,
                                sweepAngle = 270f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(EmeraldProgress, LimeBright, EmeraldProgress)
                                ),
                                startAngle = 135f,
                                sweepAngle = 270f * animatedSweepProgress.coerceAtLeast(0.03f),
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Restaurant,
                                    contentDescription = null,
                                    tint = ForestGreenPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Eco,
                                    contentDescription = null,
                                    tint = EmeraldProgress,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = formatter.format(foodDiet.totalKcal),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 23.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = InkPrimary
                            )
                            Text(
                                text = "/ ${formatter.format(foodDiet.calorieGoal)} Kcal",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = InkSecondary
                            )
                            Text(
                                text = "Calories",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = InkMuted
                            )
                            Text(
                                text = "${formatter.format(foodDiet.remainingKcal)} Kcal left",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                ),
                                color = ForestGreenPrimary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFDCFCE7),
                        border = BorderStroke(1.dp, EmeraldProgress.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = "${foodDiet.caloriePercent}% Completed",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = ForestGreenDeep,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Right: Daily Macros + View Plan > + Protein / Carbs / Fat rows
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Macros",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            ),
                            color = InkPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onViewPlanClick)
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("food_diet_view_plan_button")
                        ) {
                            Text(
                                text = "View Plan",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = EmeraldProgress
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "View Plan",
                                tint = EmeraldProgress,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    MacroProgressRow(
                        label = "Protein",
                        grams = foodDiet.proteinG,
                        goalGrams = foodDiet.proteinGoalG,
                        icon = Icons.Rounded.FitnessCenter,
                        iconBg = ProteinBlueSoft,
                        barColor = ProteinBlue
                    )
                    MacroProgressRow(
                        label = "Carbs",
                        grams = foodDiet.carbsG,
                        goalGrams = foodDiet.carbsGoalG,
                        icon = Icons.Rounded.Grain,
                        iconBg = CarbsOrangeSoft,
                        barColor = CarbsOrange
                    )
                    MacroProgressRow(
                        label = "Fat",
                        grams = foodDiet.fatG,
                        goalGrams = foodDiet.fatGoalG,
                        icon = Icons.Rounded.WaterDrop,
                        iconBg = FatYellowSoft,
                        barColor = FatYellowGreen
                    )
                }
            }

            // Bottom 2 Small Cards: Fiber 18g / 30g + Health Score 82 / 100
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDCFCE7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Eco,
                                contentDescription = "Fiber",
                                tint = EmeraldProgress,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Fiber",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                            Text(
                                text = "${foodDiet.fiberG}g / ${foodDiet.fiberGoalG}g",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                ),
                                color = InkPrimary
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFDCFCE7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = "Health Score",
                                    tint = EmeraldProgress,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Health Score",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                                Text(
                                    text = "${foodDiet.dietHealthScore} / 100",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    ),
                                    color = InkPrimary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = EmeraldProgress,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroProgressRow(
    label: String,
    grams: Int,
    goalGrams: Int,
    icon: ImageVector,
    iconBg: Color,
    barColor: Color
) {
    val pct = ((grams.toFloat() / goalGrams.coerceAtLeast(1)) * 100f).toInt().coerceIn(0, 100)
    val fraction by animateFloatAsState(
        targetValue = (grams.toFloat() / goalGrams.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "macroBar_$label"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                contentDescription = label,
                tint = barColor,
                modifier = Modifier.size(16.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    ),
                    color = InkPrimary
                )
                Text(
                    text = "${grams}g / ${goalGrams}g",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = InkPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFE2E8F0))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction.coerceAtLeast(0.05f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(barColor)
                    )
                }
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = barColor
                )
            }
        }
    }
}

@Composable
internal fun FoodDietWaterIntakeCard(
    waterGlasses: Int,
    waterGoal: Int = 8,
    onAddWaterGlass: () -> Unit,
    onOpenFullWaterTracker: () -> Unit
) {
    val safeGoal = waterGoal.coerceAtLeast(8)
    val clampedGlasses = waterGlasses.coerceIn(0, safeGoal)
    val litersConsumed = remember(waterGlasses) {
        String.format(Locale.US, "%.1f", waterGlasses * 0.25f)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, Color(0xFFBAE6FD)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("food_diet_water_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(WaterCardStart, WaterCardEnd)))
        ) {
            // Subtle decorative water wave
            Canvas(modifier = Modifier.matchParentSize()) {
                val path = Path().apply {
                    moveTo(size.width * 0.48f, size.height)
                    cubicTo(
                        size.width * 0.65f, size.height * 0.42f,
                        size.width * 0.82f, size.height * 0.25f,
                        size.width, size.height * 0.55f
                    )
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(path = path, color = Color(0xFF7DD3FC).copy(alpha = 0.22f))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Water Glass Illustration
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenFullWaterTracker),
                        contentAlignment = Alignment.Center
                    ) {
                        WaterGlassHeroCanvas(fillFraction = clampedGlasses.toFloat() / safeGoal)
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Water Intake",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            ),
                            color = InkPrimary
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = InkPrimary)) {
                                    append("$waterGlasses / $safeGoal ")
                                }
                                withStyle(SpanStyle(fontWeight = FontWeight.Medium, color = InkSecondary)) {
                                    append("Glasses • ")
                                }
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = WaterBlueAccent)) {
                                    append("$litersConsumed L of 2.5 L")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp)
                        )
                    }

                    Surface(
                        onClick = onAddWaterGlass,
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, WaterBlueAccent.copy(alpha = 0.35f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("food_diet_add_water_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add 1 glass water",
                                tint = WaterBlueAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Add",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = WaterBlueAccent
                            )
                        }
                    }
                }

                // 8 Glass icons row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(safeGoal) { index ->
                        val filled = index < clampedGlasses
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(28.dp)
                                .clickable(onClick = onAddWaterGlass),
                            contentAlignment = Alignment.Center
                        ) {
                            MiniWaterGlassIcon(filled = filled)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WaterGlassHeroCanvas(fillFraction: Float) {
    Canvas(modifier = Modifier.size(46.dp)) {
        val topLeft = size.width * 0.18f
        val topRight = size.width * 0.82f
        val botLeft = size.width * 0.27f
        val botRight = size.width * 0.73f
        val topY = size.height * 0.10f
        val botY = size.height * 0.92f

        val glassPath = Path().apply {
            moveTo(topLeft, topY)
            lineTo(topRight, topY)
            lineTo(botRight, botY)
            lineTo(botLeft, botY)
            close()
        }
        drawPath(path = glassPath, color = PureWhite.copy(alpha = 0.85f))

        val level = fillFraction.coerceIn(0.18f, 0.92f)
        val waterTopY = botY - (botY - topY) * level
        val t = (waterTopY - topY) / (botY - topY)
        val wlX = topLeft + (botLeft - topLeft) * t
        val wrX = topRight - (topRight - botRight) * t

        val waterPath = Path().apply {
            moveTo(wlX, waterTopY)
            lineTo(wrX, waterTopY)
            lineTo(botRight, botY)
            lineTo(botLeft, botY)
            close()
        }
        drawPath(
            path = waterPath,
            brush = Brush.verticalGradient(listOf(Color(0xFF60A5FA), WaterBlueAccent))
        )
        drawCircle(color = PureWhite.copy(alpha = 0.7f), radius = 2.2.dp.toPx(), center = Offset(size.width * 0.44f, size.height * 0.72f))
        drawCircle(color = PureWhite.copy(alpha = 0.6f), radius = 1.6.dp.toPx(), center = Offset(size.width * 0.56f, size.height * 0.64f))
        drawPath(path = glassPath, color = Color(0xFF64748B).copy(alpha = 0.45f), style = Stroke(width = 1.6.dp.toPx()))
    }
}

@Composable
private fun MiniWaterGlassIcon(filled: Boolean) {
    Canvas(modifier = Modifier.size(width = 18.dp, height = 24.dp)) {
        val topL = size.width * 0.08f
        val topR = size.width * 0.92f
        val botL = size.width * 0.22f
        val botR = size.width * 0.78f
        val topY = size.height * 0.08f
        val botY = size.height * 0.94f

        val outline = Path().apply {
            moveTo(topL, topY)
            lineTo(topR, topY)
            lineTo(botR, botY)
            lineTo(botL, botY)
            close()
        }
        if (filled) {
            val fillPath = Path().apply {
                moveTo(topL + 1.2f, size.height * 0.28f)
                lineTo(topR - 1.2f, size.height * 0.28f)
                lineTo(botR, botY)
                lineTo(botL, botY)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(listOf(WaterBlueFill, WaterBlueAccent))
            )
            drawPath(
                path = outline,
                color = WaterBlueAccent,
                style = Stroke(width = 1.4.dp.toPx())
            )
        } else {
            drawPath(path = outline, color = PureWhite.copy(alpha = 0.55f))
            drawPath(
                path = outline,
                color = Color(0xFF93C5FD),
                style = Stroke(width = 1.3.dp.toPx())
            )
        }
    }
}

@Composable
internal fun DietMealPlanCard(
    meal: DietMealPlanItem,
    onToggleLogged: () -> Unit,
    onEditMeal: () -> Unit,
    onAddFoodToMeal: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        shadowElevation = 3.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (meal.isLogged) EmeraldProgress.copy(alpha = 0.30f) else Color(0xFFE2E8F0)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("food_diet_meal_card_${meal.slot.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IndianMealPlateGraphic(slot = meal.slot)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = meal.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp
                        ),
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val (timeBg, timeTint, timeIcon) = when (meal.slot) {
                        DietMealSlot.BREAKFAST -> Triple(Color(0xFFDCFCE7), EmeraldProgress, Icons.Rounded.WbSunny)
                        DietMealSlot.LUNCH -> Triple(Color(0xFFFEF3C7), Color(0xFFD97706), Icons.Rounded.WbSunny)
                        DietMealSlot.EVENING_SNACK -> Triple(Color(0xFFFFEDD5), Color(0xFFEA580C), Icons.Rounded.LocalCafe)
                        DietMealSlot.DINNER -> Triple(Color(0xFFE0F2FE), Color(0xFF0284C7), Icons.Rounded.NightsStay)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = timeBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = timeIcon,
                                contentDescription = null,
                                tint = timeTint,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = meal.timeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = InkPrimary
                            )
                        }
                    }
                }

                Text(
                    text = meal.itemsSummary,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = InkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFFFF7ED),
                        border = BorderStroke(1.dp, Color(0xFFFED7AA))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFFEA580C),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "${meal.kcal} Kcal",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = InkPrimary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFF1F5F9)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF64748B))
                            )
                            Text(
                                text = "${meal.proteinG}g Protein",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = InkSecondary
                            )
                        }
                    }
                }
            }

            if (meal.isLogged) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleLogged)
                            .testTag("meal_logged_tick_${meal.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(EmeraldProgress),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "${meal.title} logged",
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Box {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { menuExpanded = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Meal options",
                                tint = InkMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Add Indian Food to ${meal.title}") },
                                onClick = {
                                    menuExpanded = false
                                    onAddFoodToMeal()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Edit Meal Plan") },
                                onClick = {
                                    menuExpanded = false
                                    onEditMeal()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Unmark as Logged") },
                                onClick = {
                                    menuExpanded = false
                                    onToggleLogged()
                                }
                            )
                        }
                    }
                }
            } else {
                Surface(
                    onClick = onToggleLogged,
                    shape = RoundedCornerShape(50),
                    color = PureWhite,
                    border = BorderStroke(1.3.dp, EmeraldProgress.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("meal_add_button_${meal.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add ${meal.title}",
                            tint = EmeraldProgress,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Add",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = EmeraldProgress
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun IndianMealPlateGraphic(slot: DietMealSlot) {
    Surface(
        shape = CircleShape,
        color = Color(0xFFF8FAFC),
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.size(64.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension / 2f

            // Plate base
            drawCircle(color = Color(0xFFF1F5F9), radius = r, center = Offset(cx, cy))
            drawCircle(color = PureWhite, radius = r * 0.88f, center = Offset(cx, cy))

            when (slot) {
                DietMealSlot.BREAKFAST -> {
                    // 2 Fluffy Idlis + Orange Sambar bowl + Green Sprouts
                    drawCircle(color = Color(0xFFEA580C), radius = r * 0.28f, center = Offset(cx + r * 0.24f, cy - r * 0.30f))
                    drawCircle(color = Color(0xFFF97316), radius = r * 0.22f, center = Offset(cx + r * 0.24f, cy - r * 0.30f))
                    drawCircle(color = Color(0xFF16A34A), radius = r * 0.17f, center = Offset(cx + r * 0.32f, cy + r * 0.28f))
                    drawCircle(color = Color(0xFFFDE047), radius = r * 0.08f, center = Offset(cx + r * 0.28f, cy + r * 0.25f))
                    drawCircle(color = Color(0xFFE2E8F0), radius = r * 0.27f, center = Offset(cx - r * 0.26f, cy - r * 0.12f))
                    drawCircle(color = Color(0xFFFAF8F5), radius = r * 0.24f, center = Offset(cx - r * 0.27f, cy - r * 0.13f))
                    drawCircle(color = Color(0xFFE2E8F0), radius = r * 0.27f, center = Offset(cx - r * 0.06f, cy + r * 0.26f))
                    drawCircle(color = Color(0xFFFAF8F5), radius = r * 0.24f, center = Offset(cx - r * 0.07f, cy + r * 0.25f))
                }
                DietMealSlot.LUNCH -> {
                    // Indian Thali: Brown rice, 2 Rotis, Yellow Dal, Curd, Green Salad
                    drawCircle(color = Color(0xFFD97706), radius = r * 0.90f, center = Offset(cx, cy), style = Stroke(width = 2.dp.toPx()))
                    drawCircle(color = Color(0xFFD6B89C), radius = r * 0.28f, center = Offset(cx - r * 0.24f, cy - r * 0.24f))
                    drawCircle(color = Color(0xFFF59E0B), radius = r * 0.26f, center = Offset(cx + r * 0.25f, cy - r * 0.20f))
                    drawCircle(color = Color(0xFFFDE68A), radius = r * 0.24f, center = Offset(cx + r * 0.28f, cy - r * 0.15f))
                    drawCircle(color = Color(0xFFEAB308), radius = r * 0.22f, center = Offset(cx - r * 0.30f, cy + r * 0.22f))
                    drawCircle(color = Color(0xFFF8FAFC), radius = r * 0.20f, center = Offset(cx + r * 0.05f, cy + r * 0.34f))
                    drawCircle(color = Color(0xFF22C55E), radius = r * 0.18f, center = Offset(cx + r * 0.35f, cy + r * 0.24f))
                }
                DietMealSlot.EVENING_SNACK -> {
                    // Makhana & Nuts bowl + Green Tea cup
                    drawCircle(color = Color(0xFF92400E), radius = r * 0.45f, center = Offset(cx - r * 0.18f, cy + r * 0.10f))
                    drawCircle(color = Color(0xFFFEF3C7), radius = r * 0.14f, center = Offset(cx - r * 0.25f, cy + r * 0.04f))
                    drawCircle(color = Color(0xFFFDE68A), radius = r * 0.13f, center = Offset(cx - r * 0.06f, cy + r * 0.14f))
                    drawCircle(color = Color(0xFFFEF9C3), radius = r * 0.12f, center = Offset(cx - r * 0.22f, cy + r * 0.22f))
                    drawCircle(color = Color(0xFF65A30D), radius = r * 0.30f, center = Offset(cx + r * 0.32f, cy - r * 0.18f))
                    drawCircle(color = Color(0xFF84CC16), radius = r * 0.22f, center = Offset(cx + r * 0.32f, cy - r * 0.18f))
                }
                DietMealSlot.DINNER -> {
                    // Veg Khichdi & Paneer Tikka cubes + Salad
                    drawCircle(color = Color(0xFF78350F), radius = r * 0.72f, center = Offset(cx - r * 0.06f, cy + r * 0.04f))
                    drawCircle(color = Color(0xFFF59E0B), radius = r * 0.60f, center = Offset(cx - r * 0.06f, cy + r * 0.04f))
                    // Paneer cubes
                    drawRoundRect(
                        color = Color(0xFFFEF3C7),
                        topLeft = Offset(cx - r * 0.25f, cy - r * 0.16f),
                        size = Size(r * 0.24f, r * 0.22f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    drawRoundRect(
                        color = Color(0xFFFDE68A),
                        topLeft = Offset(cx + r * 0.02f, cy + r * 0.06f),
                        size = Size(r * 0.24f, r * 0.22f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    // Green salad garnish
                    drawCircle(color = Color(0xFF16A34A), radius = r * 0.20f, center = Offset(cx + r * 0.42f, cy - r * 0.26f))
                    drawCircle(color = Color(0xFFEF4444), radius = r * 0.09f, center = Offset(cx + r * 0.40f, cy - r * 0.22f))
                }
            }
        }
    }
}

@Composable
internal fun AddedCustomFoodsCard(
    foods: List<LoggedCustomFoodItem>,
    onRemoveFood: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, EmeraldProgress.copy(alpha = 0.28f)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("food_diet_custom_logged_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Added Indian Foods Today (${foods.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkPrimary
                )
                Text(
                    text = "+${foods.sumOf { it.kcal }} Kcal",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = EmeraldProgress
                )
            }

            foods.forEachIndexed { idx, item ->
                if (idx > 0) {
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${item.slotName} • ${item.servingLabel} • ${item.kcal} Kcal • ${item.proteinG}g P",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onRemoveFood(item.id) }
                            .testTag("remove_custom_food_${item.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove ${item.name}",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun HealthyTipCard(
    tipIndex: Int,
    onClick: () -> Unit
) {
    val tips = remember {
        listOf(
            "Add seasonal fruits & vegetables for better nutrition!",
            "Pair Dal with Brown Rice or Roti for complete plant protein.",
            "Have soaked almonds & roasted makhana instead of fried snacks.",
            "Drink warm water or jeera water 20 mins before meals for digestion.",
            "Include curd or spiced buttermilk (chaas) with lunch for gut health."
        )
    }
    val currentTip = tips[tipIndex.coerceIn(0, tips.lastIndex)]

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.55f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("food_diet_healthy_tip_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(LimeBright, EmeraldProgress))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = "Healthy Tip",
                    tint = PureWhite,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Healthy Tip",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    ),
                    color = ForestGreenDeep
                )
                Text(
                    text = currentTip,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp
                    ),
                    color = InkPrimary
                )
            }

            Icon(
                imageVector = Icons.Rounded.Eco,
                contentDescription = null,
                tint = HealthyTipAccent.copy(alpha = 0.7f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
internal fun FoodDietBottomNavBar(
    activeDestination: AppDestination = AppDestination.FoodDiet,
    onNavigate: (AppDestination) -> Unit
) {
    Surface(
        color = PureWhite,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FoodDietNavTab(
                icon = Icons.Rounded.Home,
                label = "Home",
                selected = activeDestination == AppDestination.WalkAndRun,
                onClick = { onNavigate(AppDestination.WalkAndRun) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("food_diet_nav_home")
            )
            FoodDietNavTab(
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                label = "Activity",
                selected = activeDestination == AppDestination.LiveGpsTracker,
                onClick = { onNavigate(AppDestination.LiveGpsTracker) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("food_diet_nav_activity")
            )
            FoodDietNavTab(
                icon = Icons.Rounded.Restaurant,
                label = "Food Diet",
                selected = activeDestination == AppDestination.FoodDiet,
                onClick = { onNavigate(AppDestination.FoodDiet) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("food_diet_nav_food_diet")
            )
            FoodDietNavTab(
                icon = Icons.Rounded.CardGiftcard,
                label = "Rewards",
                selected = activeDestination == AppDestination.Reward,
                onClick = { onNavigate(AppDestination.Reward) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("food_diet_nav_rewards")
            )
            FoodDietNavTab(
                icon = Icons.Rounded.Person,
                label = "Profile",
                selected = activeDestination == AppDestination.Account,
                onClick = { onNavigate(AppDestination.Account) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("food_diet_nav_profile")
            )
        }
    }
}

@Composable
private fun FoodDietNavTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inactiveGrey = Color(0xFF6B7280)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) LimeAccent else Color.Transparent,
        modifier = modifier.height(54.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) ForestGreenDeep else inactiveGrey,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = if (selected) ForestGreenDeep else inactiveGrey,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun SearchIndianFoodDialog(
    foodsCatalog: List<IndianFoodItem>,
    initialSlot: DietMealSlot,
    onDismiss: () -> Unit,
    onAddFood: (IndianFoodItem, DietMealSlot, Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(DietFoodCategory.ALL) }
    var selectedSlot by remember { mutableStateOf(initialSlot) }
    var servings by remember { mutableIntStateOf(1) }

    val filteredFoods = remember(foodsCatalog, query, selectedCategory) {
        foodsCatalog.filter { food ->
            val matchesCat = selectedCategory == DietFoodCategory.ALL || food.category == selectedCategory
            val q = query.trim()
            val matchesQuery = q.isEmpty() ||
                food.name.contains(q, ignoreCase = true) ||
                food.category.label.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = PureWhite,
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.84f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Search Indian Foods",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkPrimary
                        )
                        Text(
                            text = "Idli, Dosa, Rice, Roti, Dal, Paneer & more",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close food search",
                                tint = InkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search Idli, Dosa, Rice, Roti, Dal...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = EmeraldProgress
                        )
                    },
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable { query = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = InkMuted)
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldProgress,
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("food_diet_search_input")
                )

                // Meal Slot + Serving Picker
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DietMealSlot.entries.forEach { slot ->
                        val active = slot == selectedSlot
                        Surface(
                            onClick = { selectedSlot = slot },
                            shape = RoundedCornerShape(50),
                            color = if (active) ForestGreenPrimary else Color(0xFFF1F5F9),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = slot.label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) PureWhite else InkPrimary
                                )
                            }
                        }
                    }
                }

                // Category Chips + Servings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DietFoodCategory.entries.forEach { cat ->
                            val selected = cat == selectedCategory
                            Surface(
                                onClick = { selectedCategory = cat },
                                shape = RoundedCornerShape(50),
                                color = if (selected) Color(0xFFDCFCE7) else Color(0xFFF8FAFC),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) EmeraldProgress else Color(0xFFE2E8F0)
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) ForestGreenDeep else InkSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        onClick = { servings = if (servings >= 3) 1 else servings + 1 },
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFFEF3C7),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${servings}x Serving",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = InkPrimary
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(filteredFoods, key = { it.id }) { food ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = food.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "${food.servingLabel} • ${food.kcal * servings} Kcal",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = ForestGreenPrimary
                                    )
                                    Text(
                                        text = "P: ${food.proteinG * servings}g • C: ${food.carbsG * servings}g • F: ${food.fatG * servings}g • Fiber: ${food.fiberG * servings}g",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = InkSecondary
                                    )
                                }

                                Button(
                                    onClick = { onAddFood(food, selectedSlot, servings) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LimeBright,
                                        contentColor = LimeDeepInk
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("log_indian_food_${food.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add ${food.name}",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Log",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
