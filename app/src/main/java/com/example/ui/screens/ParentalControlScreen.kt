package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenShare
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.StopScreenShare
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AppControlMode
import com.example.data.AppDestination
import com.example.data.FirebaseManager
import com.example.data.MonitoredAppCategory
import com.example.data.ParentalControlManager
import com.example.data.ParentalPolicyState
import com.example.data.WalkSurakshaUiState
import com.example.safety.ChildScreenMirrorService
import com.example.ui.components.HomeBottomNavigationBar
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefBlue
import com.example.ui.theme.RefBlueSoft
import com.example.ui.theme.RefCanvasBg
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.SurakshaOrangeSoft
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentalControlScreen(
    uiState: WalkSurakshaUiState,
    onUpdatePolicy: (ParentalPolicyState, Boolean) -> Unit,
    onRefreshUsage: () -> Unit,
    onAuthUpdated: () -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onSosClick: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedRoleTab by remember { mutableIntStateOf(0) } // 0 = Parent Control & Mirror, 1 = Child Phone Setup
    var isParentUnlocked by remember { mutableStateOf(true) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showFullMirrorDialog by remember { mutableStateOf(false) }
    var newSiteInput by remember { mutableStateOf("") }
    var checkSiteInput by remember { mutableStateOf("") }
    var siteCheckResult by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val policy = uiState.parentalPolicy
    val mirror = uiState.screenMirrorState
    val usage = uiState.deviceUsageInspection

    val decodedMirrorBitmap = remember(mirror.frameBase64) {
        if (mirror.frameBase64.isBlank()) {
            null
        } else {
            runCatching {
                val bytes = Base64.decode(mirror.frameBase64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
        }
    }

    val mediaProjectionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            ChildScreenMirrorService.startMirroring(context, result.resultCode, result.data!!)
            scope.launch {
                snackbarHostState.showSnackbar("Live Screen Mirror Started! Parents can now view screen.")
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Screen capture consent cancelled.")
            }
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        val mpm = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
        if (mpm != null) {
            mediaProjectionLauncher.launch(mpm.createScreenCaptureIntent())
        }
    }

    fun launchScreenMirrorConsent() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            val mpm = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
            if (mpm != null) {
                mediaProjectionLauncher.launch(mpm.createScreenCaptureIntent())
            }
        }
    }

    LaunchedEffect(Unit) {
        onRefreshUsage()
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    if (showPinDialog) {
        ParentPinUnlockDialog(
            expectedPin = policy.parentPin,
            isCurrentlyUnlocked = isParentUnlocked,
            onDismiss = { showPinDialog = false },
            onUnlock = {
                isParentUnlocked = true
                showPinDialog = false
            },
            onUpdateNewPin = { newPin ->
                onUpdatePolicy(policy.copy(parentPin = newPin), true)
                showPinDialog = false
            }
        )
    }

    if (showFullMirrorDialog && decodedMirrorBitmap != null) {
        AlertDialog(
            onDismissRequest = { showFullMirrorDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.ScreenShare, contentDescription = null, tint = SurakshaGreen)
                    Text("Live Mirror: ${mirror.childName.ifBlank { "Child Phone" }}")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Active: ${mirror.activeAppLabel} • ${mirror.lastUpdatedText}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SurakshaGreenDark
                    )
                    Image(
                        bitmap = decodedMirrorBitmap,
                        contentDescription = "Child live screen mirror full preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(9f / 16f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF101820))
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showFullMirrorDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    Scaffold(
        containerColor = RefCanvasBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.navigationBarsPadding()) },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = onOpenDrawer,
                        shape = CircleShape,
                        color = SurfaceMuted,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Open menu", tint = InkPrimary, modifier = Modifier.size(20.dp))
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Kids Guard & Mirror",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkPrimary
                        )
                        Text(
                            text = "YouTube • Insta • WhatsApp • Play Store • Games",
                            style = MaterialTheme.typography.labelSmall,
                            color = SurakshaGreenDark
                        )
                    }

                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = SurfaceMuted,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = InkPrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                // Segmented Pill Role Switcher: Parent Dashboard | Child Phone Setup
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            "Parent Control & Mirror",
                            "Child Phone Setup"
                        ).forEachIndexed { idx, label ->
                            val selected = selectedRoleTab == idx
                            Surface(
                                onClick = { selectedRoleTab = idx },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) PureWhite else Color.Transparent,
                                shadowElevation = if (selected) 2.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("parental_tab_$idx")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) Color(0xFF1E3A8A) else InkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.ParentalControl,
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onReportsClick = { onNavigate(AppDestination.Challenges) },
                onFriendsClick = { onNavigate(AppDestination.FamilyGroup) },
                onStoreClick = { onNavigate(AppDestination.Reward) },
                onProClick = { onNavigate(AppDestination.Upgrade) },
                onWalkClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onSosClick = onSosClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(RefCanvasBg)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val enabledCount = MonitoredAppCategory.entries.count { policy.modeFor(it) != AppControlMode.BLOCK }
                val disabledCount = MonitoredAppCategory.entries.size - enabledCount
                val isLiveMirror = mirror.isLocalMirrorActive || mirror.isRemoteMirrorActive

                // Executive Navy-Indigo Command Center Hero Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF2563EB))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = PureWhite.copy(alpha = 0.14f),
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.SupervisorAccount, contentDescription = null, tint = PureWhite, modifier = Modifier.size(22.dp))
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "Kids Guard Command Center",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = PureWhite
                                        )
                                        Text(
                                            text = "Pairing Code: ${uiState.familyGroupCode} • ${if (uiState.isSignedIn) "Cloud Synced" else "Sign in to Sync"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite.copy(alpha = 0.8f)
                                        )
                                    }
                                }

                                if (!uiState.isSignedIn) {
                                    Surface(
                                        onClick = {
                                            FirebaseManager.onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = { onAuthUpdated() },
                                                onAuthError = { err -> scope.launch { snackbarHostState.showSnackbar(err) } },
                                                scope = scope
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = PureWhite
                                    ) {
                                        Text(
                                            text = "Cloud Sync",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF1E3A8A),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        onClick = {
                                            if (isParentUnlocked) isParentUnlocked = false else showPinDialog = true
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = PureWhite.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.35f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isParentUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                                contentDescription = "Parent PIN Lock",
                                                tint = PureWhite,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = if (isParentUnlocked) "Lock PIN" else "Unlock",
                                                color = PureWhite,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HeroStatPill(
                                    label = "Enabled",
                                    value = "$enabledCount",
                                    accent = Color(0xFF4ADE80),
                                    modifier = Modifier.weight(1f)
                                )
                                HeroStatPill(
                                    label = "Disabled",
                                    value = "$disabledCount",
                                    accent = Color(0xFFFCA5A5),
                                    modifier = Modifier.weight(1f)
                                )
                                HeroStatPill(
                                    label = "Sites",
                                    value = "${policy.blockedSites.size}",
                                    accent = Color(0xFFFBBF24),
                                    modifier = Modifier.weight(1f)
                                )
                                HeroStatPill(
                                    label = "Mirror",
                                    value = if (isLiveMirror) "LIVE" else "OFF",
                                    accent = if (isLiveMirror) Color(0xFF4ADE80) else Color(0xFFCBD5E1),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                if (selectedRoleTab == 0) {
                    // --- PARENT TAB ---

                    // 1. Live Child Mobile Screen Mirror Card
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, if (mirror.blockedAlertText.isNotBlank()) Color(0xFFE53935) else RefBlue.copy(alpha = 0.35f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                    Icon(Icons.Rounded.ScreenShare, contentDescription = null, tint = RefBlue)
                                    Column {
                                        Text(
                                            text = "Live Child Screen Mirror",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "పిల్లల ఫోన్ స్క్రీన్ ప్రత్యక్ష వీక్షణ",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkSecondary
                                        )
                                    }
                                }

                                val isLive = mirror.isLocalMirrorActive || mirror.isRemoteMirrorActive
                                Surface(
                                    color = if (isLive) Color(0xFFE8F5E9) else SurfaceMuted,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (isLive) Color(0xFF2E7D32) else InkSecondary)
                                        )
                                        Text(
                                            text = if (isLive) "LIVE" else "STANDBY",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isLive) Color(0xFF1B5E20) else InkSecondary
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = mirror.blockedAlertText.isNotBlank()) {
                                Surface(
                                    color = Color(0xFFFFEBEE),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFFE53935)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = Color(0xFFC62828))
                                        Text(
                                            text = mirror.blockedAlertText,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFFC62828)
                                        )
                                    }
                                }
                            }

                            // Screen Frame Preview Window
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(270.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF0E1722), Color(0xFF1A2838))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (decodedMirrorBitmap != null) {
                                    Image(
                                        bitmap = decodedMirrorBitmap,
                                        contentDescription = "Live Child Mobile Screen Mirror",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(8.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { showFullMirrorDialog = true }
                                    )
                                    Surface(
                                        onClick = { showFullMirrorDialog = true },
                                        color = Color.Black.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.Fullscreen, contentDescription = "Full View", tint = PureWhite, modifier = Modifier.size(16.dp))
                                            Text("Full Screen", color = PureWhite, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(20.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Cast,
                                            contentDescription = null,
                                            tint = PureWhite.copy(alpha = 0.72f),
                                            modifier = Modifier.size(44.dp)
                                        )
                                        Text(
                                            text = "Waiting for Child Screen Mirror",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = PureWhite
                                        )
                                        Text(
                                            text = "Child device lo 'Child Phone Setup' tab open chesi 'Start Live Screen Mirror' tap cheyandi.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = PureWhite.copy(alpha = 0.75f),
                                            textAlign = TextAlign.Center
                                        )
                                        Button(
                                            onClick = { selectedRoleTab = 1 },
                                            colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Go to Child Setup")
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Active App: ${mirror.activeAppLabel}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = RefBlue
                                )
                                if (mirror.lastUpdatedText.isNotBlank()) {
                                    Text(
                                        text = "Updated: ${mirror.lastUpdatedText}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                }
                            }
                        }
                    }

                    // 2. Master Guard & PIN Lock Gate
                    if (!isParentUnlocked) {
                        Surface(
                            color = SurakshaOrangeSoft,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, SurakshaOrangeBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.PhonelinkLock, contentDescription = null, tint = SurakshaOrange)
                                    Column {
                                        Text("Controls Locked by Parent PIN", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text("Rules edit cheyadaniki 4-digit PIN enter cheyandi", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                    }
                                }
                                Button(
                                    onClick = { showPinDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite)
                                ) {
                                    Text("Unlock")
                                }
                            }
                        }
                    } else {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, SurakshaGreenBorder),
                            modifier = Modifier.fillMaxWidth()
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
                                        Icon(Icons.Rounded.Security, contentDescription = null, tint = SurakshaGreen)
                                        Column {
                                            Text("Kids Control Guard ON", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Text("Monitor YouTube, Insta, WhatsApp, Play Store & Games", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                        }
                                    }
                                    Switch(
                                        checked = policy.guardEnabled,
                                        onCheckedChange = { onUpdatePolicy(policy.copy(guardEnabled = it), true) },
                                        colors = SwitchDefaults.colors(checkedTrackColor = SurakshaGreen)
                                    )
                                }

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
                                        Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = SurakshaOrange)
                                        Column {
                                            Text("Study / Bedtime Instant Lock", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Text("Lock all entertainment, sites & games immediately", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                        }
                                    }
                                    Switch(
                                        checked = policy.bedtimeLockEnabled,
                                        onCheckedChange = { onUpdatePolicy(policy.copy(bedtimeLockEnabled = it), true) },
                                        colors = SwitchDefaults.colors(checkedTrackColor = SurakshaOrange)
                                    )
                                }

                                OutlinedButton(
                                    onClick = { showPinDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Change Parent PIN (Current: ${policy.parentPin})")
                                }
                            }
                        }

                        // 3. Per-App & Online Games Controls
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, RefBlue.copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "App & Online Game Controls",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = InkPrimary
                                    )
                                    IconButton(onClick = onRefreshUsage) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh app usage", tint = RefBlue)
                                    }
                                }

                                MonitoredAppCategory.entries.forEach { category ->
                                    val mode = policy.modeFor(category)
                                    val limit = policy.limitFor(category)
                                    val snap = usage.categoryUsage.firstOrNull { it.category == category }
                                    AppControlCategoryItem(
                                        category = category,
                                        mode = mode,
                                        limitMinutes = limit,
                                        todayMinutes = snap?.todayMinutes ?: 0,
                                        isViolation = snap?.isViolation == true,
                                        onModeChanged = { newMode ->
                                            onUpdatePolicy(policy.withCategoryRule(category, newMode, limit), true)
                                        },
                                        onLimitChanged = { newLimit ->
                                            onUpdatePolicy(policy.withCategoryRule(category, AppControlMode.LIMIT, newLimit), true)
                                        }
                                    )
                                }
                            }
                        }

                        // 4. Websites & Other Sites Filter Card
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, SurakshaOrangeBorder),
                            modifier = Modifier.fillMaxWidth()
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
                                        Icon(Icons.Rounded.Language, contentDescription = null, tint = SurakshaOrange)
                                        Column {
                                            Text("Other Sites & Safe Web Filter", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Text("Block unwanted websites, betting & adult sites", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                        }
                                    }
                                    Switch(
                                        checked = policy.safeWebFilterEnabled,
                                        onCheckedChange = { onUpdatePolicy(policy.copy(safeWebFilterEnabled = it), true) },
                                        colors = SwitchDefaults.colors(checkedTrackColor = SurakshaOrange)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = newSiteInput,
                                        onValueChange = { newSiteInput = it },
                                        label = { Text("Block website (Ex: poki.com)") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("block_site_input")
                                    )
                                    Button(
                                        onClick = {
                                            val cleanHost = newSiteInput.trim().lowercase()
                                                .removePrefix("https://")
                                                .removePrefix("http://")
                                                .removePrefix("www.")
                                                .substringBefore("/")
                                            if (cleanHost.isNotBlank() && !policy.blockedSites.contains(cleanHost)) {
                                                onUpdatePolicy(
                                                    policy.copy(blockedSites = policy.blockedSites + cleanHost),
                                                    true
                                                )
                                                newSiteInput = ""
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite),
                                        modifier = Modifier.height(52.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Block")
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    policy.blockedSites.forEach { site ->
                                        Surface(
                                            color = Color(0xFFFFEBEE),
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.dp, Color(0xFFEF9A9A))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = site,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = Color(0xFFC62828)
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Remove $site",
                                                    tint = Color(0xFFC62828),
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clickable {
                                                            onUpdatePolicy(
                                                                policy.copy(blockedSites = policy.blockedSites.filterNot { it == site }),
                                                                true
                                                            )
                                                        }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Safe Site Guard Verifier
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = checkSiteInput,
                                        onValueChange = { checkSiteInput = it },
                                        label = { Text("Test URL safety (Ex: youtube.com)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            siteCheckResult = ParentalControlManager.evaluateSiteSafety(checkSiteInput, policy)
                                        },
                                        modifier = Modifier.height(52.dp)
                                    ) {
                                        Text("Check")
                                    }
                                }
                                siteCheckResult?.let { (allowed, msg) ->
                                    Surface(
                                        color = if (allowed) SurakshaGreenSoft else Color(0xFFFFEBEE),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = msg,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (allowed) SurakshaGreenDark else Color(0xFFC62828),
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // --- CHILD PHONE SETUP TAB ---

                    // 1. Live Screen Mirror Broadcast Consent & Controls
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, SurakshaGreenBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.ScreenShare, contentDescription = null, tint = SurakshaGreen)
                                Column {
                                    Text(
                                        text = "Step 1: Child Screen Mirror Share",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "పిల్లల ఫోన్ నుండి Parents కు స్క్రీన్ షేర్ చేయండి",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                }
                            }

                            Surface(
                                color = RefBlueSoft,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Android MediaProjection consent ద్వారా మాత్రమే మీ ఫోన్ స్క్రీన్ ఫ్యామిలీ సర్కిల్ (${uiState.familyGroupCode}) లోని Parents కు సురక్షితంగా షేర్ అవుతుంది.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            if (!mirror.isLocalMirrorActive) {
                                Button(
                                    onClick = { launchScreenMirrorConsent() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("start_child_mirror_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite)
                                ) {
                                    Icon(Icons.Rounded.ScreenShare, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Start Live Screen Mirror", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                }
                            } else {
                                Button(
                                    onClick = { ChildScreenMirrorService.stopMirroring(context) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("stop_child_mirror_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F), contentColor = PureWhite)
                                ) {
                                    Icon(Icons.Rounded.StopScreenShare, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Stop Screen Mirror", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                }

                                if (decodedMirrorBitmap != null) {
                                    Image(
                                        bitmap = decodedMirrorBitmap,
                                        contentDescription = "Local screen mirror stream preview",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(190.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(0xFF101820))
                                    )
                                }
                            }
                        }
                    }

                    // 2. Real Android App Usage Access Permission (UsageStatsManager)
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, if (usage.hasUsagePermission) SurakshaGreenBorder else SurakshaOrangeBorder),
                        modifier = Modifier.fillMaxWidth()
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
                                Text(
                                    text = "Step 2: App Usage Monitoring",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                Surface(
                                    color = if (usage.hasUsagePermission) SurakshaGreenSoft else SurakshaOrangeSoft,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (usage.hasUsagePermission) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                            contentDescription = null,
                                            tint = if (usage.hasUsagePermission) SurakshaGreenDark else SurakshaOrange,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (usage.hasUsagePermission) "Granted" else "Permission Needed",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (usage.hasUsagePermission) SurakshaGreenDark else SurakshaOrange
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "YouTube, Instagram, WhatsApp, Chrome & Games screen time track cheyadaniki Android Usage Access allow cheyandi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { ParentalControlManager.openUsageAccessSettings(context) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("grant_usage_access_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Usage Settings", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                }
                                OutlinedButton(
                                    onClick = onRefreshUsage,
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Refresh")
                                }
                            }

                            // Live monitored stats rows
                            usage.categoryUsage.forEach { snap ->
                                Surface(
                                    color = if (snap.isViolation) Color(0xFFFFEBEE) else SurfaceMuted,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Image(
                                                painter = painterResource(id = logoResForCategory(snap.category)),
                                                contentDescription = "${snap.category.displayName} logo",
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                            )
                                            Column {
                                                Text(snap.category.displayName, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                                Text("${snap.installedCount} apps detected", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                            }
                                        }
                                        Text(
                                            text = snap.statusText,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (snap.isViolation) Color(0xFFC62828) else SurakshaGreenDark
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
}

@Composable
private fun AppControlCategoryItem(
    category: MonitoredAppCategory,
    mode: AppControlMode,
    limitMinutes: Int,
    todayMinutes: Int,
    isViolation: Boolean,
    onModeChanged: (AppControlMode) -> Unit,
    onLimitChanged: (Int) -> Unit
) {
    val isEnabled = mode != AppControlMode.BLOCK
    Surface(
        color = when {
            isViolation -> Color(0xFFFFF3F3)
            !isEnabled -> Color(0xFFFFF7F7)
            else -> Color(0xFFF8FAFC)
        },
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            when {
                isViolation -> Color(0xFFE53935)
                !isEnabled -> Color(0xFFEF9A9A)
                else -> Color(0xFFE2E8F0)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        shadowElevation = 2.dp,
                        color = PureWhite,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Image(
                            painter = painterResource(id = logoResForCategory(category)),
                            contentDescription = "${category.displayName} real logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = category.displayName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isEnabled) SurakshaGreenSoft else Color(0xFFFFEBEE)
                            ) {
                                Text(
                                    text = if (isEnabled) "Enabled" else "Disabled",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isEnabled) SurakshaGreenDark else Color(0xFFC62828),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${category.teluguSubtitle} • ${todayMinutes}m used today",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                }

                Switch(
                    checked = isEnabled,
                    onCheckedChange = { enabled ->
                        onModeChanged(if (enabled) AppControlMode.ALLOW else AppControlMode.BLOCK)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureWhite,
                        checkedTrackColor = SurakshaGreen,
                        uncheckedThumbColor = PureWhite,
                        uncheckedTrackColor = Color(0xFFE57373)
                    ),
                    modifier = Modifier.testTag("app_enable_switch_${category.id}")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple(AppControlMode.ALLOW, "Enable", Icons.Rounded.CheckCircle),
                    Triple(AppControlMode.LIMIT, "Time Limit", Icons.Rounded.Timer),
                    Triple(AppControlMode.BLOCK, "Disable", Icons.Rounded.Block)
                ).forEach { (option, labelText, iconVector) ->
                    val selected = mode == option
                    FilterChip(
                        selected = selected,
                        onClick = { onModeChanged(option) },
                        label = {
                            Text(
                                text = labelText,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = iconVector,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = when (option) {
                                AppControlMode.ALLOW -> SurakshaGreenSoft
                                AppControlMode.LIMIT -> SurakshaOrangeSoft
                                AppControlMode.BLOCK -> Color(0xFFFFEBEE)
                            },
                            selectedLabelColor = when (option) {
                                AppControlMode.ALLOW -> SurakshaGreenDark
                                AppControlMode.LIMIT -> SurakshaOrange
                                AppControlMode.BLOCK -> Color(0xFFC62828)
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("app_mode_${category.id}_${option.name.lowercase()}")
                    )
                }
            }

            AnimatedVisibility(visible = mode == AppControlMode.LIMIT) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val progress = if (limitMinutes > 0) (todayMinutes.toFloat() / limitMinutes.toFloat()).coerceIn(0f, 1f) else 0f
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (progress >= 1f) Color(0xFFE53935) else SurakshaOrange,
                        trackColor = Color(0xFFE2E8F0)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Limit:",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkSecondary
                        )
                        listOf(15, 30, 45, 60, 120).forEach { mins ->
                            FilterChip(
                                selected = limitMinutes == mins,
                                onClick = { onLimitChanged(mins) },
                                label = { Text("${mins}m", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.16f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = PureWhite.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ParentPinUnlockDialog(
    expectedPin: String,
    isCurrentlyUnlocked: Boolean,
    onDismiss: () -> Unit,
    onUnlock: () -> Unit,
    onUpdateNewPin: (String) -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isCurrentlyUnlocked) "Set 4-Digit Parent PIN" else "Enter Parent PIN")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isCurrentlyUnlocked) {
                        "Children settings marchakunda new 4-digit PIN set cheyandi."
                    } else {
                        "Controls unlock cheyadaniki 4-digit Parent PIN enter cheyandi (Default: 1234)."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it.filter { ch -> ch.isDigit() }.take(4)
                        errorMsg = null
                    },
                    label = { Text("4-Digit PIN") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                errorMsg?.let {
                    Text(text = it, color = Color(0xFFC62828), style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pinInput.length != 4) {
                        errorMsg = "4-digit number enter cheyandi."
                        return@Button
                    }
                    if (isCurrentlyUnlocked) {
                        onUpdateNewPin(pinInput)
                    } else if (pinInput == expectedPin) {
                        onUnlock()
                    } else {
                        errorMsg = "Incorrect PIN! Try again."
                    }
                }
            ) {
                Text(if (isCurrentlyUnlocked) "Save PIN" else "Unlock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@DrawableRes
private fun logoResForCategory(category: MonitoredAppCategory): Int = when (category) {
    MonitoredAppCategory.YOUTUBE -> R.drawable.ic_logo_youtube
    MonitoredAppCategory.INSTAGRAM -> R.drawable.ic_logo_instagram
    MonitoredAppCategory.WHATSAPP -> R.drawable.ic_logo_whatsapp
    MonitoredAppCategory.PLAYSTORE -> R.drawable.ic_logo_playstore
    MonitoredAppCategory.BROWSERS -> R.drawable.ic_logo_browser
    MonitoredAppCategory.GAMES -> R.drawable.ic_logo_games
}
