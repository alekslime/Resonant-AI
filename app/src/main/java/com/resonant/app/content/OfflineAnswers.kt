package com.resonant.app.content

import com.resonant.app.i18n.Str
import com.resonant.app.i18n.UiLanguage

/**
 * What Chat says when the AI server can't be used: an answer taken from the lessons
 * that ship inside the app, so a dead server or the wrong Wi-Fi degrades the demo
 * instead of ending it.
 *
 * Deliberately simple and honest. This is a keyword match over lesson text, not
 * understanding: it finds the section that shares the most words with the question and
 * reads it out, and it says so ("this is from the lesson"). When nothing matches well
 * enough it admits that, rather than reading out something unrelated, and tells the
 * person what it CAN answer about.
 *
 * Pure Kotlin, no Android, so all of it is unit tested on the JVM.
 */
object OfflineAnswers {

    /** Sentences to speak, in order, and whether a lesson section was actually found. */
    data class Answer(val sentences: List<String>, val matched: Boolean)

    // A word counts more the more deliberately it points at a section: an author-chosen
    // keyword beats a word in the title, which beats a word somewhere in the body.
    private const val KEYWORD_WEIGHT = 4
    private const val TITLE_WEIGHT = 3
    private const val BODY_WEIGHT = 1

    /**
     * Added per word of the lesson's own title that the question uses, so with several
     * lessons the one the question names beats one it merely brushes against. Only ever
     * added to a section that already has a real hit: topic words alone match nothing.
     */
    private const val TOPIC_BONUS = 1

    /**
     * Below this the match is a coincidence: one title word alone ("matters") is not
     * enough, one keyword ("example") is.
     */
    private const val MIN_SCORE = 4

    /** The "no lesson on that" reply names at most this many topics. */
    private const val MAX_TOPICS_SPOKEN = 6

    // Question and request words are dropped: "what", "how" and "explain" are in almost
    // every question, so they say nothing about WHICH section is wanted.
    private val STOPWORDS = setOf(
        "a", "an", "the", "is", "are", "was", "were", "be", "been", "am",
        "do", "does", "did", "of", "to", "in", "on", "for", "and", "or",
        "it", "its", "this", "that", "these", "those", "me", "my", "i", "you", "your",
        "can", "could", "would", "should", "will", "please", "let", "lets", "us",
        "with", "at", "by", "from", "as", "so", "if", "then", "than", "there", "here",
        "some", "any", "just", "also", "very", "much",
        "what", "how", "why", "when", "where", "who", "which", "about",
        "tell", "give", "explain", "describe", "talk", "say", "know", "want", "like",
        // Albanian, with ë and ç folded to e and c (see [tokens]).
        "eshte", "jane", "dhe", "apo", "ose", "nje", "te", "ne", "per", "me", "nga", "se", "qe", "por",
        "si", "cfare", "pse", "kur", "ku", "kush", "cili", "cila", "cilet", "sa", "ky", "kjo", "keto",
        "une", "ti", "ajo", "ata", "ato", "jam", "kam", "ka", "mund", "do", "ju", "na", "nuk",
        "tregom", "tregomi", "shpjego", "pershkruaj", "flisni", "thuaj", "dua", "duhet"
    )

