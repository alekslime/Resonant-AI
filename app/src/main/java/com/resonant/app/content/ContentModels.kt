package com.resonant.app.content

/**
 * The atomic unit of speech. Nothing in Resonant speaks a whole page at once —
 * everything is broken into semantic units so it can be paused, repeated, and
 * resumed without losing the user's place.
 */
data class SemanticUnit(
    val id: String,
    val text: String,
    /** When set, the unit renders as a numbered step with a bold title above the body text. */
    val stepTitle: String? = null
)

data class LessonSection(
    val id: String,
    val title: String,
    val units: List<SemanticUnit>,
    /**
     * Extra words a person might use when asking about this section, beyond the ones in
     * its title and text ("steps" for an algorithm, "instance" for an example). Used only
     * by [OfflineAnswers] to pick a section when the AI server is unreachable. Leave
     * question words (what / how / why) out: they match every section equally.
     */
    val keywords: List<String> = emptyList()
)

data class Lesson(
    val id: String,
    val title: String,
    val sections: List<LessonSection>,
    /** The school subject (see [Curriculum]) and grade (7 to 9). Blank / 0 when not set, e.g. the person's own material. */
    val subject: String = "",
    val grade: Int = 0,
    /** The language the lesson is written in: "en" or "sq" (see UiLanguage). Speech follows the app language, so the list shows only matching lessons. */
    val language: String = "en"
)

data class QuizOption(
    val letter: Char,
    val text: String
)

data class QuizQuestion(
    val id: String,
    val prompt: SemanticUnit,
    val options: List<QuizOption>,
    val correctIndex: Int,
    val explanation: String
)

data class QuizSet(
    val id: String,
    val title: String,
    val category: String = "",
    val questions: List<QuizQuestion>,
    /** Same meaning as on [Lesson]. [category] stays the spoken text, e.g. "Biology, grade 7". */
    val subject: String = "",
    val grade: Int = 0,
    /** Same meaning as on [Lesson]. */
    val language: String = "en"
)

data class ChatExchange(
    val userText: String,
    val assistantChunks: List<SemanticUnit>,
    /** Set when this exchange offers a generated quiz (Test me quiz). Null for ordinary answers. */
    val quizId: String? = null
)
