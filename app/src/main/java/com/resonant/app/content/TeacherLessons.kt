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

}
