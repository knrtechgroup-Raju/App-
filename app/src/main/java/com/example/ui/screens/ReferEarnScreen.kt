package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.FamilyMemberUi
import com.example.data.SafetyLocationHelper
import com.example.ui.components.HomeBottomNavigationBar
import com.example.ui.theme.ForestGreenBorder
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefOrangeDark
import kotlinx.coroutines.launch

@Composable
fun ReferEarnScreen(
    coins: Int,
    userName: String,
    familyMembers: List<FamilyMemberUi>,
    onOpenLeaderboard: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit = {},
    onSosClick: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val referralCode = "WALK123"

    val shareReferral: () -> Unit = {
        SafetyLocationHelper.launchWhatsAppOrShare(
            context = context,
            message = "Join WalkSuraksha using my referral code $referralCode and earn 100 Coins + daily walk rewards!",
            chooserTitle = "Share via WhatsApp"
        )
    }

    val copyCode: () -> Unit = {
        clipboard.setText(AnnotatedString(referralCode))
        scope.launch {
            snackbarHostState.showSnackbar("Referral code $referralCode copied!")
        }
    }

    Scaffold(
        containerColor = ForestGreenDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        },
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.ReferEarn,
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onRewardsClick = { onNavigate(AppDestination.Reward) },
                onInsuranceClick = { onNavigate(AppDestination.InsurancePlans) },
                onProfileClick = { onNavigate(AppDestination.Account) }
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
                            ForestGreenMid,
                            ForestGreenPrimary
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 540.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // TOP: Back + "Refer & Earn" + Drawer Menu
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("refer_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = PureWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Text(
                            text = "Refer & Earn",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 21.sp
                            ),
                            color = PureWhite,
                            modifier = Modifier.testTag("refer_earn_title")
                        )

                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open menu",
                                tint = PureWhite,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }

                    // MAIN WHITE ROUNDED CARD
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = PureWhite,
                        shadowElevation = 12.dp,
                        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("refer_earn_main_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // MIDDLE: Red Gift Box Image with subtle radial aura
                            Box(
                                modifier = Modifier.size(182.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                RefGold.copy(alpha = 0.22f),
                                                Color(0xFFFFEFEF),
                                                Color.Transparent
                                            ),
                                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                                            radius = size.width * 0.5f
                                        ),
                                        radius = size.width * 0.5f
                                    )
                                }
                                Image(
                                    painter = painterResource(id = R.drawable.img_quiz_gift_box_1797357053585),
                                    contentDescription = "Red gift box",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(156.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .testTag("refer_gift_box_image")
                                )
                            }

                            // TEXT: "Invite Friends & Earn 100 Coins"
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = InkPrimary, fontWeight = FontWeight.ExtraBold)) {
                                        append("Invite Friends &\nEarn ")
                                    }
                                    withStyle(SpanStyle(color = ForestGreenPrimary, fontWeight = FontWeight.ExtraBold)) {
                                        append("100 Coins")
                                    }
                                },
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontSize = 23.sp,
                                    lineHeight = 30.sp
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("refer_invite_headline")
                            )

                            // BELOW: "Your Referral Code" + Box with "WALK123" + Copy icon
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Your Referral Code",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = InkSecondary
                                )

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ForestGreenSoft.copy(alpha = 0.72f),
                                    border = BorderStroke(1.5.dp, ForestGreenBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(onClick = copyCode)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Spacer(modifier = Modifier.width(42.dp))
                                        Text(
                                            text = referralCode,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 2.4.sp
                                            ),
                                            color = ForestGreenDeep,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.testTag("referral_code_text")
                                        )
                                        IconButton(
                                            onClick = copyCode,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("copy_referral_code_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = "Copy referral code",
                                                tint = ForestGreenPrimary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // BELOW: Green WhatsApp Button "Share via WhatsApp"
                            Button(
                                onClick = shareReferral,
                                shape = RoundedCornerShape(50),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 6.dp,
                                    pressedElevation = 2.dp
                                ),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF16A34A),
                                    contentColor = PureWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("refer_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Chat,
                                    contentDescription = "WhatsApp",
                                    tint = PureWhite,
                                    modifier = Modifier.size(21.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Share via WhatsApp",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp
                                    )
                                )
                            }

                            // BOTTOM: "Referral Rewards: 100 Coins per Friend" with friends icon
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ForestGreenSoft.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, ForestGreenBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("referral_rewards_footer")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = PureWhite,
                                        border = BorderStroke(1.dp, ForestGreenBorder),
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Groups,
                                                contentDescription = "Friends icon",
                                                tint = ForestGreenPrimary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(color = InkSecondary, fontWeight = FontWeight.SemiBold)) {
                                                append("Referral Rewards: ")
                                            }
                                            withStyle(SpanStyle(color = RefOrangeDark, fontWeight = FontWeight.ExtraBold)) {
                                                append("100 Coins")
                                            }
                                            withStyle(SpanStyle(color = ForestGreenDeep, fontWeight = FontWeight.Bold)) {
                                                append(" per Friend")
                                            }
                                        },
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 14.sp,
                                            lineHeight = 19.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}
