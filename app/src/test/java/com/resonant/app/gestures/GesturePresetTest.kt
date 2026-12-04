package com.resonant.app.gestures

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GesturePresetTest {

    private val center = InteractionZone.CENTER

    // ---- Classic must stay exactly what the detector did before presets existed ----

    @Test
    fun classic_a_finger_moving_down_means_next() {
        assertEquals(SwipeDirection.UP, GestureMapper.swipe(GesturePreset.RESONANT, 0f, 120f, true, false))
        assertEquals(SwipeDirection.DOWN, GestureMapper.swipe(GesturePreset.RESONANT, 0f, -120f, true, false))
    }

    @Test
    fun classic_horizontal_swipes_keep_their_direction() {
        assertEquals(SwipeDirection.RIGHT, GestureMapper.swipe(GesturePreset.RESONANT, 120f, 0f, true, false))
        assertEquals(SwipeDirection.LEFT, GestureMapper.swipe(GesturePreset.RESONANT, -120f, 0f, true, false))
    }

    // ---- TalkBack style ----

    @Test
    fun talkback_swipe_right_is_next_and_left_is_previous() {
        assertEquals(SwipeDirection.UP, GestureMapper.swipe(GesturePreset.TALKBACK, 120f, 0f, true, false))
        assertEquals(SwipeDirection.DOWN, GestureMapper.swipe(GesturePreset.TALKBACK, -120f, 0f, true, false))
    }

    @Test
    fun talkback_swipe_down_continues_and_up_goes_back() {
        assertEquals(SwipeDirection.RIGHT, GestureMapper.swipe(GesturePreset.TALKBACK, 0f, 120f, true, false))
        assertEquals(SwipeDirection.LEFT, GestureMapper.swipe(GesturePreset.TALKBACK, 0f, -120f, true, false))
    }

    @Test
    fun talkback_ignores_the_classic_inversion_flags() {
        // The flags describe the classic feel only; TalkBack's meanings are fixed.
        assertEquals(
            GestureMapper.swipe(GesturePreset.TALKBACK, 120f, 0f, true, false),
            GestureMapper.swipe(GesturePreset.TALKBACK, 120f, 0f, false, true)
        )
    }

    @Test
    fun talkback_follows_the_dominant_axis() {
        assertEquals(SwipeDirection.UP, GestureMapper.swipe(GesturePreset.TALKBACK, 120f, 40f, true, false))
        assertEquals(SwipeDirection.RIGHT, GestureMapper.swipe(GesturePreset.TALKBACK, 40f, 120f, true, false))
    }

    @Test
    fun talkback_meaning_and_finger_are_each_others_inverse() {
        SwipeDirection.values().forEach {
            assertEquals(it, GestureMapper.talkBackMeaning(GestureMapper.talkBackFinger(it)))
            assertEquals(it, GestureMapper.talkBackFinger(GestureMapper.talkBackMeaning(it)))
        }
    }

    @Test
    fun every_meaning_is_reachable_in_both_presets() {
        GesturePreset.values().forEach { preset ->
            val reached = listOf(
                GestureMapper.swipe(preset, 120f, 0f, true, false),
                GestureMapper.swipe(preset, -120f, 0f, true, false),
                GestureMapper.swipe(preset, 0f, 120f, true, false),
                GestureMapper.swipe(preset, 0f, -120f, true, false)
            ).toSet()
            assertEquals(preset.toString(), SwipeDirection.values().toSet(), reached)
        }
    }

    @Test
    fun fingerFor_says_where_the_finger_goes() {
        assertEquals(SwipeDirection.DOWN, GestureMapper.fingerFor(GesturePreset.RESONANT, SwipeDirection.UP))
        assertEquals(SwipeDirection.UP, GestureMapper.fingerFor(GesturePreset.RESONANT, SwipeDirection.DOWN))
        assertEquals(SwipeDirection.RIGHT, GestureMapper.fingerFor(GesturePreset.RESONANT, SwipeDirection.RIGHT))
        assertEquals(SwipeDirection.RIGHT, GestureMapper.fingerFor(GesturePreset.TALKBACK, SwipeDirection.UP))
        assertEquals(SwipeDirection.LEFT, GestureMapper.fingerFor(GesturePreset.TALKBACK, SwipeDirection.DOWN))
        assertEquals(SwipeDirection.DOWN, GestureMapper.fingerFor(GesturePreset.TALKBACK, SwipeDirection.RIGHT))
        assertEquals(SwipeDirection.UP, GestureMapper.fingerFor(GesturePreset.TALKBACK, SwipeDirection.LEFT))
    }

    // ---- taps ----

    @Test
    fun only_talkback_makes_the_middle_tap_wait_for_a_second_tap() {
        assertTrue(GestureMapper.centerTapNeedsDoubleTap(GesturePreset.TALKBACK))
        assertFalse(GestureMapper.centerTapNeedsDoubleTap(GesturePreset.RESONANT))
    }

    @Test
    fun a_double_tap_needs_the_same_zone_inside_the_window() {
        assertTrue(GestureMapper.isDoubleTap(1_000, center, 1_300, center, 400))
        assertTrue(GestureMapper.isDoubleTap(1_000, center, 1_400, center, 400))
        assertFalse(GestureMapper.isDoubleTap(1_000, center, 1_401, center, 400))
        assertFalse(GestureMapper.isDoubleTap(1_000, InteractionZone.LEFT_EDGE, 1_200, center, 400))
        assertFalse(GestureMapper.isDoubleTap(1_000, null, 1_200, center, 400))
    }

    @Test
    fun a_cleared_first_tap_never_pairs_with_the_next() {
        assertFalse(GestureMapper.isDoubleTap(0L, center, 100, center, 400))
    }

    @Test
    fun a_two_finger_tap_is_short_still_and_only_in_talkback() {
        assertTrue(GestureMapper.isTwoFingerTap(GesturePreset.TALKBACK, 2, 120, false, 300))
        assertTrue(GestureMapper.isTwoFingerTap(GesturePreset.TALKBACK, 2, 300, false, 300))
        assertFalse(GestureMapper.isTwoFingerTap(GesturePreset.TALKBACK, 2, 301, false, 300))
        assertFalse(GestureMapper.isTwoFingerTap(GesturePreset.TALKBACK, 2, 120, true, 300))
        assertFalse(GestureMapper.isTwoFingerTap(GesturePreset.TALKBACK, 1, 120, false, 300))
        assertFalse(GestureMapper.isTwoFingerTap(GesturePreset.TALKBACK, 3, 120, false, 300))
        assertFalse(GestureMapper.isTwoFingerTap(GesturePreset.RESONANT, 2, 120, false, 300))
    }

    // ---- the preset list ----

    @Test
    fun unknown_or_missing_id_is_classic() {
        assertEquals(GesturePreset.RESONANT, GesturePresets.byId(null))
        assertEquals(GesturePreset.RESONANT, GesturePresets.byId("nope"))
        assertEquals(GesturePreset.TALKBACK, GesturePresets.byId("talkback"))
    }

    @Test
    fun next_cycles_through_every_preset_and_wraps() {
        var p = GesturePreset.RESONANT
        val seen = mutableSetOf<GesturePreset>()
        repeat(GesturePresets.ALL.size) { seen += p; p = GesturePresets.next(p) }
        assertEquals(GesturePresets.ALL.toSet(), seen)
        assertEquals(GesturePreset.RESONANT, p)
    }

    @Test
    fun ids_and_labels_are_unique() {
        assertEquals(GesturePresets.ALL.size, GesturePresets.ALL.map { it.id }.toSet().size)
        assertEquals(GesturePresets.ALL.size, GesturePresets.ALL.map { it.label }.toSet().size)
    }

    // ---- what the practice area and hints say ----

    @Test
    fun practice_area_names_the_talkback_gestures() {
        val tb = GesturePreset.TALKBACK
        assertEquals("Swipe right", explain(ResonantGesture.Swipe(center, SwipeDirection.UP), tb)!!.title)
        assertEquals("Swipe left", explain(ResonantGesture.Swipe(center, SwipeDirection.DOWN), tb)!!.title)
        assertEquals("Swipe down", explain(ResonantGesture.Swipe(center, SwipeDirection.RIGHT), tb)!!.title)
        assertEquals("Swipe up", explain(ResonantGesture.Swipe(center, SwipeDirection.LEFT), tb)!!.title)
        assertEquals("Double-tap the middle", explain(ResonantGesture.Tap(center), tb)!!.title)
        assertEquals("Tap", explain(ResonantGesture.ThreeFingerTap, tb)!!.title)
    }

    @Test
    fun practice_area_in_classic_is_unchanged() {
        val classic = GesturePreset.RESONANT
        assertEquals("Swipe down", explain(ResonantGesture.Swipe(center, SwipeDirection.UP), classic)!!.title)
        assertEquals("Tap the middle", explain(ResonantGesture.Tap(center), classic)!!.title)
        assertEquals("Three-finger tap", explain(ResonantGesture.ThreeFingerTap, classic)!!.title)
    }

    @Test
    fun gestures_that_are_the_same_in_both_presets_fall_back_to_the_classic_words() {
        val tb = GesturePreset.TALKBACK
        val classic = GesturePreset.RESONANT
        listOf(
            ResonantGesture.HoldSpeedUp,
            ResonantGesture.ThreeFingerHold,
            ResonantGesture.DoubleTap(InteractionZone.LEFT_EDGE),
            ResonantGesture.LongPress(InteractionZone.RIGHT_EDGE),
            ResonantGesture.Tap(InteractionZone.RIGHT_EDGE),
            ResonantGesture.Swipe(InteractionZone.LEFT_EDGE, SwipeDirection.UP)
        ).forEach { assertEquals(it.toString(), explain(it, classic), explain(it, tb)) }
    }

    @Test
    fun the_mechanical_gestures_stay_silent_in_talkback() {
        val tb = GesturePreset.TALKBACK
        assertNull(explain(ResonantGesture.HoldStart, tb))
        assertNull(explain(ResonantGesture.HoldEnd, tb))
        assertNull(explain(ResonantGesture.LongPressEnd(center), tb))
    }

    @Test
    fun every_gesture_has_an_explanation_in_talkback_too() {
        val all = listOf(
            ResonantGesture.Swipe(center, SwipeDirection.UP),
            ResonantGesture.Swipe(center, SwipeDirection.DOWN),
            ResonantGesture.Swipe(center, SwipeDirection.LEFT),
            ResonantGesture.Swipe(center, SwipeDirection.RIGHT),
            ResonantGesture.Tap(center),
            ResonantGesture.Tap(InteractionZone.LEFT_EDGE),
            ResonantGesture.Tap(InteractionZone.RIGHT_EDGE),
            ResonantGesture.DoubleTap(InteractionZone.LEFT_EDGE),
            ResonantGesture.LongPress(center),
            ResonantGesture.LongPress(InteractionZone.RIGHT_EDGE),
            ResonantGesture.HoldSpeedUp,
            ResonantGesture.HoldSpeedDown,
            ResonantGesture.ThreeFingerTap,
            ResonantGesture.ThreeFingerHold
        )
        all.forEach { assertNotNull(it.toString(), explain(it, GesturePreset.TALKBACK)) }
    }

    @Test
    fun the_hint_matches_the_gestures_in_use() {
        val tb = HintText.general(false, GesturePreset.TALKBACK)
        assertTrue(tb, tb.contains("Swipe right"))
        assertTrue(tb, tb.contains("tap twice"))
        val classic = HintText.general(false, GesturePreset.RESONANT)
        assertTrue(classic, classic.contains("Swipe down"))
        // TalkBack style needs no two-finger swipe, so the list and menu hints are the same sentence.
        assertEquals(HintText.general(true, GesturePreset.TALKBACK), HintText.general(false, GesturePreset.TALKBACK))
    }
}
