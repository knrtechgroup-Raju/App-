package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.AppDestination
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.SurakshaOrangeSoft
import kotlinx.coroutines.launch

private const val PLAY_STORE_DESCRIPTION =
    "Walk & Suraksha - Walk, Earn, Stay Healthy! Roju Walk Cheyandi, Coins Sampadinchandi, Gift Vouchers Pondandi! Features Walk GPS, Water Sleep, Breathing, Daily Quiz, TATA AIA Insurance Plans, Redeem Coins, Smart Watch, SOS Family Safety, Language Telugu English"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayStoreBuildScreen(
    onNavigate: (AppDestination) -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.navigationBarsPadding()) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Play Store Release Center", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        Text("${BuildConfig.APPLICATION_ID} • v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.9f))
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
                // App Identity & 512x512 Green Walk Icon
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SurakshaGreenBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon_fg),
                            contentDescription = "Walk & Suraksha 512x512 App Icon",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Walk & Suraksha - RevInsure",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = SurakshaGreenDark
                            )
                            Text("Package: ${BuildConfig.APPLICATION_ID}", style = MaterialTheme.typography.bodySmall)
                            Text("Version: ${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.bodySmall)
                            Surface(color = SurakshaGreenSoft, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "Health & Fitness • Free App • 512x512 PNG Ready",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SurakshaGreenDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                // Store Listing Description
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SurakshaOrangeBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Play Store Description", style = MaterialTheme.typography.titleMedium, color = SurakshaOrange)
                        Text(PLAY_STORE_DESCRIPTION, style = MaterialTheme.typography.bodyMedium)
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(PLAY_STORE_DESCRIPTION))
                                scope.launch { snackbarHostState.showSnackbar("Play Store description copied!") }
                            },
                            border = BorderStroke(1.dp, SurakshaOrange),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = SurakshaOrange)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Play Store Description", color = SurakshaOrange)
                        }
                    }
                }

                // 4 Required Screenshot Screens Quick Capture Launchers
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SurakshaGreenBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Screenshot, contentDescription = null, tint = SurakshaGreenDark)
                            Text("Play Store Screenshots (4 Pages)", style = MaterialTheme.typography.titleMedium, color = SurakshaGreenDark)
                        }
                        Text(
                            text = "Tap any page below to open and capture clean Play Store screenshots:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ScreenshotShortcutCard("1. Home", "Steps + SOS + Coins") { onNavigate(AppDestination.WalkAndRun) }
                            ScreenshotShortcutCard("2. Quiz", "Daily 5 Coins") { onNavigate(AppDestination.DailyQuiz) }
                            ScreenshotShortcutCard("3. Plans", "5 TATA AIA Plans") { onNavigate(AppDestination.InsurancePlans) }
                            ScreenshotShortcutCard("4. Reward", "Amazon & Flipkart") { onNavigate(AppDestination.Reward) }
                        }
                    }
                }

                // AAB Build Guide
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurakshaGreenSoft),
                    border = BorderStroke(1.dp, SurakshaGreen)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Publish, contentDescription = null, tint = SurakshaGreenDark)
                            Text("Android App Bundle (.aab) Build Ready", style = MaterialTheme.typography.titleMedium, color = SurakshaGreenDark)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SurakshaGreen, modifier = Modifier.size(16.dp))
                            Text("Native Kotlin/Gradle build configured for app-release.aab", style = MaterialTheme.typography.bodySmall)
                        }
                        Surface(color = PureWhite, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "gradle :app:bundleRelease\n# Output: app/build/outputs/bundle/release/app-release.aab\n# Icon Asset: play_store_assets/walk_suraksha_icon_512.png",
                                style = MaterialTheme.typography.labelSmall,
                                color = SurakshaGreenDark,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Button(
                            onClick = {
                                clipboard.setText(AnnotatedString("gradle :app:bundleRelease"))
                                scope.launch { snackbarHostState.showSnackbar("AAB build command copied!") }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Copy AAB Build Command")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScreenshotShortcutCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = SurakshaOrangeSoft,
        border = BorderStroke(1.dp, SurakshaOrangeBorder),
        modifier = Modifier.width(136.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = SurakshaOrange)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
