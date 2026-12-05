package com.resonant.app.ui.braille

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import com.resonant.app.braille.BrailleTyper
import com.resonant.app.braille.ChordTracker
import com.resonant.app.core.LocalAudioManager
import com.resonant.app.core.LocalHapticManager
import com.resonant.app.core.ResonantPrefs
import com.resonant.app.haptics.HapticPattern
import com.resonant.app.ui.components.ResonantButton
import com.resonant.app.ui.theme.BrandInk
import com.resonant.app.ui.theme.BrandOrange
import com.resonant.app.ui.theme.MetropolisBlack

private fun instructions(digitsOnly: Boolean, doneLabel: String): String =
    if (digitsOnly) {
        "Braille keyboard for numbers. Letters a to j are the digits one to nine and zero. " +
            "Type anywhere on the screen. Swipe left to delete, up to hear what you typed, down for $doneLabel."
    } else {
        "Braille keyboard. Type with both hands anywhere on the screen. " +
            "You can hold the phone sideways in both hands if that is easier. " +
            "To set the keys to your fingers, hold three fingers of each hand down together. " +
            "Keep holding after that to swap which side is your left hand. " +
            "Swipe right for space, left to delete, up to hear what you typed, down for $doneLabel."
    }

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * A full-screen braille keyboard for typing a short text without finding any key. Every touch on the
 * big area counts: see [ChordTracker] for how fingers become dots and [BrailleTyper] for how dots
 * become letters. Every result is spoken and felt.
 *
 * It needs the raw touch stream, which TalkBack keeps for itself; turn TalkBack off to use it. The
 * Done and Cancel buttons at the bottom work either way.
 *
 * The phone does not have to lie flat. While the keyboard is open the screen may turn to any
 * direction, so it can be held sideways in both hands, and the app's portrait lock comes back when
 * it closes. For a phone held with the screen facing away, the toggle at the bottom (remembered)
 * swaps the two halves, see [ChordTracker].
 *
 * [digitsOnly] is for a class code: a to j are the digits straight away and nothing else is accepted.
 * [doneLabel] names what finishing does ("Done", "Send"): it is the button and what the swipe down is said to do.
 */
