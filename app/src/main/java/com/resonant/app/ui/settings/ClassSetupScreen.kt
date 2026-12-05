package com.resonant.app.ui.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.resonant.app.content.TeacherWork
import com.resonant.app.core.LocalAudioManager
import com.resonant.app.core.LocalDebugState
import com.resonant.app.core.LocalHapticManager
import com.resonant.app.haptics.HapticPattern
import com.resonant.app.network.TeacherClient
import com.resonant.app.ui.braille.BrailleInputDialog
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
    // Which field the braille keyboard is typing into: "code", "name", or null when it is closed.
    var braille by remember { mutableStateOf<String?>(null) }

    // Android 13 and newer ask before a notification can show. Asked once, right after joining.
    val notifyPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        audio.announce(
            if (granted) "Okay. You will get a notification when your teacher adds a lesson."
            else "No notifications. You will still hear new lessons when the app is open."
        )
    }

    LaunchedEffect(Unit) {
        debug.setScreen("Join a class")
        joined?.let { audio.announce("You are in ${it.className.ifBlank { "a class" }}.") }
    }

    fun join() {
        if (busy) return
        busy = true
        audio.announce("Joining your class.")
        scope.launch {
            try {
                val j = TeacherSync.join(context, site, code, name)
                joined = TeacherSync.membership(context)
                code = ""
                haptics.play(HapticPattern.CONFIRM)
                audio.announce("You joined ${j.className.ifBlank { "your class" }}. Lessons from your teacher will appear in My material, and quizzes in Quizzes.")
                val fresh = TeacherSync.sync(context)
                if (fresh.isNotEmpty()) audio.announce(TeacherLessons.announcement(fresh))
                if (Build.VERSION.SDK_INT >= 33 && !TeacherWork.canNotify(context)) {
                    notifyPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } catch (e: TeacherClient.TeacherException) {
                haptics.play(HapticPattern.ERROR)
                audio.announce(e.message ?: "Could not join the class.")
            } catch (e: Exception) {
                haptics.play(HapticPattern.ERROR)
                audio.announce("Could not join the class.")
            } finally {
                busy = false
            }
        }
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
            Spacer(Modifier.height(8.dp))
            ResonantButton(text = "Type the code in braille", filled = false, onClick = { braille = "code" })
            Spacer(Modifier.height(12.dp))
            ResonantTextField(
                value = name,
                onValueChange = { name = it.take(40) },
                label = "Your name",
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { join() })
            )
            Spacer(Modifier.height(8.dp))
            ResonantButton(text = "Type your name in braille", filled = false, onClick = { braille = "name" })
            Spacer(Modifier.height(12.dp))
            ResonantTextField(
                value = site,
                onValueChange = { site = it.take(120) },
                label = "Teacher site address",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done)
            )
            Spacer(Modifier.height(20.dp))
            ResonantButton(text = if (joined == null) "Join class" else "Join another class", enabled = !busy, onClick = { join() })
            if (joined != null) {
                Spacer(Modifier.height(12.dp))
                ResonantButton(
                    text = "Leave class",
                    filled = false,
                    onClick = {
                        TeacherSync.leave(context)
                        joined = null
                        haptics.play(HapticPattern.CONFIRM)
                        audio.announce("You left the class. Lessons you already have stay in My material.")
                    }
                )
            }
            braille?.let { field ->
                val isCode = field == "code"
                BrailleInputDialog(
                    label = if (isCode) "Class code" else "Your name",
                    initial = if (isCode) code else name,
                    maxLength = if (isCode) 12 else 40,
                    digitsOnly = isCode,
                    onDone = { typed ->
                        if (isCode) code = typed else name = typed
                        braille = null
                        audio.announce(if (isCode) "Code entered." else "Name entered.")
                    },
                    onCancel = { braille = null }
                )
            }
        }
    }
}
