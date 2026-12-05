package com.resonant.app.ui.chat

import com.resonant.app.ui.components.resonantClickable
import com.resonant.app.ui.theme.MinTouchTarget
import com.resonant.app.ui.theme.controlBorder
import com.resonant.app.ui.theme.ResonantOnBar
import com.resonant.app.ui.theme.ResonantBar
import com.resonant.app.ui.theme.ResonantOnInk
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.resonant.app.core.ResonantPrefs
import com.resonant.app.ui.home.SettingsIcon
import com.resonant.app.ui.theme.BrandInk
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.collectAsState
import com.resonant.app.ResonantApp
import com.resonant.app.livekit.LiveCommand
import com.resonant.app.livekit.LiveKitState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import androidx.compose.ui.Alignment
import com.resonant.app.ui.components.DotsPing
import com.resonant.app.ui.components.DotsState
import com.resonant.app.ui.components.enterStagger
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import com.resonant.app.ui.theme.ActiveMotion
import com.resonant.app.ui.components.FitText
import com.resonant.app.ui.components.ResonantDots
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.height
import androidx.core.content.ContextCompat
import com.resonant.app.content.ChatData
import com.resonant.app.content.ChatExchange
import com.resonant.app.content.ChatHistoryStore
import com.resonant.app.content.GeneratedQuizStore
import com.resonant.app.content.QuizGenerator
import com.resonant.app.content.QuizProgressStore
import com.resonant.app.content.LessonData
import com.resonant.app.content.LessonLibrary
import com.resonant.app.content.MaterialContext
import com.resonant.app.content.MaterialImporter
import com.resonant.app.content.MaterialStore
import com.resonant.app.content.OfflineAnswers
import com.resonant.app.content.SemanticUnit
import com.resonant.app.core.LocalAudioManager
import com.resonant.app.core.LocalDebugState
import com.resonant.app.core.LocalHapticManager
import com.resonant.app.gestures.InteractionZone
import com.resonant.app.gestures.ResonantGesture
import com.resonant.app.gestures.SwipeDirection
import com.resonant.app.haptics.HapticPattern
import com.resonant.app.network.ChatMessage
import com.resonant.app.network.CloudAiConfig
import com.resonant.app.network.OllamaClient
import com.resonant.app.network.OpenAiClient
import com.resonant.app.network.QuizAi
import androidx.compose.foundation.layout.heightIn
import com.resonant.app.ui.theme.controlShape
import com.resonant.app.phoneai.PhoneAi
import com.resonant.app.phoneai.PhoneAiSupport
import com.resonant.app.network.OllamaConfig
import com.resonant.app.network.checkOllamaConnection
import com.resonant.app.network.isServerUnavailable
import com.resonant.app.network.serverIsUsable
import com.resonant.app.network.serverNotice
import com.resonant.app.network.spokenErrorFor
import com.resonant.app.network.warmUpModel
import com.resonant.app.speech.SentenceChunker
import com.resonant.app.speech.SpeechInputManager
import com.resonant.app.speech.VoiceInputController
import com.resonant.app.ui.components.GestureSurface
import com.resonant.app.ui.components.ResonantScaffold
import com.resonant.app.ui.lessons.LessonsTopBar
import com.resonant.app.ui.theme.MetropolisBlack
import androidx.compose.foundation.layout.Spacer
import com.resonant.app.ui.theme.LocalResonantColors
import com.resonant.app.ui.theme.ScreenHorizontalPadding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private data class FlatChatUnit(val unit: SemanticUnit, val exchangeIndex: Int, val userText: String)

/** Gap between the soft "still working" pulses while waiting for the model's first sentence. */
private const val THINKING_TICK_MS = 2_000L

/** Live mode: how long to wait for the PC agent to join the room before saying it is missing. */
private const val AGENT_JOIN_TIMEOUT_MS = 12_000L

/** Every this-many ms of waiting, say so out loud as well — a pulse alone doesn't say "cancel is possible". */
private const val THINKING_SPOKEN_EVERY_MS = 10_000L

/**
 * A look at a server we already think is down, taken when a question is asked. Short on
 * purpose: a dead server should cost a couple of seconds, not the full connect timeout.
 */
private const val RECHECK_TIMEOUT_MS = 2_000

/** How long the check made on entry waits for the greeting to finish before it stays quiet. */
private const val NOTICE_WAIT_MS = 20_000L

/** Hold-to-talk: how long the mic stays open after the finger lifts, so the last word isn't cut. */
private const val HOLD_TAIL_MS = 300L

/** How long the Live intro waits for the agent to publish its computer name. */
private const val HOST_WAIT_MS = 1_000L

/** Size of the dots above the pill once a conversation has started. */
private val CHAT_DOTS_SIZE = 88.dp

