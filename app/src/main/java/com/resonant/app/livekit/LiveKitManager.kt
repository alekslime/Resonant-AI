package com.resonant.app.livekit

import android.content.Context
import com.resonant.app.BuildConfig
import com.resonant.app.content.LessonData
import com.resonant.app.content.LessonLibrary
import com.resonant.app.content.MaterialContext
import com.resonant.app.content.MaterialStore
import com.resonant.app.content.QuizData
import com.resonant.app.core.ResonantPrefs
import io.livekit.android.LiveKit
import io.livekit.android.room.Room
import io.livekit.android.token.TokenRequestOptions
import io.livekit.android.token.TokenSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** One line of live captions from the PC agent. role: "user", "assistant" (one sentence) or "done". */
data class LiveCaption(val role: String, val text: String)

/** A spoken command from the PC agent. action: "open" or "back". target: home, lessons, quizzes, profile, settings, lesson, quiz. */
data class LiveCommand(val action: String, val target: String, val id: String)

class LiveKitManager(
    context: Context
) {
    companion object {
        private const val TOKEN_SERVER_ID = "resonant1-lmusel"
        private const val AGENT_MATERIAL_CHARS = 4000
    }

    private val appContext = context.applicationContext
    private val mutex = Mutex()

    private val _state = MutableStateFlow<LiveKitState>(LiveKitState.Disconnected)
    val state: StateFlow<LiveKitState> = _state.asStateFlow()

    private val _micEnabled = MutableStateFlow(false)
    /** True while the microphone is published to the room (i.e. not muted). */
    val micEnabled: StateFlow<Boolean> = _micEnabled.asStateFlow()

    private val _agentState = MutableStateFlow("")
    /**
     * What the PC agent says it is doing: "listening", "transcribing", "thinking" or
     * "speaking". Empty when unknown (not connected, or no agent in the room).
     */
    val agentState: StateFlow<String> = _agentState.asStateFlow()

    private val _agentHost = MutableStateFlow("")
    /** The PC agent's computer name, or empty if it is not known (no agent, or an older agent). */
    val agentHost: StateFlow<String> = _agentHost.asStateFlow()

    private val _captions = MutableSharedFlow<LiveCaption>(extraBufferCapacity = 64)
    /** Captions from the PC agent, in order, each delivered once. */
    val captions: SharedFlow<LiveCaption> = _captions.asSharedFlow()
    private var lastCaptionN = 0L
    private val _commands = MutableSharedFlow<LiveCommand>(extraBufferCapacity = 8)
    val commands: SharedFlow<LiveCommand> = _commands.asSharedFlow()
    private var lastCommandN = 0L
    private var lastCaptionRaw: String? = null

    private val _agentPresent = MutableStateFlow(false)
    /** True while anyone else (the PC agent) is in the room. */
    val agentPresent: StateFlow<Boolean> = _agentPresent.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var pollJob: Job? = null
    private var interruptCount = 0
    private var pttCount = 0

    private val room: Room = LiveKit.create(appContext)

    // The agent publishes its state as a participant attribute. Polling the attribute is a few
    // map reads every 100 ms, and avoids depending on the SDK's event API.
    private fun startPolling() {
        pollJob?.cancel()
        pollJob = scope.launch {
            while (isActive) {
                try {
                    _agentPresent.value = room.remoteParticipants.isNotEmpty()
                    _agentState.value =
                        room.remoteParticipants.values.firstNotNullOfOrNull { it.attributes["state"] } ?: ""
                    _agentHost.value =
                        room.remoteParticipants.values.firstNotNullOfOrNull { it.attributes["host"] } ?: ""
                    readCaptions(room.remoteParticipants.values.firstNotNullOfOrNull { it.attributes["captions"] })
                    readCommand(room.remoteParticipants.values.firstNotNullOfOrNull { it.attributes["cmd"] })
                } catch (e: Exception) {
                    _agentState.value = ""
                }
                delay(100)
            }
        }
    }

    // The agent publishes the last few captions as one JSON array, each numbered ("n"). We emit
    // every item newer than the last one we saw, so nothing is lost or repeated between polls.
    private fun readCaptions(raw: String?) {
        if (raw == null || raw == lastCaptionRaw) return
        lastCaptionRaw = raw
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val n = item.optLong("n", 0L)
                if (n > lastCaptionN) {
                    lastCaptionN = n
                    _captions.tryEmit(LiveCaption(item.optString("role"), item.optString("text")))
                }
            }
        } catch (e: Exception) {
            // Malformed caption: skip it, the next one will come through.
        }
    }

    // The agent publishes each command as one numbered attribute; emit it once.
    private fun readCommand(raw: String?) {
        if (raw == null) return
        try {
            val item = JSONObject(raw)
            val n = item.optLong("n", 0L)
            if (n > lastCommandN) {
                lastCommandN = n
                _commands.tryEmit(LiveCommand(item.optString("do"), item.optString("to"), item.optString("id")))
            }
        } catch (e: Exception) {
            // Malformed command: skip it.
        }
    }

    // The names of the lessons and quizzes, so the agent can open one when asked by name.
    private fun catalogJson(): String {
        val lessons = JSONArray()
        LessonData.allLessons.forEach { lessons.put(JSONArray().put(it.id).put(it.title)) }
        val quizzes = JSONArray()
        QuizData.allQuizSets.forEach { quizzes.put(JSONArray().put(it.id).put(it.title)) }
        return JSONObject().put("lessons", lessons).put("quizzes", quizzes).toString()
    }

    private fun stopPolling() {
        pollJob?.cancel()
        pollJob = null
        _agentState.value = ""
        _agentPresent.value = false
        _agentHost.value = ""
        lastCaptionN = 0L
        lastCaptionRaw = null
        lastCommandN = 0L
    }

    /** Tell the PC agent to stop thinking / talking now. No-op unless connected. */
    fun interruptAgent() {
        if (_state.value !is LiveKitState.Connected) return
        interruptCount += 1
        val n = interruptCount
        // Two routes, because token permissions differ: attributes need "update own metadata",
        // data packets need "publish data". The agent handles whichever arrives (it is idempotent).
        scope.launch {
            try {
                room.localParticipant.updateAttributes(mapOf("interrupt" to n.toString()))
            } catch (e: Exception) {
            }
            try {
                room.localParticipant.publishData("interrupt".toByteArray(), topic = "interrupt")
            } catch (e: Exception) {
            }
        }
    }

    /**
     * Send the Live voice and speed chosen in Settings to the PC agent. Two routes, like
     * [interruptAgent]: attributes stay on the participant (so an agent that joins later still
     * reads them), the data packet reaches an agent that is already in the room.
     */
    /** The own material opened last as JSON for the agent, or "" when there is none. */
    private fun materialPayload(): String {
        val lesson = LessonLibrary.active(MaterialStore.forContext(appContext), ResonantPrefs(appContext).activeMaterialId)
            ?: return ""
        return JSONObject().put("title", lesson.title)
            .put("text", MaterialContext.text(lesson, AGENT_MATERIAL_CHARS)).toString()
    }

    /** Tell the agent about the material chosen just now. Returns once both routes are sent. */
    suspend fun sendMaterial() {
        if (_state.value !is LiveKitState.Connected) return
        val material = withContext(Dispatchers.IO) { materialPayload() }
        try {
            room.localParticipant.updateAttributes(mapOf("material" to material))
        } catch (e: Exception) {
        }
        try {
            room.localParticipant.publishData(material.toByteArray(), topic = "material")
        } catch (e: Exception) {
        }
    }

    private fun sendVoiceSettings() {
        val prefs = ResonantPrefs(appContext)
        // The own material opened last, for the agent's answers. Empty when there is none.
        // Kept short so the data packet stays well under LiveKit's size limit.
        val material = materialPayload()
        val voice = prefs.liveVoice
        val speed = prefs.liveSpeed
        val mode = if (prefs.liveHoldToTalk) "hold" else "open"
        scope.launch {
            try {
                room.localParticipant.updateAttributes(
                    mapOf(
                        "voice" to voice, "speed" to speed.toString(), "mode" to mode,
                        "catalog" to catalogJson(), "material" to material
                    )
                )
            } catch (e: Exception) {
            }
            try {
                val json = JSONObject().put("voice", voice).put("speed", speed.toDouble()).put("mode", mode).toString()
                room.localParticipant.publishData(json.toByteArray(), topic = "voice")
            } catch (e: Exception) {
            }
            try {
                room.localParticipant.publishData(material.toByteArray(), topic = "material")
            } catch (e: Exception) {
            }
        }
    }

    /**
     * Hold-to-talk: tell the agent when the held-down turn starts and ends. A muted mic sends no
     * audio, so the agent could never hear the silence that normally ends a turn. Both routes carry
     * a running number ("end:7") so the agent can ignore a repeat or a late duplicate.
     */
    fun pushToTalk(active: Boolean) {
        if (_state.value !is LiveKitState.Connected) return
        pttCount += 1
        val value = (if (active) "start:" else "end:") + pttCount
        scope.launch {
            try {
                room.localParticipant.updateAttributes(mapOf("ptt" to value))
            } catch (e: Exception) {
            }
            try {
                room.localParticipant.publishData(value.toByteArray(), topic = "ptt")
            } catch (e: Exception) {
            }
        }
    }

    private var textCount = 0L

    /** Send typed text to the PC agent so it answers in its own voice. False if not connected. */
    fun sendText(text: String): Boolean {
        if (_state.value !is LiveKitState.Connected) return false
        textCount = maxOf(textCount + 1, System.currentTimeMillis())
        val value = "$textCount|$text"
        scope.launch {
            try {
                room.localParticipant.updateAttributes(mapOf("text" to value))
            } catch (e: Exception) {
            }
            try {
                room.localParticipant.publishData(value.toByteArray(), topic = "text")
            } catch (e: Exception) {
            }
        }
        return true
    }

    private val tokenSource =
        TokenSource.fromDevelopmentTokenServer(TOKEN_SERVER_ID)

    /**
     * Server address and join token. From our own token server when `live.tokenUrl` is set in
     * local.properties, otherwise from LiveKit's dev sandbox (testing only).
     */
    private suspend fun fetchCredentials(participantName: String): Pair<String, String> {
        val prefs = ResonantPrefs(appContext)
        val tokenUrl = prefs.liveTokenUrl ?: BuildConfig.LIVE_TOKEN_URL
        val tokenKey = prefs.liveTokenKey ?: BuildConfig.LIVE_TOKEN_KEY
        if (tokenUrl.isBlank()) {
            val credentials = tokenSource.fetch(
                TokenRequestOptions(participantName = participantName)
            ).getOrThrow()
            return credentials.serverUrl to credentials.participantToken
        }
        return withContext(Dispatchers.IO) {
            val connection = URL("$tokenUrl?name=${URLEncoder.encode(participantName, "UTF-8")}")
                .openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 5_000
                connection.readTimeout = 5_000
                if (tokenKey.isNotBlank()) {
                    connection.setRequestProperty("X-Resonant-Key", tokenKey)
                }
                if (connection.responseCode != 200) {
                    throw TokenServerException(connection.responseCode)
                }
                val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                json.getString("serverUrl") to json.getString("participantToken")
            } finally {
                connection.disconnect()
            }
        }
    }

    suspend fun connect(
        participantName: String = "resonant-android",
        enableMicrophone: Boolean = true
    ) {
        mutex.withLock {
            if (_state.value is LiveKitState.Connecting ||
                _state.value is LiveKitState.Connected
            ) {
                return
            }

            _state.value = LiveKitState.Connecting

            var phase = ConnectPhase.TOKEN
            try {
                val (serverUrl, participantToken) = fetchCredentials(participantName)
                phase = ConnectPhase.ROOM

                room.connect(serverUrl, participantToken)

                if (enableMicrophone) {
                    room.localParticipant.setMicrophoneEnabled(true)
                    _micEnabled.value = true
                }

                _state.value = LiveKitState.Connected
                startPolling()
                sendVoiceSettings()
            } catch (e: CancellationException) {
                stopPolling()
                room.disconnect()
                _state.value = LiveKitState.Disconnected
                throw e
            } catch (e: Exception) {
                android.util.Log.e(
                    "ResonantLiveKit",
                    "LiveKit connection failed: ${e::class.java.name}: ${e.message}",
                    e
                )
                stopPolling()
                room.disconnect() // don't leave a half-open room behind
                val described = LiveErrors.describe(phase, e)
                _state.value = LiveKitState.Error(
                    e.message ?: "Unknown LiveKit connection error",
                    described.spoken,
                    described.short
                )
            }
        }
    }

    /** Mute / unmute the microphone without leaving the room. No-op unless connected. */
    suspend fun setMicrophoneEnabled(enabled: Boolean) {
        mutex.withLock {
            if (_state.value !is LiveKitState.Connected) return
            try {
                room.localParticipant.setMicrophoneEnabled(enabled)
                _micEnabled.value = enabled
            } catch (e: Exception) {
                // Leave the flag as it was; the UI keeps showing the real state.
            }
        }
    }

    suspend fun disconnect() {
        mutex.withLock {
            stopPolling()
            room.disconnect()
            _micEnabled.value = false
            _state.value = LiveKitState.Disconnected
        }
    }
}
