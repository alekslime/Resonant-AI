package com.resonant.app.braille

/**
 * Turns chords into text. It remembers only two things between chords: whether the number sign was
 * just typed (so a to j mean 1 to 0) and whether a capital sign was just typed. It never holds the
 * text itself; the screen does, and tells [backspace] what is there.
 *
 * With [digitsOnly] (a class code, a PIN) a to j are the digits straight away, with no number sign,
 * and nothing else is accepted.
 */
class BrailleTyper(private val digitsOnly: Boolean = false) {

    /**
     * What one chord or key did. [insert] is added to the end of the text and [delete] characters are
     * removed from it first. [speech] is always something to say, even when nothing was typed.
     * [accepted] is false for a chord that means nothing, so the screen can buzz.
     */
    data class Press(val insert: String = "", val delete: Int = 0, val speech: String, val accepted: Boolean = true)

    private var numberMode = false
    private var capitalNext = false

    /** Forget a pending number or capital sign, for example when the text is cleared. */
    fun reset() {
        numberMode = false
        capitalNext = false
    }

    fun chord(mask: Int): Press {
        if (digitsOnly) {
            val letter = BrailleCode.LETTERS[mask]
            val i = if (letter == null) -1 else BrailleCode.DIGIT_LETTERS.indexOf(letter)
            return if (i < 0) rejected() else typed(BrailleCode.DIGITS[i].toString())
        }
        if (mask == BrailleCode.NUMBER_SIGN) {
            numberMode = true
            capitalNext = false
            return Press(speech = "number")
        }
        if (mask == BrailleCode.CAPITAL_SIGN) {
            capitalNext = true
            return Press(speech = "capital")
        }
        BrailleCode.LETTERS[mask]?.let { letter ->
            if (numberMode) {
                val i = BrailleCode.DIGIT_LETTERS.indexOf(letter)
                if (i >= 0) return typed(BrailleCode.DIGITS[i].toString())
                numberMode = false // k to z end the number, as they would on paper
            }
            val c = if (capitalNext) letter.uppercaseChar() else letter
            capitalNext = false
            return typed(c.toString())
        }
        BrailleCode.PUNCTUATION[mask]?.let { p ->
            // A point inside a number is a decimal point, and the number goes on.
            if (!(numberMode && p == '.')) numberMode = false
            capitalNext = false
            return typed(p.toString())
        }
        return rejected()
    }

    fun space(): Press {
        reset()
        return Press(insert = " ", speech = "space")
    }

    /** [current] is the text now, so the screen can hear what was removed. */
    fun backspace(current: String): Press {
        reset()
        if (current.isEmpty()) return Press(speech = "nothing to delete", accepted = false)
        return Press(delete = 1, speech = "deleted ${BrailleCode.spoken(current.last())}")
    }

    private fun typed(s: String): Press = Press(insert = s, speech = BrailleCode.spoken(s.single()))

    private fun rejected(): Press {
        numberMode = false
        capitalNext = false
        return Press(speech = "not a braille letter", accepted = false)
    }

    companion object {
        /** Applies a [Press] to [text], keeping it at most [maxLength] characters. */
        fun apply(text: String, press: Press, maxLength: Int): String =
            (text.dropLast(press.delete) + press.insert).take(maxLength)

        /** The text as it is read back: digits one by one for a code, otherwise as it stands. */
        fun readBack(text: String, digitsOnly: Boolean): String = when {
            text.isEmpty() -> "Nothing typed yet."
            digitsOnly -> text.toList().joinToString(" ")
            else -> text
        }
    }
}
