package com.resonant.app.braille

import com.resonant.app.ui.profile.BrailleAvatar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BrailleTyperTest {

    private fun m(digits: String) = BrailleCode.mask(*digits.map { it - '0' }.toIntArray())

    /** Types a list of chords and returns the text, the way the screen does. */
    private fun type(typer: BrailleTyper, vararg chords: Int): String =
        chords.fold("") { text, c -> BrailleTyper.apply(text, typer.chord(c), 100) }

    @Test
    fun masks_count_dots_from_one() {
        assertEquals(1, BrailleCode.mask(1))
        assertEquals(0b100101, BrailleCode.mask(1, 3, 6))
        assertEquals(listOf(1, 3, 6), BrailleCode.dots(0b100101))
        try { BrailleCode.mask(7); throw AssertionError("should fail") } catch (e: IllegalArgumentException) { }
    }

    @Test
    fun every_letter_matches_the_dots_the_avatar_draws() {
        for (c in 'a'..'z') {
            val avatar = BrailleAvatar.cells(c.toString()).single()
            assertEquals("letter $c", c, BrailleCode.LETTERS[BrailleCode.mask(*avatar.toIntArray())])
        }
    }

    @Test
    fun hello_in_lower_case() {
        assertEquals("hello", type(BrailleTyper(), m("125"), m("15"), m("123"), m("123"), m("135")))
    }

    @Test
    fun a_capital_sign_lifts_only_the_next_letter() {
        assertEquals("Ab", type(BrailleTyper(), m("6"), m("1"), m("12")))
    }

    @Test
    fun the_number_sign_turns_a_to_j_into_digits() {
        val t = BrailleTyper()
        assertEquals("1230", type(t, m("3456"), m("1"), m("12"), m("14"), m("245")))
    }

    @Test
    fun a_letter_after_k_ends_the_number() {
        val t = BrailleTyper()
        assertEquals("1ka", type(t, m("3456"), m("1"), m("13"), m("1")))
    }

    @Test
    fun a_space_ends_the_number() {
        val t = BrailleTyper()
        t.chord(m("3456"))
        t.space()
        assertEquals("a", type(t, m("1")))
    }

    @Test
    fun a_point_inside_a_number_is_a_decimal_point_and_the_number_goes_on() {
        assertEquals("1.2", type(BrailleTyper(), m("3456"), m("1"), m("256"), m("12")))
    }

    @Test
    fun punctuation_and_the_albanian_letters() {
        assertEquals("a.", type(BrailleTyper(), m("1"), m("256")))
        assertEquals("?", type(BrailleTyper(), m("236")))
        assertEquals("çë", type(BrailleTyper(), m("12346"), m("12456")))
        assertEquals("Ç", type(BrailleTyper(), m("6"), m("12346")))
    }

    @Test
    fun a_chord_that_means_nothing_is_not_accepted() {
        val p = BrailleTyper().chord(m("123456"))
        assertFalse(p.accepted)
        assertEquals("", p.insert)
        assertEquals("not a braille letter", p.speech)
    }

    @Test
    fun a_stray_sign_does_not_leak_into_the_next_letter() {
        val t = BrailleTyper()
        t.chord(m("6"))
        t.chord(m("123456")) // nonsense cancels the capital
        assertEquals("a", type(t, m("1")))
    }

    @Test
    fun digits_only_takes_a_to_j_as_digits_and_nothing_else() {
        val t = BrailleTyper(digitsOnly = true)
        assertEquals("1230", type(t, m("1"), m("12"), m("14"), m("245")))
        assertFalse(t.chord(m("13")).accepted) // k
        assertFalse(t.chord(m("3456")).accepted)
        assertFalse(t.chord(m("256")).accepted)
    }

    @Test
    fun backspace_removes_one_and_says_what_it_removed() {
        val t = BrailleTyper()
        val p = t.backspace("ab")
        assertEquals("deleted b", p.speech)
        assertEquals("a", BrailleTyper.apply("ab", p, 10))
        assertEquals("deleted space", t.backspace("a ").speech)
        assertEquals("deleted capital a", t.backspace("A").speech)
        val none = t.backspace("")
        assertFalse(none.accepted)
        assertEquals("", BrailleTyper.apply("", none, 10))
    }

    @Test
    fun text_stops_at_the_length_limit() {
        assertEquals("abc", BrailleTyper.apply("abc", BrailleTyper.Press(insert = "d", speech = ""), 3))
    }

    @Test
    fun reading_back_a_code_goes_digit_by_digit() {
        assertEquals("4 8 1 0 2 6", BrailleTyper.readBack("481026", digitsOnly = true))
        assertEquals("Arben", BrailleTyper.readBack("Arben", digitsOnly = false))
        assertEquals("Nothing typed yet.", BrailleTyper.readBack("", digitsOnly = true))
    }

    @Test
    fun spoken_names_cover_punctuation_and_capitals() {
        assertEquals("period", BrailleCode.spoken('.'))
        assertEquals("space", BrailleCode.spoken(' '))
        assertEquals("capital a", BrailleCode.spoken('A'))
        assertEquals("7", BrailleCode.spoken('7'))
        assertTrue(BrailleCode.PUNCTUATION.values.all { it in BrailleCode.SPOKEN.keys })
    }
}
