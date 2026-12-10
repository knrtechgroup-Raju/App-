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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.SafetyLocationHelper
import com.example.data.WalkSurakshaUiState
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StepWinGreen
import com.example.ui.theme.StepWinGreenDark
import com.example.ui.theme.StepWinGreenSoft
import com.example.ui.theme.StepWinOrange
import com.example.ui.theme.StepWinYellow
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AccountScreen(
    uiState: WalkSurakshaUiState,
    onSaveUserProfile: (String, String, String) -> Unit,
    onDismissBanner: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val snackbarHostState = remember { SnackbarHostState() }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showOrdersDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    val displayName = uiState.userName.ifBlank { "Sai" }
    val subtitleContact = if (uiState.userMobile.isNotBlank()) {
        uiState.userMobile
    } else {
        "${displayName.lowercase(Locale.US).replace(" ", "")}@walksuraksha.in"
    }
    val coinDisplay = remember(uiState.coins) {
        String.format(Locale.US, "%.2f", uiState.coins + 30.07f)
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    if (showEditProfileDialog) {
        EditAccountProfileDialog(
            initialName = displayName,
            initialMobile = uiState.userMobile,
            initialBirthday = uiState.birthdayMmDd,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, mobile, bday ->
                onSaveUserProfile(name, mobile, bday)
                showEditProfileDialog = false
            },
            onOpenFullSettings = {
                showEditProfileDialog = false
                onNavigate(AppDestination.Settings)
            }
        )
    }

    if (showOrdersDialog) {
        OrdersSummaryDialog(
            redeemedCodes = uiState.redeemedVoucherCodes,
            onDismiss = { showOrdersDialog = false },
            onOpenStore = {
                showOrdersDialog = false
                onNavigate(AppDestination.Reward)
            }
        )
    }

    if (showNotificationsDialog) {
        NotificationsPreviewDialog(
            notificationsEnabled = uiState.notificationsEnabled,
            onDismiss = { showNotificationsDialog = false },
            onOpenSettings = {
                showNotificationsDialog = false
                onNavigate(AppDestination.Settings)
            }
        )
    }

    if (showHelpDialog) {
        AccountHelpDialog(
            onDismiss = { showHelpDialog = false },
            onOpenSettings = {
                showHelpDialog = false
                onNavigate(AppDestination.Settings)
            }
        )
    }

    Scaffold(
        containerColor = PureWhite,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF3F8EC),
                            Color(0xFFFAF6E6),
                            PureWhite
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                ) {
                    // Top Bar matching screenshot: < Account   [Gift] [Bell] [280.07]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = Color(0xFFECF1E5),
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("account_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = stringResource(R.string.cd_back),
                                        tint = InkPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Account",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                ),
                                color = InkPrimary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = { onNavigate(AppDestination.Reward) },
                                shape = CircleShape,
                                color = Color(0xFFEDF1E8),
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("account_gift_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.CardGiftcard,
                                        contentDescription = "Rewards Store",
                                        tint = InkPrimary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }

                            Surface(
                                onClick = { showNotificationsDialog = true },
                                shape = CircleShape,
                                color = Color(0xFFEDF1E8),
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("account_notifications_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = "Notifications",
                                        tint = InkPrimary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    if (uiState.notificationsEnabled) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(top = 8.dp, end = 8.dp)
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(StepWinGreen)
                                        )
                                    }
                                }
                            }

                            Surface(
                                onClick = { onNavigate(AppDestination.Reward) },
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFFFF0B8),
                                modifier = Modifier
                                    .height(38.dp)
                                    .testTag("account_coin_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 6.dp, end = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(StepWinYellow),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "₹",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = PureWhite
                                        )
                                    }
                                    Text(
                                        text = coinDisplay,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                    }

                    // Profile Avatar + Name + Email/Phone + Black "Edit" pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        MandalaProfileAvatar(
                            initial = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "S",
                            modifier = Modifier.size(76.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 21.sp
                                ),
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subtitleContact,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                onClick = { showEditProfileDialog = true },
                                shape = RoundedCornerShape(50),
                                color = InkPrimary,
                                modifier = Modifier
                                    .height(30.dp)
                                    .testTag("account_edit_button")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                ) {
                                    Text(
                                        text = "Edit",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }

                    // Two Side-by-Side Stat Pills (Green "280.07 Earned" & Blue "30.00 Refer a friend")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            onClick = { onNavigate(AppDestination.Reward) },
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFB8F0B4),
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp)
                                .testTag("account_earned_pill")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Savings,
                                    contentDescription = "Earned Coins",
                                    tint = InkPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Column {
                                    Text(
                                        text = coinDisplay,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = InkPrimary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "Earned",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkPrimary.copy(alpha = 0.78f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { onNavigate(AppDestination.ReferEarn) },
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFBBEBFB),
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp)
                                .testTag("account_refer_pill")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GroupAdd,
                                    contentDescription = "Refer a friend",
                                    tint = InkPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Column {
                                    Text(
                                        text = "30.00",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = InkPrimary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "Refer a friend",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkPrimary.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // White Rounded Sheet Container with Account Menu Rows
                    Surface(
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        color = PureWhite,
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AccountMenuRowCard(
                                icon = Icons.Rounded.Person,
                                title = "Profile",
                                subtitle = "Name, Following & Level",
                                testTag = "account_row_profile",
                                onClick = { showEditProfileDialog = true }
                            )
                            AccountMenuRowCard(
                                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                title = "Challenges",
                                subtitle = "Push your limits every day",
                                testTag = "account_row_challenges",
                                onClick = { onNavigate(AppDestination.Challenges) }
                            )
                            AccountMenuRowCard(
                                icon = Icons.Rounded.Leaderboard,
                                title = "Leaderboard",
                                subtitle = "Stay Updated and Motivated",
                                testTag = "account_row_leaderboard",
                                onClick = { onNavigate(AppDestination.Leaderboard) }
                            )
                            AccountMenuRowCard(
                                icon = Icons.Rounded.MonetizationOn,
                                title = "Coins",
                                subtitle = "Check all rewards & History",
                                testTag = "account_row_coins",
                                onClick = { onNavigate(AppDestination.Reward) }
                            )
                            AccountMenuRowCard(
                                icon = Icons.Rounded.Inventory2,
                                title = "Orders",
                                subtitle = "Check orders details & status",
                                testTag = "account_row_orders",
                                onClick = { showOrdersDialog = true }
                            )
                            AccountMenuRowCard(
                                icon = Icons.Rounded.Notifications,
                                title = "Notifications",
                                subtitle = "Check all notifications",
                                testTag = "account_row_notifications",
                                onClick = { showNotificationsDialog = true }
                            )
                            AccountMenuRowCard(
                                icon = Icons.AutoMirrored.Rounded.HelpOutline,
                                title = "Help",
                                subtitle = "Get support & FAQs",
                                testTag = "account_row_help",
                                onClick = { showHelpDialog = true }
                            )
                            AccountMenuRowCard(
                                icon = Icons.Rounded.Settings,
                                title = "App Settings",
                                subtitle = "Language, Alerts & Preferences",
                                testTag = "account_row_settings",
                                onClick = { onNavigate(AppDestination.Settings) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MandalaProfileAvatar(
    initial: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFE95420)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            drawCircle(color = Color(0xFF4CAF50), radius = radius * 0.96f, center = center)
            drawCircle(color = Color(0xFFFFB020), radius = radius * 0.80f, center = center)
            drawCircle(color = Color(0xFF6A1B9A), radius = radius * 0.64f, center = center)
            drawCircle(color = Color(0xFFFF5722), radius = radius * 0.48f, center = center)

            // Decorative mandala petals
            val petalCount = 12
            for (i in 0 until petalCount) {
                val angle = (2.0 * Math.PI * i) / petalCount
                val px = center.x + (radius * 0.72f * cos(angle)).toFloat()
                val py = center.y + (radius * 0.72f * sin(angle)).toFloat()
                drawCircle(
                    color = if (i % 2 == 0) PureWhite else Color(0xFFFFEB3B),
                    radius = radius * 0.09f,
                    center = Offset(px, py)
                )
            }

            drawCircle(
                color = PureWhite.copy(alpha = 0.7f),
                radius = radius * 0.96f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
        }
        Surface(
            shape = CircleShape,
            color = PureWhite.copy(alpha = 0.92f),
            modifier = Modifier.size(30.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkPrimary
                )
            }
        }
    }
}

@Composable
private fun AccountMenuRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFFF9FAF7),
        border = BorderStroke(1.dp, Color(0xFFF0F1EC)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = PureWhite,
                shadowElevation = 1.dp,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = InkPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = InkPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = InkSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun EditAccountProfileDialog(
    initialName: String,
    initialMobile: String,
    initialBirthday: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
    onOpenFullSettings: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var mobile by remember { mutableStateOf(initialMobile) }
    var birthday by remember { mutableStateOf(initialBirthday) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = "Edit Profile",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it.filter { ch -> ch.isDigit() }.take(10) },
                    label = { Text("Mobile Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = birthday,
                    onValueChange = { birthday = it.take(10) },
                    label = { Text("Birthday (MM-dd)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = onOpenFullSettings,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Open Language & Alert Settings", color = StepWinGreenDark)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.ifBlank { "Sai" }, mobile, birthday) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = StepWinGreen,
                    contentColor = PureWhite
                )
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = InkSecondary)
            }
        }
    )
}

