package com.resonant.app.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumMoreTest {

    private val lessons = CurriculumMore.all
    private val quizzes = CurriculumMore.allQuizzes
    private val questionWords = setOf("what", "how", "why", "when", "where", "who", "which")

    @Test
    fun the_new_content_is_part_of_the_library() {
        assertEquals(12, lessons.size)
        assertTrue(LessonData.allLessons.containsAll(lessons))
        assertTrue(QuizData.allQuizSets.containsAll(quizzes))
    }

    @Test
    fun ids_stay_unique_across_the_whole_library() {
        assertEquals(LessonData.allLessons.size, LessonData.allLessons.map { it.id }.toSet().size)
        assertEquals(QuizData.allQuizSets.size, QuizData.allQuizSets.map { it.id }.toSet().size)
        val questionIds = QuizData.allQuizSets.flatMap { it.questions }.map { it.id }
        assertEquals(questionIds.size, questionIds.toSet().size)
    }

    @Test
    fun every_lesson_has_a_known_subject_and_a_grade_from_seven_to_nine() {
        for (l in lessons) {
            assertTrue("${l.id} subject", Curriculum.areaOf(l.subject) != null)
            assertTrue("${l.id} grade", l.grade in Curriculum.grades)
        }
    }

    @Test
    fun every_lesson_has_five_sections_with_a_summary_and_keywords() {
        for (l in lessons) {
            assertEquals(l.id, 5, l.sections.size)
            assertEquals("Key takeaway", l.sections.last().title)
            assertEquals(l.id, l.sections.size, l.sections.map { it.id }.toSet().size)
            for (s in l.sections) assertTrue("${l.id}/${s.id}", s.keywords.isNotEmpty() && s.units.size >= 3)
        }
    }

    @Test
    fun each_lesson_has_a_matching_quiz() {
        assertEquals(lessons.size, quizzes.size)
        for (l in lessons) {
            val quiz = quizzes.single { it.id == l.id.replace("lesson_", "quiz_") }
            assertEquals(l.subject, quiz.subject)
            assertEquals(l.grade, quiz.grade)
            assertEquals(Curriculum.categoryFor(l.subject, l.grade), quiz.category)
            assertTrue("${quiz.id} has too few questions", quiz.questions.size >= 4)
        }
    }

    @Test
    fun every_question_is_well_formed() {
        for (set in quizzes) for (q in set.questions) {
            assertEquals("${q.id} options", 4, q.options.size)
            assertTrue("${q.id} correctIndex", q.correctIndex in q.options.indices)
            assertEquals("${q.id} letters", q.options.indices.map { 'A' + it }, q.options.map { it.letter })
            assertEquals("${q.id} repeats an option", q.options.size, q.options.map { it.text }.toSet().size)
            assertTrue("${q.id} has no explanation", q.explanation.isNotBlank())
        }
    }

    @Test
    fun the_right_answer_is_not_always_in_the_same_place() {
        val counts = quizzes.flatMap { it.questions }.groupingBy { it.correctIndex }.eachCount()
        assertEquals(setOf(0, 1, 2, 3), counts.keys)
        assertTrue(counts.toString(), counts.values.all { it >= 6 })
    }

    @Test
    fun everything_read_aloud_is_plain_text_with_numbers_as_words() {
        val spoken = lessons.flatMap { l -> listOf(l.title) + l.sections.flatMap { s -> listOf(s.title) + s.units.map { it.text } } } +
            quizzes.flatMap { s -> listOf(s.title) + s.questions.flatMap { q -> listOf(q.prompt.text, q.explanation) + q.options.map { it.text } } }
        for (t in spoken) {
            assertTrue("blank text", t.isNotBlank())
            assertFalse("\"$t\" has markdown or a symbol", t.any { it in "*#`_=+%<>/\\&^~|" })
            assertFalse("\"$t\" has a digit", t.any { it.isDigit() })
        }
    }

    @Test
    fun keywords_are_never_question_words() {
        for (l in lessons) for (s in l.sections) for (k in s.keywords) {
            assertFalse("${l.id}/${s.id} keyword $k", k.lowercase() in questionWords)
            assertTrue("${l.id}/${s.id} keyword $k", k == k.lowercase() && k.isNotBlank())
        }
    }

    @Test
    fun a_question_about_a_new_lesson_reaches_that_lesson() {
        fun lessonOf(q: String): String? {
            val title = OfflineAnswers.answer(q, LessonData.allLessons).sentences.getOrNull(1) ?: return null
            return lessons.firstOrNull { l -> l.sections.any { "${it.title}." == title || it.title == title } }?.id
        }
        assertEquals("lesson_bones_muscles", lessonOf("what do tendons do"))
        assertEquals("lesson_breathing", lessonOf("what are alveoli"))
        assertEquals("lesson_microbes", lessonOf("do antibiotics work on viruses"))
        assertEquals("lesson_inheritance", lessonOf("what is a recessive allele"))
        assertEquals("lesson_speed_motion", lessonOf("how do i calculate speed"))
        assertEquals("lesson_heat_temperature", lessonOf("what are conductors and insulators"))
        assertEquals("lesson_magnets", lessonOf("what happens when like poles meet"))
        assertEquals("lesson_circuits", lessonOf("what is ohm's law"))
        assertEquals("lesson_states_matter", lessonOf("what is sublimation"))
        assertEquals("lesson_mixtures", lessonOf("what is distillation"))
        assertEquals("lesson_atoms_elements", lessonOf("who made the periodic table"))
        assertEquals("lesson_chemical_reactions", lessonOf("what are reactants"))
    }
}
