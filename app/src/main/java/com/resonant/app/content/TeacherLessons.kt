package com.resonant.app.content

import org.json.JSONObject

/**
 * Lessons a teacher approved on the teacher site, turned into things the app already knows how to
 * read aloud: a Markdown text for [MaterialStore] (headings become sections) and a [QuizSet] for
 * [GeneratedQuizStore]. Pure Kotlin apart from org.json, tested on the JVM.
 */
object TeacherLessons {

    /** Teacher quizzes get this prefix on their id, so the app knows which results to report. */
    const val QUIZ_PREFIX = "t_"

    data class Question(val prompt: String, val options: List<String>, val correct: Int)

    data class Remote(
        val id: String,
        val title: String,
        /** "en" or "sq". */
        val language: String,
        val approvedAt: Long,
        /** Heading to body, in order. Empty bodies are dropped. */
        val sections: List<Pair<String, String>>,
        val questions: List<Question>
    )

    /** Blank options are dropped and the right answer follows its option. Null if fewer than two are left. */
    private fun question(prompt: String, options: org.json.JSONArray?, correct: Int): Question? {
        if (prompt.isBlank() || options == null) return null
        val all = (0 until options.length()).map { options.optString(it).trim() }
        if (correct !in all.indices || all[correct].isEmpty()) return null
        val kept = all.filter { it.isNotEmpty() }
        if (kept.size < 2) return null
        return Question(prompt.trim(), kept, all.take(correct).count { it.isNotEmpty() })
    }

}
