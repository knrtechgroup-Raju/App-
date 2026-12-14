package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.FirebaseManager
import com.example.data.LocalizedStrings
import com.example.data.WalkSurakshaUiState
import com.example.notifications.ReminderScheduler
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.WalkTheme
import com.example.ui.theme.bilingualText
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: WalkSurakshaUiState,
    strings: LocalizedStrings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit = {},
    onSaveUserProfile: (String, String, String) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onAuthUpdated: () -> Unit,
    onLogoutMobileOtp: () -> Unit = {},
    onOpenRewardAd: () -> Unit,
    onToggleZeroAdsPro: (Boolean) -> Unit,
    onPreviewBirthday: () -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var nameInput by remember(uiState.userName) { mutableStateOf(uiState.userName) }
    var mobileInput by remember(uiState.userMobile) { mutableStateOf(uiState.userMobile) }
    var birthdayInput by remember(uiState.birthdayMmDd) { mutableStateOf(uiState.birthdayMmDd) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleNotifications(true)
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Notification permission denied. Settings lo allow cheyandi.")
            }
        }
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.navigationBarsPadding()) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(bilingualText(strings.settingsTitle), style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                        Text(bilingualText(strings.settingsSubtitle), style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.9f))
                    }
                },
                navigationIcon = {
                    Row {
                        IconButton(onClick = onOpenDrawer) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Open menu", tint = PureWhite)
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
                // 0. Theme Mode (Light / Dark / System)
                val walkPalette = WalkTheme.colors
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = walkPalette.cardSurface),
                    border = BorderStroke(1.dp, walkPalette.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = ForestGreenPrimary)
                            Text(
                                text = "Appearance • Light & Dark Mode",
                                style = MaterialTheme.typography.titleMedium,
                                color = walkPalette.inkPrimary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppThemeMode.entries.forEach { mode ->
                                val selected = uiState.themeMode == mode
                                val modeIcon = when (mode) {
                                    AppThemeMode.LIGHT -> Icons.Rounded.LightMode
                                    AppThemeMode.DARK -> Icons.Rounded.DarkMode
                                    AppThemeMode.SYSTEM -> Icons.Rounded.Palette
                                }
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectThemeMode(mode) },
                                    label = {
                                        Text(
                                            text = when (mode) {
                                                AppThemeMode.SYSTEM -> "Auto"
                                                AppThemeMode.LIGHT -> "Light"
                                                AppThemeMode.DARK -> "Dark"
                                            },
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(modeIcon, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = LimeAccent,
                                        selectedLabelColor = LimeDeepInk,
                                        selectedLeadingIconColor = LimeDeepInk
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("theme_mode_${mode.code}")
                                )
                            }
                        }
                    }
                }

                // 1. Language Switcher (Telugu / English / Telugu+English Mix Default)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = walkPalette.cardSurface),
                    border = BorderStroke(1.dp, walkPalette.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = SurakshaGreen)
                            Text(bilingualText(strings.languageSectionTitle), style = MaterialTheme.typography.titleLarge, color = SurakshaGreenDark)
                        }

                        Text(
                            text = "Saved automatically • All pages update immediately!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                val selected = uiState.language == lang
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectLanguage(lang) },
                                    label = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(lang.displayLabel, style = MaterialTheme.typography.titleSmall)
                                            if (lang == AppLanguage.MIX) {
                                                Text("Default", style = MaterialTheme.typography.labelSmall, color = SurakshaOrange)
                                            }
                                        }
                                    },
                                    leadingIcon = if (selected) {
                                        { Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                    } else null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SurakshaGreenSoft,
                                        selectedLabelColor = SurakshaGreenDark,
                                        selectedLeadingIconColor = SurakshaGreen
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("language_option_${lang.code}")
                                )
                            }
                        }
                    }
                }

                // 2. Registered User Profile & Birthday (For FCM Notifications + Birthday Gift)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = walkPalette.cardSurface),
                    border = BorderStroke(1.dp, walkPalette.goldBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = SurakshaOrange)
                                Text("Registered Profile & Birthday", style = MaterialTheme.typography.titleLarge)
                            }
                            if (uiState.isRegisteredUser) {
                                Surface(color = SurakshaGreenSoft, shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = "Registered ✓",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SurakshaGreenDark,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Your Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = mobileInput,
                            onValueChange = { mobileInput = it.filter { ch -> ch.isDigit() }.take(10) },
                            label = { Text("10-Digit Mobile (For Daily Alerts)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = birthdayInput,
                                onValueChange = { birthdayInput = it.take(10) },
                                label = { Text("Birthday (MM-dd, Ex: 11-29)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = {
                                    val today = SimpleDateFormat("MM-dd", Locale.US).format(Date())
                                    birthdayInput = today
                                    onSaveUserProfile(nameInput, mobileInput, today)
                                },
                                border = BorderStroke(1.dp, SurakshaOrange),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Icon(Icons.Rounded.Cake, contentDescription = null, tint = SurakshaOrange, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Today", color = SurakshaOrange)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onSaveUserProfile(nameInput, mobileInput, birthdayInput) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("save_user_profile_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Save Profile")
                            }
                            if (!uiState.isSignedIn) {
                                OutlinedButton(
                                    onClick = {
                                        FirebaseManager.onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = { onAuthUpdated() },
                                            onAuthError = { err -> scope.launch { snackbarHostState.showSnackbar(err) } },
                                            scope = scope
                                        )
                                    },
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Google Sign-In")
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onPreviewBirthday,
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, SurakshaOrange)
                        ) {
                            Icon(Icons.Rounded.Cake, contentDescription = null, tint = SurakshaOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Birthday 500 Coins Gift 🎂", color = SurakshaOrange)
                        }

                        if (uiState.isMobileOtpLoggedIn) {
                            OutlinedButton(
                                onClick = onLogoutMobileOtp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("settings_logout_button"),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Logout (Mobile OTP)",
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 3. Notifications (Registered Users Only - FCM + 6 AM / 2 PM / 8 PM)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = walkPalette.cardSurface),
                    border = BorderStroke(1.dp, walkPalette.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = SurakshaGreen)
                                Column {
                                    Text(bilingualText(strings.notificationsSectionTitle), style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        text = bilingualText(strings.notificationsRegisteredOnlyNote),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.notificationsEnabled,
                                onCheckedChange = { enable ->
                                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !ReminderScheduler.hasNotificationPermission(context)) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onToggleNotifications(enable)
                                    }
                                },
                                colors = SwitchDefaults.colors(checkedTrackColor = SurakshaGreen)
                            )
                        }

                        Surface(color = SurakshaGreenSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("• Morning 6:00 AM — Health Tip + Daily Quiz", style = MaterialTheme.typography.bodySmall, color = SurakshaGreenDark)
                                Text("• Afternoon 2:00 PM — Walk Reminder", style = MaterialTheme.typography.bodySmall, color = SurakshaGreenDark)
                                Text("• Evening 8:00 PM — Coins Reminder (FCM)", style = MaterialTheme.typography.bodySmall, color = SurakshaGreenDark)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                if (!uiState.isRegisteredUser) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Registered Users Only: Paina Name + Mobile save cheyandi.")
                                    }
                                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !ReminderScheduler.hasNotificationPermission(context)) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    ReminderScheduler.sendImmediateSampleNotification(context)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, SurakshaGreen)
                        ) {
                            Text("Send Sample Reminder Notification", color = SurakshaGreenDark)
                        }
                    }
                }

                // 4. User-Friendly Ads & Premium Rs 99/month = 0 Ads
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = walkPalette.cardSurface),
                    border = BorderStroke(1.dp, walkPalette.goldBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = SurakshaOrange)
                            Text(bilingualText(strings.upgradeZeroAdsTitle), style = MaterialTheme.typography.titleLarge)
                        }

                        Text(
                            text = "User-Friendly Policy: Only 1 Banner Ad at Bottom of Home Page Only. Zero Ads in Quiz, Walk, SOS & Emergency!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Pro (3d Free • ₹199/mo • ₹999/yr)", style = MaterialTheme.typography.titleMedium)
                            Switch(
                                checked = uiState.isPremiumZeroAds,
                                onCheckedChange = onToggleZeroAdsPro,
                                colors = SwitchDefaults.colors(checkedTrackColor = SurakshaOrange)
                            )
                        }

                        Button(
                            onClick = onOpenRewardAd,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_watch_ad_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(bilingualText(strings.watchAdGetCoins), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