@Composable
fun ChatScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onVoiceCommand: (LiveCommand) -> Unit = {},
    /** Opens a quiz made in this chat, in the same swipe screen as every other quiz. */
    onOpenQuiz: (String) -> Unit = {},
    liveMode: Boolean = false
) {
    val context = LocalContext.current
    // The own material opened last, if any: Chat answers from it.
    fun activeMaterial() = LessonLibrary.active(
        MaterialStore.forContext(context), ResonantPrefs(context).activeMaterialId
    )
    val audio = LocalAudioManager.current
    val haptics = LocalHapticManager.current
    val debug = LocalDebugState.current
    val colors = LocalResonantColors.current
    val scope = rememberCoroutineScope()

    // --- Live mode (LiveKit) -------------------------------------------------
    val liveKitManager = remember { (context.applicationContext as ResonantApp).liveKitManager }
    val liveKitState by liveKitManager.state.collectAsState()
    val liveMicOn by liveKitManager.micEnabled.collectAsState()
    val agentState by liveKitManager.agentState.collectAsState()
    val agentPresent by liveKitManager.agentPresent.collectAsState()
    val agentHost by liveKitManager.agentHost.collectAsState()
    var agentMissing by remember { mutableStateOf(false) }
    var liveIntroDone by remember { mutableStateOf(false) }
    var liveReviewing by remember { mutableStateOf(false) }
    val holdToTalk = remember { ResonantPrefs(context).liveHoldToTalk }
    var holdTalking by remember { mutableStateOf(false) }
    var holdJob by remember { mutableStateOf<Job?>(null) }
    var liveMicGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val liveMicLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> liveMicGranted = granted }
    LaunchedEffect(liveMode) {
        if (liveMode && !liveMicGranted) liveMicLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
    // Connect only once the mic is allowed (connect() enables the mic immediately).
    // Teardown runs on its own scope: this composition's scope is already cancelled
    // by the time onDispose fires, and a suspend disconnect() would be cancelled with it.
    DisposableEffect(liveMode, liveMicGranted) {
        if (!liveMode || !liveMicGranted) return@DisposableEffect onDispose {}
        val job = scope.launch { liveKitManager.connect("resonant-android", enableMicrophone = false) }
        onDispose {
            job.cancel()
            CoroutineScope(Dispatchers.Default + NonCancellable).launch {
                liveKitManager.disconnect()
            }
        }
    }
    // -------------------------------------------------------------------------

    val speech = remember { VoiceInputController(context, preload = !liveMode) }
    var alive by remember { mutableStateOf(true) }
    var requestJob by remember { mutableStateOf<Job?>(null) }
    var pendingTextJob by remember { mutableStateOf<Job?>(null) }
    // Bumped every time a request is cancelled or replaced. A cancelled request's
    // `finally` still runs later; comparing ids stops it from resetting the state of
    // the request (or the listening session) that superseded it.
    var requestId by remember { mutableIntStateOf(0) }
    DisposableEffect(Unit) {
        onDispose {
            alive = false
            speech.stopListening()
            speech.release() // frees the native Whisper model — nothing does this automatically
            PhoneAi.unload() // and the on-phone language model, if it was ever loaded
            requestJob?.cancel()
            audio.endStream()
        }
    }

    // Live mode: the microphone stays closed until the spoken intro has finished, otherwise the
    // PC agent would hear the app's own voice and answer it (same rule as "Listening." below).
    LaunchedEffect(liveMode, liveKitState) {
        if (!liveMode || liveIntroDone) return@LaunchedEffect
        when (val state = liveKitState) {
            LiveKitState.Connected -> {
                // "Connected" only means LiveKit answered. Wait for the PC agent to actually join.
                val late = withTimeoutOrNull(AGENT_JOIN_TIMEOUT_MS) {
                    liveKitManager.agentPresent.first { it }
                } == null
                if (late) {
                    agentMissing = true
                    haptics.play(HapticPattern.ERROR)
                    audio.announce(
                        "Your PC isn't responding. Check that the Resonant agent is running on your computer." +
                            if (PhoneAi.isReady(context)) " Or tap the center to talk on this phone." else ""
                    )
                    liveKitManager.agentPresent.first { it } // keep waiting; cancelled when we leave
                    agentMissing = false
                }
                liveIntroDone = true
                // The agent publishes its computer name a moment after it joins; an older agent never does.
                withTimeoutOrNull(HOST_WAIT_MS) { liveKitManager.agentHost.first { it.isNotEmpty() } }
                val host = liveKitManager.agentHost.value.replace('-', ' ').replace('_', ' ').trim()
                val pc = if (host.isEmpty()) "Your PC" else "Your PC, $host,"
                val to = if (host.isEmpty()) "" else " to $host"
                val intro = when {
                    holdToTalk && late -> "$pc is connected. Hold the center and talk."
                    holdToTalk -> "Live. Connected$to. Hold the center and talk."
                    late -> "$pc is connected. Just start talking. Tap the center to mute."
                    else -> "Live. Connected$to. Just start talking. Tap the center to mute."
                }
                audio.announce(intro) {
                    if (holdToTalk) return@announce
                    scope.launch {
                        if (!alive) return@launch
                        haptics.play(HapticPattern.LISTENING) // cue first, mic after: the beep isn't heard
                        delay(250)
                        if (alive) liveKitManager.setMicrophoneEnabled(true)
                    }
                }
            }
            is LiveKitState.Error -> {
                liveIntroDone = true
                haptics.play(HapticPattern.ERROR)
                audio.announce(state.spoken + if (PhoneAi.isReady(context)) " Tap the center to talk on this phone." else "")
            }
            else -> {}
        }
    }

    // The PC went away (or came back) after we were up and running.
    LaunchedEffect(liveMode, liveIntroDone, agentPresent) {
        if (!liveMode || !liveIntroDone || liveKitState != LiveKitState.Connected) return@LaunchedEffect
        if (!agentPresent) {
            delay(3_000) // ride out a blip
            agentMissing = true
            haptics.play(HapticPattern.ERROR)
            audio.announce("Lost connection to your PC.")
        } else if (agentMissing) {
            agentMissing = false
            // Vibration only: the mic is open and the agent is listening again.
            haptics.play(HapticPattern.CONFIRM, withSound = false)
        }
    }

    // Eyes-free feedback that follows what the PC agent is doing. Vibration only (withSound = false):
    // the mic is open, and the agent must never hear the app's own cues.
    var prevAgentState by remember { mutableStateOf("") }
    LaunchedEffect(liveMode, agentState) {
        if (!liveMode) return@LaunchedEffect
        val prev = prevAgentState
        prevAgentState = agentState
        when {
            agentState == "speaking" -> haptics.play(HapticPattern.SELECT, withSound = false)
            agentState == "listening" && prev == "speaking" ->
                haptics.play(HapticPattern.LISTENING, withSound = false) // your turn
            agentState == "thinking" -> {
                haptics.play(HapticPattern.THINKING, withSound = false)
                while (true) {
                    delay(THINKING_TICK_MS)
                    haptics.play(HapticPattern.THINKING, withSound = false)
                }
            }
        }
    }

    var exchanges by remember { mutableStateOf<List<ChatExchange>>(emptyList()) }
    var flatIndex by remember { mutableIntStateOf(0) }
    var lastExchangeIndex by remember { mutableIntStateOf(0) }
    var listening by remember { mutableStateOf(false) }  // microphone open
    var thinking by remember { mutableStateOf(false) }   // question sent, no sentence back yet
    var statusText by remember { mutableStateOf("") }
    var micPermanentlyDenied by remember { mutableStateOf(false) }
    // Separate from `exchanges.isEmpty()` on purpose: persisted history from a
    // previous session means `exchanges` is non-empty from the moment this
    // screen opens, but the server-down notice below should still fire on a
    // fresh open where nothing has been asked *this* session yet.
    var askedThisSession by remember { mutableStateOf(false) }
    // What we last learned about the AI server: null = not known yet, false = unusable, so
    // questions go to the lessons (after a quick look), true = fine.
    var serverUp by remember { mutableStateOf<Boolean?>(null) }
    // Set by Live (a command from the agent) when someone asks to be tested; see makeQuiz.
    var quizTrigger by remember { mutableStateOf<String?>(null) }

    fun flatten(list: List<ChatExchange>): List<FlatChatUnit> =
        list.flatMapIndexed { ei, exchange ->
            exchange.assistantChunks.map { FlatChatUnit(it, ei, exchange.userText) }
        }

    // Spoken commands from the agent ("open the lessons") move the app.
    LaunchedEffect(liveMode) {
        if (!liveMode) return@LaunchedEffect
        liveKitManager.commands.collect { cmd ->
            // "Test me": the agent hears it, says so, and asks the phone to make the quiz
            // ({"do":"quiz","to":"generate","id":"<what was said>"}). See agent/voice_commands.py.
            if (cmd.action == "quiz" && cmd.target == "generate") quizTrigger = cmd.id.ifBlank { "test me" } else onVoiceCommand(cmd)
        }
    }

    // Live mode: captions from the PC agent become normal Chat exchanges, so they show on screen
    // as she speaks and are saved to the same history the old Chat used. No speech is queued here:
    // the agent's own voice is already playing, and the app's TTS must stay quiet with the mic open.
    LaunchedEffect(liveMode) {
        if (!liveMode) return@LaunchedEffect
        var pendingUser: String? = null
        var open = false
        liveKitManager.captions.collect { cap ->
            when (cap.role) {
                "user" -> {
                    pendingUser = cap.text
                    open = false
                }
                "assistant" -> {
                    if (!open) {
                        val idx = exchanges.size
                        exchanges = exchanges + ChatExchange(
                            pendingUser ?: "",
                            listOf(SemanticUnit("e${idx}u0", cap.text))
                        )
                        pendingUser = null
                        open = true
                    } else {
                        val last = exchanges.last()
                        val unit = SemanticUnit(
                            "e${exchanges.lastIndex}u${last.assistantChunks.size}",
                            cap.text
                        )
                        exchanges = exchanges.dropLast(1) + last.copy(assistantChunks = last.assistantChunks + unit)
                    }
                    val f = flatten(exchanges)
                    flatIndex = f.lastIndex
                    lastExchangeIndex = f.last().exchangeIndex
                }
                "done" -> if (open) {
                    open = false
                    val snapshot = exchanges
                    scope.launch(Dispatchers.IO) { ChatHistoryStore.save(context, snapshot) }
                }
            }
        }
    }

    fun resetBusy() {
        listening = false
        thinking = false
        statusText = ""
    }

    fun handleError(message: String) {
        resetBusy()
        haptics.play(HapticPattern.ERROR)
        audio.announce(message)
    }

    /** Stop waiting for (or streaming) an answer. Safe to call when nothing is in flight. */
    fun cancelRequest() {
        requestId++
        requestJob?.cancel()
        requestJob = null
        audio.endStream()
        thinking = false
        statusText = ""
    }

    // Eyes-free rule: with the live mic open the app must not speak (the agent would answer it),
    // so a problem is a buzz then, and said out loud otherwise.
    fun quizProblem(spoken: String) {
        if (liveMode && liveMicOn) {
            resetBusy()
            haptics.play(HapticPattern.ERROR)
        } else {
            handleError(spoken)
        }
    }

    // "Test me" / "me testo": make a quiz from the open lesson (or, with none open, from what was just
    // talked about), save it so it is first in Quizzes, and offer it here. It then plays in the same
    // swipe screen as every other quiz. Cancels like a question does: tap the center.
    fun makeQuiz(userText: String) {
        cancelRequest()
        askedThisSession = true
        val myId = requestId
        thinking = true
        statusText = "Making a quiz…"
        requestJob = scope.launch {
            val ticker = launch {
                var waited = 0L
                while (true) {
                    delay(THINKING_TICK_MS)
                    waited += THINKING_TICK_MS
                    if (waited % THINKING_SPOKEN_EVERY_MS == 0L && !(liveMode && liveMicOn)) {
                        audio.announce("Still making your quiz. Tap the center to cancel.")
                    } else {
                        haptics.play(HapticPattern.THINKING)
                    }
                }
            }
            try {
                val lesson = activeMaterial()
                val material = if (lesson != null) {
                    MaterialContext.text(lesson, MaterialContext.CLOUD_MAX_CHARS)
                } else {
                    exchanges.takeLast(6).joinToString(" ") { ex ->
                        ex.userText + " " + ex.assistantChunks.joinToString(" ") { it.text }
                    }.trim()
                }
                if (material.isBlank()) {
                    quizProblem("Tell me what to quiz you on, or open a lesson first. Then say test me.")
                    return@launch
                }
                val quizId = "quiz_gen_${System.currentTimeMillis()}"
                val quiz = withContext(Dispatchers.IO) { QuizAi.generate(context, material, userText, quizId) }
                if (requestId != myId) return@launch
                if (quiz == null) {
                    quizProblem("I couldn't make a quiz right now. Tap the center to try again.")
                    return@launch
                }
                withContext(Dispatchers.IO) { GeneratedQuizStore.add(context, quiz) }
                if (requestId != myId) return@launch

                val unit = SemanticUnit("e${exchanges.size}u0", QuizGenerator.readyMessage(quiz))
                exchanges = exchanges + ChatExchange(userText, listOf(unit), quizId = quiz.id)
                val f = flatten(exchanges)
                flatIndex = f.lastIndex
                lastExchangeIndex = f.last().exchangeIndex
                thinking = false
                statusText = ""
                // Live with the mic open: anything the app says would be heard by the agent, so a buzz instead.
                if (liveMode && liveMicOn) {
                    haptics.play(HapticPattern.CONFIRM)
                } else {
                    audio.setQueue(
                        f.map { it.unit },
                        startIndex = f.lastIndex,
                        autoAdvance = true,
                        queueBehindAnnouncement = true
                    )
                }
                val snapshot = exchanges
                scope.launch(Dispatchers.IO) { ChatHistoryStore.save(context, snapshot) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (requestId == myId) {
                    Log.w("ResonantChat", "Making a quiz failed", e)
                    quizProblem("I couldn't make a quiz right now. Tap the center to try again.")
                }
            } finally {
                ticker.cancel()
                if (requestId == myId) {
                    thinking = false
                    statusText = ""
                }
            }
        }
    }

    LaunchedEffect(quizTrigger) {
        val request = quizTrigger ?: return@LaunchedEffect
        quizTrigger = null
        makeQuiz(request)
    }

    fun askModel(userText: String) {
        if (QuizGenerator.isQuizRequest(userText)) {
            makeQuiz(userText)
            return
        }
        cancelRequest()
        askedThisSession = true
        val myId = requestId
        thinking = true
        statusText = "Thinking…"

        requestJob = scope.launch {
            // Silence reads as a frozen app to someone who can't see "Thinking…". Pulse
            // softly, and every so often say so — including that a tap will cancel.
            val ticker = launch {
                var waited = 0L
                while (true) {
                    delay(THINKING_TICK_MS)
                    waited += THINKING_TICK_MS
                    if (waited % THINKING_SPOKEN_EVERY_MS == 0L) {
                        audio.announce("Still thinking. Tap the center to cancel.")
                    } else {
                        haptics.play(HapticPattern.THINKING)
                    }
                }
            }

            val history = buildList {
                add(ChatMessage("system", MaterialContext.systemPrompt(ChatData.systemPrompt, activeMaterial())))
                // Same cap ChatHistoryStore saves with — sending unbounded history to the
                // model isn't new to this feature, but persistence makes it far more likely
                // to actually be hit (a demo session was never going to run 20+ exchanges).
                exchanges.takeLast(ChatHistoryStore.MAX_EXCHANGES).forEach { ex ->
                    add(ChatMessage("user", ex.userText))
                    add(ChatMessage("assistant", ex.assistantChunks.joinToString(" ") { it.text }))
                }
                add(ChatMessage("user", userText))
            }

            val chunker = SentenceChunker()
            var sentenceCount = 0

            // Speak the first sentence as soon as it exists; append the rest as they land.
            fun onSentence(sentence: String) {
                if (sentenceCount == 0) {
                    ticker.cancel()
                    thinking = false
                    statusText = ""
                    val exchangeIndex = exchanges.size
                    val unit = SemanticUnit("e${exchangeIndex}u0", sentence)
                    exchanges = exchanges + ChatExchange(userText, listOf(unit))
                    val flat = flatten(exchanges)
                    // Queued behind "You said … Thinking." rather than cutting it off.
                    audio.setQueue(
                        flat.map { it.unit },
                        startIndex = flat.size - 1,
                        autoAdvance = true,
                        queueBehindAnnouncement = true
                    )
                } else {
                    val last = exchanges.last()
                    val unit = SemanticUnit("e${exchanges.lastIndex}u$sentenceCount", sentence)
                    exchanges = exchanges.dropLast(1) + last.copy(assistantChunks = last.assistantChunks + unit)
                    audio.appendUnits(listOf(unit))
                }
                sentenceCount++
            }

            // When the AI server can't answer, the lesson text does: a degraded demo, not a dead one.
            fun answerFromLessons() {
                val lessons = listOfNotNull(activeMaterial()) + LessonData.allLessons
                OfflineAnswers.answer(userText, lessons).sentences.forEach { onSentence(it) }
            }

            // The cloud model first (Meta Model API): it needs no PC and can hold a whole chapter. True if it said
            // anything; otherwise the next one tries, as before.
            suspend fun answerFromCloud(): Boolean {
                if (!CloudAiConfig.usable) return false
                val cloudHistory = history.toMutableList()
                if (cloudHistory.isNotEmpty() && cloudHistory[0].role == "system") {
                    cloudHistory[0] = ChatMessage(
                        "system",
                        MaterialContext.systemPrompt(ChatData.systemPrompt, activeMaterial(), MaterialContext.CLOUD_MAX_CHARS)
                    )
                }
                val cloudChunker = SentenceChunker()
                try {
                    OpenAiClient.chatStream(cloudHistory).collect { delta ->
                        cloudChunker.feed(delta).forEach { onSentence(it) }
                    }
                    cloudChunker.flush()?.let { onSentence(it) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w("ResonantChat", "Cloud AI failed, trying the next one", e)
                    if (sentenceCount > 0) cloudChunker.flush()?.let { onSentence(it) }
                }
                return sentenceCount > 0
            }

            // No PC to answer: the language model on this phone, if it has been downloaded, then the
            // lesson text. Only if the phone model has said nothing yet does the lesson text step in.
            suspend fun answerOnPhone() {
                if (PhoneAi.isReady(context)) {
                    val phoneChunker = SentenceChunker()
                    try {
                        PhoneAi.chatStream(context, history).collect { delta ->
                            phoneChunker.feed(delta).forEach { onSentence(it) }
                        }
                        phoneChunker.flush()?.let { onSentence(it) }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.w("ResonantChat", "On-phone AI failed", e)
                        phoneChunker.flush()?.let { onSentence(it) }
                        if (sentenceCount > 0) return // it had started answering: keep that, don't add lesson text after it
                    }
                    if (sentenceCount > 0) return
                }
                answerFromLessons()
            }

            suspend fun serverCameBack(): Boolean {
                val check = checkOllamaConnection(OllamaConfig.BASE_URL, OllamaConfig.MODEL, RECHECK_TIMEOUT_MS)
                val usable = serverIsUsable(check)
                if (usable) serverUp = true
                return usable
            }

            audio.beginStream()
            try {
                // We already believe the server is down (the check made when Chat opened, or an
                // earlier failure). Take a quick look instead of waiting out a long connect
                // timeout for an answer that is probably not coming.
                // No server was ever set up (the build default is the emulator's address): do not
                // wait out a connect timeout for a PC that does not exist.
                val noPc = PhoneAiSupport.noServerConfigured(OllamaConfig.BASE_URL) && PhoneAi.isReady(context)
                val cloudAnswered = answerFromCloud()
                val skipNetwork = cloudAnswered || noPc || (serverUp == false && !serverCameBack())
                if (skipNetwork) {
                    if (!cloudAnswered) answerOnPhone()
                } else {
                    try {
                        OllamaClient.chatStream(history).collect { delta ->
                            chunker.feed(delta).forEach { onSentence(it) }
                        }
                        chunker.flush()?.let { onSentence(it) }
                        if (sentenceCount == 0) handleError("The AI didn't reply. Tap the center to try again.")
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        // Nothing has been said yet and the server can't serve us: answer from the
                        // lessons instead of only reporting the failure.
                        if (sentenceCount == 0 && isServerUnavailable(e) && requestId == myId) {
                            Log.w("ResonantChat", "AI server unavailable, answering from the lessons", e)
                            serverUp = false
                            answerOnPhone()
                        } else {
                            throw e
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (requestId == myId) {
                    // The exception's own text can be an HTTP body or a raw socket error:
                    // log that, and speak something a person can act on.
                    Log.w("ResonantChat", "Chat request failed", e)
                    // It broke part-way through an answer. Next question looks before it leaps.
                    if (isServerUnavailable(e)) serverUp = false
                    handleError(spokenErrorFor(e))
                }
            } finally {
                ticker.cancel()
                if (requestId == myId) {
                    audio.endStream()
                    thinking = false
                    statusText = ""
                    if (sentenceCount > 0) {
                        // Snapshot now: `exchanges` is a val capture below, but this closure
                        // runs on Dispatchers.IO later, by which point a *new* question could
                        // already be in flight and have changed it again.
                        val snapshot = exchanges
                        scope.launch(Dispatchers.IO) { ChatHistoryStore.save(context, snapshot) }
                    }
                }
            }
        }
    }

    fun startListening() {
        // Barge-in: a new question interrupts any answer still streaming or speaking.
        cancelRequest()
        audio.stop()
        listening = true
        statusText = "Listening…"
        haptics.play(HapticPattern.LISTENING)
        // The microphone opens only AFTER "Listening." has finished. Started together,
        // the recognizer can pick up the app's own voice as the user's question.
        audio.announce("Listening.") {
            if (alive && listening) {
                speech.startListening(
                    onOutcome = { outcome ->
                        listening = false
                        when (outcome) {
                            is SpeechInputManager.Outcome.Success -> {
                                haptics.play(HapticPattern.CONFIRM)
                                // One announcement, not two: a second announce() would flush this one,
                                // and the reply's first sentence is queued behind it (see askModel).
                                audio.announce("You said: ${outcome.text}. Thinking.")
                                askModel(outcome.text)
                            }
                            is SpeechInputManager.Outcome.Error -> handleError(outcome.message)
                        }
                    },
                    onStatus = { status, onSpoken ->
                        // Same reasoning as "Listening." above: the mic must not
                        // open until this has actually finished being spoken, or
                        // Whisper would transcribe this announcement itself.
                        if (alive && listening) audio.announce(status, onSpoken) else onSpoken()
                    }
                )
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startListening()
        } else {
            val activity = context as? Activity
            val canAskAgain = activity == null ||
                ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.RECORD_AUDIO)
            if (canAskAgain) {
                handleError("Microphone permission is needed to ask a question.")
            } else {
                // "Don't ask again" was chosen (or the system otherwise won't
                // show the dialog anymore) — re-requesting from here on would
                // silently no-op forever with no way out. Route future taps to
                // the app's Settings page instead of repeating a dead end.
                micPermanentlyDenied = true
                handleError("Microphone permission was denied. Tap center again to open Settings and allow it.")
            }
        }
    }

    // Typed question from the pill. Same barge-in as voice: it interrupts anything in flight.
    fun askTypedOnPhone(question: String) {
        speech.stopListening()
        listening = false
        cancelRequest()
        audio.stop()
        haptics.play(HapticPattern.CONFIRM)
        audio.announce("Thinking.")
        askModel(question)
    }

    fun askTyped(question: String) {
        // Live: the PC agent answers in its own voice. If it has not joined yet, wait for it;
        // only if it never comes does the phone answer.
        if (liveMode && !agentMissing && liveKitState !is LiveKitState.Error) {
            pendingTextJob?.cancel()
            audio.stop()
            haptics.play(HapticPattern.CONFIRM, withSound = false)
            pendingTextJob = scope.launch {
                val ready = withTimeoutOrNull(AGENT_JOIN_TIMEOUT_MS) {
                    liveKitManager.agentState.first { it.isNotEmpty() }
                } != null
                if (ready && liveKitManager.sendText(question)) return@launch
                askTypedOnPhone(question)
            }
            return
        }
        askTypedOnPhone(question)
    }

    // Add material from Chat: pick a file, save it as a lesson, make it this chat's material, then
    // have Resonant explain it. The live mic is closed first, so the app never talks over it.
    val pickMaterial = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) {
            audio.announce("Nothing was added.")
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            MaterialImporter.startMessage(context.contentResolver.getType(uri))?.let { audio.announce(it) }
            val result = withContext(Dispatchers.IO) {
                MaterialImporter.fromUri(context, MaterialStore.forContext(context), uri)
            }
            if (result is MaterialImporter.Result.Saved) {
                ResonantPrefs(context).activeMaterialId = result.entry.id
                haptics.play(HapticPattern.CONFIRM)
                if (liveMode) liveKitManager.sendMaterial()
                askTyped("I just added my own material, called ${result.entry.title}. Give me a short overview of it, in your own words.")
            } else {
                haptics.play(HapticPattern.ERROR)
                audio.announce(MaterialImporter.message(result))
            }
        }
    }

    fun startAddMaterial() {
        val micWasOpen = liveMode && liveMicOn
        if (micWasOpen) scope.launch { liveKitManager.setMicrophoneEnabled(false) }
        haptics.play(HapticPattern.SELECT, withSound = !micWasOpen)
        pickMaterial.launch(arrayOf("text/*", "application/pdf", "image/*", "application/octet-stream"))
    }

    fun toggleLiveMic() {
        if (liveKitState != LiveKitState.Connected) {
            audio.announce("Not connected yet.")
            return
        }
        if (agentMissing) {
            audio.announce("Your PC isn't connected.")
            return
        }
        // While she is thinking or talking, a tap means "stop". Cue only, no speech: the mic is open.
        if (agentState == "thinking" || agentState == "speaking") {
            liveKitManager.interruptAgent()
            haptics.play(HapticPattern.CONFIRM)
            return
        }
        if (liveMicOn) {
            scope.launch { liveKitManager.setMicrophoneEnabled(false) }
            haptics.play(HapticPattern.BACK)
            audio.announce("Microphone off. Tap the center to talk again.")
        } else {
            haptics.play(HapticPattern.LISTENING)
            if (liveReviewing) {
                liveReviewing = false
                audio.stop()
                audio.setQueue(emptyList())
            }
            // Open the mic only after this has been spoken, so it isn't picked up.
            audio.announce("Microphone on.") {
                scope.launch { if (alive) liveKitManager.setMicrophoneEnabled(true) }
            }
        }
    }

    fun liveReview(direction: SwipeDirection) {
        val busy = holdTalking || agentState == "thinking" || agentState == "speaking" || agentState == "transcribing"
        if (!liveIntroDone || agentMissing || liveKitState != LiveKitState.Connected || busy) {
            haptics.play(HapticPattern.EDGE)
            return
        }
        if (liveReviewing) {
            when (direction) {
                SwipeDirection.UP -> haptics.play(if (audio.next()) HapticPattern.NEXT else HapticPattern.EDGE)
                SwipeDirection.DOWN -> haptics.play(if (audio.previous()) HapticPattern.PREVIOUS else HapticPattern.EDGE)
                else -> {}
            }
            return
        }
        val units = flatten(exchanges).map { it.unit }
        if (units.isEmpty()) {
            haptics.play(HapticPattern.EDGE)
            return
        }
        liveReviewing = true
        scope.launch {
            liveKitManager.setMicrophoneEnabled(false)
            if (!alive || !liveReviewing) return@launch
            haptics.play(HapticPattern.BACK)
            audio.setQueue(units, startIndex = units.lastIndex)
        }
    }

    // Hold-to-talk. The mic is closed except while the centre is held. Cue first, mic after, so the
    // agent never hears the cue; the agent is told when the turn starts and ends, because a muted
    // mic sends no silence for it to detect.
    fun startHoldTalk() {
        if (liveKitState != LiveKitState.Connected || !liveIntroDone) {
            haptics.play(HapticPattern.EDGE)
            return
        }
        if (agentMissing) {
            haptics.play(HapticPattern.ERROR)
            return
        }
        if (agentState == "transcribing" || agentState == "thinking" || agentState == "speaking") {
            haptics.play(HapticPattern.EDGE)
            return
        }
        if (liveReviewing) {
            liveReviewing = false
            audio.stop()
            audio.setQueue(emptyList())
        }
        holdTalking = true
        haptics.play(HapticPattern.LISTENING)
        holdJob = scope.launch {
            delay(250)
            if (!alive || !holdTalking) return@launch
            liveKitManager.setMicrophoneEnabled(true)
            if (holdTalking) liveKitManager.pushToTalk(true)
        }
    }

    fun endHoldTalk() {
        if (!holdTalking) return
        holdTalking = false
        val startJob = holdJob
        holdJob = scope.launch {
            startJob?.join()
            delay(HOLD_TAIL_MS) // let the last word finish before the mic closes
            if (holdTalking) return@launch // held again straight away: that turn owns the mic
            liveKitManager.pushToTalk(false)
            liveKitManager.setMicrophoneEnabled(false)
            if (alive) haptics.play(HapticPattern.CONFIRM)
        }
    }

    fun holdModeTapped() {
        if (liveKitState != LiveKitState.Connected) {
            audio.announce("Not connected yet.")
            return
        }
        if (agentMissing) {
            audio.announce("Your PC isn't connected.")
            return
        }
        if (agentState == "thinking" || agentState == "speaking") {
            liveKitManager.interruptAgent()
            haptics.play(HapticPattern.CONFIRM)
            return
        }
        if (liveReviewing) {
            liveReviewing = false
            audio.stop()
            audio.setQueue(emptyList())
        }
        audio.announce("Hold the center to talk.")
    }

    // No PC agent to talk to (it never joined, went away, or there is no internet for LiveKit):
    // the phone listens itself with its own speech recognition and answers with its own AI.
    fun phoneVoiceNow() = liveMode && (agentMissing || liveKitState is LiveKitState.Error)

    fun onAskTapped() {
        if (liveMode && !phoneVoiceNow()) { if (holdToTalk) holdModeTapped() else toggleLiveMic(); return }
        // The live microphone and the phone's recognizer must not both want the mic.
        if (liveMode && liveMicOn) scope.launch { liveKitManager.setMicrophoneEnabled(false) }
        // A tap while waiting for the model cancels the wait — otherwise the only
        // way out of a slow or hung request would be sitting through the timeout.
        if (thinking) {
            cancelRequest()
            haptics.play(HapticPattern.BACK)
            audio.announce("Cancelled. Tap the center to ask again.")
            return
        }
        if (listening) return
        if (micPermanentlyDenied) {
            audio.announce("Opening settings. Turn on the microphone permission for Resonant.")
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
            context.startActivity(intent)
            return
        }
        val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (hasMic) startListening() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    LaunchedEffect(Unit) {
        debug.setScreen("AI Chat")
        val loaded = withContext(Dispatchers.IO) { ChatHistoryStore.load(context) }
        exchanges = loaded
        val loadedFlat = flatten(loaded)
        if (loadedFlat.isNotEmpty()) {
            lastExchangeIndex = loadedFlat.last().exchangeIndex
            flatIndex = loadedFlat.lastIndex
        }

        // Start from an empty queue. AudioManager is shared by every screen, so without
        // this next/previous/repeat here would walk the previous screen's items (Home's
        // menu) until the loaded history (or the first reply) is put in its place below.
        audio.setQueue(emptyList(), autoAdvance = true)
        val greetingDone = CompletableDeferred<Unit>()
        val greetingText = if (loaded.isEmpty()) {
            ChatData.greeting
        } else {
            val n = loaded.size
            "Ask Resonant. You have $n previous ${if (n == 1) "exchange" else "exchanges"} from " +
                "before. Swipe up or down to review them, or tap center to ask something new."
        }
        if (liveMode) greetingDone.complete(Unit) else audio.announce(greetingText) { greetingDone.complete(Unit) }

        if (loadedFlat.isNotEmpty() && !liveMode) {
            // Queued behind the greeting rather than cutting it off — same idiom askModel's
            // onSentence uses for "You said … Thinking." followed by the actual reply.
            audio.setQueue(
                loadedFlat.map { it.unit },
                startIndex = loadedFlat.lastIndex,
                autoAdvance = true,
                queueBehindAnnouncement = true
            )
        }

        // Find out now, not after someone has asked a question and waited, whether the server is
        // usable. If it is, load the model in the background so the first answer isn't the slow
        // one; if not, say so once and answer from the lessons instead.
        if (!liveMode) launch {
            val check = checkOllamaConnection(OllamaConfig.BASE_URL, OllamaConfig.MODEL)
            if (serverIsUsable(check)) {
                serverUp = true
                warmUpModel(OllamaConfig.BASE_URL, OllamaConfig.MODEL)
            } else {
                serverUp = false
                // Never talk over the greeting, and stay quiet if the person has already begun.
                withTimeoutOrNull(NOTICE_WAIT_MS) { greetingDone.await() }
                if (alive && !askedThisSession && !listening && !thinking) {
                    audio.announce(serverNotice(check))
                }
            }
        }

        audio.index.collect { idx ->
            val flat = flatten(exchanges)
            flatIndex = idx.coerceIn(0, (flat.size - 1).coerceAtLeast(0))
            val exchange = flat.getOrNull(flatIndex)?.exchangeIndex ?: 0
            if (exchange != lastExchangeIndex) {
                haptics.play(HapticPattern.SECTION_CHANGE)
                lastExchangeIndex = exchange
            }
        }
    }

    val flat = flatten(exchanges)
    val current = flat.getOrNull(flatIndex)
    val currentQuizId = exchanges.getOrNull(current?.exchangeIndex ?: exchanges.lastIndex)?.quizId

    fun openCurrentQuiz() {
        val id = currentQuizId ?: return
        scope.launch {
            val quiz = withContext(Dispatchers.IO) { GeneratedQuizStore.find(context, id) }
            if (quiz == null) {
                quizProblem("That quiz is no longer available.")
                return@launch
            }
            QuizProgressStore.markInProgress(context, quiz.id, quiz.questions.size)
            haptics.play(HapticPattern.SELECT)
            if (!(liveMode && liveMicOn)) audio.announce("Opening ${quiz.title}.")
            onOpenQuiz(quiz.id)
        }
    }
    val unitSpeaking by audio.isSpeaking.collectAsState()
    val announcing by audio.isAnnouncing.collectAsState()
    val audioSpeaking = unitSpeaking || announcing // Resonant is talking: a reply, or the app itself
    // Hold "speaking" briefly so the gap between two sentences doesn't flick the dots to idle.
    var speakingHold by remember { mutableStateOf(false) }
    LaunchedEffect(audioSpeaking) {
        if (audioSpeaking) speakingHold = true else { delay(600); speakingHold = false }
    }
    val whisperTranscribing by speech.whisperTranscribing.collectAsState()
    val fallbackTranscribing by speech.fallbackTranscribing.collectAsState()
    val transcribing = whisperTranscribing || fallbackTranscribing
    val realDotsState = if (liveMode) when {
        // Live: until the PC agent reports its own state (roadmap #1), follow what the phone knows.
        liveKitState is LiveKitState.Error || agentMissing -> DotsState.Offline
        liveKitState != LiveKitState.Connected -> DotsState.Thinking
        !liveMicOn -> DotsState.Idle
        agentState == "transcribing" -> DotsState.Transcribing
        agentState == "thinking" -> DotsState.Thinking
        agentState == "speaking" -> DotsState.Speaking
        else -> DotsState.Listening
    } else when {
        listening && transcribing -> DotsState.Transcribing
        listening -> DotsState.Listening
        thinking -> DotsState.Thinking
        speakingHold -> DotsState.Speaking
        else -> if (serverUp == false) DotsState.Offline else DotsState.Idle
    }
    // Debug > "Dots preview" can force any state (and a level) to check each animation.
    val dotsPreview by debug.dotsPreview.collectAsState()
    val forcedName by debug.dotsForced.collectAsState()
    val forcedLevel by debug.dotsLevel.collectAsState()
    val dotsState = forcedName?.let { n -> DotsState.values().firstOrNull { it.name == n } } ?: realDotsState

    val userName = remember { ResonantPrefs(context).userName?.takeIf { it.isNotBlank() } }

    val hero = exchanges.isEmpty()
    // Loudness for the dots: the mic while listening, the voice while speaking. Shared by the big
    // dots on the empty chat and the small ones above the pill during a conversation.
    val dotsLevel: () -> Float = {
        when {
            forcedName != null -> forcedLevel ?: -1f // -1 = simulated
            dotsState == DotsState.Listening -> speech.micLevel()
            else -> audio.speechLevel()
        }
    }
    // Live status. ResonantScaffold ignores `subtitle` whenever a custom header is
    // supplied (i.e. once there is chat history), so the status is also drawn in chatHeader.
    val liveStatusBase: String? = if (liveMode) {
        when {
            !liveMicGranted -> "Live · Microphone needed"
            else -> when (val live = liveKitState) {
                LiveKitState.Disconnected -> "Live · Disconnected"
                LiveKitState.Connecting -> "Live · Connecting…"
                LiveKitState.Connected -> when {
                    agentMissing -> "Live · PC not responding"
                    !liveIntroDone -> "Live · Connecting to your PC…"
                    !liveMicOn -> when {
                        holdToTalk && liveReviewing -> "Live · Reviewing, hold center to talk"
                        holdToTalk -> "Live · Hold center to talk"
                        liveReviewing -> "Live · Reviewing, tap center to talk"
                        else -> "Live · Muted"
                    }
                    agentState == "thinking" -> "Live · Thinking"
                    agentState == "speaking" -> "Live · Speaking, tap to stop"
                    else -> "Live · Listening"
                }
                is LiveKitState.Error -> "Live · ${live.short}"
            }
        }
    } else null
    val liveStatus: String? =
        if (liveStatusBase != null && agentHost.isNotEmpty() && liveKitState == LiveKitState.Connected && !agentMissing)
            "$liveStatusBase · $agentHost"
        else liveStatusBase
    val chatHeader: @Composable () -> Unit = {
        LessonsTopBar(
            onBack = onBack,
            title = "Chat",
            backAnnouncement = "Back to Home.",
            onSettings = onOpenSettings
        )
        if (liveStatus != null) {
            Text(
                text = liveStatus,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 15.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold
                ),
                color = colors.text,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
            )
        }
    }

    ResonantScaffold(
        title = "Resonant",
        subtitle = liveStatus ?: when {
            thinking -> "Tap center to cancel"
            exchanges.isEmpty() -> "Chat"
            else -> "Exchange ${(current?.exchangeIndex ?: 0) + 1} of ${exchanges.size}"
        },
        // Conversation view (Figma "chat 3"): back pill + settings circle, titled "Chat".
        header = if (hero) null else chatHeader,
        trailing = {
            Box(
                Modifier
                    .size(MinTouchTarget)
                    .clip(CircleShape)
                    .background(ResonantBar)
                    .controlBorder(CircleShape)
                    .semantics { role = Role.Button; contentDescription = "Settings" }
                    .resonantClickable { onOpenSettings() },
                contentAlignment = Alignment.Center
            ) { SettingsIcon(tint = ResonantOnBar, modifier = Modifier.size(24.dp)) }
        },
        bottomBar = {
            Column {
                if (dotsPreview) DotsDebugPanel(
                    forced = forcedName,
                    level = forcedLevel,
                    onForce = { debug.forceDots(it) },
                    onLevel = { debug.setDotsLevel(it) }
                )
                // During a conversation the dots stay alive above the pill: listening, thinking,
                // speaking, offline. (On the empty chat the big ones above show the same thing.)
                if (!hero) {
                    Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
                        DotsPing(state = dotsState, modifier = Modifier.size(CHAT_DOTS_SIZE)) {
                            ResonantDots(
                                state = dotsState,
                                level = dotsLevel,
                                modifier = Modifier.size(CHAT_DOTS_SIZE)
                            )
                        }
                    }
                }
                AskPill(
                    listening = listening,
                    onSubmit = { askTyped(it) },
                    onMic = { onAskTapped() },
                    onAddMaterial = { startAddMaterial() },
                    onBraille = {
                        // With the live mic open anything the app says is heard by the agent, so no spoken keyboard then.
                        if (liveMode && liveMicOn && !liveReviewing) {
                            haptics.play(HapticPattern.EDGE)
                            false
                        } else {
                            speech.stopListening()
                            listening = false
                            audio.stop()
                            true
                        }
                    }
                )
            }
        }
    ) {
        GestureSurface(hints = false, onGesture = { gesture ->
            // Live with the mic open: anything the app says would be heard and answered by the
            // agent, so gestures that talk give a vibration instead.
            val quietLive = liveMode && liveMicOn && !liveReviewing
            when (gesture) {
                is ResonantGesture.Swipe -> if (gesture.zone == InteractionZone.CENTER) {
                    if (liveMode) liveReview(gesture.direction) else when (gesture.direction) {
                        SwipeDirection.UP -> haptics.play(if (audio.next()) HapticPattern.NEXT else HapticPattern.EDGE)
                        SwipeDirection.DOWN -> haptics.play(if (audio.previous()) HapticPattern.PREVIOUS else HapticPattern.EDGE)
                        else -> {}
                    }
                }
                is ResonantGesture.Tap -> when (gesture.zone) {
                    InteractionZone.LEFT_EDGE -> {
                        if (quietLive) haptics.play(HapticPattern.EDGE) else { audio.togglePause(); haptics.play(HapticPattern.CONFIRM) }
                    }
                    InteractionZone.CENTER -> onAskTapped()
                    InteractionZone.RIGHT_EDGE -> openCurrentQuiz()
                }
                is ResonantGesture.DoubleTap -> if (gesture.zone == InteractionZone.LEFT_EDGE) {
                    if (quietLive) haptics.play(HapticPattern.EDGE) else audio.repeatCurrent()
                }
                is ResonantGesture.LongPress -> if (gesture.zone == InteractionZone.RIGHT_EDGE) {
                    haptics.play(HapticPattern.BACK)
                    audio.announce("Back to Home.")
                    onBack()
                } else if (liveMode && holdToTalk && gesture.zone == InteractionZone.CENTER) {
                    startHoldTalk()
                } else if (gesture.zone == InteractionZone.LEFT_EDGE) {
                    startAddMaterial()
                }
                is ResonantGesture.LongPressEnd -> if (liveMode && holdToTalk) endHoldTalk()
                ResonantGesture.ThreeFingerTap -> if (quietLive) haptics.play(HapticPattern.EDGE) else audio.repeatCurrent()
                ResonantGesture.ThreeFingerHold -> if (quietLive) haptics.play(HapticPattern.CONFIRM) else audio.announce(
                    if (liveMode && agentHost.isNotEmpty()) "Live, connected to ${agentHost.replace('-', ' ').replace('_', ' ')}."
                    else if (exchanges.isEmpty()) "AI Chat. Tap the center of the screen to ask a question."
                    else "AI Chat, exchange ${lastExchangeIndex + 1} of ${exchanges.size}. Tap center to ask another question."
                )
                ResonantGesture.HoldSpeedUp -> if (quietLive) haptics.play(HapticPattern.EDGE) else { if (audio.increaseSpeed()) haptics.play(HapticPattern.SPEED_UP) else haptics.play(HapticPattern.ERROR) }
                ResonantGesture.HoldSpeedDown -> if (quietLive) haptics.play(HapticPattern.EDGE) else { if (audio.decreaseSpeed()) haptics.play(HapticPattern.SPEED_DOWN) else haptics.play(HapticPattern.ERROR) }
                else -> {}
            }
        }) {
            // Empty chat = the hero from the design: dots, greeting, prompt. Once there is a
            // conversation the dots shrink to the top and the exchange takes the space.
            // Sized from the space and the system font scale, so nothing clips at large text.
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val fontScale = maxOf(1f, LocalDensity.current.fontScale)
                val dotsSize = if (hero) minOf(300.dp, maxHeight * .48f / fontScale)
                else minOf(120.dp, maxHeight * .16f / fontScale)
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = if (hero) Arrangement.Center else Arrangement.Top
                ) {
                    if (hero) {
                    DotsPing(state = dotsState, modifier = Modifier.size(dotsSize)) {
                        ResonantDots(
                            state = dotsState,
                            level = dotsLevel,
                            modifier = Modifier.size(dotsSize)
                        )
                    }
                    }
                    if (hero) {
                        Text(
                            "Hi ${userName ?: "there"}!",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 40.sp, lineHeight = 48.sp, fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.text,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.enterStagger(1)
                        )
                        // Figma has no prompt line under the greeting. This slot only shows
                        // "Listening…" / "Thinking…", and is reserved so the layout doesn't jump.
                        Box(Modifier.height(32.dp), contentAlignment = Alignment.Center) {
                            if (statusText.isNotEmpty()) Text(
                                statusText,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.text,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        // Figma: your question small and right-aligned, the whole answer big,
                        // then the next thing you said (or Listening… / Thinking…) small below.
                        val exchange = exchanges.getOrNull(current?.exchangeIndex ?: exchanges.lastIndex)
                        val nextUser = exchanges.getOrNull((current?.exchangeIndex ?: exchanges.lastIndex) + 1)?.userText
                        Spacer(Modifier.height(8.dp))
                        UserLine(exchange?.userText ?: "")
                        // Crossfades when you move to another exchange. Keyed on the exchange and not on its text,
                        // which grows while the answer streams in and must not fade on every sentence.
                        Crossfade(
                            targetState = current?.exchangeIndex ?: exchanges.lastIndex,
                            animationSpec = tween(ActiveMotion.ms(250)),
                            modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp),
                            label = "answer"
                        ) { shownIndex ->
                            FitText(
                                text = exchanges.getOrNull(shownIndex)?.assistantChunks?.joinToString(" ") { it.text } ?: "",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 31.sp,
                                    lineHeight = 35.sp
                                ),
                                color = colors.text,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (exchange?.quizId != null) StartQuizButton(onClick = { openCurrentQuiz() })
                        UserLine(statusText.ifEmpty { nextUser ?: "" })
                    }
                }
            }
        }
    }
}

/** Small right-aligned line (Figma chat 3): the user's side of the conversation. */
@Composable
private fun UserLine(text: String) {
    if (text.isEmpty()) return
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        Text(
            text = text,
            fontFamily = MetropolisBlack,
            fontWeight = FontWeight.SemiBold,
            fontSize = 19.sp,
            lineHeight = 22.sp,
            color = LocalResonantColors.current.text,
            textAlign = TextAlign.End,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(0.55f)
        )
    }
}

/** Shown under a reply that made a quiz. The right edge of the screen does the same, for people who do not look. */
@Composable
private fun StartQuizButton(onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .heightIn(min = MinTouchTarget)
            .clip(controlShape())
            .background(BrandInk)
            .controlBorder(controlShape())
            .resonantClickable(onClick = onClick)
            .semantics { role = Role.Button; contentDescription = "Start quiz" },
        contentAlignment = Alignment.Center
    ) {
        Text(
            "Start quiz",
            fontFamily = MetropolisBlack,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = ResonantOnInk,
            modifier = Modifier.padding(vertical = 14.dp)
        )
    }
}
