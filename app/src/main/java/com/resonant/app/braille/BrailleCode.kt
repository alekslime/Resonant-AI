package com.resonant.app.braille

/**
 * Six-dot braille as typed on a chord keyboard: every key press is a set of dots 1 to 6 held down
 * together and released together. Dots 1-3 run down the left column and 4-6 down the right, the same
 * numbering the name avatar uses. A chord is kept as a bit mask, bit 0 for dot 1 up to bit 5 for dot 6.
 *
 * The table is English grade 1 (uncontracted) braille plus the two Albanian letters, digits through
 * the number sign, and the common punctuation. Pure Kotlin, no Android: tested on the JVM.
 */
object BrailleCode {

    /** The mask for the dots given by number, for example mask(1, 2, 4) is "f". */
    fun mask(vararg dots: Int): Int = dots.fold(0) { acc, d ->
        require(d in 1..6) { "dot $d is not 1 to 6" }
        acc or (1 shl (d - 1))
    }

    /** The dot numbers in a mask, lowest first. */
    fun dots(mask: Int): List<Int> = (1..6).filter { mask and (1 shl (it - 1)) != 0 }

    private fun m(digits: String) = mask(*digits.map { it - '0' }.toIntArray())

    /** a to z, as the avatar draws them. */
    val LETTERS: Map<Int, Char> = mapOf(
        m("1") to 'a', m("12") to 'b', m("14") to 'c', m("145") to 'd', m("15") to 'e', m("124") to 'f',
        m("1245") to 'g', m("125") to 'h', m("24") to 'i', m("245") to 'j', m("13") to 'k', m("123") to 'l',
        m("134") to 'm', m("1345") to 'n', m("135") to 'o', m("1234") to 'p', m("12345") to 'q',
        m("1235") to 'r', m("234") to 's', m("2345") to 't', m("136") to 'u', m("1236") to 'v',
        m("2456") to 'w', m("1346") to 'x', m("13456") to 'y', m("1356") to 'z',
        // Albanian. These follow French braille; have an Albanian braille reader confirm them.
        m("12346") to 'ç', m("12456") to 'ë'
    )

    /** After the number sign, a to j are 1 to 9 and 0. */
    const val DIGIT_LETTERS = "abcdefghij"
    const val DIGITS = "1234567890"

    val NUMBER_SIGN: Int = m("3456")
    val CAPITAL_SIGN: Int = m("6")

    val PUNCTUATION: Map<Int, Char> = mapOf(
        m("2") to ',', m("23") to ';', m("25") to ':', m("256") to '.', m("235") to '!',
        m("236") to '?', m("36") to '-', m("3") to '\''
    )

    /** What is said for a character that has no good spoken form of its own. */
    val SPOKEN: Map<Char, String> = mapOf(
        ' ' to "space", ',' to "comma", ';' to "semicolon", ':' to "colon", '.' to "period",
        '!' to "exclamation mark", '?' to "question mark", '-' to "hyphen", '\'' to "apostrophe"
    )

    fun spoken(c: Char): String = SPOKEN[c] ?: if (c.isUpperCase()) "capital ${c.lowercaseChar()}" else c.toString()
}
