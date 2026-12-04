package com.resonant.app.ui.components

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.Indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.platform.LocalView
import com.resonant.app.gestures.ActiveGesturePreset
import com.resonant.app.gestures.GesturePreset

/**
 * Drop-in replacement for [clickable] on anything a finger can land on directly (list rows,
 * cards, buttons).
 *
 * With the TalkBack-style gesture preset a single touch only hears things and a double tap opens
 * them, the way TalkBack works. Without that, an item would open on the first tap while the middle
 * of the screen needs two, and a person who touches by chance would open things by accident.
 *
 * When a real screen reader is running it owns the touches and activates the item through the
 * semantics click action, so this behaves exactly like [clickable] then.
 */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.resonantClickable(
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val view = LocalView.current
    val screenReaderOn = remember(view) {
        val manager = view.context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        manager?.isTouchExplorationEnabled == true
    }
    val doubleTapToOpen = ActiveGesturePreset.current == GesturePreset.TALKBACK && !screenReaderOn
    when {
        doubleTapToOpen && interactionSource != null ->
            Modifier.combinedClickable(
                interactionSource = interactionSource,
                indication = indication,
                enabled = enabled,
                onDoubleClick = onClick,
                onClick = {}
            )
        doubleTapToOpen ->
            Modifier.combinedClickable(enabled = enabled, onDoubleClick = onClick, onClick = {})
        interactionSource != null ->
            Modifier.clickable(interactionSource = interactionSource, indication = indication, enabled = enabled, onClick = onClick)
        else ->
            Modifier.clickable(enabled = enabled, onClick = onClick)
    }
}
