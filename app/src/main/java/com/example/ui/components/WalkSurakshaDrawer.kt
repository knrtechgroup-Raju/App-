package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.CrisisAlert
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.LocalizedStrings
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.net.URL
import kotlin.math.roundToInt

private val DrawerBgTop = Color(0xFF062E2B)
private val DrawerBgMid = Color(0xFF083E3A)
private val DrawerBgBottom = Color(0xFF0B4F4A)
private val DrawerGold = Color(0xFFE6C25A)
private val DrawerGoldRich = Color(0xFFD4AF37)
private val DrawerGoldDark = Color(0xFF7B5B15)
private val DrawerMint = Color(0xFFA8E063)
private val DrawerLogoutRed = Color(0xFFEF5350)
private val DrawerGlassFill = Color(0xFF0D4742)

private data class DrawerMenuItem(
    val destination: AppDestination,
    val title: String,
    val teluguLabel: String,
    val icon: ImageVector,
    val accentColor: Color,
    val iconBgStart: Color,
    val iconBgEnd: Color,
    val tag: String,
    val isTataAiaHighlight: Boolean = false
)

private data class DrawerFirestoreUser(
    val name: String = "",
    val contact: String = "",
    val isPremium: Boolean? = null
)

@Composable
fun WalkSurakshaAnimatedDrawerOverlay(
    isOpen: Boolean,
    currentDestination: AppDestination,
    userName: String,
    userMobile: String,
    isPremium: Boolean,
    @Suppress("UNUSED_PARAMETER") coins: Int,
    @Suppress("UNUSED_PARAMETER") strings: LocalizedStrings,
    onClose: () -> Unit,
    onSelectDestination: (AppDestination) -> Unit,
    onConfirmLogout: () -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val animProgress = remember { Animatable(0f) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(isOpen) {
        dragOffsetPx = 0f
        if (isOpen) {
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            )
        } else {
            animProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
            )
        }
    }

    BackHandler(enabled = isOpen) {
        if (showLogoutDialog) {
            showLogoutDialog = false
        } else {
            onClose()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val drawerWidthDp = minOf(maxWidth * 0.82f, 380.dp)
        val drawerWidthPx = with(density) { drawerWidthDp.toPx() }.coerceAtLeast(1f)

        val effectiveProgress = (animProgress.value + (dragOffsetPx / drawerWidthPx))
            .coerceIn(0f, 1f)

        // Underlying screen content
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }

        // Dim scrim + Sliding Drawer when visible
        if (isOpen || animProgress.value > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.50f * effectiveProgress))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClose
                    )
                    .testTag("drawer_dim_scrim")
            )

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(drawerWidthDp + 22.dp) // Extra room for right-edge golden light spill
                    .offset {
                        val closedOffset = -drawerWidthPx
                        val tx = (closedOffset * (1f - effectiveProgress)).roundToInt()
                        IntOffset(tx, 0)
                    }
                    .pointerInput(drawerWidthPx) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { change, dragAmount ->
                                val next = (dragOffsetPx + dragAmount).coerceAtMost(0f)
                                dragOffsetPx = next
                                change.consume()
                            },
                            onDragEnd = {
                                if (-dragOffsetPx > drawerWidthPx * 0.22f) {
                                    dragOffsetPx = 0f
                                    onClose()
                                } else {
                                    dragOffsetPx = 0f
                                }
                            },
                            onDragCancel = {
                                dragOffsetPx = 0f
                            }
                        )
                    }
            ) {
                // Soft golden outer glow spilling onto dimmed home screen
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .width(24.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    DrawerGold.copy(alpha = 0.42f * effectiveProgress),
                                    DrawerGoldRich.copy(alpha = 0.14f * effectiveProgress),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Drawer body (82% width)
                WalkSurakshaSideMenuPanel(
                    isOpen = isOpen,
                    currentDestination = currentDestination,
                    fallbackUserName = userName,
                    fallbackUserMobile = userMobile,
                    fallbackIsPremium = isPremium,
                    onClose = onClose,
                    onSelectDestination = { dest ->
                        onClose()
                        onSelectDestination(dest)
                    },
                    onLogoutClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxHeight()
                        .width(drawerWidthDp)
                )
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = DrawerBgMid,
            shape = RoundedCornerShape(22.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DrawerLogoutRed.copy(alpha = 0.18f))
                        .border(1.dp, DrawerLogoutRed.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = "Logout",
                        tint = DrawerLogoutRed,
                        modifier = Modifier.size(26.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Logout • లాగ్అవుట్",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PureWhite
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to logout from WalkSuraksha?\nమీరు ఖాతా నుండి లాగ్అవుట్ చేయాలనుకుంటున్నారా?",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = NotoSansTeluguFamily
                    ),
                    color = PureWhite.copy(alpha = 0.82f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onClose()
                        onConfirmLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DrawerLogoutRed,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("drawer_logout_confirm_button")
                ) {
                    Text(
                        text = "Logout",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false },
                    modifier = Modifier.testTag("drawer_logout_cancel_button")
                ) {
                    Text(
                        text = "Cancel",
                        color = DrawerMint,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }
}

@Composable
private fun WalkSurakshaSideMenuPanel(
    isOpen: Boolean,
    currentDestination: AppDestination,
    fallbackUserName: String,
    fallbackUserMobile: String,
    fallbackIsPremium: Boolean,
    onClose: () -> Unit,
    onSelectDestination: (AppDestination) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Live Auth + Firestore user profile hydration
    val currentUser = remember { Firebase.auth.currentUser }
    var remoteUser by remember { mutableStateOf(DrawerFirestoreUser()) }
    var remotePhoto by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(isOpen, currentUser?.uid) {
        val uid = currentUser?.uid
        if (isOpen && !uid.isNullOrBlank()) {
            try {
                val snap = Firebase.firestore.collection("users").document(uid).get().await()
                if (snap.exists()) {
                    val docName = snap.getString("name")
                        ?: snap.getString("displayName")
                        ?: ""
                    val docEmail = snap.getString("email").orEmpty()
                    val docMobile = snap.getString("mobileNumber")
                        ?: snap.getString("phone")
                        ?: ""
                    val docPremium = snap.getBoolean("premiumZeroAds")
                        ?: snap.getBoolean("isPremium")
                    remoteUser = DrawerFirestoreUser(
                        name = docName,
                        contact = docEmail.ifBlank {
                            if (docMobile.isNotBlank()) "+91 $docMobile" else ""
                        },
                        isPremium = docPremium
                    )
                }
            } catch (_: Exception) {
                // Gracefully fall back to Auth + ViewModel state
            }
        }
    }

    LaunchedEffect(currentUser?.photoUrl) {
        val photoUri = currentUser?.photoUrl?.toString().orEmpty()
        if (photoUri.startsWith("https://")) {
            val loaded = withContext(Dispatchers.IO) {
                try {
                    URL(photoUri).openStream().use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                } catch (_: Exception) {
                    null
                }
            }
            if (loaded != null) remotePhoto = loaded
        }
    }

    val resolvedName = remoteUser.name
        .ifBlank { currentUser?.displayName.orEmpty() }
        .ifBlank { fallbackUserName }
        .ifBlank { "WalkSuraksha Member" }

    val resolvedContact = remoteUser.contact
        .ifBlank { currentUser?.email.orEmpty() }
        .ifBlank {
            if (fallbackUserMobile.isNotBlank()) "+91 $fallbackUserMobile" else "Protected Member"
        }

    val resolvedIsPremium = remoteUser.isPremium ?: fallbackIsPremium

    val mainMenuItems = remember {
        listOf(
            DrawerMenuItem(
                destination = AppDestination.WalkAndRun,
                title = "Home",
                teluguLabel = "హోమ్",
                icon = Icons.Rounded.Home,
                accentColor = DrawerGold,
                iconBgStart = Color(0xFFD9AE3F),
                iconBgEnd = Color(0xFF916E16),
                tag = "drawer_home"
            ),
            DrawerMenuItem(
                destination = AppDestination.LiveGpsTracker,
                title = "Walk and Run",
                teluguLabel = "వాక్ మరియు రన్",
                icon = Icons.AutoMirrored.Rounded.DirectionsRun,
                accentColor = Color(0xFF22C55E),
                iconBgStart = Color(0xFF1A5E3B),
                iconBgEnd = Color(0xFF0B3522),
                tag = "drawer_walk_run"
            ),
            DrawerMenuItem(
                destination = AppDestination.HealthTips,
                title = "Health Tips",
                teluguLabel = "ఆరోగ్య చిట్కాలు",
                icon = Icons.Rounded.Favorite,
                accentColor = Color(0xFFFF5252),
                iconBgStart = Color(0xFF5C2434),
                iconBgEnd = Color(0xFF33111B),
                tag = "drawer_tips"
            ),
            DrawerMenuItem(
                destination = AppDestination.WaterTracker,
                title = "Water Tracker",
                teluguLabel = "వాటర్ ట్రాకర్",
                icon = Icons.Rounded.WaterDrop,
                accentColor = Color(0xFF38BDF8),
                iconBgStart = Color(0xFF164A66),
                iconBgEnd = Color(0xFF0A2A3B),
                tag = "drawer_water"
            ),
            DrawerMenuItem(
                destination = AppDestination.SleepTracker,
                title = "Sleep Tracker",
                teluguLabel = "స్లీప్ ట్రాకర్",
                icon = Icons.Rounded.Bedtime,
                accentColor = Color(0xFFA78BFA),
                iconBgStart = Color(0xFF382A6A),
                iconBgEnd = Color(0xFF1E163B),
                tag = "drawer_sleep"
            ),
            DrawerMenuItem(
                destination = AppDestination.BmiCalculator,
                title = "BMI Calculator",
                teluguLabel = "BMI కాలిక్యులేటర్",
                icon = Icons.Rounded.Calculate,
                accentColor = Color(0xFF2DD4BF),
                iconBgStart = Color(0xFF145952),
                iconBgEnd = Color(0xFF0A302C),
                tag = "drawer_bmi"
            ),
            DrawerMenuItem(
                destination = AppDestination.BpSugarTracker,
                title = "BP & Sugar Tracker",
                teluguLabel = "BP & షుగర్ ట్రాకర్",
                icon = Icons.Rounded.MonitorHeart,
                accentColor = Color(0xFFFB7185),
                iconBgStart = Color(0xFF5D2136),
                iconBgEnd = Color(0xFF33101E),
                tag = "drawer_bp_sugar"
            ),
            DrawerMenuItem(
                destination = AppDestination.MedicationReminder,
                title = "Tablet Reminder",
                teluguLabel = "టాబ్లెట్ రిమైండర్",
                icon = Icons.Rounded.Medication,
                accentColor = Color(0xFFF472B6),
                iconBgStart = Color(0xFF592348),
                iconBgEnd = Color(0xFF301227),
                tag = "drawer_medication"
            ),
            DrawerMenuItem(
                destination = AppDestination.Breathing,
                title = "Breathing Tracker",
                teluguLabel = "బ్రీతింగ్ ట్రాకర్",
                icon = Icons.Rounded.Air,
                accentColor = Color(0xFF22D3EE),
                iconBgStart = Color(0xFF134F5E),
                iconBgEnd = Color(0xFF0A2C36),
                tag = "drawer_breathing"
            ),
            DrawerMenuItem(
                destination = AppDestination.VoiceControl,
                title = "Gemini AI Voice",
                teluguLabel = "జెమిని AI వాయిస్",
                icon = Icons.Rounded.AutoAwesome,
                accentColor = Color(0xFF7C8CFF),
                iconBgStart = Color(0xFF1E4C68),
                iconBgEnd = Color(0xFF162B52),
                tag = "drawer_voice_control"
            ),
            DrawerMenuItem(
                destination = AppDestination.SmartWatchConnect,
                title = "Smart Watch Connect",
                teluguLabel = "స్మార్ట్ వాచ్ కనెక్ట్",
                icon = Icons.Rounded.Watch,
                accentColor = Color(0xFF2DD4BF),
                iconBgStart = Color(0xFF115E59),
                iconBgEnd = Color(0xFF0A3432),
                tag = "drawer_smart_watch"
            ),
            DrawerMenuItem(
                destination = AppDestination.FamilyGroup,
                title = "Safety Family",
                teluguLabel = "సేఫ్టీ ఫ్యామిలీ",
                icon = Icons.Rounded.Shield,
                accentColor = Color(0xFF10B981),
                iconBgStart = Color(0xFF15583F),
                iconBgEnd = Color(0xFF0B3224),
                tag = "drawer_family_group"
            ),
            DrawerMenuItem(
                destination = AppDestination.EmergencyContacts,
                title = "Emergency Contacts",
                teluguLabel = "ఎమర్జెన్సీ కాంటాక్ట్స్",
                icon = Icons.Rounded.ContactPhone,
                accentColor = Color(0xFFF87171),
                iconBgStart = Color(0xFF5C1E1E),
                iconBgEnd = Color(0xFF330F0F),
                tag = "drawer_emergency_contacts"
            ),
            DrawerMenuItem(
                destination = AppDestination.FallCrashDetection,
                title = "Fall & Crash Detection",
                teluguLabel = "ఫాల్ & క్రాష్ డిటెక్షన్",
                icon = Icons.Rounded.CrisisAlert,
                accentColor = Color(0xFFEF4444),
                iconBgStart = Color(0xFF5C1E1E),
                iconBgEnd = Color(0xFF330F0F),
                tag = "drawer_fall_crash"
            ),
            DrawerMenuItem(
                destination = AppDestination.ParentalControl,
                title = "Kids Guard",
                teluguLabel = "కిడ్స్ గార్డ్",
                icon = Icons.Rounded.SupervisorAccount,
                accentColor = Color(0xFFF97316),
                iconBgStart = Color(0xFF154E46),
                iconBgEnd = Color(0xFF0D2F2C),
                tag = "drawer_parental_control"
            ),
            DrawerMenuItem(
                destination = AppDestination.InsurancePlans,
                title = "Insurance TATA AIA",
                teluguLabel = "ఇన్సూరెన్స్ TATA AIA",
                icon = Icons.Rounded.HealthAndSafety,
                accentColor = Color(0xFF3B82F6),
                iconBgStart = Color(0xFF184274),
                iconBgEnd = Color(0xFF0E2542),
                tag = "drawer_plans",
                isTataAiaHighlight = true
            ),
            DrawerMenuItem(
                destination = AppDestination.Reward,
                title = "Rewards Coins",
                teluguLabel = "రివార్డ్స్ కాయిన్స్",
                icon = Icons.Rounded.MonetizationOn,
                accentColor = Color(0xFFF59E0B),
                iconBgStart = Color(0xFF4F3E12),
                iconBgEnd = Color(0xFF2B2108),
                tag = "drawer_reward"
            ),
            DrawerMenuItem(
                destination = AppDestination.DailyQuiz,
                title = "Daily Quiz",
                teluguLabel = "రోజువారీ క్విజ్",
                icon = Icons.Rounded.Quiz,
                accentColor = Color(0xFFA78BFA),
                iconBgStart = Color(0xFF3E266B),
                iconBgEnd = Color(0xFF22143E),
                tag = "drawer_daily_quiz"
            ),
            DrawerMenuItem(
                destination = AppDestination.ReferEarn,
                title = "Refer & Earn",
                teluguLabel = "రిఫర్ & ఎర్న్",
                icon = Icons.Rounded.CardGiftcard,
                accentColor = Color(0xFF4ADE80),
                iconBgStart = Color(0xFF175232),
                iconBgEnd = Color(0xFF0B2C1B),
                tag = "drawer_refer_earn"
            ),
            DrawerMenuItem(
                destination = AppDestination.Challenges,
                title = "Challenges",
                teluguLabel = "ఛాలెంజెస్",
                icon = Icons.Rounded.EmojiEvents,
                accentColor = Color(0xFFD97706),
                iconBgStart = Color(0xFF4D3313),
                iconBgEnd = Color(0xFF261909),
                tag = "drawer_challenges"
            ),
            DrawerMenuItem(
                destination = AppDestination.AdminCrm,
                title = "Admin Web Panel",
                teluguLabel = "అడ్మిన్ వెబ్ ప్యానెల్",
                icon = Icons.Rounded.AdminPanelSettings,
                accentColor = Color(0xFF38BDF8),
                iconBgStart = Color(0xFF0C4A6E),
                iconBgEnd = Color(0xFF082F49),
                tag = "drawer_admin_web_panel"
            )
        )
    }

    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(DrawerBgTop, DrawerBgMid, DrawerBgBottom)
                )
            )
            .drawBehind {
                // Ambient luminous emerald arc glow & golden right edge sparkle
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF178A68).copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.55f, size.height * 0.14f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.55f, size.height * 0.14f)
                )
                drawArc(
                    color = Color(0xFF29A882).copy(alpha = 0.22f),
                    startAngle = -60f,
                    sweepAngle = 155f,
                    useCenter = false,
                    topLeft = Offset(size.width * 0.08f, size.height * 0.02f),
                    size = Size(size.width * 1.15f, size.width * 1.15f),
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            DrawerGold.copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(size.width, size.height * 0.60f),
                        radius = size.width * 0.55f
                    ),
                    radius = size.width * 0.55f,
                    center = Offset(size.width, size.height * 0.60f)
                )
                // Delicate botanical leaf curves at bottom right
                val leafPath = Path().apply {
                    moveTo(size.width * 0.72f, size.height * 0.98f)
                    cubicTo(
                        size.width * 0.66f, size.height * 0.88f,
                        size.width * 0.85f, size.height * 0.80f,
                        size.width * 0.96f, size.height * 0.84f
                    )
                    cubicTo(
                        size.width * 0.90f, size.height * 0.93f,
                        size.width * 0.80f, size.height * 0.96f,
                        size.width * 0.72f, size.height * 0.98f
                    )
                }
                drawPath(
                    path = leafPath,
                    color = DrawerMint.copy(alpha = 0.06f)
                )
                drawPath(
                    path = leafPath,
                    color = DrawerMint.copy(alpha = 0.14f),
                    style = Stroke(width = 1.dp.toPx())
                )
                // Crisp vertical gold glow border along the right edge
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            DrawerGoldDark.copy(alpha = 0.45f),
                            DrawerGold.copy(alpha = 0.92f),
                            Color(0xFFFFEBA0),
                            DrawerGold.copy(alpha = 0.95f),
                            DrawerGoldDark.copy(alpha = 0.55f)
                        )
                    ),
                    start = Offset(size.width - 1.dp.toPx(), 0f),
                    end = Offset(size.width - 1.dp.toPx(), size.height),
                    strokeWidth = 2.dp.toPx()
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
                .padding(bottom = 14.dp)
        ) {
            // Top Brand Header + Close X
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            ) {
                // Close X button (48.dp touch target)
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("drawer_close_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0A3935).copy(alpha = 0.72f))
                            .border(
                                width = 1.2.dp,
                                color = DrawerGold.copy(alpha = 0.65f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Menu",
                            tint = PureWhite.copy(alpha = 0.92f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                // Centered Gold-Shield Logo + Wordmark + Tagline
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "WalkSuraksha Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(78.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append("Walk")
                            }
                            withStyle(
                                SpanStyle(
                                    color = DrawerGold,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append("Suraksha")
                            }
                        },
                        fontSize = 23.sp,
                        letterSpacing = 0.2.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(1.dp)
                                .background(DrawerGold.copy(alpha = 0.48f))
                        )
                        DrawerMiniLeaf(modifier = Modifier.size(11.dp))
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(1.dp)
                                .background(DrawerGold.copy(alpha = 0.48f))
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "STEP  •  PROTECT  •  THRIVE",
                        color = PureWhite.copy(alpha = 0.80f),
                        fontSize = 9.5.sp,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.6.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Glass Transparent Profile Card
            DrawerProfileGlassCard(
                name = resolvedName,
                contact = resolvedContact,
                isPremium = resolvedIsPremium,
                remotePhoto = remotePhoto,
                onClick = { onSelectDestination(AppDestination.Account) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Scrollable 11 Main Menu Rows with 40ms stagger slide+fade
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                mainMenuItems.forEachIndexed { index, item ->
                    val isSelected = currentDestination == item.destination
                    StaggeredMenuRow(
                        isOpen = isOpen,
                        index = index,
                        item = item,
                        isSelected = isSelected,
                        onClick = { onSelectDestination(item.destination) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Upgrade Premium Gold Gradient Card
            DrawerUpgradePremiumCard(
                isPremium = resolvedIsPremium,
                onClick = { onSelectDestination(AppDestination.Upgrade) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Utility Rows: Profile, Settings, Logout (Red)
            DrawerUtilityRow(
                title = "Profile",
                teluguLabel = "ప్రొఫైల్",
                icon = Icons.Rounded.Person,
                accentColor = Color(0xFFB0C4CC),
                iconBgStart = Color(0xFF285552),
                iconBgEnd = Color(0xFF163835),
                isDestructive = false,
                testTag = "drawer_bottom_profile",
                onClick = { onSelectDestination(AppDestination.Account) }
            )
            Spacer(modifier = Modifier.height(2.dp))
            DrawerUtilityRow(
                title = "Settings",
                teluguLabel = "సెట్టింగ్స్",
                icon = Icons.Rounded.Settings,
                accentColor = Color(0xFFB0C4CC),
                iconBgStart = Color(0xFF285552),
                iconBgEnd = Color(0xFF163835),
                isDestructive = false,
                testTag = "drawer_settings",
                onClick = { onSelectDestination(AppDestination.Settings) }
            )
            Spacer(modifier = Modifier.height(2.dp))
            DrawerUtilityRow(
                title = "Logout",
                teluguLabel = "లాగ్అవుట్",
                icon = Icons.Rounded.PowerSettingsNew,
                accentColor = DrawerLogoutRed,
                iconBgStart = Color(0xFF5D2222),
                iconBgEnd = Color(0xFF341111),
                isDestructive = true,
                testTag = "drawer_logout_button",
                onClick = onLogoutClick
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Footer: Leaf divider + WalkSuraksha v2.4.1 + Made in India
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(1.dp)
                            .background(DrawerMint.copy(alpha = 0.25f))
                    )
                    DrawerMiniLeaf(modifier = Modifier.size(13.dp))
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(1.dp)
                            .background(DrawerMint.copy(alpha = 0.25f))
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "WalkSuraksha v2.4.1",
                    color = PureWhite.copy(alpha = 0.78f),
                    fontSize = 11.5.sp,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Made in India",
                        color = PureWhite.copy(alpha = 0.56f),
                        fontSize = 10.5.sp,
                        fontFamily = PoppinsFontFamily
                    )
                    // Minimal tricolor bar
                    Row(
                        modifier = Modifier
                            .height(3.5.dp)
                            .width(20.dp)
                            .clip(RoundedCornerShape(2.dp))
                    ) {
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFFFF9933)))
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().background(PureWhite))
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFF138808)))
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerProfileGlassCard(
    name: String,
    contact: String,
    isPremium: Boolean,
    remotePhoto: ImageBitmap?,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(120),
        label = "drawerProfileScale"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = DrawerGlassFill.copy(alpha = 0.58f),
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(
                listOf(
                    DrawerMint.copy(alpha = 0.35f),
                    DrawerGold.copy(alpha = 0.45f)
                )
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .testTag("drawer_profile_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(listOf(Color(0xFFFFEBA0), DrawerGoldRich)),
                        shape = CircleShape
                    )
                    .padding(2.dp)
            ) {
                if (remotePhoto != null) {
                    Image(
                        bitmap = remotePhoto,
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_ramesh_avatar_1797412449484),
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = name,
                    color = PureWhite,
                    fontSize = 15.5.sp,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = contact,
                    color = PureWhite.copy(alpha = 0.72f),
                    fontSize = 11.5.sp,
                    fontFamily = PoppinsFontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isPremium) DrawerGoldRich.copy(alpha = 0.24f) else PureWhite.copy(alpha = 0.12f),
                    border = BorderStroke(
                        0.8.dp,
                        if (isPremium) DrawerGold.copy(alpha = 0.75f) else PureWhite.copy(alpha = 0.28f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isPremium) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = DrawerGold,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = if (isPremium) "PREMIUM MEMBER" else "FREE MEMBER",
                            color = if (isPremium) Color(0xFFF6D97C) else PureWhite.copy(alpha = 0.85f),
                            fontSize = 9.sp,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open Profile",
                tint = PureWhite.copy(alpha = 0.78f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun StaggeredMenuRow(
    isOpen: Boolean,
    index: Int,
    item: DrawerMenuItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    var revealed by remember(isOpen) { mutableStateOf(false) }

    LaunchedEffect(isOpen) {
        if (isOpen) {
            delay(40L * index)
            revealed = true
        } else {
            revealed = false
        }
    }

    val rowAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "drawerItemAlpha_$index"
    )
    val rowOffsetX by animateFloatAsState(
        targetValue = if (revealed) 0f else -24f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "drawerItemOffset_$index"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(100),
        label = "drawerItemScale_$index"
    )

    val isGlowing = isSelected || isPressed || isHovered
    val containerColor = when {
        isSelected -> Color(0xFF1F4E42).copy(alpha = 0.78f)
        isPressed || isHovered -> item.accentColor.copy(alpha = 0.16f)
        else -> PureWhite.copy(alpha = 0.03f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .offset { IntOffset(rowOffsetX.dp.roundToPx(), 0) }
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isSelected) {
                    Brush.horizontalGradient(
                        listOf(
                            DrawerGoldRich.copy(alpha = 0.24f),
                            containerColor,
                            Color.Transparent
                        )
                    )
                } else {
                    Brush.horizontalGradient(listOf(containerColor, containerColor))
                }
            )
            .border(
                width = if (isSelected) 1.dp else if (isPressed || isHovered) 0.9.dp else 0.5.dp,
                color = when {
                    isSelected -> DrawerGold.copy(alpha = 0.62f)
                    isPressed || isHovered -> item.accentColor.copy(alpha = 0.52f)
                    else -> PureWhite.copy(alpha = 0.06f)
                },
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(item.tag)
    ) {
        // Left vertical glowing gold/mint highlight bar for active item
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(4.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(DrawerMint, Color(0xFFFFEBA0), DrawerGoldRich)
                        )
                    )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rounded square color-coded icon container
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                if (isSelected) Color(0xFFE7C25B) else item.iconBgStart,
                                if (isSelected) Color(0xFF9F7918) else item.iconBgEnd
                            )
                        )
                    )
                    .border(
                        width = if (isGlowing) 1.1.dp else 0.8.dp,
                        color = if (isSelected) Color(0xFFFFEBA0).copy(alpha = 0.9f)
                        else item.accentColor.copy(alpha = if (isGlowing) 0.75f else 0.35f),
                        shape = RoundedCornerShape(11.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = if (isSelected) Color(0xFF062E2B) else item.accentColor,
                    modifier = Modifier.size(21.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    color = PureWhite,
                    fontSize = 14.5.sp,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.isTataAiaHighlight) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = PureWhite.copy(alpha = 0.72f))) {
                                append("ఇన్సూరెన్స్ ")
                            }
                            withStyle(
                                SpanStyle(
                                    color = PureWhite.copy(alpha = 0.82f),
                                    fontWeight = FontWeight.SemiBold
                                )
                            ) {
                                append("TATA ")
                            }
                            withStyle(
                                SpanStyle(
                                    color = Color(0xFF60A5FA),
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append("AIA")
                            }
                        },
                        fontSize = 11.5.sp,
                        fontFamily = NotoSansTeluguFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = item.teluguLabel,
                        color = PureWhite.copy(alpha = 0.68f),
                        fontSize = 11.5.sp,
                        fontFamily = NotoSansTeluguFamily,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = if (isSelected) DrawerGold else PureWhite.copy(alpha = 0.42f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun DrawerUpgradePremiumCard(
    isPremium: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(110),
        label = "drawerPremiumCardScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF433712),
                        Color(0xFF634F18),
                        Color(0xFF28432F)
                    )
                )
            )
            .border(
                width = 1.4.dp,
                brush = Brush.horizontalGradient(
                    listOf(DrawerGold, Color(0xFFFFEBA0), DrawerGoldRich)
                ),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 11.dp)
            .testTag("drawer_upgrade")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFFFFEBA0), DrawerGoldRich.copy(alpha = 0.35f), Color.Transparent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = "Crown",
                    tint = Color(0xFFFFDF73),
                    modifier = Modifier.size(30.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isPremium) "Gold Member Active" else "Upgrade Premium",
                    color = Color(0xFFFFE79A),
                    fontSize = 14.5.sp,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isPremium) "మీ గోల్డ్ బెనిఫిట్స్ యాక్టివ్" else "గోల్డ్ ప్రీమియమ్ కు అప్‌గ్రేడ్ చేయండి",
                    color = PureWhite.copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    fontFamily = NotoSansTeluguFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = DrawerGoldRich,
                border = BorderStroke(0.8.dp, Color(0xFFFFF0B8))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPremium) "VIEW" else "GO PREMIUM",
                        color = Color(0xFF062E2B),
                        fontSize = 9.5.sp,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF062E2B),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerUtilityRow(
    title: String,
    teluguLabel: String,
    icon: ImageVector,
    accentColor: Color,
    iconBgStart: Color,
    iconBgEnd: Color,
    isDestructive: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(100),
        label = "drawerUtilityScale_$title"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .background(
                when {
                    isPressed && isDestructive -> DrawerLogoutRed.copy(alpha = 0.22f)
                    isPressed -> PureWhite.copy(alpha = 0.10f)
                    isDestructive -> DrawerLogoutRed.copy(alpha = 0.06f)
                    else -> Color.Transparent
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Brush.linearGradient(listOf(iconBgStart, iconBgEnd)))
                .border(
                    width = 0.9.dp,
                    color = accentColor.copy(alpha = if (isDestructive) 0.55f else 0.30f),
                    shape = RoundedCornerShape(11.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (isDestructive) Color(0xFFFF7A7A) else PureWhite,
                fontSize = 14.5.sp,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = teluguLabel,
                color = if (isDestructive) Color(0xFFFF8F8F).copy(alpha = 0.85f) else PureWhite.copy(alpha = 0.65f),
                fontSize = 11.5.sp,
                fontFamily = NotoSansTeluguFamily
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = if (isDestructive) DrawerLogoutRed.copy(alpha = 0.72f) else PureWhite.copy(alpha = 0.42f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun DrawerMiniLeaf(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(0f, h * 0.95f)
            cubicTo(w * 0.05f, h * 0.15f, w * 0.55f, h * 0.05f, w, h * 0.05f)
            cubicTo(w * 0.92f, h * 0.62f, w * 0.52f, h * 0.96f, 0f, h * 0.95f)
        }
        drawPath(
            path = path,
            brush = Brush.linearGradient(listOf(DrawerMint, Color(0xFF4ADE80)))
        )
    }
}
