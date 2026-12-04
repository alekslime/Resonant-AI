package com.resonant.app.ui.home

import com.resonant.app.ui.components.resonantClickable
import com.resonant.app.ui.theme.CappedTextScale
import com.resonant.app.ui.components.focusColor
import com.resonant.app.ui.components.focusLift
import com.resonant.app.ui.components.enterStagger
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.ExperimentalFoundationApi
import com.resonant.app.ui.theme.BrandFamily
import com.resonant.app.ui.theme.ResonantDim
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.*
import com.resonant.app.content.SemanticUnit
import com.resonant.app.content.TeacherLessons
import com.resonant.app.content.TeacherSync
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import com.resonant.app.core.LocalAudioManager
import com.resonant.app.core.LocalDebugState
import com.resonant.app.core.LocalHapticManager
import com.resonant.app.i18n.Str
import com.resonant.app.i18n.tr
import com.resonant.app.gestures.InteractionZone
import com.resonant.app.gestures.ResonantGesture
import com.resonant.app.gestures.SwipeDirection
import com.resonant.app.haptics.HapticPattern
import com.resonant.app.ui.components.GestureSurface
import com.resonant.app.ui.components.SystemBarsColor
import com.resonant.app.ui.theme.BrandInk
import com.resonant.app.ui.theme.BrandOrange
import com.resonant.app.ui.theme.MetropolisBlack

private data class HomeItem(val label: Str, val route: String)

/** Route sentinel — handled by the nav host, not an actual destination. */
const val ROUTE_EXIT = "exit"

private val homeItems = listOf(
    HomeItem(Str.HOME_CHAT, "chat"),
    HomeItem(Str.HOME_LESSONS, "lessons"),
    HomeItem(Str.HOME_QUIZ, "quiz"),
    HomeItem(Str.HOME_PROFILE, "profile"),
    HomeItem(Str.HOME_SETTINGS, "settings"),
    HomeItem(Str.HOME_QUIT, ROUTE_EXIT)
)

/**
 * Figma redesign (file 7WUwiMrri25Z9motdBHDc7, node 2001:33). This screen is
 * now a fixed brand surface — flat [BrandOrange], not the adaptive
 * light/dark gradient every other screen sits on (see ResonantSurface) —
 * matching the Splash screen it now visually continues from.
 *
 * Decisions made turning this into code:
 *  - The two brand fonts (Agharti / GC Sublime) aren't in the project yet;
 *    see ui/theme/Fonts.kt for exactly where the files need to go.
 *  - Focus is shown by color alone (black on the focused item, white on the
 *    rest, on the [BrandOrange] background), per the reference design —
 *    matched here exactly as an explicit call after flagging that the
 *    white/orange pairing measures ~1.9:1 contrast, under WCAG AA and short
 *    of the deliberate contrast work described in Color.kt. If that ever
 *    needs revisiting, pairing the color with weight and/or an underline on
 *    the focused item (as this screen briefly did) restores a second,
 *    color-independent signal without changing the color scheme itself.
 *  - The mic/settings icons are the Figma SVGs, exported as vector drawables
 *    (res/drawable/ic_mic.xml, ic_settings.xml) and wrapped in Icons.kt.
 */
private val WordmarkStyle = TextStyle(
    fontFamily = BrandFamily,
    fontWeight = FontWeight.Black,
    fontSize = 130.sp
)

// Figma: ~60 size, ~83 line pitch (1.38x), block vertically centered.
private val MenuTextStyle get() = TextStyle(
    fontFamily = MetropolisBlack,
    fontWeight = FontWeight.Black,
    fontSize = 60.sp,
    lineHeight = 83.sp,
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None
    )
)


@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    CappedTextScale(1.2f) { HomeContent(onNavigate) }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeContent(onNavigate: (String) -> Unit) {
    val audio = LocalAudioManager.current
    val haptics = LocalHapticManager.current
    val debug = LocalDebugState.current
    var index by remember { mutableIntStateOf(0) }
    val context = LocalContext.current

    // Lessons a teacher approves arrive while Home is open: felt and spoken, never only shown.
    LaunchedEffect(Unit) {
        while (true) {
            val fresh = TeacherSync.sync(context)
            if (fresh.isNotEmpty()) {
                haptics.play(HapticPattern.CONFIRM)
                audio.announce(TeacherLessons.announcement(fresh))
            }
            delay(30_000)
        }
    }

    // Single effect: setQueue must land before collection starts, or the first
    // collected value could be the pre-queue default instead of the real start.
    LaunchedEffect(Unit) {
        debug.setScreen("Home")
        audio.setQueue(
            homeItems.mapIndexed { i, item -> SemanticUnit("home_$i", tr(item.label)) },
            startIndex = 0,
            autoAdvance = false
        )
        audio.index.collect { idx ->
            index = idx.coerceIn(0, (homeItems.size - 1).coerceAtLeast(0))
        }
    }

    fun open(i: Int) {
        val item = homeItems[i]
        haptics.play(HapticPattern.SELECT)
        if (item.route == ROUTE_EXIT) {
            audio.announce(tr(Str.HOME_EXITING))
        } else {
            audio.announce(tr(Str.OPENING, tr(item.label)))
        }
        onNavigate(item.route)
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
                    InteractionZone.LEFT_EDGE -> {
                        audio.togglePause()
                        haptics.play(HapticPattern.CONFIRM)
                    }
                    InteractionZone.RIGHT_EDGE -> {}
                }
                is ResonantGesture.DoubleTap -> if (gesture.zone == InteractionZone.LEFT_EDGE) {
                    audio.repeatCurrent()
                }
                is ResonantGesture.LongPress -> if (gesture.zone == InteractionZone.RIGHT_EDGE) {
                    haptics.play(HapticPattern.BACK)
                    audio.announce(tr(Str.HOME_ALREADY))
                }
                ResonantGesture.ThreeFingerTap -> audio.repeatCurrent()
                ResonantGesture.ThreeFingerHold -> audio.announce(
                    tr(Str.HOME_WHERE, tr(homeItems[index].label))
                )
                ResonantGesture.HoldSpeedUp -> {
                    if (audio.increaseSpeed()) haptics.play(HapticPattern.SPEED_UP)
                    else haptics.play(HapticPattern.ERROR)
                }
                ResonantGesture.HoldSpeedDown -> {
                    if (audio.decreaseSpeed()) haptics.play(HapticPattern.SPEED_DOWN)
                    else haptics.play(HapticPattern.ERROR)
                }
                else -> {}
            }
        }) {
            // Figma frame: menu only, centered on screen. Wordmark and Ask bar
            // are not in the frame, so they're not shown.
            // One finger scrolls (six lines at this size do not fit every phone); two fingers move focus.
            // fillMaxSize comes before verticalScroll so a short menu is still centered.
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                homeItems.forEachIndexed { i, item ->
                    val focused = i == index
                    val inView = remember { BringIntoViewRequester() }
                    LaunchedEffect(focused) { if (focused) inView.bringIntoView() }
                    Text(
                        text = tr(item.label),
                        style = MenuTextStyle,
                        color = focusColor(if (focused) BrandInk else ResonantDim),
                        modifier = Modifier
                            .bringIntoViewRequester(inView)
                            .enterStagger(i)
                            .focusLift(focused, amount = 1.06f)
                            .resonantClickable {
                                audio.jumpTo(i)
                                open(i)
                            }
                            .semantics {
                                contentDescription =
                                    tr(item.label) + if (focused) tr(Str.FOCUSED_SUFFIX) else ""
                            }
                    )
                }
            }
        }
    }
}