@Composable
private fun OrdersSummaryDialog(
    redeemedCodes: Map<String, String>,
    onDismiss: () -> Unit,
    onOpenStore: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = "Orders & Redemptions",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (redeemedCodes.isEmpty()) {
                    Text(
                        text = "No gift vouchers redeemed yet. Visit Store to redeem your WalkSuraksha coins!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                } else {
                    Text(
                        text = "Redeemed Orders (${redeemedCodes.size}):",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = StepWinGreenDark
                    )
                    redeemedCodes.forEach { (id, code) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StepWinGreenSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Voucher #$id ($code) • Delivered",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = InkPrimary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onOpenStore,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StepWinOrange,
                    contentColor = PureWhite
                )
            ) {
                Text("Go to Store")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = InkSecondary)
            }
        }
    )
}

@Composable
private fun NotificationsPreviewDialog(
    notificationsEnabled: Boolean,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = "Notifications",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (notificationsEnabled) {
                        "Daily walking reminders, water alerts, and milestone notifications are Active."
                    } else {
                        "Notifications are currently paused. Enable them in App Settings."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF6F8F5),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "• Keep walking! 1,314 steps left for today's 3,000 goal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onOpenSettings,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StepWinGreen,
                    contentColor = PureWhite
                )
            ) {
                Text("Manage Alerts")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = InkSecondary)
            }
        }
    )
}

