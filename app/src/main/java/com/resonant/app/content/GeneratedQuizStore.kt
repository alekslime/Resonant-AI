package com.resonant.app.content

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Quizzes the assistant made in Chat. Plain JSON in filesDir, like [ChatHistoryStore] and
 * [QuizProgressStore]. Newest first, capped so the Quizzes list does not grow forever.
 * The JSON half is split out ([toJson] / [fromJson]) so the JVM tests can check it without Android.
 */
object GeneratedQuizStore {

    const val MAX_QUIZZES = 20

    private fun file(context: Context) = File(context.filesDir, "generated_quizzes.json")

    /** Never throws: a missing or corrupt file is just an empty list. Newest first. */
    fun load(context: Context): List<QuizSet> {
        val f = file(context)
        if (!f.exists()) return emptyList()
        return try { fromJson(f.readText()) } catch (e: Exception) { emptyList() }
    }

    /** The newest quiz is put first; the oldest fall off past [MAX_QUIZZES]. Best-effort write. */
    fun add(context: Context, quiz: QuizSet) {
        val updated = (listOf(quiz) + load(context).filter { it.id != quiz.id }).take(MAX_QUIZZES)
        try { file(context).writeText(toJson(updated)) } catch (e: Exception) { /* best-effort */ }
    }

    fun find(context: Context, id: String): QuizSet? = load(context).firstOrNull { it.id == id }

    /** Generated quizzes first (newest on top), then the built-in ones. */
    fun allWithBuiltIn(context: Context): List<QuizSet> = load(context) + QuizData.allQuizSets

    fun clear(context: Context) { file(context).delete() }

    internal fun toJson(quizzes: List<QuizSet>): String {
        val arr = JSONArray()
        quizzes.forEach { quiz ->
            arr.put(JSONObject().apply {
                put("id", quiz.id)
                put("title", quiz.title)
                put("category", quiz.category)
                put("questions", JSONArray().apply {
                    quiz.questions.forEach { q ->
                        put(JSONObject().apply {
                            put("id", q.id)
                            put("promptId", q.prompt.id)
                            put("prompt", q.prompt.text)
                            put("options", JSONArray(q.options.map { it.text }))
                            put("correct", q.correctIndex)
                            put("explanation", q.explanation)
                        })
                    }
                })
            })
        }
        return arr.toString()
    }

    internal fun fromJson(text: String): List<QuizSet> {
        val arr = JSONArray(text)
        return (0 until arr.length()).mapNotNull { i ->
            try {
                val o = arr.getJSONObject(i)
                val qs = o.getJSONArray("questions")
                QuizSet(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    category = o.optString("category"),
                    questions = (0 until qs.length()).map { j ->
                        val q = qs.getJSONObject(j)
                        val opts = q.getJSONArray("options")
                        QuizQuestion(
                            id = q.getString("id"),
                            prompt = SemanticUnit(q.getString("promptId"), q.getString("prompt")),
                            options = (0 until opts.length()).map { k -> QuizOption('A' + k, opts.getString(k)) },
                            correctIndex = q.getInt("correct"),
                            explanation = q.optString("explanation")
                        )
                    }
                )
            } catch (e: Exception) { null }
        }
    }
}
