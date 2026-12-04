package com.resonant.app.gestures

/**
 * The pure, Android-free half of the gesture presets: which meaning a finger movement has.
 * Kept apart from the pointer-input loop so it can be unit tested on the JVM, like
 * [GestureClassifier].
 *
 * TALKBACK preset, one finger, in the middle of the screen:
 *   swipe right  = next        (TalkBack: next item)
 *   swipe left   = previous    (TalkBack: previous item)
 *   swipe down   = continue    (a bigger step forward: next section, submit)
 *   swipe up     = back        (a bigger step back: previous section)
 *   tap          = hear the current item again (TalkBack: tap speaks what is focused)
 *   double tap   = select      (TalkBack: double tap activates)
 *   two-finger tap = pause / resume (TalkBack: two-finger tap pauses and resumes media)
 * Up and down are free in TalkBack to change how much you move by, so here they move by a
 * section. The edge zones, the right-edge speed hold, three-finger hold, pinch and
 * four-finger rewind are Resonant's own and stay the same in both presets.
 */
object GestureMapper {

    /** The meaning of a swipe, from the finger's own movement. [dx] and [dy] are in screen pixels. */
    fun swipe(
        preset: GesturePreset,
        dx: Float,
        dy: Float,
        invertVertical: Boolean,
        invertHorizontal: Boolean
    ): SwipeDirection = when (preset) {
        GesturePreset.RESONANT ->
            GestureClassifier.swipeDirection(dx, dy, invertVertical, invertHorizontal)
        GesturePreset.TALKBACK ->
            talkBackMeaning(GestureClassifier.swipeDirection(dx, dy, false, false))
    }

    /** Where the finger went, as the meaning it has in the TALKBACK preset. */
    fun talkBackMeaning(finger: SwipeDirection): SwipeDirection = when (finger) {
        SwipeDirection.RIGHT -> SwipeDirection.UP      // next
        SwipeDirection.LEFT -> SwipeDirection.DOWN     // previous
        SwipeDirection.DOWN -> SwipeDirection.RIGHT    // continue
        SwipeDirection.UP -> SwipeDirection.LEFT       // back
    }

    /** Where the finger goes for a meaning, in the TALKBACK preset. The opposite of [talkBackMeaning]. */
    fun talkBackFinger(meaning: SwipeDirection): SwipeDirection = when (meaning) {
        SwipeDirection.UP -> SwipeDirection.RIGHT
        SwipeDirection.DOWN -> SwipeDirection.LEFT
        SwipeDirection.RIGHT -> SwipeDirection.DOWN
        SwipeDirection.LEFT -> SwipeDirection.UP
    }

    /** The finger movement that gives [meaning] in [preset], for explanations and hints. */
    fun fingerFor(preset: GesturePreset, meaning: SwipeDirection, invertVertical: Boolean = true): SwipeDirection =
        when (preset) {
            GesturePreset.TALKBACK -> talkBackFinger(meaning)
            GesturePreset.RESONANT -> when (meaning) {
                // Classic inverts the vertical axis: a finger moving down means UP (next).
                SwipeDirection.UP -> if (invertVertical) SwipeDirection.DOWN else SwipeDirection.UP
                SwipeDirection.DOWN -> if (invertVertical) SwipeDirection.UP else SwipeDirection.DOWN
                else -> meaning
            }
        }

    /** True when a middle tap has to wait for a possible second tap before it is acted on. */
    fun centerTapNeedsDoubleTap(preset: GesturePreset): Boolean = preset == GesturePreset.TALKBACK

    /** A second tap close enough to the first, in the same zone, makes a double tap. */
    fun isDoubleTap(
        previousUpMs: Long,
        previousZone: InteractionZone?,
        nowMs: Long,
        zone: InteractionZone,
        maxIntervalMs: Long
    ): Boolean = previousZone == zone && previousUpMs > 0L && nowMs - previousUpMs <= maxIntervalMs

    /**
     * A two-finger tap: two fingers at most, down briefly, hardly moved. In the TALKBACK preset
     * it pauses or resumes; the classic preset never listened for it.
     */
    fun isTwoFingerTap(
        preset: GesturePreset,
        maxPointerCount: Int,
        durationMs: Long,
        moved: Boolean,
        maxDurationMs: Long
    ): Boolean = preset == GesturePreset.TALKBACK && maxPointerCount == 2 && !moved && durationMs <= maxDurationMs
}
