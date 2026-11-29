package com.resonant.app.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumTest {

    private val lessons = CurriculumContent.all
    private val quizzes = CurriculumContent.allQuizzes

    @Test
    fun every_lesson_has_a_known_subject_and_a_grade_from_seven_to_nine() {
        for (l in lessons) {
            assertNotNull("${l.id} subject", Curriculum.areaOf(l.subject))
            assertTrue("${l.id} grade", l.grade in Curriculum.grades)
        }
    }

    @Test
    fun lessons_and_quizzes_are_in_the_library() {
        assertTrue(LessonData.allLessons.containsAll(lessons))
        assertTrue(QuizData.allQuizSets.containsAll(quizzes))
    }

    @Test
    fun each_lesson_has_a_quiz_of_the_same_subject_and_grade() {
        assertEquals(lessons.size, quizzes.size)
        for (l in lessons) {
            val quiz = quizzes.single { it.subject == l.subject && it.grade == l.grade }
            assertEquals(Curriculum.categoryFor(l.subject, l.grade), quiz.category)
            assertTrue("${quiz.id} has too few questions", quiz.questions.size >= 4)
        }
    }

    @Test
    fun lessons_are_listed_by_subject_then_grade() {
        val keys = lessons.map { Curriculum.sortKey(it.subject, it.grade) }
        assertEquals(keys.sorted(), keys)
        assertEquals(keys.size, keys.toSet().size)
    }

    @Test
    fun every_new_lesson_has_five_sections_with_a_summary_and_keywords() {
        for (l in lessons) {
            assertEquals(l.id, 5, l.sections.size)
            assertEquals("Key takeaway", l.sections.last().title)
            for (s in l.sections) assertTrue("${l.id}/${s.id}", s.keywords.isNotEmpty() && s.units.size >= 3)
        }
    }

    @Test
    fun list_titles_name_the_subject_and_grade() {
        val biology = lessons.first { it.subject == "Biology" }
        assertEquals("Grade 7 Biology: Classifying Living Things", Curriculum.listTitle(biology))
        val earlier = LessonData.allLessons.first { it.id == "lesson_cells" }
        assertEquals("Biology: ${earlier.title}", Curriculum.listTitle(earlier))
        assertEquals("notes", Curriculum.listTitle(Lesson("x", "notes", emptyList())))
    }

    @Test
    fun every_built_in_lesson_has_a_subject() {
        for (l in LessonData.allLessons) assertTrue("${l.id} has no subject", Curriculum.subjectOf(l).isNotBlank())
    }

    @Test
    fun the_no_lesson_reply_does_not_read_every_title() {
        val reply = OfflineAnswers.answer("zzzz qqqq", LessonData.allLessons).sentences.last()
        assertTrue(reply, reply.length < 200)
    }

    @Test
    fun a_question_about_a_new_lesson_reaches_that_lesson() {
        fun title(q: String) = OfflineAnswers.answer(q, LessonData.allLessons).sentences.getOrNull(1)
        assertEquals("When do we use the past simple?", title("what is the past simple"))
        assertEquals("Acids and bases around us.", title("tell me about acids"))
        assertEquals("The triangle.", title("how do you find the area of a triangle"))
        assertEquals("The League of Prizren.", title("what is the league of prizren"))
        assertEquals("Harmony and dynamics.", title("what is a chord"))
    }
}