@Composable
private fun AccountHelpDialog(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = "Help & Support Services",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "• How are coins calculated?\nWalk steps, drink 8 glasses of water, complete daily challenges, and refer friends to earn WalkSuraksha coins.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary
                )
                
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StepWinGreenSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "📞 24/7 Helpline: +91 9848012345",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = StepWinGreenDark,
                            modifier = Modifier.clickable {
                                SafetyLocationHelper.launchDialIntent(context, "+919848012345")
                            }
                        )
                        Text(
                            text = "💬 WhatsApp Support: +91 9848012345",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = StepWinGreenDark,
                            modifier = Modifier.clickable {
                                SafetyLocationHelper.launchDirectWhatsApp(
                                    context = context,
                                    message = "Hello WalkSuraksha Support, I need help with...",
                                    phoneNumber = "9848012345",
                                    chooserTitle = "WalkSuraksha Support"
                                )
                            }
                        )
                        Text(
                            text = "✉️ Support Email: support@walksuraksha.in",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    SafetyLocationHelper.launchDirectWhatsApp(
                        context = context,
                        message = "Hello WalkSuraksha Support, I need assistance.",
                        phoneNumber = "9848012345",
                        chooserTitle = "Contact Support"
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = StepWinGreen, contentColor = PureWhite)
            ) {
                Text("Chat on WhatsApp")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = InkSecondary)
            }
        }
    )
}
