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

    /** Null when the lesson has no id or nothing to read. Bad questions are dropped, not fatal. */
    fun parse(o: JSONObject): Remote? {
        val id = o.optString("id")
        if (id.isBlank() || !id.all { it.isLetterOrDigit() }) return null
        val secs = o.optJSONArray("sections") ?: return null
        val sections = (0 until secs.length()).mapNotNull { i ->
            val s = secs.optJSONObject(i) ?: return@mapNotNull null
            val body = s.optString("body").trim()
            if (body.isEmpty()) null else s.optString("heading").trim() to body
        }
        if (sections.isEmpty()) return null
        val qs = o.optJSONArray("quiz")
        val questions = if (qs == null) emptyList() else (0 until qs.length()).mapNotNull { i ->
            val q = qs.optJSONObject(i) ?: return@mapNotNull null
            question(q.optString("question"), q.optJSONArray("options"), q.optInt("correct", -1))
        }
        return Remote(
            id = id,
            title = o.optString("title").trim().ifEmpty { sections.first().first.ifEmpty { "Lesson" } },
            language = if (o.optString("lang") == "sq") "sq" else "en",
            approvedAt = o.optLong("approved_at"),
            sections = sections,
            questions = questions
        )
    }

    /** Blank options are dropped and the right answer follows its option. Null if fewer than two are left. */
    private fun question(prompt: String, options: org.json.JSONArray?, correct: Int): Question? {
        if (prompt.isBlank() || options == null) return null
        val all = (0 until options.length()).map { options.optString(it).trim() }
        if (correct !in all.indices || all[correct].isEmpty()) return null
        val kept = all.filter { it.isNotEmpty() }
        if (kept.size < 2) return null
        return Question(prompt.trim(), kept, all.take(correct).count { it.isNotEmpty() })
    }

    private fun prefix(language: String) = if (language == "sq") "Nga mësuesi: " else "From your teacher: "

    /** The quiz title. It keeps the prefix because the Quizzes list is not grouped by teacher. */
    fun title(r: Remote) = prefix(r.language) + r.title

    /** File name handed to [MaterialStore.add], which turns it into the list title. The Lessons list already groups these under From your teacher, so no prefix. */
    fun fileName(r: Remote) = r.title.replace(Regex("""[/\\]"""), " ") + ".md"

    /** The prefixes [title] adds, so a lesson filed before they were dropped can be shown without one. */
    fun withoutPrefix(title: String) = title.removePrefix(prefix("en")).removePrefix(prefix("sq"))

    /** Which questions of [quiz] (0-based, in order) are among the [missed] ones. What the teacher site counts. */
    fun missedIndices(quiz: QuizSet, missed: List<QuizQuestion>): List<Int> =
        quiz.questions.indices.filter { i -> missed.any { it.id == quiz.questions[i].id } }

    /** Markdown the parser reads: one heading and one body per section. */
    fun materialText(r: Remote): String =
        r.sections.mapIndexed { i, (heading, body) ->
            val h = heading.replace(Regex("""^#+\s*"""), "").ifEmpty { "Part ${i + 1}" }
            "# $h\n\n" + body.lines().joinToString("\n") { it.replace(Regex("""^\s*#+\s*"""), "") }
        }.joinToString("\n\n") + "\n"

    fun quizId(remoteId: String) = QUIZ_PREFIX + remoteId

    fun remoteIdOf(quizId: String): String? =
        if (quizId.startsWith(QUIZ_PREFIX) && quizId.length > QUIZ_PREFIX.length) quizId.removePrefix(QUIZ_PREFIX) else null

    /** Null when the teacher wrote no usable questions. */
    fun quiz(r: Remote): QuizSet? {
        if (r.questions.isEmpty()) return null
        val id = quizId(r.id)
        return QuizSet(
            id = id,
            title = title(r),
            category = if (r.language == "sq") "Nga mësuesi" else "From your teacher",
            questions = r.questions.mapIndexed { i, q ->
                val qid = "${id}_q${i + 1}"
                val letter = 'A' + q.correct
                QuizQuestion(
                    id = qid,
                    prompt = SemanticUnit("${qid}_p", q.prompt),
                    options = q.options.mapIndexed { k, text -> QuizOption('A' + k, text) },
                    correctIndex = q.correct,
                    explanation = if (r.language == "sq") "Përgjigjja është $letter: ${q.options[q.correct]}."
                    else "The answer is $letter: ${q.options[q.correct]}."
                )
            },
            language = r.language
        )
    }

    /** What is spoken when new lessons arrive. */
    fun announcement(fresh: List<Remote>): String {
        val first = fresh.first()
        val sq = first.language == "sq"
        return when {
            fresh.size == 1 && sq -> "Mësim i ri nga mësuesi: ${first.title}. Gjendet te Materiali im."
            fresh.size == 1 -> "New lesson from your teacher: ${first.title}. Find it in My material."
            sq -> "${fresh.size} mësime të reja nga mësuesi. Gjenden te Materiali im."
            else -> "${fresh.size} new lessons from your teacher. Find them in My material."
        }
    }
}
