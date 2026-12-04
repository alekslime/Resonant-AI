package com.resonant.app.gestures

import com.resonant.app.haptics.HapticPattern

/**
 * What the practice area says back for a gesture. [spoken] is the whole sentence,
 * [title] and [meaning] are the same thing as short text for the card.
 */
data class GestureExplanation(
    val title: String,
    val meaning: String,
    val spoken: String,
    val haptic: HapticPattern?
)

private fun said(title: String, did: String, meaning: String, haptic: HapticPattern?) =
    GestureExplanation(title, meaning, "You just $did, which means $meaning.", haptic)

/**
 * Plain-English answer for a gesture, or null for the mechanical ones (hold start and
 * end, release after a centre hold) that are never something the user did on purpose.
 *
 * Vertical swipes are described by where the finger went. ResonantGesture reports the
 * meaning (UP = next), so the words here are the opposite of the enum names.
 */
fun explain(
    gesture: ResonantGesture,
    preset: GesturePreset = ActiveGesturePreset.current
): GestureExplanation? = if (preset == GesturePreset.TALKBACK) explainTalkBack(gesture) ?: explainClassic(gesture) else explainClassic(gesture)

/**
 * What the practice area says in the TALKBACK preset, or null for a gesture that means the same
 * in both presets (those fall through to [explainClassic]). A single tap in the middle reaches
 * screens as the same meaning as a three-finger tap (say it again), so one sentence covers both.
 */
private fun explainTalkBack(gesture: ResonantGesture): GestureExplanation? = when (gesture) {
    is ResonantGesture.Swipe -> if (gesture.zone != InteractionZone.CENTER) null else when (gesture.direction) {
        SwipeDirection.UP -> said("Swipe right", "swiped right", "next", HapticPattern.NEXT)
        SwipeDirection.DOWN -> said("Swipe left", "swiped left", "previous", HapticPattern.PREVIOUS)
        SwipeDirection.RIGHT ->
            said("Swipe down", "swiped down", "continue. It moves to the next section, or sends in your answer", HapticPattern.SECTION_CHANGE)
        SwipeDirection.LEFT ->
            said("Swipe up", "swiped up", "back. It moves to the previous section", HapticPattern.BACK)
    }
    is ResonantGesture.Tap -> when (gesture.zone) {
        InteractionZone.CENTER ->
            said("Double-tap the middle", "double-tapped the middle", "select. It opens or confirms whatever you are on", HapticPattern.SELECT)
        InteractionZone.LEFT_EDGE ->
            said("Tap the left edge, or tap with two fingers", "tapped the left edge or tapped with two fingers", "pause or resume the speech", HapticPattern.CONFIRM)
        InteractionZone.RIGHT_EDGE -> null
    }
    ResonantGesture.ThreeFingerTap ->
        said("Tap", "tapped", "hear the current item again. Tap twice to select it", HapticPattern.CONFIRM)
    else -> null
}

private fun explainClassic(gesture: ResonantGesture): GestureExplanation? = when (gesture) {
    is ResonantGesture.Swipe -> when {
        gesture.zone != InteractionZone.CENTER -> GestureExplanation(
            title = "Swipe on an edge",
            meaning = "nothing",
            spoken = "That swipe started on the edge of the screen, so it does nothing. Swipes work in the middle.",
            haptic = HapticPattern.ERROR
        )
        gesture.direction == SwipeDirection.UP ->
            said("Swipe down", "swiped down with two fingers", "next", HapticPattern.NEXT)
        gesture.direction == SwipeDirection.DOWN ->
            said("Swipe up", "swiped up with two fingers", "previous", HapticPattern.PREVIOUS)
        gesture.direction == SwipeDirection.RIGHT ->
            said("Swipe right", "swiped right", "continue", HapticPattern.SECTION_CHANGE)
        else ->
            said("Swipe left", "swiped left", "back", HapticPattern.BACK)
    }
    is ResonantGesture.Tap -> when (gesture.zone) {
        InteractionZone.CENTER ->
            said("Tap the middle", "tapped the middle", "select. It opens or confirms whatever you are on", HapticPattern.SELECT)
        InteractionZone.LEFT_EDGE ->
            said("Tap the left edge", "tapped the left edge", "pause or resume the speech", HapticPattern.CONFIRM)
        InteractionZone.RIGHT_EDGE -> GestureExplanation(
            title = "Tap the right edge",
            meaning = "nothing",
            spoken = "That was a tap on the right edge. It does nothing, on purpose, so you can't set something off by accident.",
            haptic = null
        )
    }
    is ResonantGesture.DoubleTap ->
        said("Double-tap the left edge", "double-tapped the left edge", "repeat what was just said", HapticPattern.CONFIRM)
    is ResonantGesture.LongPress -> when (gesture.zone) {
        InteractionZone.RIGHT_EDGE ->
            said("Hold the right edge", "held the right edge", "back. On other screens it takes you out of the screen", HapticPattern.BACK)
        InteractionZone.CENTER ->
            said("Hold the middle", "held the middle", "hold to talk in Chat, if you turned that on in Settings. On the theme, font and spacing rows in Settings it opens a preview", null)
        InteractionZone.LEFT_EDGE -> null
    }
    ResonantGesture.HoldSpeedUp ->
        said("Drag up on the right edge", "dragged up on the right edge", "faster speech", HapticPattern.SPEED_UP)
    ResonantGesture.HoldSpeedDown ->
        said("Drag down on the right edge", "dragged down on the right edge", "slower speech", HapticPattern.SPEED_DOWN)
    ResonantGesture.ThreeFingerTap ->
        said("Three-finger tap", "tapped with three fingers", "repeat what was just said", HapticPattern.CONFIRM)
    ResonantGesture.ThreeFingerHold ->
        said("Three-finger hold", "held three fingers", "where am I. On other screens I tell you the screen and your place in it", null)
    is ResonantGesture.LongPressEnd, ResonantGesture.HoldStart, ResonantGesture.HoldEnd -> null
}

/**
 * The practice area's answer for a pinch. [factor] is the total change over the whole pinch:
 * more than 1 = fingers moved apart.
 */
fun explainPinch(factor: Float): GestureExplanation =
    if (factor >= 1f) {
        said("Pinch apart", "spread two fingers apart", "larger text. It works on any screen", HapticPattern.SPEED_UP)
    } else {
        said("Pinch together", "pinched two fingers together", "smaller text. It works on any screen", HapticPattern.SPEED_DOWN)
    }

/** The practice area's answer for a four-finger drag left that went back [seconds] seconds' worth. */
fun explainRewind(seconds: Int): GestureExplanation =
    said("Four fingers left", "dragged four fingers left", "rewind. In a lesson it would go back $seconds seconds", null)
