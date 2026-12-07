package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AiDailyGenState
import com.example.data.HealthTipItem
import com.example.data.SafetyLocationHelper
import com.example.data.WalkSurakshaCatalog
import com.example.data.WalkSurakshaUiState
import com.example.ui.components.AccentLeftBorderCard
import com.example.ui.theme.AccentTipsTeal
import com.example.ui.theme.AccentTipsTealDark
import com.example.ui.theme.AccentTipsTealSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthTipsScreen(
    uiState: WalkSurakshaUiState,
    onReadTip: (HealthTipItem) -> Unit,
    onShareTipBonus: (HealthTipItem) -> Unit,
    onGenerateTodayTip: () -> Unit,
    onTest6AmNotification: () -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    val shareTipToWhatsApp: (HealthTipItem) -> Unit = { tip ->
        val shareMessage = buildString {
            append("Good Morning! Iroju Health Tip (${tip.category}):\n")
            append(tip.bodyTelugu)
            append("\n\nWalk & Suraksha App lo Quiz aadi Coins gelavandi!")
        }
        SafetyLocationHelper.launchWhatsAppOrShare(
            context = context,
            message = shareMessage,
            chooserTitle = "Share Health Tip on WhatsApp"
        )
        onShareTipBonus(tip)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState, modifier = Modifier.navigationBarsPadding())
        },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Daily Health Tips",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Text(
                            text = "6 AM Tip • Read +2 Coins • Share +2 Coins",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.92f)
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
                                Icons.AutoMirrored.Rounded.ArrowBack,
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
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    val todayTip = uiState.todayHealthTip
                    val todayRead = uiState.readHealthTipIds.contains(todayTip.tipIdKey)
                    val todayShared = uiState.sharedHealthTipIds.contains(todayTip.tipIdKey)

                    TodayHealthTipCard(
                        tip = todayTip,
                        isRead = todayRead,
                        isShared = todayShared,
                        isGenerating = uiState.aiDailyGenState is AiDailyGenState.Loading,
                        onReadClick = { onReadTip(todayTip) },
                        onShareClick = { shareTipToWhatsApp(todayTip) },
                        onGenerateTodayTip = onGenerateTodayTip,
                        onTest6AmNotification = onTest6AmNotification
                    )
                }

                if (uiState.isPremiumZeroAds) {
                    item {
                        AccentLeftBorderCard(
                            accentColor = AccentTipsTeal,
                            cornerRadius = 18.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = AccentTipsTeal)
                                    Text(
                                        text = "Premium Extra Health Tips • Unlocked ★",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = AccentTipsTealDark
                                    )
                                }
                                Text(
                                    text = "1) Evening 15-min Pranayama reduces BP & stress.\n2) Eat dinner 2 hours before sleep + drink 1 glass warm water.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Previous 7 Days Tips",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AccentTipsTealDark
                        )
                        Text(
                            text = "Scroll Cheyandi ↓",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentTipsTeal
                        )
                    }
                }

                itemsIndexed(
                    items = uiState.previous7DaysTips,
                    key = { index, tip -> "${tip.tipIdKey}_$index" }
                ) { index, tip ->
                    val dayLabel = if (index == 0) "Yesterday" else "${index + 1} Days Ago"
                    val isRead = uiState.readHealthTipIds.contains(tip.tipIdKey)
                    val isShared = uiState.sharedHealthTipIds.contains(tip.tipIdKey)
                    PastHealthTipCard(
                        index = index,
                        dayLabel = dayLabel,
                        tip = tip,
                        isRead = isRead,
                        isShared = isShared,
                        onReadClick = { onReadTip(tip) },
                        onShareClick = { shareTipToWhatsApp(tip) }
                    )
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun TodayHealthTipCard(
    tip: HealthTipItem,
    isRead: Boolean,
    isShared: Boolean,
    isGenerating: Boolean,
    onReadClick: () -> Unit,
    onShareClick: () -> Unit,
    onGenerateTodayTip: () -> Unit,
    onTest6AmNotification: () -> Unit
) {
    val displayDate = remember(tip.date) {
        WalkSurakshaCatalog.formatDisplayDate(tip.date.ifBlank { WalkSurakshaCatalog.istDateDaysAgo(0) })
    }

    AccentLeftBorderCard(
        accentColor = AccentTipsTeal,
        cornerRadius = 22.dp,
        modifier = Modifier.testTag("today_health_tip_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 18.dp, top = 18.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = AccentTipsTeal,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
                        Text(
                            text = "Today's Tip • $displayDate",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                    }
                }

                Surface(
                    color = AccentTipsTealSoft,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AccentTipsTeal.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = tip.category,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = AccentTipsTealDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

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
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = AccentTipsTeal)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tip.titleTenglish,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = AccentTipsTealDark
                    )
                    Text(
                        text = if (tip.isFromFirebase) "Synced from Firebase health_tips ✓" else "Daily 6 AM Tip Ready",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                color = AccentTipsTealSoft,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AccentTipsTeal.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = tip.bodyTelugu,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .padding(14.dp)
                        .testTag("today_health_tip_text")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onReadClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("today_tip_read_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRead) AccentTipsTealDark else AccentTipsTeal,
                        contentColor = PureWhite
                    )
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isRead) "Read ✓ (+2)" else "Read (+2 Coins)")
                }

                OutlinedButton(
                    onClick = onShareClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("today_tip_share_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, AccentTipsTeal),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentTipsTealDark)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isShared) "Shared ✓ (+2)" else "WhatsApp (+2)")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onGenerateTodayTip,
                    enabled = !isGenerating,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("health_tip_generate_ai_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AccentTipsTeal)
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(strokeWidth = 2.dp, color = AccentTipsTeal, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generating...", color = AccentTipsTealDark)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AccentTipsTealDark, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("New Gemini Tip", color = AccentTipsTealDark)
                    }
                }

                OutlinedButton(
                    onClick = onTest6AmNotification,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("health_tip_6am_notif_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AccentTipsTeal)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = AccentTipsTealDark, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("6 AM Alert Test", color = AccentTipsTealDark)
                }
            }
        }
    }
}

@Composable
private fun PastHealthTipCard(
    index: Int,
    dayLabel: String,
    tip: HealthTipItem,
    isRead: Boolean,
    isShared: Boolean,
    onReadClick: () -> Unit,
    onShareClick: () -> Unit
) {
    val displayDate = remember(tip.date) {
        WalkSurakshaCatalog.formatDisplayDate(tip.date)
    }

    AccentLeftBorderCard(
        accentColor = AccentTipsTeal,
        cornerRadius = 18.dp,
        modifier = Modifier.testTag("past_tip_card_$index")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$dayLabel • $displayDate",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = AccentTipsTealDark
                )
                Surface(color = AccentTipsTealSoft, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = tip.category,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = AccentTipsTealDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = tip.titleTenglish,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = tip.bodyTelugu,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onReadClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("past_tip_read_$index"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AccentTipsTeal)
                ) {
                    Text(
                        text = if (isRead) "Read ✓ (+2)" else "Read (+2 Coins)",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentTipsTealDark
                    )
                }
                OutlinedButton(
                    onClick = onShareClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("past_tip_share_$index"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AccentTipsTeal)
                ) {
                    Text(
                        text = if (isShared) "Shared ✓ (+2)" else "WhatsApp (+2)",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentTipsTealDark
                    )
                }
            }
        }
    }
}
