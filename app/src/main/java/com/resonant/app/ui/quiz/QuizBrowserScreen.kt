package com.resonant.app.ui.quiz

import com.resonant.app.ui.components.focusLift
import com.resonant.app.ui.components.enterStagger
import com.resonant.app.ui.components.focusColor
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import com.resonant.app.ui.components.pressScale
import com.resonant.app.ui.theme.MinTouchTarget
import androidx.compose.foundation.layout.heightIn
import com.resonant.app.ui.theme.cardShape
import com.resonant.app.ui.theme.controlShape
import com.resonant.app.ui.theme.ResonantOnButton
import com.resonant.app.ui.theme.ResonantButton
import com.resonant.app.ui.theme.controlBorder
import com.resonant.app.ui.theme.cardBorder
import com.resonant.app.ui.theme.ResonantOnInk
import com.resonant.app.ui.theme.ResonantCard
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.resonant.app.content.GeneratedQuizStore
import com.resonant.app.content.QuizData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.resonant.app.content.QuizProgressStore
import com.resonant.app.content.QuizProgressStore.QuizProgress
import com.resonant.app.content.QuizProgressStore.Status
import com.resonant.app.content.QuizSet
import com.resonant.app.content.SemanticUnit
import com.resonant.app.core.LocalAudioManager
import com.resonant.app.core.LocalDebugState
import com.resonant.app.core.LocalHapticManager
import com.resonant.app.i18n.ActiveLanguage
import com.resonant.app.i18n.Str
import com.resonant.app.i18n.tr
import com.resonant.app.gestures.InteractionZone
import com.resonant.app.gestures.ResonantGesture
import com.resonant.app.gestures.SwipeDirection
import com.resonant.app.haptics.HapticPattern
import com.resonant.app.ui.components.GestureSurface
import com.resonant.app.ui.components.SystemBarsColor
import com.resonant.app.ui.lessons.ArrowIcon
import com.resonant.app.ui.lessons.FittedTitle
import com.resonant.app.ui.lessons.LessonsTopBar
import com.resonant.app.ui.theme.BrandInk
import com.resonant.app.ui.theme.BrandOrange
import com.resonant.app.ui.theme.MetropolisBlack
import kotlinx.coroutines.launch

private val CardBackground = Color(0xFF1A1A1A)
private val TopBarBackground = Color(0xFF0A0A0A)

private val TopBarTitleStyle get() = TextStyle(
    fontFamily = MetropolisBlack,
    fontWeight = FontWeight.Black,
    fontSize = 18.sp
)
private val HeadlineStyle get() = TextStyle(
    fontFamily = MetropolisBlack,
    fontWeight = FontWeight.Black,
    fontSize = 28.sp,
    lineHeight = 34.sp
)
private val SubheadStyle get() = TextStyle(
    fontFamily = MetropolisBlack,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 20.sp
)
private val CardTitleStyle get() = TextStyle(
    fontFamily = MetropolisBlack,
    fontWeight = FontWeight.Black,
    fontSize = 18.sp
)
private val CardMetaStyle get() = TextStyle(
    fontFamily = MetropolisBlack,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp
)
private val CardStatusStyle get() = TextStyle(
    fontFamily = MetropolisBlack,
    fontWeight = FontWeight.Bold,
    fontSize = 13.sp
)
private val CardButtonStyle get() = TextStyle(
    fontFamily = MetropolisBlack,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp
)

