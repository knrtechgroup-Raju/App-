package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.QuizQuestion
import com.example.data.WalkSurakshaCatalog
import com.example.ui.components.AccentLeftBorderCard
import com.example.ui.theme.AccentQuizYellow
import com.example.ui.theme.AccentQuizYellowButtonText
import com.example.ui.theme.AccentQuizYellowInk
import com.example.ui.theme.AccentQuizYellowSoft
import com.example.ui.theme.AccentRewardGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeSoft
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyQuizScreen(
    quizAlreadyCompleted: Boolean,
    onQuizCompleted: (Int) -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    activeQuestion: QuizQuestion = WalkSurakshaCatalog.dayOneQuizQuestion,
    onQuizAnswerLogged: (questionTitle: String, selectedOption: String, correct: Boolean) -> Unit = { _, _, _ -> }
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val question = activeQuestion
    var selectedOption by remember(question.id) {
        mutableStateOf<Int?>(if (quizAlreadyCompleted) question.correctIndex else null)
    }
    var isCorrectSubmitted by remember(question.id, quizAlreadyCompleted) { mutableStateOf(quizAlreadyCompleted) }
    var showWrongFeedback by remember(question.id) { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = question.titleBadge,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "Telugu Mix English • Win FREE Coins",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                    }
                },
                navigationIcon = {
                    Row {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier.testTag("quiz_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open menu",
                                tint = PureWhite
                            )
                        }
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("quiz_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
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
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Prize Header Pill
                    AccentLeftBorderCard(
                        accentColor = AccentQuizYellow,
                        cornerRadius = 18.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 18.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AccentQuizYellowSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = "Trophy",
                                    tint = AccentRewardGold,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Daily Quiz - Day 1 - Prize 5 Coins",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AccentQuizYellowInk
                                )
                                Text(
                                    text = "Right answer chepthe ventane 5 Coins = ₹5 Voucher FREE!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Question Card
                    AccentLeftBorderCard(
                        accentColor = AccentQuizYellow,
                        cornerRadius = 22.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 18.dp, top = 18.dp, bottom = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = question.questionEnglish,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = question.questionTelugu,
                                style = MaterialTheme.typography.bodyLarge,
                                color = AccentQuizYellowInk
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            question.options.forEachIndexed { index, option ->
                                val isSelected = selectedOption == index
                                val bgColor = when {
                                    isCorrectSubmitted && index == question.correctIndex -> SurakshaGreenSoft
                                    isSelected -> AccentQuizYellowSoft
                                    else -> PureWhite
                                }
                                val borderColor = when {
                                    isCorrectSubmitted && index == question.correctIndex -> SurakshaGreen
                                    isSelected -> AccentQuizYellow
                                    else -> AccentQuizYellow.copy(alpha = 0.35f)
                                }

                                Surface(
                                    onClick = {
                                        if (!isCorrectSubmitted) {
                                            selectedOption = index
                                            showWrongFeedback = false
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quiz_option_$index"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = bgColor,
                                    border = BorderStroke(1.4.dp, borderColor)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isSelected || (isCorrectSubmitted && index == question.correctIndex)) {
                                                Icons.Rounded.CheckCircle
                                            } else {
                                                Icons.Rounded.RadioButtonUnchecked
                                            },
                                            contentDescription = null,
                                            tint = if (isCorrectSubmitted && index == question.correctIndex) {
                                                SurakshaGreen
                                            } else if (isSelected) {
                                                AccentQuizYellowInk
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            if (showWrongFeedback) {
                                Surface(
                                    color = SurakshaOrangeSoft,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, SurakshaOrange),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Try Again! Parama Raksha Life minimum entho malli check chesi select cheyandi.",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SurakshaOrange,
                                        modifier = Modifier
                                            .padding(12.dp)
                                            .testTag("quiz_try_again_text")
                                    )
                                }
                            }

                            if (!isCorrectSubmitted) {
                                Button(
                                    onClick = {
                                        val choice = selectedOption
                                        if (choice == null) {
                                            showWrongFeedback = true
                                        } else if (choice == question.correctIndex) {
                                            isCorrectSubmitted = true
                                            showWrongFeedback = false
                                            onQuizAnswerLogged(
                                                question.questionEnglish,
                                                question.options[choice],
                                                true
                                            )
                                            onQuizCompleted(question.rewardCoins)
                                        } else {
                                            onQuizAnswerLogged(
                                                question.questionEnglish,
                                                question.options[choice],
                                                false
                                            )
                                            showWrongFeedback = true
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("quiz_submit_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AccentQuizYellow,
                                        contentColor = AccentQuizYellowButtonText
                                    )
                                ) {
                                    Text(
                                        text = "Submit Answer",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }

                    // Congrats + Confetti Banner + Share Button on Correct Answer
                    AnimatedVisibility(
                        visible = isCorrectSubmitted,
                        enter = fadeIn() + scaleIn()
                    ) {
                        AccentLeftBorderCard(
                            accentColor = AccentQuizYellow,
                            cornerRadius = 22.dp,
                            modifier = Modifier.testTag("quiz_congrats_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(AccentQuizYellowSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = "Winner",
                                        tint = AccentRewardGold,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Text(
                                    text = "Congrats! 5 Coins Vachayi 🎉",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = AccentQuizYellowInk,
                                    modifier = Modifier.testTag("quiz_congrats_text")
                                )
                                Text(
                                    text = question.explanationBilingual,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    "Congrats! Nenu Walk & Suraksha Daily Quiz lo 5 Coins gelichanu 🎉 Meeru kooda join avvandi — Code: SURAKSHA145"
                                                )
                                            }
                                            context.startActivity(
                                                Intent.createChooser(shareIntent, "Share Quiz Win")
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("quiz_share_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AccentQuizYellow,
                                            contentColor = AccentQuizYellowButtonText
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Share",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = onBack,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, AccentQuizYellowInk),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = AccentQuizYellowInk
                                        )
                                    ) {
                                        Text(
                                            text = "Home Page",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Animated Confetti Overlay when Correct Answer Submitted
            if (isCorrectSubmitted) {
                ConfettiBurstOverlay(
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

private data class ConfettiPiece(
    val startX: Float,
    val startY: Float,
    val speedY: Float,
    val driftX: Float,
    val sizeDp: Float,
    val color: Color,
    val rotationSpeed: Float
)

@Composable
private fun ConfettiBurstOverlay(modifier: Modifier = Modifier) {
    val confettiColors = remember {
        listOf(
            SurakshaGreen,
            SurakshaOrange,
            Color(0xFFFFC107),
            Color(0xFF00C864),
            Color(0xFFFF8A33),
            PureWhite
        )
    }
    val pieces = remember {
        val rng = Random(42)
        List(44) {
            ConfettiPiece(
                startX = rng.nextFloat(),
                startY = rng.nextFloat() * 0.25f - 0.1f,
                speedY = 0.45f + rng.nextFloat() * 0.65f,
                driftX = (rng.nextFloat() - 0.5f) * 0.25f,
                sizeDp = 7f + rng.nextFloat() * 7f,
                color = confettiColors[it % confettiColors.size],
                rotationSpeed = (rng.nextFloat() - 0.5f) * 360f
            )
        }
    }

    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val steps = 90
        for (i in 1..steps) {
            progress = i / steps.toFloat()
            delay(28L)
        }
    }

    if (progress < 1f) {
        Canvas(modifier = modifier) {
            val alpha = (1f - progress).coerceIn(0f, 1f)
            pieces.forEach { piece ->
                val x = (piece.startX + piece.driftX * progress + 0.03f * sin(progress * 10f)) * size.width
                val y = (piece.startY + piece.speedY * progress) * size.height
                val pxSize = piece.sizeDp.dp.toPx()
                if (y in 0f..size.height) {
                    rotate(degrees = piece.rotationSpeed * progress, pivot = Offset(x, y)) {
                        drawRect(
                            color = piece.color.copy(alpha = alpha),
                            topLeft = Offset(x - pxSize / 2f, y - pxSize / 2f),
                            size = Size(pxSize, pxSize * 0.6f)
                        )
                    }
                }
            }
        }
    }
}
