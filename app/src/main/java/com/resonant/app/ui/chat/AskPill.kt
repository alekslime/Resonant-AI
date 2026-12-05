package com.resonant.app.ui.chat

import com.resonant.app.ui.components.resonantClickable
import com.resonant.app.ui.theme.MinTouchTarget
import com.resonant.app.ui.theme.ResonantOnBar
import com.resonant.app.ui.theme.ResonantBar
import com.resonant.app.ui.theme.ResonantOnInk
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.resonant.app.ui.braille.BrailleInputDialog
import com.resonant.app.ui.home.MicIcon
import com.resonant.app.ui.theme.BrandInk
import com.resonant.app.ui.theme.MetropolisBlack

private val PillColor get() = ResonantBar
private val PillText get() = TextStyle(fontFamily = MetropolisBlack, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, color = ResonantOnBar)

/**
 * "Ask anything…" — type a question, or tap the mic to ask by voice (same path as tapping the
 * center of the screen). Lives outside the GestureSurface on purpose: the gesture detector
 * consumes touches, so a text field inside it could never be focused.
 */
@Composable
fun AskPill(
    listening: Boolean,
    onSubmit: (String) -> Unit,
    onMic: () -> Unit,
    modifier: Modifier = Modifier,
    onAddMaterial: (() -> Unit)? = null,
    /** Asked before the braille keyboard opens: false means it may not open right now, and the caller says why. Null hides the button. */
    onBraille: (() -> Boolean)? = null
) {
    var text by remember { mutableStateOf("") }
    var braille by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current

    fun submit() {
        val q = text.trim()
        if (q.isEmpty()) return
        text = ""
        focus.clearFocus()
        onSubmit(q)
    }

    Row(
        modifier = modifier
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .fillMaxWidth()
            .heightIn(min = 64.dp) // grows with the system font size
            .clip(RoundedCornerShape(percent = 50))
            .background(PillColor)
            .padding(start = 22.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (text.isEmpty()) Text(
                "Ask anything...",
                style = PillText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                textStyle = PillText,
                cursorBrush = SolidColor(ResonantOnBar),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { submit() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Type a question, then press send" }
            )
        }
        if (onBraille != null) {
            Box(
                Modifier
                    .size(MinTouchTarget)
                    .clip(CircleShape)
                    .semantics {
                        role = Role.Button
                        contentDescription = "Type in braille"
                    }
                    .resonantClickable { if (onBraille()) braille = true },
                contentAlignment = Alignment.Center
            ) {
                Text("\u283F", style = PillText.copy(fontSize = 30.sp))
            }
        }
        if (onAddMaterial != null) {
            Box(
                Modifier
                    .size(MinTouchTarget)
                    .clip(CircleShape)
                    .semantics {
                        role = Role.Button
                        contentDescription = "Add your own material"
                    }
                    .resonantClickable { onAddMaterial() },
                contentAlignment = Alignment.Center
            ) {
                Text("+", style = PillText.copy(fontSize = 32.sp))
            }
        }
        Box(
            Modifier
                .size(MinTouchTarget)
                .clip(CircleShape)
                .background(ResonantOnBar)
                .semantics {
                    role = Role.Button
                    contentDescription = if (listening) "Listening" else "Ask by voice"
                }
                .resonantClickable { onMic() },
            contentAlignment = Alignment.Center
        ) {
            MicIcon(tint = ResonantBar, modifier = Modifier.size(26.dp))
        }
    }
    if (braille) {
        BrailleInputDialog(
            label = "Your question for Resonant",
            initial = text,
            maxLength = 500,
            digitsOnly = false,
            doneLabel = "Send",
            onDone = { typed ->
                braille = false
                text = typed
                submit()
            },
            onCancel = { braille = false }
        )
    }
}
