package com.resonant.app.braille

import kotlin.math.abs
import kotlin.math.hypot

/**
 * Reads braille chords from raw touches, anywhere on the screen. Nothing here knows about Compose:
 * the screen feeds [down], [move] and [up] and gets back an [Event] when the last finger lifts.
 *
 * Two ways to decide which dot a finger is:
 *  - Set up to the hands: hold three fingers of each hand on the screen at once. The six positions
 *    are remembered, left hand's top to bottom are dots 1 to 3, right hand's are dots 4 to 6, and a
 *    later touch counts as the nearest of the six. This is how a person who cannot see the screen
 *    types, because the keys are wherever their fingers are.
 *  - Before that, the screen is a plain grid: the left half is dots 1 to 3 from top to bottom, the
 *    right half is dots 4 to 6.
 *
 * The phone does not have to lie flat. Held sideways in both hands it works the same, because only
 * the left-to-right order of the fingers matters. With [mirrored] set, for a phone held with the
 * screen facing away from the typist, the typist's left hand is on the right of the screen, so the
 * two halves swap: the right side is dots 1 to 3 and the left side is dots 4 to 6.
 *
 * Holding all six fingers after the keys are set, for [HOLD_TO_SWAP_MS] or longer, swaps the two halves
 * ([mirrored]) and reports [Event.HoldSwapped]. Typing never holds six fingers, so a person who cannot
 * see the screen can change how they hold the phone without a button. The caller owns the clock: it
 * waits after [Event.Calibrated] and then calls [holdLong].
 *
 * Fingers do not land at the same instant, so everything touched between the first finger down and
 * the last finger up is one chord. A single finger that travels at least [swipePx] before lifting is
 * a swipe instead of a dot.
 */
class ChordTracker(
    private val width: Float,
    private val height: Float,
    private val swipePx: Float = 120f,
    mirrored: Boolean = false
) {

    /** True for a phone held with the screen facing away. Can change at any time; the keys follow. */
    var mirrored: Boolean = mirrored

    enum class Direction { LEFT, RIGHT, UP, DOWN }

    sealed class Event {
        data class Chord(val mask: Int) : Event()
        data class Swipe(val direction: Direction) : Event()
        /** Six fingers were held and the keys now follow them. */
        object Calibrated : Event()
        /** Six fingers stayed down long enough: the two halves swapped. [mirrored] is the new state. */
        data class HoldSwapped(val mirrored: Boolean) : Event()
    }

    private class Touch(val startX: Float, val startY: Float) {
        var x = startX
        var y = startY
    }

    private val active = mutableMapOf<Long, Touch>()
    private var anchors: List<Pair<Float, Float>>? = null

    private var chordMask = 0
    private var fingersInChord = 0
    private var onlyTouch: Touch? = null
    private var calibrating = false
    private var holdArmed = false

    /** True once six fingers have set the keys. */
    val isCalibrated: Boolean get() = anchors != null

    /** Go back to the plain grid. */
    fun clearCalibration() {
        anchors = null
    }

    /**
     * Call this when the hold has lasted [HOLD_TO_SWAP_MS] after [Event.Calibrated]. If the same six
     * fingers are still down and nothing else has touched since, the halves swap and the new state is
     * returned, once per hold. Otherwise null, so a late call after a lift is harmless.
     */
    fun holdLong(): Event? {
        if (!holdArmed || !calibrating || active.size != 6) return null
        holdArmed = false
        mirrored = !mirrored
        return Event.HoldSwapped(mirrored)
    }

    /** Returns [Event.Calibrated] when this finger is the sixth and the six look like two hands, otherwise null. */
    fun down(id: Long, x: Float, y: Float): Event? {
        if (active.isEmpty()) {
            chordMask = 0
            fingersInChord = 0
            onlyTouch = null
            calibrating = false
        }
        holdArmed = false // any new finger, even a seventh, cancels a hold in progress
        val touch = Touch(x, y)
        active[id] = touch
        fingersInChord++
        onlyTouch = if (fingersInChord == 1) touch else null
        if (active.size == 6 && !calibrating) {
            calibrating = true // six fingers is never a letter, so this touch is only for setting up
            return calibrateFromHeldFingers()
        }
        if (!calibrating) chordMask = chordMask or dotAt(x, y)
        return null
    }

    fun move(id: Long, x: Float, y: Float) {
        val t = active[id] ?: return
        t.x = x
        t.y = y
    }

    /** Returns what the finished touch meant once the last finger is up, otherwise null. */
    fun up(id: Long): Event? {
        if (active.remove(id) == null) return null
        holdArmed = false // lifting any finger ends the hold
        if (active.isNotEmpty()) return null
        return if (calibrating) null else finish()
    }

    private fun finish(): Event? {
        val single = onlyTouch
        if (single != null && fingersInChord == 1) {
            val dx = single.x - single.startX
            val dy = single.y - single.startY
            if (hypot(dx, dy) >= swipePx) {
                return Event.Swipe(
                    if (abs(dx) >= abs(dy)) (if (dx > 0) Direction.RIGHT else Direction.LEFT)
                    else (if (dy > 0) Direction.DOWN else Direction.UP)
                )
            }
        }
        return if (chordMask != 0) Event.Chord(chordMask) else null
    }

    /**
     * Remembers where the six held fingers are, if they look like two hands (three on the left,
     * three on the right, with a gap between). Null when they did not.
     */
    private fun calibrateFromHeldFingers(): Event? {
        val byX = active.values.sortedBy { it.x }
        val left = byX.take(3).sortedBy { it.y }
        val right = byX.drop(3).sortedBy { it.y }
        if (left.maxOf { it.x } >= right.minOf { it.x }) return null
        anchors = (left + right).map { it.x to it.y } // where the fingers are, left to right on the screen
        holdArmed = true
        return Event.Calibrated
    }

    private fun dotAt(x: Float, y: Float): Int {
        val a = anchors
        if (a != null) {
            val nearest = a.indices.minByOrNull { i -> hypot(x - a[i].first, y - a[i].second) } ?: 0
            // The first three anchors are the left of the screen; with the screen facing away they are dots 4 to 6.
            return 1 shl (if (mirrored) (nearest + 3) % 6 else nearest)
        }
        val column = if ((x < width / 2f) != mirrored) 0 else 3
        val row = (y / height * 3f).toInt().coerceIn(0, 2)
        return 1 shl (column + row)
    }

    companion object {
        /** How long six fingers stay down after the keys are set before the halves swap. */
        const val HOLD_TO_SWAP_MS = 3000L
    }
}
