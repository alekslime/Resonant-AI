package com.resonant.app.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.resonant.app.ResonantApp
import com.resonant.app.content.TeacherLessons
import com.resonant.app.content.TeacherSync
import com.resonant.app.core.LocalAudioManager
import com.resonant.app.core.LocalDebugState
import com.resonant.app.core.LocalHapticManager
import com.resonant.app.haptics.HapticPattern
import com.resonant.app.network.TeacherClient
import com.resonant.app.ui.components.ResonantButton
import com.resonant.app.ui.components.ResonantScaffold
import com.resonant.app.ui.components.ResonantTextField
import kotlinx.coroutines.launch

/**
 * Join a class with the code the teacher gives out. After that, lessons the teacher approves arrive
 * by themselves (see [TeacherSync]). Every result is spoken and felt, never only shown.
 */
@Composable
fun ClassSetupScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    val prefs = (context.applicationContext as ResonantApp).container.prefs
    val audio = LocalAudioManager.current
    val haptics = LocalHapticManager.current
    val debug = LocalDebugState.current
    val scope = rememberCoroutineScope()

    var joined by remember { mutableStateOf(TeacherSync.membership(context)) }
    var site by remember { mutableStateOf(TeacherSync.site(context)) }
    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf(prefs.userName.orEmpty()) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        debug.setScreen("Join a class")
    }

    ResonantScaffold(
        title = "Join a class",
        subtitle = joined?.let { "In ${it.className.ifBlank { "a class" }}" } ?: "Use the code from your teacher",
        onBack = onDone,
        backAnnouncement = "Back to Settings."
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            ResonantTextField(
                value = code,
                onValueChange = { code = it.filter(Char::isDigit).take(12) },
                label = "Class code",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Next),
                autoFocus = joined == null
            )
            Spacer(Modifier.height(12.dp))
            ResonantTextField(
                value = name,
                onValueChange = { name = it.take(40) },
                label = "Your name",
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions.Default
            )
            Spacer(Modifier.height(12.dp))
            ResonantTextField(
                value = site,
                onValueChange = { site = it.take(120) },
                label = "Teacher site address",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done)
            )
            Spacer(Modifier.height(20.dp))
            ResonantButton(text = if (joined == null) "Join class" else "Join another class", enabled = !busy, onClick = { })
        }
    }
}