    fun answer(
        question: String,
        lessons: List<Lesson> = LessonData.allLessons,
        language: UiLanguage = UiLanguage.EN
    ): Answer {
        val wanted = tokens(question).toSet()

        var best: LessonSection? = null
        var bestScore = 0
        var topicLesson: Lesson? = null

        if (wanted.isNotEmpty()) {
            for (lesson in lessons) {
                // The lesson title's own words ("binary", "search") appear all through the
                // lesson, so they can't say which section is wanted. Score on everything else.
                val topic = tokens(lesson.title).toSet()
                val shared = wanted.count { it in topic }
                val distinct = wanted - topic

                if (distinct.isEmpty() && shared > 0 && topicLesson == null) topicLesson = lesson

                for (section in lesson.sections) {
                    val raw = score(section, distinct)
                    val score = if (raw > 0) raw + shared * TOPIC_BONUS else 0
                    // Strictly better only, so on a tie the earlier section wins.
                    if (score > bestScore) {
                        best = section
                        bestScore = score
                    }
                }
            }
        }

        val section = when {
            // A question made only of the lesson's own words ("binary search", "tell me
            // about binary search", "acids and bases") is asking for the lesson itself: start
            // at the top. This wins over a keyword hit in another lesson ("acid" also
            // appears in the digestion lesson), which would answer a different question.
            topicLesson != null -> topicLesson.sections.firstOrNull()
            best != null && bestScore >= MIN_SCORE -> best
            else -> null
        }

        if (section == null) {
            return Answer(
                sentences = listOf(
                    Str.OFFLINE_NO_LESSON.text(language),
                    topicsLine(lessons, language)
                ),
                matched = false
            )
        }
        return Answer(
            sentences = listOf(Str.OFFLINE_PREFACE.text(language), asSentence(section.title)) + section.units.map { it.text },
            matched = true
        )
    }

    private fun score(section: LessonSection, wanted: Set<String>): Int {
        val weights = HashMap<String, Int>()
        fun add(words: List<String>, weight: Int) {
            for (w in words) if ((weights[w] ?: 0) < weight) weights[w] = weight
        }
        add(section.units.flatMap { tokens(it.text) }, BODY_WEIGHT)
        add(tokens(section.title), TITLE_WEIGHT)
        add(section.keywords.flatMap { tokens(it) }, KEYWORD_WEIGHT)
        return wanted.sumOf { weights[it] ?: 0 }
    }

    private fun topicsLine(lessons: List<Lesson>, language: UiLanguage): String {
        val topics = lessons.map { it.title.removePrefix("Introduction to ") }
        return when (topics.size) {
            0 -> Str.OFFLINE_TRY_NONE.text(language)
            1 -> Str.OFFLINE_TRY_ONE.format(language, topics[0])
            // With dozens of lessons the full list takes a minute to hear: name a few and point to the list.
            in 2..MAX_TOPICS_SPOKEN -> Str.OFFLINE_TRY_LIST.format(language, topics.dropLast(1).joinToString(", "), topics.last())
            else -> Str.OFFLINE_TRY_MANY.format(language, topics.take(MAX_TOPICS_SPOKEN - 1).joinToString(", "))
        }
    }

    /** Titles are spoken as a sentence of their own; give them closing punctuation. */
    private fun asSentence(title: String): String =
        if (title.last() in ".?!") title else "$title."

    /** Lowercased words with the boring ones dropped and plurals/tenses folded together. Albanian ë and ç count as e and c. */
    internal fun tokens(text: String): List<String> =
        Regex("[a-z0-9]+").findAll(text.lowercase().replace('ë', 'e').replace('ç', 'c'))
            .map { it.value }
            .filter { it.length > 1 && it !in STOPWORDS }
            .map { stem(it) }
            .toList()

    /**
     * A light stemmer, just enough that "sorted", "sorting" and "sorts" all meet at
     * "sort". It only strips when at least three letters remain, and it does not touch
     * "-es" except after ch/sh/ss/x/z, because "examples" must become "example", not
     * "exampl".
     */
    internal fun stem(word: String): String {
        fun strip(suffix: String): String? =
            if (word.endsWith(suffix) && word.length - suffix.length >= 3) word.dropLast(suffix.length) else null

        strip("ing")?.let { return it }
        strip("ed")?.let { return it }
        if (word.endsWith("ches") || word.endsWith("shes") || word.endsWith("sses") ||
            word.endsWith("xes") || word.endsWith("zes")
        ) {
            strip("es")?.let { return it }
        }
        if (!word.endsWith("ss")) strip("s")?.let { return it }
        return word
    }
}