@Composable
fun QuizBrowserScreen(
    onOpenQuiz: (quizId: String) -> Unit,
    onBack: () -> Unit,
    onOpenSettings: (() -> Unit)? = null
) {
    val audio = LocalAudioManager.current
    val haptics = LocalHapticManager.current
    val debug = LocalDebugState.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Quizzes made in Chat come first, newest on top, then the built-in ones. Loaded below.
    var quizSets by remember { mutableStateOf(QuizData.forLanguage(ActiveLanguage.current.id)) }

    var index by remember { mutableIntStateOf(0) }
    var progressMap by remember { mutableStateOf<Map<String, QuizProgress>>(emptyMap()) }

    val completedCount = progressMap.values.count { it.status == Status.COMPLETED }

    LaunchedEffect(Unit) {
        debug.setScreen("Quizzes")
        progressMap = QuizProgressStore.loadAll(context)
        val language = ActiveLanguage.current.id
        val builtInIds = QuizData.allQuizSets.map { it.id }.toSet()
        val sets = withContext(Dispatchers.IO) { GeneratedQuizStore.allWithBuiltIn(context) }
            .filter { it.id !in builtInIds || it.language == language }
        quizSets = sets
        audio.setQueue(
            sets.mapIndexed { i, q ->
                val p = progressMap[q.id] ?: QuizProgress()
                SemanticUnit(
                    "quiz_browser_$i",
                    tr(Str.QUIZ_CARD, q.title, q.category, q.questions.size, p.status.label(), p.percentComplete)
                )
            },
            startIndex = 0,
            autoAdvance = false
        )
        audio.index.collect { idx ->
            index = idx.coerceIn(0, (sets.size - 1).coerceAtLeast(0))
        }
    }

    fun open(i: Int) {
        val quiz = quizSets[i]
        haptics.play(HapticPattern.SELECT)
        audio.announce("Opening ${quiz.title}.")
        scope.launch {
            QuizProgressStore.markInProgress(context, quiz.id, quiz.questions.size)
            progressMap = QuizProgressStore.loadAll(context)
        }
        onOpenQuiz(quiz.id)
    }

    SystemBarsColor(BrandOrange)

    Box(
        Modifier
            .fillMaxSize()
            .background(BrandOrange)
    ) {
        GestureSurface(twoFingerSwipe = true, ignoreChildTaps = true, onGesture = { gesture ->
            when (gesture) {
                is ResonantGesture.Swipe -> if (gesture.zone == InteractionZone.CENTER) {
                    when (gesture.direction) {
                        SwipeDirection.UP -> if (audio.next()) haptics.play(HapticPattern.NEXT)
                        SwipeDirection.DOWN -> if (audio.previous()) haptics.play(HapticPattern.PREVIOUS)
                        else -> {}
                    }
                }
                is ResonantGesture.Tap -> when (gesture.zone) {
                    InteractionZone.CENTER -> open(index)
                    InteractionZone.LEFT_EDGE -> { audio.togglePause(); haptics.play(HapticPattern.CONFIRM) }
                    InteractionZone.RIGHT_EDGE -> {}
                }
                is ResonantGesture.DoubleTap -> if (gesture.zone == InteractionZone.LEFT_EDGE) audio.repeatCurrent()
                is ResonantGesture.LongPress -> if (gesture.zone == InteractionZone.RIGHT_EDGE) {
                    haptics.play(HapticPattern.BACK)
                    audio.announce("Back to Home.")
                    onBack()
                }
                ResonantGesture.ThreeFingerTap -> audio.repeatCurrent()
                ResonantGesture.ThreeFingerHold -> {
                    val q = quizSets[index]
                    val p = progressMap[q.id] ?: QuizProgress()
                    audio.announce(
                        "Quizzes. $completedCount of ${quizSets.size} completed. " +
                        "Currently focused: ${q.title}. ${p.statusLabel}."
                    )
                }
                ResonantGesture.HoldSpeedUp -> { if (audio.increaseSpeed()) haptics.play(HapticPattern.SPEED_UP) else haptics.play(HapticPattern.ERROR) }
                ResonantGesture.HoldSpeedDown -> { if (audio.decreaseSpeed()) haptics.play(HapticPattern.SPEED_DOWN) else haptics.play(HapticPattern.ERROR) }
                else -> {}
            }
        }) {
            Column(Modifier.fillMaxSize()) {
                LessonsTopBar(onBack = onBack, title = "Quizzes", onSettings = onOpenSettings)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Figma: just the headline, then the cards (no subtitle).
                    Text(
                        "Test what you know.",
                        style = TextStyle(
                            fontFamily = MetropolisBlack,
                            fontWeight = FontWeight.Black,
                            fontSize = 44.sp,
                            lineHeight = 52.sp
                        ),
                        color = BrandInk,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    quizSets.forEachIndexed { i, quiz ->
                        val progress = progressMap[quiz.id] ?: QuizProgress()
                        QuizCard(
                            quiz = quiz,
                            progress = progress,
                            focused = i == index,
                            index = i,
                            onClick = { open(i) }
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun QuizCard(
    quiz: QuizSet,
    progress: QuizProgress,
    focused: Boolean,
    index: Int,
    onClick: () -> Unit
) {
    val pressSource = remember { MutableInteractionSource() }
    // The focused card is the inverted one, as on Settings, and the list scrolls to keep it in view.
    val inView = remember { BringIntoViewRequester() }
    LaunchedEffect(focused) { if (focused) inView.bringIntoView() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(inView)
            .enterStagger(index)
            .focusLift(focused)
            .pressScale(pressSource)
            .clip(cardShape())
            .background(focusColor(if (focused) BrandInk else ResonantCard))
            .cardBorder(cardShape())
            .clickable(interactionSource = pressSource, indication = LocalIndication.current, onClick = onClick)
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 32.dp)
            // Progress/status/category aren't drawn (Figma), but stay in the spoken description.
            .semantics {
                contentDescription = "${quiz.title}. ${quiz.category}. " +
                    "${quiz.questions.size} questions. ${progress.statusLabel}. " +
                    "${progress.percentComplete} percent complete." +
                    if (focused) " Focused." else ""
            }
    ) {
        FittedTitle(quiz.title, maxSp = 42f, lineRatio = 55f / 42f, color = focusColor(if (focused) ResonantOnInk else BrandInk))

        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTarget)
                .clip(controlShape())
                .background(focusColor(if (focused) ResonantOnInk else ResonantButton))
                .controlBorder(controlShape())
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val onButton = focusColor(if (focused) BrandInk else ResonantOnButton)
            Text(
                text = progress.buttonLabel.split(" ")
                    .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } },
                style = TextStyle(fontFamily = MetropolisBlack, fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
                color = onButton
            )
            ArrowIcon(pointRight = true, tint = onButton, modifier = Modifier.size(22.dp))
        }
    }
}
