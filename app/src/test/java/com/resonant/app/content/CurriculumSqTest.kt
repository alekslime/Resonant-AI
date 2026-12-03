package com.resonant.app.content

import com.resonant.app.i18n.UiLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumSqTest {

    private val lessons = CurriculumSq.all
    private val quizzes = CurriculumSq.allQuizzes
    private val questionWords = setOf("çfarë", "cfare", "si", "pse", "kur", "ku", "kush", "cili", "cila", "cilët", "sa")

    @Test
    fun the_albanian_content_is_part_of_the_library_and_marked_albanian() {
        assertEquals(4, lessons.size)
        assertTrue(LessonData.allLessons.containsAll(lessons))
        assertTrue(QuizData.allQuizSets.containsAll(quizzes))
        assertTrue(lessons.all { it.language == "sq" })
        assertTrue(quizzes.all { it.language == "sq" })
    }

    @Test
    fun the_language_lists_do_not_mix() {
        assertEquals(lessons.map { it.id }.sorted(), LessonData.forLanguage("sq").map { it.id }.sorted())
        assertEquals(quizzes.map { it.id }.sorted(), QuizData.forLanguage("sq").map { it.id }.sorted())
        assertTrue(LessonData.forLanguage("en").none { it.language == "sq" })
        assertEquals(LessonData.allLessons.size, LessonData.forLanguage("en").size + LessonData.forLanguage("sq").size)
        assertEquals(QuizData.allQuizSets.size, QuizData.forLanguage("en").size + QuizData.forLanguage("sq").size)
    }

    @Test
    fun ids_stay_unique_across_the_whole_library() {
        assertEquals(LessonData.allLessons.size, LessonData.allLessons.map { it.id }.toSet().size)
        assertEquals(QuizData.allQuizSets.size, QuizData.allQuizSets.map { it.id }.toSet().size)
        val questionIds = QuizData.allQuizSets.flatMap { it.questions }.map { it.id }
        assertEquals(questionIds.size, questionIds.toSet().size)
    }

    @Test
    fun every_lesson_has_a_known_subject_and_grade_and_the_order_is_display_order() {
        for (l in lessons) {
            assertTrue("${l.id} subject", Curriculum.areaOf(l.subject) != null)
            assertTrue("${l.id} grade", l.grade in Curriculum.grades)
        }
        val keys = lessons.map { Curriculum.sortKey(it.subject, it.grade) }
        assertEquals(keys.sorted(), keys)
    }

    @Test
    fun every_lesson_has_five_sections_ending_in_a_summary() {
        for (l in lessons) {
            assertEquals(l.id, 5, l.sections.size)
            assertEquals("Përmbledhje", l.sections.last().title)
            assertEquals(l.id, l.sections.size, l.sections.map { it.id }.toSet().size)
            for (s in l.sections) assertTrue("${l.id}/${s.id}", s.keywords.isNotEmpty() && s.units.size >= 3)
        }
    }

    @Test
    fun each_lesson_has_a_matching_quiz_with_an_albanian_category() {
        assertEquals(lessons.size, quizzes.size)
        for (l in lessons) {
            val quiz = quizzes.single { it.id == l.id.replace("lesson_", "quiz_") }
            assertEquals(l.subject, quiz.subject)
            assertEquals(l.grade, quiz.grade)
            assertTrue(quiz.category, quiz.category.endsWith("klasa ${l.grade}"))
            assertTrue("${quiz.id} has too few questions", quiz.questions.size >= 4)
        }
    }

    @Test
    fun every_question_is_well_formed_and_the_right_answer_moves_around() {
        for (set in quizzes) for (q in set.questions) {
            assertEquals("${q.id} options", 4, q.options.size)
            assertTrue("${q.id} correctIndex", q.correctIndex in q.options.indices)
            assertEquals("${q.id} letters", q.options.indices.map { 'A' + it }, q.options.map { it.letter })
            assertEquals("${q.id} repeats an option", q.options.size, q.options.map { it.text }.toSet().size)
            assertTrue("${q.id} has no explanation", q.explanation.isNotBlank())
        }
        val counts = quizzes.flatMap { it.questions }.groupingBy { it.correctIndex }.eachCount()
        assertEquals(setOf(0, 1, 2, 3), counts.keys)
        assertTrue(counts.toString(), counts.values.all { it >= 3 })
    }

    @Test
    fun everything_read_aloud_is_plain_text_with_numbers_as_words() {
        val spoken = lessons.flatMap { l -> listOf(l.title) + l.sections.flatMap { s -> listOf(s.title) + s.units.map { it.text } } } +
            quizzes.flatMap { s -> listOf(s.title, s.category) + s.questions.flatMap { q -> listOf(q.prompt.text, q.explanation) + q.options.map { it.text } } }
        for (t in spoken) {
            assertTrue("blank text", t.isNotBlank())
            assertFalse("\"$t\" has markdown or a symbol", t.any { it in "*#`_=+%<>/\\&^~|" })
            assertTrue("\"$t\" has a digit", t.none { it.isDigit() } || t.endsWith("klasa 7") || t.endsWith("klasa 8") || t.endsWith("klasa 9"))
        }
    }

    @Test
    fun keywords_are_lowercase_and_never_question_words() {
        for (l in lessons) for (s in l.sections) for (k in s.keywords) {
            assertTrue("${l.id}/${s.id} keyword $k", k == k.lowercase() && k.isNotBlank())
            assertFalse("${l.id}/${s.id} keyword $k", k in questionWords)
        }
    }

    @Test
    fun the_matcher_folds_the_albanian_letters() {
        assertTrue(OfflineAnswers.tokens("çfarë është një ëndërr").contains("enderr"))
        assertFalse(OfflineAnswers.tokens("çfarë është një procesor").contains("cfare"))
    }

    @Test
    fun an_albanian_question_reaches_the_albanian_lesson() {
        val sq = LessonData.forLanguage("sq")
        fun lessonOf(q: String): String? {
            val title = OfflineAnswers.answer(q, sq, UiLanguage.SQ).sentences.getOrNull(1) ?: return null
            return lessons.firstOrNull { l -> l.sections.any { "${it.title}." == title } }?.id
        }
        assertEquals("lesson_sq_online_safety", lessonOf("çfarë është phishing"))
        assertEquals("lesson_sq_nervous_system", lessonOf("çfarë është refleksi"))
        assertEquals("lesson_sq_hardware_software", lessonOf("çfarë është procesori"))
        assertEquals("lesson_sq_statistics", lessonOf("çfarë është amplituda"))
    }

    @Test
    fun the_albanian_fallback_messages_are_albanian() {
        val none = OfflineAnswers.answer("zzzz", LessonData.forLanguage("sq"), UiLanguage.SQ)
        assertFalse(none.matched)
        assertTrue(none.sentences[0].startsWith("Nuk arrij"))
        assertTrue(none.sentences[1].startsWith("Provo të pyesësh"))
        val yes = OfflineAnswers.answer("çfarë është phishing", LessonData.forLanguage("sq"), UiLanguage.SQ)
        assertTrue(yes.sentences[0].startsWith("Nuk arrij"))
        assertEquals("I can't reach the AI server, so this is from the lesson.", OfflineAnswers.answer("what is phishing").sentences[0])
    }
}
