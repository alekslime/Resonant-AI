package com.resonant.app.ui.lessons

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
import androidx.compose.runtime.saveable.rememberSaveable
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

private val GroupsMargin = 20.dp

@Composable
fun LessonGroupsScreen(onOpenGroup: (String) -> Unit, onBack: () -> Unit, onOpenSettings: (() -> Unit)? = null) {
    val audio = LocalAudioManager.current
    val haptics = LocalHapticManager.current
    val debug = LocalDebugState.current
    val context = LocalContext.current
    val store = remember { MaterialStore.forContext(context) }
    val groups = remember {
        LessonBrowse.groups(LessonData.allLessons, store.list().map { LessonBrowse.Own(it.id, it.title, it.teacher) }, ActiveLanguage.current.id)
    }
    var index by rememberSaveable { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        debug.setScreen("Lessons")
        audio.setQueue(
            groups.mapIndexed { i, g -> SemanticUnit("lesson_group_$i", UiNames.groupSpoken(ActiveLanguage.current, g)) },
            startIndex = index,
            autoAdvance = false
        )
        audio.index.collect { idx ->
            index = idx.coerceIn(0, (groups.size - 1).coerceAtLeast(0))
        }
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
                    InteractionZone.CENTER -> groups.getOrNull(index)?.let { group ->
                        haptics.play(HapticPattern.SELECT)
                        audio.announce(tr(Str.OPENING, UiNames.groupLabel(ActiveLanguage.current, group.key)))
                        onOpenGroup(group.key)
                    }
                    InteractionZone.LEFT_EDGE -> { audio.togglePause(); haptics.play(HapticPattern.CONFIRM) }
                    InteractionZone.RIGHT_EDGE -> {}
                }
                is ResonantGesture.DoubleTap -> if (gesture.zone == InteractionZone.LEFT_EDGE) audio.repeatCurrent()
                is ResonantGesture.LongPress -> if (gesture.zone == InteractionZone.RIGHT_EDGE) {
                    haptics.play(HapticPattern.BACK)
                    audio.announce(tr(Str.BACK_HOME))
                    onBack()
                }
                ResonantGesture.ThreeFingerTap -> audio.repeatCurrent()
                ResonantGesture.ThreeFingerHold -> audio.announce(
                    tr(
                        Str.PICKER_WHERE,
                        groups.getOrNull(index)?.let { UiNames.groupSpoken(ActiveLanguage.current, it) } ?: tr(Str.NOTHING)
                    )
                )
                ResonantGesture.HoldSpeedUp -> { if (audio.increaseSpeed()) haptics.play(HapticPattern.SPEED_UP) else haptics.play(HapticPattern.ERROR) }
                ResonantGesture.HoldSpeedDown -> { if (audio.decreaseSpeed()) haptics.play(HapticPattern.SPEED_DOWN) else haptics.play(HapticPattern.ERROR) }
                else -> {}
            }
        }) {
            Column(Modifier.fillMaxSize()) {

                LessonsTopBar(onBack = onBack, onSettings = onOpenSettings)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = GroupsMargin),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    groups.forEachIndexed { i, group ->
                        LessonCard(
                            title = UiNames.groupLabel(ActiveLanguage.current, group.key),
                            focused = i == index,
                            index = i,
                            subtitle = UiNames.groupSummary(ActiveLanguage.current, group),
                            buttonText = tr(if (group.key == LessonBrowse.OWN) Str.SHOW_MATERIAL else Str.SHOW_LESSONS),
                            onClick = {
                                audio.jumpTo(i)
                                haptics.play(HapticPattern.SELECT)
                                audio.announce(tr(Str.OPENING, UiNames.groupLabel(ActiveLanguage.current, group.key)))
                                onOpenGroup(group.key)
                            }
                        )
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}