@Composable
fun BrailleInputDialog(
    label: String,
    initial: String,
    maxLength: Int,
    digitsOnly: Boolean,
    onDone: (String) -> Unit,
    onCancel: () -> Unit,
    doneLabel: String = "Done"
) {
    val audio = LocalAudioManager.current
    val haptics = LocalHapticManager.current
    val density = LocalDensity.current
    val context = LocalContext.current
    val prefs = remember { ResonantPrefs(context) }
    var screenAway by remember { mutableStateOf(prefs.brailleScreenAway) }
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    var text by remember { mutableStateOf(initial.take(maxLength)) }
    var area by remember { mutableStateOf(IntSize.Zero) }
    val typer = remember(digitsOnly) { BrailleTyper(digitsOnly) }
    // Turning the phone changes where the fingers are, so the keys start again. Flipping the hold does
    // not: the tracker swaps its halves in place, so fingers that are already set stay set.
    val tracker = remember(area.width, area.height) {
        ChordTracker(
            area.width.toFloat(), area.height.toFloat(),
            swipePx = with(density) { 56.dp.toPx() },
            mirrored = screenAway
        )
    }

    // The app is locked to portrait; the keyboard lets the phone turn so it can be held sideways.
    DisposableEffect(Unit) {
        val activity = context.findActivity()
        val previous = activity?.requestedOrientation
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
        onDispose { if (activity != null && previous != null) activity.requestedOrientation = previous }
    }

    // Counts how many times six fingers have set the keys. Each count starts a wait; the next one, or
    // the dialog closing, cancels the old wait.
    var calibrations by remember { mutableStateOf(0) }

    fun swapped(nowAway: Boolean) {
        screenAway = nowAway
        prefs.brailleScreenAway = nowAway
        haptics.play(HapticPattern.CONFIRM)
        audio.announce(
            if (nowAway) "Now set for holding the screen away from you."
            else "Now set for holding the screen toward you."
        )
    }

    LaunchedEffect(Unit) {
        val hold = if (screenAway) " Set for holding the phone with the screen facing away from you." else ""
        audio.announce("$label. " + instructions(digitsOnly, doneLabel) + hold)
    }

    fun press(p: BrailleTyper.Press) {
        val next = BrailleTyper.apply(text, p, maxLength)
        val tooLong = p.accepted && p.insert.isNotEmpty() && text.length - p.delete + p.insert.length > maxLength
        if (!p.accepted || tooLong) {
            haptics.play(HapticPattern.ERROR, withSound = false)
            audio.announce(if (tooLong) "That is as long as it can be." else p.speech)
            return
        }
        text = next
        haptics.play(HapticPattern.CONFIRM, withSound = false)
        audio.announce(p.speech)
    }

    fun handle(event: ChordTracker.Event?) {
        when (event) {
            null -> Unit
            is ChordTracker.Event.Chord -> press(typer.chord(event.mask))
            ChordTracker.Event.Calibrated -> {
                haptics.play(HapticPattern.CONFIRM)
                audio.announce("Keys set to your fingers. Keep holding to swap which side is your left hand.")
                calibrations++
            }
            is ChordTracker.Event.HoldSwapped -> swapped(event.mirrored)
            is ChordTracker.Event.Swipe -> when (event.direction) {
                ChordTracker.Direction.RIGHT ->
                    if (digitsOnly) press(BrailleTyper.Press(speech = "A code has no spaces.", accepted = false)) else press(typer.space())
                ChordTracker.Direction.LEFT -> press(typer.backspace(text))
                ChordTracker.Direction.UP -> audio.announce(BrailleTyper.readBack(text, digitsOnly))
                ChordTracker.Direction.DOWN -> {
                    haptics.play(HapticPattern.CONFIRM)
                    onDone(text)
                }
            }
        }
    }

    // The touch block below starts once and keeps running, so it must reach the newest handler and tracker.
    val latestHandle by rememberUpdatedState({ e: ChordTracker.Event? -> handle(e) })
    val latestTracker by rememberUpdatedState(tracker)

    // Six fingers held after the keys are set: the tracker only swaps if they are all still down.
    LaunchedEffect(calibrations) {
        if (calibrations > 0) {
            delay(ChordTracker.HOLD_TO_SWAP_MS)
            latestHandle(latestTracker.holdLong())
        }
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        Column(Modifier.fillMaxSize().background(BrandOrange)) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onSizeChanged { area = it }
                    .semantics { contentDescription = "Braille keyboard. $label." }
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                for (change in event.changes) {
                                    val id = change.id.value
                                    val at = change.position
                                    when {
                                        change.changedToDown() -> latestHandle(latestTracker.down(id, at.x, at.y))
                                        change.changedToUp() -> latestHandle(latestTracker.up(id))
                                        change.pressed -> latestTracker.move(id, at.x, at.y)
                                    }
                                    change.consume()
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(label, color = BrandInk, fontFamily = MetropolisBlack, fontWeight = FontWeight.SemiBold, fontSize = 22.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = if (text.isEmpty()) "…" else if (digitsOnly) text.toList().joinToString(" ") else text,
                        color = BrandInk,
                        fontFamily = MetropolisBlack,
                        fontWeight = FontWeight.Black,
                        fontSize = 44.sp
                    )
                }
            }
            val toggleLabel = if (screenAway) "Screen faces away: on" else "Screen faces away: off"
            val toggle: () -> Unit = {
                tracker.mirrored = !screenAway
                swapped(!screenAway)
            }
            if (landscape) {
                // Short screen: one row, so the typing area keeps as much height as possible.
                Row(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    ResonantButton(text = doneLabel, onClick = { onDone(text) }, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    ResonantButton(text = "Cancel", filled = false, onClick = onCancel, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    ResonantButton(text = toggleLabel, filled = false, onClick = toggle, modifier = Modifier.weight(1f))
                }
            } else {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    ResonantButton(text = doneLabel, onClick = { onDone(text) })
                    Spacer(Modifier.height(8.dp))
                    Row {
                        ResonantButton(text = "Cancel", filled = false, onClick = onCancel, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        ResonantButton(text = toggleLabel, filled = false, onClick = toggle, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
