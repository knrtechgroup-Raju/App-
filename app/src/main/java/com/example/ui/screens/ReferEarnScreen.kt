package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.FamilyMemberUi
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WalkGoldCoin
import com.example.ui.theme.WalkLimeGreen

private data class ReferralPerson(
    val name: String,
    val subtitle: String,
    val isRewarded: Boolean,
    val amount: String,
    val avatarRes: Int? = null,
    val initials: String = "",
    val badgeTint: Color = Color(0xFF0D9488)
)

private val ReferTeal = Color(0xFF0D9488)
private val ReferBlue = Color(0xFF1D4ED8)
private val ReferSky = Color(0xFF0284C7)
private val ReferGreen = Color(0xFF16A34A)
private val ReferGreenSoft = Color(0xFFDCFCE7)
private val ReferOrange = Color(0xFFEA580C)
private val ReferOrangeSoft = Color(0xFFFFEDD5)
private val ReferGlassDark = Color(0xFF0D4641)
private val ReferTextMuted = Color(0xFFBBDCD6)

@Composable
fun ReferEarnScreen(
    @Suppress("UNUSED_PARAMETER") coins: Int,
    @Suppress("UNUSED_PARAMETER") userName: String,
    @Suppress("UNUSED_PARAMETER") familyMembers: List<FamilyMemberUi>,
    @Suppress("UNUSED_PARAMETER") onOpenLeaderboard: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onNavigate: (AppDestination) -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onSosClick: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var showHelpDialog by remember { mutableStateOf(false) }

    val referralCode = "WALK500"
    val referralMessage = "Join me on WalkSuraksha! Use my referral code $referralCode to get 7 days Premium FREE. I earn ₹50 + 7 days Premium when you join!"

    val referrals = remember {
        listOf(
            ReferralPerson(
                name = "Priya Sharma",
                subtitle = "Joined • 2 days ago",
                isRewarded = true,
                amount = "₹50",
                avatarRes = R.drawable.img_priya_avatar_1797412124877
            ),
            ReferralPerson(
                name = "Ramesh Kumar",
                subtitle = "Joined • 5 days ago",
                isRewarded = true,
                amount = "₹50",
                avatarRes = R.drawable.img_ramesh_avatar_1797412449484
            ),
            ReferralPerson(
                name = "Ananya Reddy",
                subtitle = "Joined • 1 week ago",
                isRewarded = true,
                amount = "₹50",
                avatarRes = R.drawable.img_ananya_avatar_1797412450797
            ),
            ReferralPerson(
                name = "Aarav Verma",
                subtitle = "Joined • 1 week ago",
                isRewarded = true,
                amount = "₹50",
                avatarRes = R.drawable.img_aarav_adult_avatar_1797412450196
            ),
            ReferralPerson(
                name = "Kavitha Devi",
                subtitle = "Joined • 2 weeks ago",
                isRewarded = true,
                amount = "₹50",
                initials = "KD",
                badgeTint = Color(0xFF0D9488)
            ),
            ReferralPerson(
                name = "Suresh Babu",
                subtitle = "Invited • First walk pending",
                isRewarded = false,
                amount = "₹50",
                initials = "SB",
                badgeTint = Color(0xFF0284C7)
            ),
            ReferralPerson(
                name = "Lakshmi Devi",
                subtitle = "Invited • Sign-up pending",
                isRewarded = false,
                amount = "₹50",
                initials = "LD",
                badgeTint = Color(0xFF7C3AED)
            )
        )
    }

    val copyCode: () -> Unit = {
        clipboard.setText(AnnotatedString(referralCode))
        Toast.makeText(context, "Code copied!", Toast.LENGTH_SHORT).show()
    }

    val openNativeShare: () -> Unit = {
        launchNativeShare(context, referralMessage)
    }

    val openWhatsAppShare: () -> Unit = {
        val url = "https://wa.me/?text=${Uri.encode(referralMessage)}"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        val launched = runCatching { context.startActivity(intent) }.isSuccess
        if (!launched) launchNativeShare(context, referralMessage)
    }

    val openTelegramShare: () -> Unit = {
        val url = "https://t.me/share/url?url=${Uri.encode("https://walksuraksha.in")}&text=${Uri.encode(referralMessage)}"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        val launched = runCatching { context.startActivity(intent) }.isSuccess
        if (!launched) launchNativeShare(context, referralMessage)
    }

    val openSmsShare: () -> Unit = {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:")
            putExtra("sms_body", referralMessage)
        }
        val launched = runCatching { context.startActivity(intent) }.isSuccess
        if (!launched) launchNativeShare(context, referralMessage)
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = Color(0xFF093935),
            shape = RoundedCornerShape(22.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ReferTeal.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = WalkLimeGreen,
                        modifier = Modifier.size(26.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "How Refer & Earn Works",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PureWhite
                )
            },
            text = {
                Text(
                    text = "Share your unique code $referralCode with friends and family. When they join WalkSuraksha and finish their first walk, they unlock 7 days Premium FREE and you earn ₹50 + 7 days Premium added automatically.\n\nమీ కోడ్ $referralCode ను స్నేహితులతో పంచుకోండి. వారు చేరి మొదటి నడక పూర్తి చేసిన తర్వాత ఇద్దరికీ రివార్డ్ లభిస్తుంది.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = NotoSansTeluguFamily
                    ),
                    color = PureWhite.copy(alpha = 0.86f)
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text(
                        text = "Got it",
                        color = WalkLimeGreen,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            // Sticky bottom button "Invite Friends Now" opening native share
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF062E2B).copy(alpha = 0.85f),
                                Color(0xFF062E2B)
                            )
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                val btnInteraction = remember { MutableInteractionSource() }
                val btnPressed by btnInteraction.collectIsPressedAsState()
                val btnScale by animateFloatAsState(
                    targetValue = if (btnPressed) 0.97f else 1f,
                    animationSpec = tween(100),
                    label = "inviteBottomScale"
                )
                Button(
                    onClick = openNativeShare,
                    interactionSource = btnInteraction,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WalkLimeGreen,
                        contentColor = Color(0xFF062E2B)
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .height(54.dp)
                        .scale(btnScale)
                        .testTag("invite_friends_now_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = Color(0xFF062E2B),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Invite Friends Now",
                        fontSize = 16.sp,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Top bar: Back button, title "Refer & Earn", Help icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("refer_back_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.14f))
                                .border(1.dp, PureWhite.copy(alpha = 0.22f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Refer & Earn",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            ),
                            color = PureWhite
                        )
                        Text(
                            text = "రిఫర్ & ఎర్న్",
                            fontFamily = NotoSansTeluguFamily,
                            fontSize = 11.sp,
                            color = ReferTextMuted
                        )
                    }

                    IconButton(
                        onClick = { showHelpDialog = true },
                        modifier = Modifier.testTag("refer_help_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.14f))
                                .border(1.dp, PureWhite.copy(alpha = 0.22f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                contentDescription = "Help",
                                tint = WalkGoldCoin,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }

                // 2. Gradient Hero Card (Teal to Blue) with Shield / Gift Icon
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(ReferTeal, ReferSky, ReferBlue)
                            )
                        )
                        .border(
                            1.2.dp,
                            PureWhite.copy(alpha = 0.30f),
                            RoundedCornerShape(24.dp)
                        )
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = PureWhite.copy(alpha = 0.10f),
                            radius = size.width * 0.34f,
                            center = Offset(size.width * 0.90f, size.height * 0.15f)
                        )
                        drawCircle(
                            color = WalkLimeGreen.copy(alpha = 0.14f),
                            radius = size.width * 0.26f,
                            center = Offset(size.width * 0.10f, size.height * 0.92f)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite.copy(alpha = 0.20f))
                                    .border(1.5.dp, PureWhite.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = "Shield",
                                    tint = PureWhite.copy(alpha = 0.95f),
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(WalkGoldCoin)
                                    .border(2.dp, PureWhite, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = "Gift",
                                    tint = Color(0xFF062E2B),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Text(
                            text = "Invite Friends, Earn Rewards",
                            fontSize = 22.sp,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite,
                            textAlign = TextAlign.Center,
                            lineHeight = 28.sp
                        )

                        Text(
                            text = "Your friends get 7 days Premium FREE. You earn ₹50 + 7 days Premium for every friend who joins.",
                            fontSize = 13.5.sp,
                            fontFamily = PoppinsFontFamily,
                            color = PureWhite.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }

                // 3. Referral Code Card with Dashed Border showing WALK500 + Copy Button
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val stroke = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                            )
                            drawRoundRect(
                                color = ReferTeal,
                                style = stroke,
                                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "YOUR REFERRAL CODE",
                                    fontSize = 10.sp,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF476B66),
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = referralCode,
                                    fontSize = 26.sp,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF062E2B),
                                    letterSpacing = 2.sp,
                                    modifier = Modifier.testTag("referral_code_text")
                                )
                            }

                            Button(
                                onClick = copyCode,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ReferTeal,
                                    contentColor = PureWhite
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("copy_referral_code_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy Code",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Copy",
                                    fontSize = 14.sp,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 4. Share Row: WhatsApp, Telegram, SMS, More
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShareChannelButton(
                        label = "WhatsApp",
                        icon = Icons.Rounded.Chat,
                        bgColor = Color(0xFF25D366),
                        onClick = openWhatsAppShare,
                        testTag = "share_whatsapp_button",
                        modifier = Modifier.weight(1f)
                    )
                    ShareChannelButton(
                        label = "Telegram",
                        icon = Icons.AutoMirrored.Rounded.Send,
                        bgColor = Color(0xFF26A5E4),
                        onClick = openTelegramShare,
                        testTag = "share_telegram_button",
                        modifier = Modifier.weight(1f)
                    )
                    ShareChannelButton(
                        label = "SMS",
                        icon = Icons.Rounded.Sms,
                        bgColor = Color(0xFF0EA5E9),
                        onClick = openSmsShare,
                        testTag = "share_sms_button",
                        modifier = Modifier.weight(1f)
                    )
                    ShareChannelButton(
                        label = "More",
                        icon = Icons.Rounded.Share,
                        bgColor = Color(0xFF6366F1),
                        onClick = openNativeShare,
                        testTag = "share_more_button",
                        modifier = Modifier.weight(1f)
                    )
                }

                // 5. Earnings Summary: 3 Cards — Total Earned ₹250 | Friends Joined 5 | Pending ₹100
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EarningsSummaryMiniCard(
                        title = "Total Earned",
                        value = "₹250",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        accent = Color(0xFF22C55E),
                        modifier = Modifier.weight(1f)
                    )
                    EarningsSummaryMiniCard(
                        title = "Friends Joined",
                        value = "5",
                        icon = Icons.Rounded.Group,
                        accent = Color(0xFF38BDF8),
                        modifier = Modifier.weight(1f)
                    )
                    EarningsSummaryMiniCard(
                        title = "Pending",
                        value = "₹100",
                        icon = Icons.Rounded.HourglassTop,
                        accent = Color(0xFFF59E0B),
                        modifier = Modifier.weight(1f)
                    )
                }

                // 6. How It Works Section (3 Numbered Steps)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ReferGlassDark.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "How it works",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ),
                            color = PureWhite
                        )

                        HowItWorksStepRow(
                            stepNumber = "1",
                            title = "Share your code",
                            description = "Send code $referralCode to friends on WhatsApp, Telegram, or SMS.",
                            accent = Color(0xFF2DD4BF)
                        )
                        HowItWorksStepRow(
                            stepNumber = "2",
                            title = "Friend joins WalkSuraksha",
                            description = "They sign up with $referralCode and get 7 days Premium FREE.",
                            accent = Color(0xFF38BDF8)
                        )
                        HowItWorksStepRow(
                            stepNumber = "3",
                            title = "Both earn rewards",
                            description = "You instantly receive ₹50 + 7 days Premium for each friend.",
                            accent = WalkGoldCoin
                        )
                    }
                }

                // 7. Your Referrals List with Avatar, Name, Status Chip (Rewarded green / Pending orange), Amount
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Your Referrals",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ),
                            color = PureWhite
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PureWhite.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${referrals.size} Total",
                                color = WalkLimeGreen,
                                fontSize = 11.sp,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    referrals.forEach { person ->
                        ReferralPersonCard(person = person)
                    }
                }

                // 9. Small Terms Text at Bottom
                Text(
                    text = "Terms & Conditions apply. Rewards are credited within 24 hours after your invited friend completes registration with code $referralCode and finishes their first walk. Valid for new WalkSuraksha users only.",
                    fontSize = 11.sp,
                    fontFamily = PoppinsFontFamily,
                    color = ReferTextMuted.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun ShareChannelButton(
    label: String,
    icon: ImageVector,
    bgColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = tween(100),
        label = "shareScale_$label"
    )

    Column(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(PureWhite.copy(alpha = 0.10f))
            .border(1.dp, PureWhite.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 10.dp, horizontal = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = PureWhite,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            color = PureWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EarningsSummaryMiniCard(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = value,
                fontSize = 18.sp,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF062E2B),
                maxLines = 1
            )
            Text(
                text = title,
                fontSize = 11.sp,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF476B66),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HowItWorksStepRow(
    stepNumber: String,
    title: String,
    description: String,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.22f))
                .border(1.2.dp, accent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                fontSize = 14.sp,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = PureWhite
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                color = PureWhite
            )
            Text(
                text = description,
                fontSize = 12.sp,
                fontFamily = PoppinsFontFamily,
                color = ReferTextMuted,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun ReferralPersonCard(person: ReferralPerson) {
    val chipBg = if (person.isRewarded) ReferGreenSoft else ReferOrangeSoft
    val chipInk = if (person.isRewarded) ReferGreen else ReferOrange
    val chipLabel = if (person.isRewarded) "Rewarded" else "Pending"

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (person.avatarRes != null) {
                Image(
                    painter = painterResource(id = person.avatarRes),
                    contentDescription = person.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, chipInk.copy(alpha = 0.45f), CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(person.badgeTint.copy(alpha = 0.16f))
                        .border(1.5.dp, person.badgeTint.copy(alpha = 0.50f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = person.initials,
                        fontSize = 15.sp,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = person.badgeTint
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = person.name,
                    fontSize = 14.5.sp,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF062E2B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = person.subtitle,
                    fontSize = 11.5.sp,
                    fontFamily = PoppinsFontFamily,
                    color = Color(0xFF5A7873),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = person.amount,
                    fontSize = 15.sp,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF062E2B)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = chipBg
                ) {
                    Text(
                        text = chipLabel,
                        fontSize = 10.sp,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = chipInk,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

private fun launchNativeShare(context: Context, message: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    runCatching {
        context.startActivity(Intent.createChooser(shareIntent, "Invite Friends to WalkSuraksha"))
    }
}
