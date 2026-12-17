package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDestination
import com.example.data.DietMealPlanItem
import com.example.data.DietMealSlot
import com.example.data.FoodDietUiState
import com.example.data.IndianFoodItem
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import java.util.Calendar

@Composable
fun FoodDietScreen(
    foodDietState: FoodDietUiState,
    waterGlasses: Int,
    waterGoal: Int = 8,
    statusBannerMessage: String? = null,
    onToggleMealLogged: (String) -> Unit,
    onAddIndianFood: (IndianFoodItem, DietMealSlot, Int) -> Unit,
    onRemoveCustomFood: (String) -> Unit,
    onUpdateMealPlan: (String, String, Int, Int) -> Unit,
    onAddWaterGlass: () -> Unit,
    onCycleHealthyTip: () -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit
) {
    BackHandler(onBack = onBack)

    val snackbarHostState = remember { SnackbarHostState() }
    var selectedCity by remember { mutableStateOf("Hyderabad") }
    var showSearchFoodDialog by remember { mutableStateOf(false) }
    var searchInitialSlot by remember { mutableStateOf(DietMealSlot.LUNCH) }
    var showViewPlanDialog by remember { mutableStateOf(false) }
    var showNutritionBellDialog by remember { mutableStateOf(false) }
    var editingMeal by remember { mutableStateOf<DietMealPlanItem?>(null) }

    val greetingText = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good Morning!"
            hour < 17 -> "Good Afternoon!"
            else -> "Good Evening!"
        }
    }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    Scaffold(
        containerColor = ForestGreenDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            FoodDietBottomNavBar(
                activeDestination = AppDestination.FoodDiet,
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ForestGreenDeep,
                            ForestGreenPrimary,
                            ForestGreenMid
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            // Subtle sunlit emerald backdrop glow
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(LimeAccent.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.80f, size.height * 0.12f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.80f, size.height * 0.12f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                FoodDietTopHeader(
                    selectedCity = selectedCity,
                    greetingText = greetingText,
                    onSelectCity = { selectedCity = it },
                    onBack = onBack,
                    onBellClick = { showNutritionBellDialog = true },
                    onProfileClick = onOpenDrawer
                )

                DailyMacrosCalorieCard(
                    foodDiet = foodDietState,
                    onViewPlanClick = { showViewPlanDialog = true }
                )

                FoodDietWaterIntakeCard(
                    waterGlasses = waterGlasses,
                    waterGoal = waterGoal,
                    onAddWaterGlass = onAddWaterGlass,
                    onOpenFullWaterTracker = { onNavigate(AppDestination.WaterTracker) }
                )

                // Today's Diet Plan Header + Edit Plan + See All >
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Today's Diet Plan",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            ),
                            color = PureWhite
                        )
                        Icon(
                            imageVector = Icons.Rounded.Eco,
                            contentDescription = null,
                            tint = LimeBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = {
                                editingMeal = foodDietState.meals.firstOrNull { !it.isLogged }
                                    ?: foodDietState.meals.firstOrNull()
                            },
                            shape = RoundedCornerShape(50),
                            color = PureWhite.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("food_diet_edit_plan_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit Plan",
                                    tint = LimeBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Edit Plan",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = LimeBright
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    searchInitialSlot = DietMealSlot.LUNCH
                                    showSearchFoodDialog = true
                                }
                                .padding(horizontal = 4.dp, vertical = 8.dp)
                                .testTag("food_diet_see_all_button")
                        ) {
                            Text(
                                text = "See All",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = PureWhite
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "See all Indian foods",
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // 4 Meal Cards
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    foodDietState.meals.forEach { meal ->
                        DietMealPlanCard(
                            meal = meal,
                            onToggleLogged = { onToggleMealLogged(meal.id) },
                            onEditMeal = { editingMeal = meal },
                            onAddFoodToMeal = {
                                searchInitialSlot = meal.slot
                                showSearchFoodDialog = true
                            }
                        )
                    }
                }

                if (foodDietState.customLoggedFoods.isNotEmpty()) {
                    AddedCustomFoodsCard(
                        foods = foodDietState.customLoggedFoods,
                        onRemoveFood = onRemoveCustomFood
                    )
                }

                // Big Lime Green Gradient CTA Button "+ Add Food ->"
                Surface(
                    onClick = {
                        searchInitialSlot = DietMealSlot.EVENING_SNACK
                        showSearchFoodDialog = true
                    },
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("food_diet_add_food_cta")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(LimeBright, LimeAccent, EmeraldProgress)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = ForestGreenDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Add Food",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                ),
                                color = LimeDeepInk
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = LimeDeepInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                HealthyTipCard(
                    tipIndex = foodDietState.healthyTipIndex,
                    onClick = onCycleHealthyTip
                )

                // Subtle Firebase Sync Status Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDone,
                        contentDescription = null,
                        tint = LimeBright.copy(alpha = 0.85f),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (foodDietState.savedToFirebase) {
                            "Daily Nutrition Synced to Cloud • ${foodDietState.lastSyncedLabel}"
                        } else {
                            "Indian Nutrition Tracker • ${foodDietState.lastSyncedLabel}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.78f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    if (showSearchFoodDialog) {
        SearchIndianFoodDialog(
            foodsCatalog = foodDietState.indianFoodsCatalog,
            initialSlot = searchInitialSlot,
            onDismiss = { showSearchFoodDialog = false },
            onAddFood = { food, slot, servings ->
                onAddIndianFood(food, slot, servings)
                showSearchFoodDialog = false
            }
        )
    }

    if (showViewPlanDialog) {
        AlertDialog(
            onDismissRequest = { showViewPlanDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = EmeraldProgress
                )
            },
            title = {
                Text(
                    text = "Balanced Indian Diet Plan",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Daily Target: ${foodDietState.calorieGoal} Kcal • Health Score ${foodDietState.dietHealthScore}/100")
                    HorizontalDivider()
                    Text("• Protein: ${foodDietState.proteinG}g / ${foodDietState.proteinGoalG}g (Dal, Sprouts, Curd, Paneer)")
                    Text("• Carbs: ${foodDietState.carbsG}g / ${foodDietState.carbsGoalG}g (Idli, Brown Rice, Whole Wheat Roti)")
                    Text("• Fat: ${foodDietState.fatG}g / ${foodDietState.fatGoalG}g (Mixed Nuts, A2 Ghee, Paneer)")
                    Text("• Fiber: ${foodDietState.fiberG}g / ${foodDietState.fiberGoalG}g (Salads, Fruits & Whole Grains)")
                    Text("• Hydration: $waterGlasses / $waterGoal Glasses synced with Water Tracker")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showViewPlanDialog = false
                        showSearchFoodDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    )
                ) {
                    Text("Add Food", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showViewPlanDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showNutritionBellDialog) {
        AlertDialog(
            onDismissRequest = { showNutritionBellDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = ForestGreenPrimary
                )
            },
            title = {
                Text(
                    text = "Diet & Water Reminders",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Breakfast (7:30 AM): Complete! 320 Kcal logged.")
                    Text("• Lunch (1:00 PM): Complete! 540 Kcal logged.")
                    Text("• Evening Snack (5:00 PM): Roasted Makhana & Green Tea reminder.")
                    Text("• Dinner (8:00 PM): Light Veg Khichdi & Paneer Tikka.")
                    Text("• Water Intake: $waterGlasses / $waterGoal glasses completed today.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showNutritionBellDialog = false }) {
                    Text("Got It", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    editingMeal?.let { mealToEdit ->
        EditMealPlanDialog(
            meal = mealToEdit,
            onDismiss = { editingMeal = null },
            onSave = { summary, kcal, protein ->
                onUpdateMealPlan(mealToEdit.id, summary, kcal, protein)
                editingMeal = null
            }
        )
    }
}

@Composable
private fun EditMealPlanDialog(
    meal: DietMealPlanItem,
    onDismiss: () -> Unit,
    onSave: (String, Int, Int) -> Unit
) {
    var itemsText by remember(meal.id) { mutableStateOf(meal.itemsSummary) }
    var kcalText by remember(meal.id) { mutableStateOf(meal.kcal.toString()) }
    var proteinText by remember(meal.id) { mutableStateOf(meal.proteinG.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit ${meal.title} (${meal.timeLabel})",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = itemsText,
                    onValueChange = { itemsText = it },
                    label = { Text("Food Items") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = kcalText,
                        onValueChange = { kcalText = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Calories (Kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = proteinText,
                        onValueChange = { proteinText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Protein (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val kcal = kcalText.toIntOrNull() ?: meal.kcal
                    val protein = proteinText.toIntOrNull() ?: meal.proteinG
                    onSave(itemsText, kcal, protein)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = LimeBright,
                    contentColor = LimeDeepInk
                )
            ) {
                Text("Save Plan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
