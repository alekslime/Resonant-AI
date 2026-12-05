package com.resonant.app.core

import com.resonant.app.ui.theme.TextScale
import android.content.Context
import com.resonant.app.audio.AudioManager

/**
 * The only persisted state in Resonant: whether the user has been through the
 * gesture tutorial, their chosen speech speed, whether sound cues are on, and an
 * optional Ollama server address/model that overrides the build-time default. Deliberately a plain
 * SharedPreferences wrapper — there is no database here and adding DataStore for
 * a handful of values would be overkill.
 */
class ResonantPrefs(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("resonant_prefs", Context.MODE_PRIVATE)

    var onboardingComplete: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_COMPLETE, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETE, value).apply()

    /** Whether the first-launch setup (theme, font, text size, speed, name) has been through or skipped. */
    var setupComplete: Boolean
        get() = prefs.getBoolean(KEY_SETUP_COMPLETE, false)
        set(value) = prefs.edit().putBoolean(KEY_SETUP_COMPLETE, value).apply()

    /** Id of the own material the person opened last. Chat answers from it. Null when the last lesson opened was a built-in one. */
    var activeMaterialId: String?
        get() = prefs.getString(KEY_ACTIVE_MATERIAL, null)
        set(value) = putOrRemove(KEY_ACTIVE_MATERIAL, value)

    /** Index into [AudioManager.SPEEDS]. Out-of-range values are clamped by the reader. */
    var speedIndex: Int
        get() = prefs.getInt(KEY_SPEED_INDEX, AudioManager.DEFAULT_SPEED_INDEX)
        set(value) = prefs.edit().putInt(KEY_SPEED_INDEX, value).apply()

    /** Package name of the chosen TTS engine. Null means the system default. */
    var ttsEngine: String?
        get() = prefs.getString(KEY_TTS_ENGINE, null)
        set(value) = putOrRemove(KEY_TTS_ENGINE, value)

    /** Id of the chosen color theme (see Palettes). Null means the default. */
    var colorTheme: String?
        get() = prefs.getString(KEY_COLOR_THEME, null)
        set(value) = putOrRemove(KEY_COLOR_THEME, value)

    /** Id of the chosen font (see AppFonts). Null means the default. */
    var font: String?
        get() = prefs.getString(KEY_FONT, null)
        set(value) = putOrRemove(KEY_FONT, value)

    /** Id of the chosen text spacing (see TextSpacings). Null means normal. */
    var textSpacing: String?
        get() = prefs.getString(KEY_TEXT_SPACING, null)
        set(value) = putOrRemove(KEY_TEXT_SPACING, value)

    /** App-wide text size from pinching, 0.75 to 2.5. */
    var textScale: Float
        get() = TextScale.clamp(prefs.getFloat(KEY_TEXT_SCALE, 1f))
        set(value) = prefs.edit().putFloat(KEY_TEXT_SCALE, value).apply()

    /**
     * The braille keyboard is used with the phone held with its screen facing away from the typist,
     * so the typist's left hand is on the right of the screen. Off by default.
     */
    var brailleScreenAway: Boolean
        get() = prefs.getBoolean(KEY_BRAILLE_SCREEN_AWAY, false)
        set(value) = prefs.edit().putBoolean(KEY_BRAILLE_SCREEN_AWAY, value).apply()

    /** Reduce motion switched on in Settings. Off by default. */
    var reduceMotion: Boolean
        get() = prefs.getBoolean(KEY_REDUCE_MOTION, false)
        set(value) = prefs.edit().putBoolean(KEY_REDUCE_MOTION, value).apply()

    /** Id of the gesture preset (see GesturePresets). Null means the original Resonant grammar. */
    var gesturePreset: String?
        get() = prefs.getString(KEY_GESTURE_PRESET, null)
        set(value) = putOrRemove(KEY_GESTURE_PRESET, value)

    /** Id of the chosen interface language (see UiLanguage). Null means English. */
    var uiLanguage: String?
        get() = prefs.getString(KEY_UI_LANGUAGE, null)
        set(value) = putOrRemove(KEY_UI_LANGUAGE, value)

    /** Whether navigation/feedback tones play alongside the haptics. On by default. */
    var soundCuesEnabled: Boolean
        get() = prefs.getBoolean(KEY_SOUND_CUES, true)
        set(value) = prefs.edit().putBoolean(KEY_SOUND_CUES, value).apply()

    /** Null means "use the build-time default". */
    var ollamaBaseUrl: String?
        get() = prefs.getString(KEY_OLLAMA_BASE_URL, null)
        set(value) = putOrRemove(KEY_OLLAMA_BASE_URL, value)

    var ollamaModel: String?
        get() = prefs.getString(KEY_OLLAMA_MODEL, null)
        set(value) = putOrRemove(KEY_OLLAMA_MODEL, value)

    /** First name shown in the Chat greeting ("Hi Marc!"). Null/blank = a generic greeting. */
    var userName: String?
        get() = prefs.getString(KEY_USER_NAME, null)
        set(value) = putOrRemove(KEY_USER_NAME, value?.trim())

    /** Kokoro voice id the PC agent should speak with in Live mode. */
    var liveVoice: String
        get() = prefs.getString(KEY_LIVE_VOICE, null)?.takeIf { v -> LIVE_VOICES.any { it.id == v } } ?: LIVE_VOICES.first().id
        set(value) = prefs.edit().putString(KEY_LIVE_VOICE, value).apply()

    /** Kokoro speaking speed for Live mode, one of [LIVE_SPEEDS]. */
    var liveSpeed: Float
        get() = prefs.getFloat(KEY_LIVE_SPEED, 1.0f).takeIf { it in LIVE_SPEEDS } ?: 1.0f
        set(value) = prefs.edit().putFloat(KEY_LIVE_SPEED, value).apply()

    /** Live mode: false = the mic stays open, true = it is open only while the centre is held. */
    var liveHoldToTalk: Boolean
        get() = prefs.getBoolean(KEY_LIVE_HOLD, false)
        set(value) = prefs.edit().putBoolean(KEY_LIVE_HOLD, value).apply()

    /** Live token server address typed on the phone. Null means "use the build-time one". */
    var liveTokenUrl: String?
        get() = prefs.getString(KEY_LIVE_TOKEN_URL, null)
        set(value) = putOrRemove(KEY_LIVE_TOKEN_URL, value?.trim())

    var liveTokenKey: String?
        get() = prefs.getString(KEY_LIVE_TOKEN_KEY, null)
        set(value) = putOrRemove(KEY_LIVE_TOKEN_KEY, value?.trim())

    /** Cloud model key, address and model, set in Server setup. Null means the build value (local.properties). */
    var cloudApiKey: String?
        get() = prefs.getString(KEY_CLOUD_API_KEY, null)
        set(value) = putOrRemove(KEY_CLOUD_API_KEY, value?.trim())

    var cloudBaseUrl: String?
        get() = prefs.getString(KEY_CLOUD_BASE_URL, null)
        set(value) = putOrRemove(KEY_CLOUD_BASE_URL, value?.trim())

    var cloudModel: String?
        get() = prefs.getString(KEY_CLOUD_MODEL, null)
        set(value) = putOrRemove(KEY_CLOUD_MODEL, value?.trim())

    private fun putOrRemove(key: String, value: String?) {
        val editor = prefs.edit()
        if (value.isNullOrBlank()) editor.remove(key) else editor.putString(key, value)
        editor.apply()
    }

    data class LiveVoice(val id: String, val label: String)

    companion object {
        val LIVE_VOICES = listOf(
            LiveVoice("af_heart", "Heart"),
            LiveVoice("af_bella", "Bella"),
            LiveVoice("af_nicole", "Nicole"),
            LiveVoice("af_sarah", "Sarah"),
            LiveVoice("af_sky", "Sky"),
            LiveVoice("am_adam", "Adam"),
            LiveVoice("am_michael", "Michael"),
            LiveVoice("bf_emma", "Emma, British"),
            LiveVoice("bf_isabella", "Isabella, British"),
            LiveVoice("bm_george", "George, British"),
            LiveVoice("bm_lewis", "Lewis, British")
        )
        val LIVE_SPEEDS = listOf(0.8f, 0.9f, 1.0f, 1.1f, 1.25f, 1.5f)

        private const val KEY_LIVE_VOICE = "live_voice"
        private const val KEY_LIVE_SPEED = "live_speed"
        private const val KEY_LIVE_HOLD = "live_hold_to_talk"
        private const val KEY_LIVE_TOKEN_URL = "live_token_url"
        private const val KEY_LIVE_TOKEN_KEY = "live_token_key"
        private const val KEY_CLOUD_API_KEY = "cloud_api_key"
        private const val KEY_CLOUD_BASE_URL = "cloud_base_url"
        private const val KEY_CLOUD_MODEL = "cloud_model"
        const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
        private const val KEY_SETUP_COMPLETE = "setup_complete"
        private const val KEY_ACTIVE_MATERIAL = "active_material"
        const val KEY_SPEED_INDEX = "speed_index"
        const val KEY_TTS_ENGINE = "tts_engine"
        const val KEY_FONT = "font"
        const val KEY_TEXT_SPACING = "text_spacing"
        const val KEY_COLOR_THEME = "color_theme"
        const val KEY_TEXT_SCALE = "text_scale"
        const val KEY_REDUCE_MOTION = "reduce_motion"
        const val KEY_BRAILLE_SCREEN_AWAY = "braille_screen_away"
        const val KEY_GESTURE_PRESET = "gesture_preset"
        const val KEY_SOUND_CUES = "sound_cues"
        const val KEY_UI_LANGUAGE = "ui_language"
        const val KEY_OLLAMA_BASE_URL = "ollama_base_url"
        const val KEY_OLLAMA_MODEL = "ollama_model"
        const val KEY_USER_NAME = "user_name"
    }
}
