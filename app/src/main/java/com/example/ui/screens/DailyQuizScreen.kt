package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.QuizQuestion
import com.example.data.WalkSurakshaCatalog
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefOrange
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeSoft
import com.example.ui.theme.WalkTheme
import com.example.ui.theme.bilingualText
import kotlinx.coroutines.delay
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
    questions: List<QuizQuestion> = WalkSurakshaCatalog.dailyFiveQuizQuestions,
    completedQuestionIds: Set<Int> = emptySet(),
    onQuestionCompleted: (QuizQuestion) -> Unit = { onQuizCompleted(it.rewardCoins) },
    onQuizAnswerLogged: (questionTitle: String, selectedOption: String, correct: Boolean) -> Unit = { _, _, _ -> }
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val effectiveQuestions = remember(questions, activeQuestion) {
        if (questions.isNotEmpty()) questions else listOf(activeQuestion)
    }

    var localCompletedIds by remember(completedQuestionIds, quizAlreadyCompleted, effectiveQuestions) {
        mutableStateOf(
            if (quizAlreadyCompleted) {
                completedQuestionIds + effectiveQuestions.map { it.id }
            } else {
                completedQuestionIds
            }
        )
    }

    val initialIndex = remember(effectiveQuestions) {
        val firstUnanswered = effectiveQuestions.indexOfFirst { it.id !in localCompletedIds }
        if (firstUnanswered >= 0) firstUnanswered else 0
    }
    var currentIndex by remember { mutableStateOf(initialIndex.coerceIn(0, effectiveQuestions.lastIndex)) }
    val safeIndex = currentIndex.coerceIn(0, effectiveQuestions.lastIndex)
    val question = effectiveQuestions[safeIndex]

    val isQuestionCompleted = question.id in localCompletedIds || quizAlreadyCompleted
    val answeredCount = effectiveQuestions.count { it.id in localCompletedIds || quizAlreadyCompleted }
    val allQuestionsCompleted = answeredCount >= effectiveQuestions.size
    val totalQuizCoins = effectiveQuestions.sumOf { it.rewardCoins }.coerceAtLeast(50)
    val earnedQuizCoins = effectiveQuestions
        .filter { it.id in localCompletedIds || quizAlreadyCompleted }
        .sumOf { it.rewardCoins }

    var selectedOption by remember(question.id, isQuestionCompleted) {
        mutableStateOf<Int?>(if (isQuestionCompleted) question.correctIndex else null)
    }
    var showWrongFeedback by remember(question.id) { mutableStateOf(false) }
    var celebrateAllCompleted by remember { mutableStateOf(false) }

    val walkPalette = WalkTheme.colors
    val accentForest = if (walkPalette.isDark) walkPalette.limeAccent else ForestGreenPrimary

    Scaffold(
        containerColor = walkPalette.heroTop,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(walkPalette.heroTop, walkPalette.heroMid, walkPalette.heroBottom)
                    )
                )
                .padding(innerPadding)
        ) {
            // Subtle radiant emerald-gold halo behind top Trophy
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFACC15).copy(alpha = 0.16f),
                            Color(0xFF22C55E).copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.14f),
                        radius = size.width * 0.45f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.14f),
                    radius = size.width * 0.45f
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header: Back + "Daily Quiz" + Trophy Icon + Drawer Menu
                Row(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = CircleShape,
                            color = PureWhite.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("quiz_back_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = PureWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Text(
                            text = "Daily Quiz",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )
                    }

                    Surface(
                        onClick = onOpenDrawer,
                        shape = CircleShape,
                        color = PureWhite.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("quiz_menu_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open menu",
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Centered Gold Trophy Emblem right above the White Card (Reference Phone #5)
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFD97706))
                            )
                        )
                        .border(2.dp, Color(0xFFFEF9C3).copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Daily Quiz Trophy",
                        tint = ForestGreenDeep,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Main White Rounded Card (Reference Phone #5)
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = if (walkPalette.isDark) walkPalette.cardSurface else PureWhite,
                    border = BorderStroke(1.dp, walkPalette.cardBorder),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Question Index Heading ("Question 1 of 5")
                        Text(
                            text = "Question ${safeIndex + 1} of ${effectiveQuestions.size}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = walkPalette.inkPrimary,
                            textAlign = TextAlign.Center
                        )

                        // Question English + Subtle Telugu
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = bilingualText(question.questionEnglish),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 25.sp
                                ),
                                color = walkPalette.inkPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = bilingualText(question.questionTelugu),
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSansTeluguFamily),
                                color = walkPalette.inkSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Compact 5-Question Step Dots / Pills for jumping between Daily 5 Questions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            effectiveQuestions.forEachIndexed { idx, q ->
                                val done = q.id in localCompletedIds || quizAlreadyCompleted
                                val isCurrent = idx == safeIndex
                                Surface(
                                    onClick = {
                                        currentIndex = idx
                                        showWrongFeedback = false
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = when {
                                        isCurrent -> ForestGreenPrimary
                                        done -> walkPalette.emeraldSoft
                                        else -> walkPalette.cardMuted
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            isCurrent -> ForestGreenPrimary
                                            done -> EmeraldProgress
                                            else -> walkPalette.cardBorder
                                        }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                        .testTag("quiz_step_pill_$idx")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (done && !isCurrent) "Q${idx + 1} ✓" else "Q${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = when {
                                                isCurrent -> PureWhite
                                                done -> accentForest
                                                else -> walkPalette.inkSecondary
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // 4 Options with clean Radio Circles (Reference Phone #5)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            question.options.forEachIndexed { index, option ->
                                val isSelected = selectedOption == index
                                val isCorrectOpt = isQuestionCompleted && index == question.correctIndex
                                val bgColor = when {
                                    isCorrectOpt -> walkPalette.emeraldSoft
                                    isSelected -> walkPalette.emeraldSoft
                                    else -> if (walkPalette.isDark) walkPalette.cardMuted else PureWhite
                                }
                                val borderColor = when {
                                    isCorrectOpt -> ForestGreenPrimary
                                    isSelected -> ForestGreenPrimary
                                    else -> walkPalette.cardBorder
                                }

                                Surface(
                                    onClick = {
                                        if (!isQuestionCompleted) {
                                            selectedOption = index
                                            showWrongFeedback = false
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quiz_option_$index"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = bgColor,
                                    border = BorderStroke(if (isSelected || isCorrectOpt) 1.8.dp else 1.dp, borderColor)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // Crisp Radio Circle
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .border(
                                                    width = 2.dp,
                                                    color = if (isSelected || isCorrectOpt) ForestGreenPrimary else walkPalette.inkSecondary.copy(alpha = 0.5f),
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected || isCorrectOpt) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(11.dp)
                                                        .clip(CircleShape)
                                                        .background(ForestGreenPrimary)
                                                )
                                            }
                                        }

                                        Text(
                                            text = bilingualText(option),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = if (isSelected || isCorrectOpt) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = walkPalette.inkPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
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
                                    text = "Try Again! Correct option check chesi malli select cheyandi.",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = RefOrange,
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .testTag("quiz_try_again_text")
                                )
                            }
                        }

                        // Yellow Reward Banner Card: "Win 50 Coins for correct answer!" with Gift Icon
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(Color(0xFFFFF7D6), Color(0xFFFDE68A))
                                        )
                                    )
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(PureWhite),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_quiz_gift_box_1797357053585),
                                        contentDescription = "Quiz Prize Gift",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(3.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Win $totalQuizCoins Coins",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = Color(0xFF422006)
                                    )
                                    Text(
                                        text = "for correct answer!",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF713F12)
                                    )
                                }
                            }
                        }

                        if (!isQuestionCompleted) {
                            // Bottom Dark Green Pill Button: "Submit Answer"
                            Button(
                                onClick = {
                                    val choice = selectedOption
                                    if (choice == null) {
                                        showWrongFeedback = true
                                    } else if (choice == question.correctIndex) {
                                        val nextCompleted = localCompletedIds + question.id
                                        localCompletedIds = nextCompleted
                                        showWrongFeedback = false
                                        onQuizAnswerLogged(
                                            question.questionEnglish,
                                            question.options[choice],
                                            true
                                        )
                                        onQuestionCompleted(question)
                                        if (effectiveQuestions.all { it.id in nextCompleted }) {
                                            celebrateAllCompleted = true
                                        }
                                    } else {
                                        onQuizAnswerLogged(
                                            question.questionEnglish,
                                            question.options[choice],
                                            false
                                        )
                                        showWrongFeedback = true
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = PureWhite
                                ),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(ForestGreenDeep, ForestGreenPrimary)
                                        )
                                    )
                                    .testTag("quiz_submit_button")
                            ) {
                                Text(
                                    text = "Submit Answer",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        // Congrats / Explanation Card on Correct Answer
                        AnimatedVisibility(
                            visible = isQuestionCompleted,
                            enter = fadeIn() + scaleIn()
                        ) {
                            val nextUnansweredIdx = effectiveQuestions.indexOfFirst {
                                it.id !in localCompletedIds && !quizAlreadyCompleted
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = walkPalette.emeraldSoft,
                                border = BorderStroke(1.5.dp, EmeraldProgress),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_congrats_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = if (allQuestionsCompleted) {
                                            "All ${effectiveQuestions.size} Done! $totalQuizCoins Coins Vachayi 🎉"
                                        } else {
                                            "Congrats! +${question.rewardCoins} Coins Vachayi 🎉"
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = accentForest,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.testTag("quiz_congrats_text")
                                    )
                                    Text(
                                        text = bilingualText(question.explanationBilingual),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = walkPalette.inkPrimary,
                                        textAlign = TextAlign.Center
                                    )

                                    if (nextUnansweredIdx >= 0) {
                                        Button(
                                            onClick = {
                                                currentIndex = nextUnansweredIdx
                                                showWrongFeedback = false
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp)
                                                .testTag("quiz_next_button"),
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ForestGreenPrimary,
                                                contentColor = PureWhite
                                            )
                                        ) {
                                            Text(
                                                text = "Next Question (${nextUnansweredIdx + 1} of ${effectiveQuestions.size})",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }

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
                                                        "Congrats! Nenu Walk & Suraksha Daily Quiz lo $earnedQuizCoins Coins gelichanu ($answeredCount/${effectiveQuestions.size} Questions) 🎉 Meeru kooda join avvandi — Code: WALK123"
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
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = LimeAccent,
                                                contentColor = ForestGreenDeep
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
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = onBack,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.dp, accentForest),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = accentForest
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

                Spacer(modifier = Modifier.height(16.dp))
            }

            if (celebrateAllCompleted || isQuestionCompleted) {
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
