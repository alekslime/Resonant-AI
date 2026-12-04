package com.resonant.app.ui.lessons

import com.resonant.app.ui.components.resonantClickable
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
import com.resonant.app.ui.theme.ResonantBar
import com.resonant.app.ui.theme.ResonantButton
import com.resonant.app.ui.theme.cardBorder
import com.resonant.app.ui.theme.controlBorder
import com.resonant.app.ui.theme.ResonantOnInk
import com.resonant.app.ui.theme.ResonantCard
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import com.resonant.app.content.LessonBrowse
import com.resonant.app.content.LessonData
import com.resonant.app.i18n.ActiveLanguage
import com.resonant.app.i18n.Str
import com.resonant.app.i18n.UiNames
import com.resonant.app.i18n.tr
import com.resonant.app.content.MaterialStore
import com.resonant.app.content.SemanticUnit
import com.resonant.app.core.LocalAudioManager
import com.resonant.app.core.LocalDebugState
import com.resonant.app.core.LocalHapticManager
import com.resonant.app.gestures.InteractionZone
import com.resonant.app.gestures.ResonantGesture
import com.resonant.app.gestures.SwipeDirection
import com.resonant.app.haptics.HapticPattern
import com.resonant.app.ui.components.GestureSurface
import com.resonant.app.ui.components.SystemBarsColor
import com.resonant.app.ui.theme.BrandInk
import com.resonant.app.ui.theme.BrandOrange
import com.resonant.app.ui.theme.MetropolisBlack

private val CardBackground get() = ResonantCard
private val CardButtonBackground get() = ResonantButton
private val TopBarBackground get() = ResonantBar

// Figma "Lessons" frame: 20dp margins, 20dp gaps, 28dp card radius.
private val ScreenMargin = 20.dp
private const val CardTitleMaxSp = 56f
private const val CardTitleMinSp = 26f

private val TopBarTitleStyle get() = TextStyle(
    fontFamily = MetropolisBlack,
    fontWeight = FontWeight.SemiBold,
    fontSize = 22.sp
)
private val CardTitleStyle get() = TextStyle(
    fontFamily = MetropolisBlack,
    fontWeight = FontWeight.SemiBold,
    fontSize = CardTitleMaxSp.sp,
    lineHeight = 72.sp
)
private val CardSubtitleStyle get() = TextStyle(
    fontFamily = MetropolisBlack,
    fontWeight = FontWeight.SemiBold,
    fontSize = 20.sp
)
private val HeadingStyle get() = TextStyle(
    fontFamily = MetropolisBlack,
    fontWeight = FontWeight.SemiBold,
    fontSize = 28.sp
)
private val CardButtonStyle get() = TextStyle(
    fontFamily = MetropolisBlack,
    fontWeight = FontWeight.SemiBold,
    fontSize = 22.sp
)

