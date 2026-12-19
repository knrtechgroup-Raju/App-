package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDestination
import com.example.data.HealthTipItem
import com.example.data.HealthTipV2Article
import com.example.data.HealthTipV2Category
import com.example.data.SafetyLocationHelper
import com.example.data.WalkSurakshaUiState
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WalkDarkGreenText
import com.example.ui.theme.WalkLimeGreen
import com.example.ui.theme.WalkSubLightGreen
import java.util.Locale

@Composable
fun HealthTipsV2Screen(
    uiState: WalkSurakshaUiState,
    onReadTip: (HealthTipItem) -> Unit,
    onShareTipBonus: (HealthTipItem) -> Unit,
    onToggleBookmark: (String, String) -> Unit,
    onGenerateTodayTip: () -> Unit,
    onTest6AmNotification: () -> Unit,
    onDismissBanner: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(HealthTipV2Category.ALL) }
    var showSavedOnly by remember { mutableStateOf(false) }
    var showAllExpanded by remember { mutableStateOf(false) }
    var selectedArticle by remember { mutableStateOf<HealthTipV2Article?>(null) }
    var showGoalsDialog by remember { mutableStateOf(false) }
    var showBellAlertDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    val curatedArticles = remember { defaultHealthTipsV2Catalog() }

    val cloudAndAiArticles = remember(uiState.allFirestoreHealthTips, uiState.aiGeneratedTips) {
        val combinedRaw = (uiState.allFirestoreHealthTips + uiState.aiGeneratedTips)
            .distinctBy { it.tipIdKey }
        combinedRaw.map { item ->
            val v2Cat = HealthTipV2Category.fromRawCategory(item.category)
            val bodyEn = item.bodyEnglish.ifBlank { item.bodyTelugu }
            val wordCount = bodyEn.split(Regex("\\s+")).size
            val mins = ((wordCount / 35) + 2).coerceIn(2, 6)
            HealthTipV2Article(
                tipKey = item.tipIdKey,
                titleEn = item.titleTenglish.ifBlank { "${item.category} Health Tip" },
                titleTe = if (item.bodyTelugu != bodyEn) item.bodyTelugu.take(40) else "${v2Cat.labelTe} చిట్కా",
                summaryEn = bodyEn,
                summaryTe = if (item.bodyTelugu != bodyEn) item.bodyTelugu else "",
                detailGuide = buildString {
                    append(bodyEn)
                    if (item.bodyTelugu.isNotBlank() && item.bodyTelugu != bodyEn) {
                        append("\n\n")
                        append(item.bodyTelugu)
                    }
                },
                readMinutes = mins,
                category = v2Cat,
                imageRes = drawableForCategory(v2Cat),
                isFeatured = false,
                isFromFirestore = item.isFromFirebase
            )
        }
    }

    // List articles shown in "Health Tips For You": 5 curated (excluding featured breakfast duplicate unless filtered) + Firestore admin/AI tips
    val allListArticles = remember(curatedArticles, cloudAndAiArticles) {
        val curatedFeed = curatedArticles.filterNot { it.tipKey == "v2_featured_healthy_breakfast" }
        val existingTitles = curatedFeed.map { it.titleEn.lowercase(Locale.US) }.toSet()
        val extraCloud = cloudAndAiArticles.filterNot {
            it.titleEn.lowercase(Locale.US) in existingTitles
        }
        curatedFeed + extraCloud
    }

    val featuredSlides = remember(curatedArticles) {
        curatedArticles.filter { it.isFeatured }
    }

    val filteredArticles = remember(allListArticles, selectedCategory, searchQuery, showSavedOnly, uiState.bookmarkedHealthTipIds) {
        val q = searchQuery.trim().lowercase(Locale.US)
        allListArticles.filter { article ->
            val matchesCat = selectedCategory == HealthTipV2Category.ALL || article.category == selectedCategory
            val matchesSaved = !showSavedOnly || article.tipKey in uiState.bookmarkedHealthTipIds
            val matchesQuery = q.isBlank() ||
                article.titleEn.lowercase(Locale.US).contains(q) ||
                article.titleTe.lowercase(Locale.US).contains(q) ||
                article.summaryEn.lowercase(Locale.US).contains(q) ||
                article.summaryTe.lowercase(Locale.US).contains(q) ||
                article.category.labelEn.lowercase(Locale.US).contains(q)
            matchesCat && matchesSaved && matchesQuery
        }
    }

    val displayedArticles = remember(filteredArticles, showAllExpanded, selectedCategory, searchQuery, showSavedOnly) {
        if (showAllExpanded || selectedCategory != HealthTipV2Category.ALL || searchQuery.isNotBlank() || showSavedOnly) {
            filteredArticles
        } else {
            filteredArticles.take(5)
        }
    }

    val toHealthTipItem: (HealthTipV2Article) -> HealthTipItem = { article ->
        HealthTipItem(
            id = article.tipKey.hashCode(),
            date = com.example.data.WalkSurakshaCatalog.istDateDaysAgo(0),
            titleTenglish = article.titleEn,
            bodyTelugu = article.summaryTe.ifBlank { article.summaryEn },
            bodyEnglish = article.summaryEn,
            category = article.category.labelEn,
            tipIdKey = article.tipKey,
            isFromFirebase = article.isFromFirestore
        )
    }

    val shareTipToWhatsApp: (HealthTipV2Article) -> Unit = { article ->
        val item = toHealthTipItem(article)
        val msg = buildString {
            append("🌿 WalkSuraksha Health Tip: ${article.titleEn} (${article.titleTe})\n\n")
            append(article.summaryEn)
            if (article.summaryTe.isNotBlank()) {
                append("\n")
                append(article.summaryTe)
            }
            append("\n\nWalk • Health • Safety with WalkSuraksha App!")
        }
        SafetyLocationHelper.launchWhatsAppOrShare(
            context = context,
            message = msg,
            chooserTitle = "Share Health Tip"
        )
        onShareTipBonus(item)
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState, modifier = Modifier.navigationBarsPadding())
        },
        topBar = {
            HealthTipsV2TopSection(
                searchVisible = searchVisible,
                searchQuery = searchQuery,
                onToggleSearch = {
                    searchVisible = !searchVisible
                    if (!searchVisible) searchQuery = ""
                },
                onSearchQueryChange = { searchQuery = it },
                onNotificationClick = {
                    onTest6AmNotification()
                    showBellAlertDialog = true
                }
            )
        },
        bottomBar = {
            HealthTipsV2BottomNavBar(onNavigate = onNavigate)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Today's Daily Goals (Real Water, Sleep, Steps data)
                item {
                    HealthTipsV2DailyGoalsCard(
                        waterGlasses = uiState.waterGlasses,
                        waterGoal = uiState.waterGoal,
                        sleepHours = uiState.sleepHours,
                        sleepGoalHours = uiState.sleepGoalHours,
                        todaySteps = uiState.todaySteps,
                        stepGoal = uiState.stepGoal,
                        onViewAllClick = { showGoalsDialog = true },
                        onWaterClick = { onNavigate(AppDestination.WaterTracker) },
                        onSleepClick = { onNavigate(AppDestination.SleepTracker) },
                        onStepsClick = { onNavigate(AppDestination.LiveGpsTracker) }
                    )
                }

                // 2. Bilingual Category Pills
                item {
                    HealthTipsV2CategoriesRow(
                        selectedCategory = selectedCategory,
                        onSelectCategory = { cat ->
                            selectedCategory = cat
                            if (cat != HealthTipV2Category.ALL) showSavedOnly = false
                        }
                    )
                }

                // 3. Featured Carousel
                item {
                    HealthTipsV2FeaturedCarousel(
                        featuredArticles = featuredSlides,
                        onReadArticle = { article -> selectedArticle = article }
                    )
                }

                // 4. Health Tips For You Header + Saved filter + See All >
                item {
                    val savedCount = uiState.bookmarkedHealthTipIds.size
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Health Tips For You",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PureWhite
                            )
                            Text(
                                text = "మీ కోసం ఆరోగ్య చిట్కాలు",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WalkLimeGreen
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (savedCount > 0) {
                                Surface(
                                    onClick = { showSavedOnly = !showSavedOnly },
                                    shape = RoundedCornerShape(50),
                                    color = if (showSavedOnly) WalkLimeGreen else PureWhite,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("health_v2_saved_filter_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bookmark,
                                            contentDescription = "Saved Tips",
                                            tint = WalkDarkGreenText,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Saved ($savedCount)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = WalkDarkGreenText
                                        )
                                    }
                                }
                            }

                            Surface(
                                onClick = {
                                    showAllExpanded = !showAllExpanded
                                    if (showAllExpanded) {
                                        selectedCategory = HealthTipV2Category.ALL
                                        showSavedOnly = false
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("health_v2_see_all_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (showAllExpanded) "Show Less" else "See All",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = WalkLimeGreen
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = WalkLimeGreen,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Filtered Health Tips List (5 curated + Firestore Admin/Cloud tips)
                if (displayedArticles.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = PureWhite,
                            shadowElevation = 3.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "No matching health tips found",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HealthV2Colors.TextPrimary
                                )
                                Text(
                                    text = "ఫిల్టర్ లేదా సెర్చ్ మార్చి చూడండి",
                                    fontSize = 12.sp,
                                    color = HealthV2Colors.TextMuted
                                )
                                Button(
                                    onClick = {
                                        selectedCategory = HealthTipV2Category.ALL
                                        showSavedOnly = false
                                        searchQuery = ""
                                    },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = com.example.ui.theme.BtnHealthSolid,
                                        contentColor = PureWhite
                                    )
                                ) {
                                    Text("Reset Filters", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    items(displayedArticles, key = { it.tipKey }) { article ->
                        HealthTipsV2TipRowCard(
                            article = article,
                            isBookmarked = article.tipKey in uiState.bookmarkedHealthTipIds,
                            isRead = article.tipKey in uiState.readHealthTipIds,
                            onCardClick = { selectedArticle = article },
                            onBookmarkToggle = { onToggleBookmark(article.tipKey, article.titleEn) }
                        )
                    }
                }

                // 6. Daily Quiz Banner
                item {
                    HealthTipsV2DailyQuizBanner(
                        completedCount = uiState.completedDailyQuizCount,
                        totalCount = uiState.dailyQuizQuestions.size,
                        onPlayNowClick = { onNavigate(AppDestination.DailyQuiz) }
                    )
                }

                // 7. General Health Info Disclaimer Footer
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "General health information disclaimer",
                                tint = WalkLimeGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "General health info only — not medical diagnosis. / ఇది సాధారణ ఆరోగ్య సమాచారం మాత్రమే.",
                                fontSize = 11.sp,
                                color = WalkSubLightGreen,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(6.dp)) }
            }
        }
    }

    // Tip Detail Bottom Sheet
    selectedArticle?.let { article ->
        HealthTipV2DetailSheet(
            article = article,
            isBookmarked = article.tipKey in uiState.bookmarkedHealthTipIds,
            isRead = article.tipKey in uiState.readHealthTipIds,
            onDismiss = { selectedArticle = null },
            onMarkRead = { onReadTip(toHealthTipItem(article)) },
            onToggleBookmark = { onToggleBookmark(article.tipKey, article.titleEn) },
            onShareWhatsApp = { shareTipToWhatsApp(article) }
        )
    }

    // Daily Goals Quick Overview Dialog
    if (showGoalsDialog) {
        AlertDialog(
            onDismissRequest = { showGoalsDialog = false },
            containerColor = HealthV2Colors.CardWhite,
            title = {
                Text(
                    text = "Today's Daily Goals • ఈరోజు లక్ష్యాలు",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = HealthV2Colors.TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Water (నీరు): ${uiState.waterGlasses} / ${uiState.waterGoal} Glasses (${uiState.waterIntakeMl} ml)",
                        fontSize = 13.sp,
                        color = HealthV2Colors.TextPrimary
                    )
                    Text(
                        text = "Sleep (నిద్ర): ${String.format(Locale.US, "%.1f", uiState.sleepHours)} / ${uiState.sleepGoalHours.toInt()} hrs",
                        fontSize = 13.sp,
                        color = HealthV2Colors.TextPrimary
                    )
                    Text(
                        text = "Steps (అడుగులు): ${uiState.todaySteps} / ${uiState.stepGoal}",
                        fontSize = 13.sp,
                        color = HealthV2Colors.TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                showGoalsDialog = false
                                onNavigate(AppDestination.WaterTracker)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HealthV2Colors.WaterBlue),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Water", fontSize = 12.sp)
                        }
                        Button(
                            onClick = {
                                showGoalsDialog = false
                                onNavigate(AppDestination.SleepTracker)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HealthV2Colors.SleepPurple),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Sleep", fontSize = 12.sp)
                        }
                        Button(
                            onClick = {
                                showGoalsDialog = false
                                onNavigate(AppDestination.LiveGpsTracker)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HealthV2Colors.TealPrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Walk", fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGoalsDialog = false }) {
                    Text("Close", color = HealthV2Colors.TealPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // 6 AM Reminder / AI Daily Tip Dialog
    if (showBellAlertDialog) {
        AlertDialog(
            onDismissRequest = { showBellAlertDialog = false },
            containerColor = HealthV2Colors.CardWhite,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = HealthV2Colors.TealPrimary
                )
            },
            title = {
                Text(
                    text = "6 AM Health Reminder • అలర్ట్",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = HealthV2Colors.TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = uiState.todayHealthTip.titleTenglish,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = HealthV2Colors.TealPrimary
                    )
                    Text(
                        text = uiState.todayHealthTip.bodyTelugu,
                        fontSize = 13.sp,
                        color = HealthV2Colors.TextPrimary
                    )
                    Text(
                        text = "Every morning at 6:00 AM, WalkSuraksha sends your fresh Telugu & English wellness tip.",
                        fontSize = 11.5.sp,
                        color = HealthV2Colors.TextMuted
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onGenerateTodayTip()
                        showBellAlertDialog = false
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = com.example.ui.theme.BtnHealthSolid,
                        contentColor = PureWhite
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(" Fresh Tip", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBellAlertDialog = false }) {
                    Text("OK", color = HealthV2Colors.TextMuted)
                }
            }
        )
    }
}
