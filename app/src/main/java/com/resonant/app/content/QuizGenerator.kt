package com.resonant.app.content

import org.json.JSONArray
import org.json.JSONObject

/**
 * Turns "test me" in Chat into a [QuizSet] that plays in the normal swipe quiz screen.
 * Everything here is pure (no Android, no network), so the JVM tests cover it: spotting the
 * request, building the prompt, and reading whatever JSON the model sends back.
 */
object QuizGenerator {

    const val QUESTION_COUNT = 5
    const val CATEGORY = "Made in chat"
    private const val MAX_TITLE_CHARS = 60

    /**
     * The phrases that make a quiz. Kept to these two on purpose: the agent's spoken quiz still
     * answers "quiz me" and "start a quiz", and agent/voice_commands.py uses the same two phrases.
     */
    private val triggers = listOf("test me", "me testo", "më testo")

    /** True when [text] asks to be tested. Lowercased, punctuation ignored, so speech-to-text output matches. */
    fun isQuizRequest(text: String): Boolean {
        val clean = text.lowercase()
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (clean.isEmpty()) return false
        val padded = " $clean "
        return triggers.any { padded.contains(" $it ") }
    }

    val systemPrompt: String =
        "You write multiple-choice quizzes. Reply with one JSON object and nothing else: no markdown, " +
        "no code fences, no commentary. Shape: " +
        "{\"title\":\"short topic name\",\"questions\":[{\"prompt\":\"...\",\"options\":[\"...\",\"...\",\"...\",\"...\"]," +
        "\"correct\":0,\"explanation\":\"one short sentence\"}]}. " +
        "Write exactly $QUESTION_COUNT questions. Each has exactly 4 options and exactly one right answer; " +
        "\"correct\" is the position of the right option, counting from 0. Put the right answer in a different " +
        "position from question to question. Keep every question and option short and plain, because they are " +
        "read aloud: no symbols, no formulas, no references to a picture or to other options like \"all of the above\". " +
        "Write in the language of the material and of the learner's request."

    /** The user message: the material to quiz on, and what the learner actually said. */
    fun userPrompt(source: String, request: String): String =
        "Learner's request: ${request.trim()}\n\nMaterial:\n${source.trim()}"

    /**
     * Reads the model's reply into a quiz, or null when it is not usable. Models wrap JSON in fences or
     * add a sentence before it, so the first {...} block is taken. Questions that are malformed are
     * dropped; fewer than 3 good ones means the reply is rejected so the caller can try the next model.
     */
    fun parse(raw: String, id: String): QuizSet? {
        val json = extractObject(raw) ?: return null
        val obj = try { JSONObject(json) } catch (e: Exception) { return null }
        val arr = obj.optJSONArray("questions") ?: return null
        val questions = mutableListOf<QuizQuestion>()
        for (i in 0 until arr.length()) {
            val q = arr.optJSONObject(i) ?: continue
            parseQuestion(q, "${id}_q${questions.size + 1}")?.let { questions += it }
        }
        if (questions.size < 3) return null
        val title = obj.optString("title").trim().ifEmpty { "Quiz" }.take(MAX_TITLE_CHARS)
        return QuizSet(id = id, title = title, category = CATEGORY, questions = questions)
    }

    private fun parseQuestion(q: JSONObject, qid: String): QuizQuestion? {
        val prompt = q.optString("prompt").trim()
        val options: JSONArray = q.optJSONArray("options") ?: return null
        if (prompt.isEmpty() || options.length() != 4) return null
        val texts = (0 until 4).map { options.optString(it).trim() }
        if (texts.any { it.isEmpty() }) return null
        val correct = q.optInt("correct", -1)
        if (correct !in 0..3) return null
        return QuizQuestion(
            id = qid,
            prompt = SemanticUnit("${qid}_prompt", prompt),
            options = texts.mapIndexed { i, t -> QuizOption('A' + i, t) },
            correctIndex = correct,
            explanation = q.optString("explanation").trim()
        )
    }

    /** The first balanced {...} block, ignoring braces inside strings. Null if there is none. */
    internal fun extractObject(raw: String): String? {
        val start = raw.indexOf('{')
        if (start < 0) return null
        var depth = 0
        var inString = false
        var escaped = false
        for (i in start until raw.length) {
            val c = raw[i]
            if (inString) {
                when {
                    escaped -> escaped = false
                    c == '\\' -> escaped = true
                    c == '"' -> inString = false
                }
                continue
            }
            when (c) {
                '"' -> inString = true
                '{' -> depth++
                '}' -> { depth--; if (depth == 0) return raw.substring(start, i + 1) }
            }
        }
        return null
    }

    /** What the assistant says once a quiz is ready. Spoken, so plain words. */
    fun readyMessage(quiz: QuizSet): String =
        "I made a quiz called ${quiz.title}, with ${quiz.questions.size} questions. " +
        "Tap the right edge of the screen to start it. It is also first in your quizzes."
}