@Composable
fun LessonsScreen(group: String, onOpenLesson: (String) -> Unit, onBack: () -> Unit, onOpenSettings: (() -> Unit)? = null) {
    val audio = LocalAudioManager.current
    val haptics = LocalHapticManager.current
    val debug = LocalDebugState.current
    val context = LocalContext.current
    val store = remember { MaterialStore.forContext(context) }
    val builtIn = LessonData.allLessons
    var lessons by remember { mutableStateOf(LessonBrowse.entries(group, builtIn, ownMaterial(store), ActiveLanguage.current.id)) }
    var index by remember { mutableIntStateOf(0) }
    // Id of the material the person has been asked to confirm deleting, if any.
    var confirmDelete by remember { mutableStateOf<String?>(null) }

    // Hold the middle on your own material: the first hold asks, the second deletes.
    fun holdToDelete() {
        val item = lessons.getOrNull(index) ?: return
        if (!item.own) {
            haptics.play(HapticPattern.ERROR)
            audio.announce(tr(Str.DELETE_BUILT_IN, item.title))
        } else if (confirmDelete != item.id) {
            confirmDelete = item.id
            haptics.play(HapticPattern.HOLD_ENGAGED)
            audio.announce(tr(Str.DELETE_ASK, item.title))
        } else {
            confirmDelete = null
            if (store.delete(item.id)) {
                val remaining = LessonBrowse.entries(group, builtIn, ownMaterial(store), ActiveLanguage.current.id)
                lessons = remaining
                haptics.play(HapticPattern.CONFIRM)
                if (remaining.isEmpty()) {
                    audio.announce(tr(Str.DELETED_LAST, item.title))
                    onBack()
                } else {
                    audio.setQueue(
                        remaining.mapIndexed { i, l -> SemanticUnit("lesson_list_$i", UiNames.entrySpoken(ActiveLanguage.current, l)) },
                        startIndex = index.coerceAtMost(remaining.size - 1),
                        autoAdvance = false
                    )
                    audio.announce(tr(Str.DELETED, item.title))
                }
            } else {
                haptics.play(HapticPattern.ERROR)
                audio.announce(tr(Str.DELETE_FAILED, item.title))
            }
        }
    }

    LaunchedEffect(Unit) {
        debug.setScreen("Lessons")
        if (lessons.isEmpty()) {
            onBack()
            return@LaunchedEffect
        }
        audio.setQueue(
            lessons.mapIndexed { i, l -> SemanticUnit("lesson_list_$i", UiNames.entrySpoken(ActiveLanguage.current, l)) },
            startIndex = 0,
            autoAdvance = false
        )
        audio.index.collect { idx ->
            index = idx.coerceIn(0, (lessons.size - 1).coerceAtLeast(0))
        }
    }

    SystemBarsColor(BrandOrange)

    Box(
        Modifier
            .fillMaxSize()
            .background(BrandOrange)
    ) {
        GestureSurface(twoFingerSwipe = true, ignoreChildTaps = true, onGesture = { gesture ->
            val isHold = gesture is ResonantGesture.LongPress || gesture is ResonantGesture.LongPressEnd ||
                gesture is ResonantGesture.HoldStart || gesture is ResonantGesture.HoldEnd
            if (!isHold) confirmDelete = null
            when (gesture) {
                is ResonantGesture.Swipe -> if (gesture.zone == InteractionZone.CENTER) {
                    when (gesture.direction) {
                        SwipeDirection.UP -> if (audio.next()) haptics.play(HapticPattern.NEXT)
                        SwipeDirection.DOWN -> if (audio.previous()) haptics.play(HapticPattern.PREVIOUS)
                        else -> {}
                    }
                }
                is ResonantGesture.Tap -> when (gesture.zone) {
                    InteractionZone.CENTER -> lessons.getOrNull(index)?.let { entry ->
                        haptics.play(HapticPattern.SELECT)
                        audio.announce(tr(Str.OPENING, entry.title))
                        onOpenLesson(entry.id)
                    }
                    InteractionZone.LEFT_EDGE -> { audio.togglePause(); haptics.play(HapticPattern.CONFIRM) }
                    InteractionZone.RIGHT_EDGE -> {}
                }
                is ResonantGesture.DoubleTap -> if (gesture.zone == InteractionZone.LEFT_EDGE) audio.repeatCurrent()
                is ResonantGesture.LongPress -> when (gesture.zone) {
                    InteractionZone.RIGHT_EDGE -> {
                        haptics.play(HapticPattern.BACK)
                        audio.announce(tr(Str.BACK_LESSONS))
                        onBack()
                    }
                    InteractionZone.CENTER -> holdToDelete()
                    InteractionZone.LEFT_EDGE -> {}
                }
                ResonantGesture.ThreeFingerTap -> audio.repeatCurrent()
                ResonantGesture.ThreeFingerHold -> audio.announce(
                    tr(
                        Str.GROUP_WHERE,
                        UiNames.groupLabel(ActiveLanguage.current, group),
                        lessons.getOrNull(index)?.let { UiNames.entrySpoken(ActiveLanguage.current, it) } ?: tr(Str.NOTHING)
                    )
                )
                ResonantGesture.HoldSpeedUp -> { if (audio.increaseSpeed()) haptics.play(HapticPattern.SPEED_UP) else haptics.play(HapticPattern.ERROR) }
                ResonantGesture.HoldSpeedDown -> { if (audio.decreaseSpeed()) haptics.play(HapticPattern.SPEED_DOWN) else haptics.play(HapticPattern.ERROR) }
                else -> {}
            }
        }) {
            Column(Modifier.fillMaxSize()) {

                LessonsTopBar(
                    onBack = onBack,
                    title = UiNames.groupLabel(ActiveLanguage.current, group),
                    backAnnouncement = tr(Str.BACK_LESSONS),
                    onSettings = onOpenSettings
                )

                // Lesson cards
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = ScreenMargin),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    lessons.forEachIndexed { i, lesson ->
                        if (lesson.subject.isNotBlank() && (i == 0 || lessons[i - 1].subject != lesson.subject)) {
                            SubjectHeading(UiNames.subject(ActiveLanguage.current, lesson.subject))
                        }
                        LessonCard(
                            title = lesson.title,
                            focused = i == index,
                            index = i,
                            onClick = {
                                audio.jumpTo(i)
                                haptics.play(HapticPattern.SELECT)
                                audio.announce(tr(Str.OPENING, lesson.title))
                                onOpenLesson(lesson.id)
                            }
                        )
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

private fun ownMaterial(store: MaterialStore) = store.list().map { LessonBrowse.Own(it.id, it.title, it.teacher) }

@Composable
private fun SubjectHeading(text: String) {
    Text(
        text = text,
        style = HeadingStyle,
        color = BrandInk,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .semantics { heading() }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LessonCard(
    title: String,
    focused: Boolean,
    index: Int,
    onClick: () -> Unit,
    subtitle: String? = null,
    buttonText: String = tr(Str.CONTINUE_LESSON)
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
            .background(focusColor(if (focused) BrandInk else CardBackground))
            .cardBorder(cardShape())
            .resonantClickable(interactionSource = pressSource, indication = LocalIndication.current, onClick = onClick)
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp)
            .semantics {
                contentDescription = (if (subtitle != null) "$title, $subtitle" else title) + if (focused) tr(Str.FOCUSED_SUFFIX) else ""
            }
    ) {
        FittedTitle(title, color = focusColor(if (focused) ResonantOnInk else BrandInk))

        if (subtitle != null) {
            Spacer(Modifier.height(8.dp))
            Text(text = subtitle, style = CardSubtitleStyle, color = focusColor(if (focused) ResonantOnInk else BrandInk))
        }

        Spacer(Modifier.height(24.dp))

        // "Continue lesson  →" — full width, text left, arrow right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTarget)
                .clip(controlShape())
                .background(focusColor(if (focused) ResonantOnInk else CardButtonBackground))
                .controlBorder(controlShape())
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val onButton = focusColor(if (focused) BrandInk else ResonantOnButton)
            Text(text = buttonText, style = CardButtonStyle, color = onButton)
            ArrowIcon(pointRight = true, tint = onButton, modifier = Modifier.size(22.dp))
        }
    }
}
