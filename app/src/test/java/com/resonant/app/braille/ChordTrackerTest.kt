package com.resonant.app.braille

import com.resonant.app.braille.ChordTracker.Direction
import com.resonant.app.braille.ChordTracker.Event
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChordTrackerTest {

    // A 1000 x 1800 screen: the left half is dots 1-3 in thirds from the top, the right half 4-6.
    private fun tracker() = ChordTracker(1000f, 1800f, swipePx = 120f)

    private fun m(vararg dots: Int) = BrailleCode.mask(*dots)

    @Test
    fun one_touch_on_the_grid_is_one_dot() {
        val t = tracker()
        t.down(1, 200f, 100f)
        assertEquals(Event.Chord(m(1)), t.up(1))
        t.down(2, 800f, 1700f)
        assertEquals(Event.Chord(m(6)), t.up(2))
    }

    @Test
    fun fingers_down_together_make_one_chord_when_the_last_lifts() {
        val t = tracker()
        t.down(1, 200f, 100f)
        t.down(2, 200f, 900f)
        t.down(3, 800f, 900f)
        assertNull(t.up(1))
        assertNull(t.up(2))
        assertEquals(Event.Chord(m(1, 2, 5)), t.up(3))
    }

    @Test
    fun fingers_that_land_and_leave_at_different_times_still_count() {
        val t = tracker()
        t.down(1, 200f, 100f)
        t.down(2, 800f, 100f)
        assertNull(t.up(1))
        t.down(3, 200f, 1500f)   // lands while finger 2 is still down
        assertNull(t.up(2))
        assertEquals(Event.Chord(m(1, 3, 4)), t.up(3))
    }

    @Test
    fun the_next_chord_starts_clean() {
        val t = tracker()
        t.down(1, 200f, 100f); t.up(1)
        t.down(2, 800f, 900f)
        assertEquals(Event.Chord(m(5)), t.up(2))
    }

    @Test
    fun a_long_single_finger_move_is_a_swipe() {
        val t = tracker()
        t.down(1, 100f, 500f)
        t.move(1, 400f, 540f)
        assertEquals(Event.Swipe(Direction.RIGHT), t.up(1))
        t.down(2, 500f, 500f); t.move(2, 200f, 480f)
        assertEquals(Event.Swipe(Direction.LEFT), t.up(2))
        t.down(3, 500f, 500f); t.move(3, 510f, 900f)
        assertEquals(Event.Swipe(Direction.DOWN), t.up(3))
        t.down(4, 500f, 900f); t.move(4, 490f, 500f)
        assertEquals(Event.Swipe(Direction.UP), t.up(4))
    }

    @Test
    fun a_small_wobble_is_still_a_dot() {
        val t = tracker()
        t.down(1, 200f, 100f)
        t.move(1, 230f, 120f)
        assertEquals(Event.Chord(m(1)), t.up(1))
    }

    @Test
    fun two_fingers_that_move_are_a_chord_not_a_swipe() {
        val t = tracker()
        t.down(1, 200f, 100f)
        t.down(2, 800f, 100f)
        t.move(1, 600f, 100f)
        t.up(1)
        assertEquals(Event.Chord(m(1, 4)), t.up(2))
    }

    @Test
    fun six_fingers_like_two_hands_set_the_keys_to_the_fingers() {
        val t = tracker()
        // Hands resting low on the screen, nowhere near the grid's thirds.
        assertNull(t.down(1, 300f, 1300f)); assertNull(t.down(2, 320f, 1450f)); assertNull(t.down(3, 340f, 1600f))
        assertNull(t.down(4, 700f, 1310f)); assertNull(t.down(5, 690f, 1460f))
        assertEquals(Event.Calibrated, t.down(6, 680f, 1610f))
        assertTrue(t.isCalibrated)
        for (id in 1L..5L) assertNull(t.up(id))
        assertNull(t.up(6)) // setting up types nothing

        t.down(10, 690f, 1450f)                      // right middle: dot 5, though the grid would say dot 6
        assertEquals(Event.Chord(m(5)), t.up(10))
        t.down(11, 305f, 1310f); t.down(12, 700f, 1620f)
        t.up(11)
        assertEquals(Event.Chord(m(1, 6)), t.up(12))
    }

    @Test
    fun the_order_in_which_the_six_fingers_land_does_not_matter() {
        val t = tracker()
        t.down(1, 700f, 1610f); t.down(2, 300f, 1300f); t.down(3, 690f, 1460f)
        t.down(4, 340f, 1600f); t.down(5, 320f, 1450f)
        assertEquals(Event.Calibrated, t.down(6, 700f, 1310f))
        for (id in 1L..6L) t.up(id)
        t.down(9, 335f, 1590f) // left bottom is dot 3
        assertEquals(Event.Chord(m(3)), t.up(9))
    }

    @Test
    fun six_touches_that_are_not_two_hands_set_nothing() {
        val t = tracker()
        for (i in 1L..5L) t.down(i, 500f, 200f * i)
        assertNull(t.down(6, 500f, 1500f)) // all in one column: no gap between left and right
        assertFalse(t.isCalibrated)
        for (id in 1L..6L) assertNull(t.up(id))
    }

    @Test
    fun going_back_to_the_grid() {
        val t = tracker()
        for (i in 1L..3L) t.down(i, 300f, 200f * i)
        for (i in 4L..5L) t.down(i, 700f, 200f * i)
        t.down(6, 700f, 1500f)
        assertTrue(t.isCalibrated)
        for (id in 1L..6L) t.up(id)
        t.clearCalibration()
        assertFalse(t.isCalibrated)
        t.down(20, 800f, 1700f)
        assertEquals(Event.Chord(m(6)), t.up(20))
    }

    @Test
    fun an_up_for_a_finger_that_was_never_down_is_ignored() {
        assertNull(tracker().up(99))
    }

    // The phone held sideways in both hands: 1800 x 800, fingers stacked along the short side.
    private fun sideways(mirrored: Boolean = false) = ChordTracker(1800f, 800f, swipePx = 120f, mirrored = mirrored)

    @Test
    fun held_sideways_the_grid_still_reads_left_as_1_to_3_and_right_as_4_to_6() {
        val t = sideways()
        t.down(1, 300f, 100f)   // left half, top third
        t.down(2, 1500f, 700f)  // right half, bottom third
        t.up(1)
        assertEquals(Event.Chord(m(1, 6)), t.up(2))
    }

    @Test
    fun held_sideways_six_fingers_set_the_keys_like_in_portrait() {
        val t = sideways()
        assertNull(t.down(1, 250f, 120f)); assertNull(t.down(2, 270f, 400f)); assertNull(t.down(3, 260f, 690f))
        assertNull(t.down(4, 1550f, 130f)); assertNull(t.down(5, 1540f, 410f))
        assertEquals(Event.Calibrated, t.down(6, 1560f, 700f))
        for (id in 1L..6L) t.up(id)
        t.down(9, 1545f, 400f)  // right middle
        assertEquals(Event.Chord(m(5)), t.up(9))
        t.down(10, 255f, 125f); t.down(11, 255f, 695f)
        t.up(10)
        assertEquals(Event.Chord(m(1, 3)), t.up(11))
    }

    @Test
    fun with_the_screen_facing_away_the_two_halves_swap() {
        val t = sideways(mirrored = true)
        t.down(1, 300f, 100f)   // left of the screen is the typist's right hand: dot 4
        assertEquals(Event.Chord(m(4)), t.up(1))
        t.down(2, 1500f, 700f)  // right of the screen is the typist's left hand: dot 3
        assertEquals(Event.Chord(m(3)), t.up(2))
    }

    @Test
    fun with_the_screen_facing_away_six_fingers_put_dots_1_to_3_on_the_right() {
        val t = sideways(mirrored = true)
        for ((i, y) in listOf(120f, 400f, 690f).withIndex()) t.down(1L + i, 260f, y)
        for ((i, y) in listOf(130f, 410f).withIndex()) t.down(4L + i, 1550f, y)
        assertEquals(Event.Calibrated, t.down(6, 1560f, 700f))
        for (id in 1L..6L) t.up(id)
        t.down(9, 1550f, 130f)  // right side, top: dot 1
        assertEquals(Event.Chord(m(1)), t.up(9))
        t.down(10, 260f, 690f)  // left side, bottom: dot 6
        assertEquals(Event.Chord(m(6)), t.up(10))
    }

    @Test
    fun swipes_do_not_depend_on_the_hold() {
        val t = sideways(mirrored = true)
        t.down(1, 400f, 400f); t.move(1, 800f, 410f)
        assertEquals(Event.Swipe(Direction.RIGHT), t.up(1))
    }
}
