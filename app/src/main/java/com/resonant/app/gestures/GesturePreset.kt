package com.resonant.app.gestures

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Which physical gestures drive the app. Every screen keeps speaking the same meaning
 * vocabulary ([ResonantGesture]: UP = next, DOWN = previous, RIGHT = continue, LEFT = back,
 * Tap = select). The preset only decides which finger movement produces which meaning, so
 * switching it changes the whole app at once and no screen needs to know about it.
 *
 * [RESONANT] is the original grammar. [TALKBACK] copies the vocabulary of Android's screen
 * reader, so someone who already knows TalkBack can use Resonant straight away.
 */
enum class GesturePreset(val id: String, val label: String) {
    RESONANT("resonant", "Resonant classic"),
    TALKBACK("talkback", "TalkBack style")
}

object GesturePresets {
    val ALL: List<GesturePreset> = GesturePreset.values().toList()

    fun byId(id: String?): GesturePreset = ALL.firstOrNull { it.id == id } ?: GesturePreset.RESONANT

    fun next(current: GesturePreset): GesturePreset = ALL[(ALL.indexOf(current) + 1) % ALL.size]
}

/** The preset in use. A snapshot state, like ActiveMotion, so screens redraw when it changes. */
object ActiveGesturePreset {
    var current: GesturePreset by mutableStateOf(GesturePreset.RESONANT)
}
