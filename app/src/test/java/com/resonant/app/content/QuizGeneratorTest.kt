package com.resonant.app.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizGeneratorTest {

    private fun q(correct: Int = 1, options: String = "\"a\",\"b\",\"c\",\"d\"") =
        """{"prompt":"What?","options":[$options],"correct":$correct,"explanation":"Because."}"""

    private fun reply(vararg questions: String, title: String = "Cells") =
        """{"title":"$title","questions":[${questions.joinToString(",")}]}"""

    @Test
    fun spots_the_request_in_english_and_italian() {
        assertTrue(QuizGenerator.isQuizRequest("test me"))
        assertTrue(QuizGenerator.isQuizRequest("Test me!"))
        assertTrue(QuizGenerator.isQuizRequest("ok, test me on cells please"))
        assertTrue(QuizGenerator.isQuizRequest("Me testo."))
        assertTrue(QuizGenerator.isQuizRequest("ME TESTO sulle cellule"))
        assertTrue(QuizGenerator.isQuizRequest("Më testo!"))
    }

    @Test
    fun does_not_fire_on_ordinary_questions() {
        assertFalse(QuizGenerator.isQuizRequest(""))
        assertFalse(QuizGenerator.isQuizRequest("what is a latest test"))
        assertFalse(QuizGenerator.isQuizRequest("contest me"))
        assertFalse(QuizGenerator.isQuizRequest("how do I test my code"))
        // The agent's spoken quiz keeps these.
        assertFalse(QuizGenerator.isQuizRequest("quiz me"))
        assertFalse(QuizGenerator.isQuizRequest("start a quiz"))
    }

    @Test
    fun parses_a_clean_reply() {
        val quiz = QuizGenerator.parse(reply(q(0), q(1), q(2), q(3), q(1)), "quiz_gen_1")!!
        assertEquals("quiz_gen_1", quiz.id)
        assertEquals("Cells", quiz.title)
        assertEquals(QuizGenerator.CATEGORY, quiz.category)
        assertEquals(5, quiz.questions.size)
        assertEquals(listOf('A', 'B', 'C', 'D'), quiz.questions[0].options.map { it.letter })
        assertEquals(2, quiz.questions[2].correctIndex)
        assertEquals("quiz_gen_1_q1", quiz.questions[0].id)
    }

    @Test
    fun reads_json_wrapped_in_fences_and_chatter() {
        val raw = "Sure! Here you go:\n```json\n" + reply(q(), q(), q()) + "\n```\nGood luck."
        assertEquals(3, QuizGenerator.parse(raw, "x")!!.questions.size)
    }

    @Test
    fun braces_inside_strings_do_not_break_extraction() {
        val tricky = """{"title":"Sets {x}","questions":[${q()},${q()},${q()}]}"""
        assertEquals("Sets {x}", QuizGenerator.parse("note: $tricky", "x")!!.title)
    }

    @Test
    fun drops_bad_questions_and_keeps_the_good_ones() {
        val raw = reply(q(), q(correct = 7), q(options = "\"a\",\"b\""), q(), q(options = "\"a\",\"\",\"c\",\"d\""), q())
        val quiz = QuizGenerator.parse(raw, "x")!!
        assertEquals(3, quiz.questions.size)
        assertEquals("x_q3", quiz.questions.last().id)
    }

    @Test
    fun rejects_replies_with_too_few_good_questions_or_no_json() {
        assertNull(QuizGenerator.parse(reply(q(), q()), "x"))
        assertNull(QuizGenerator.parse("I cannot do that.", "x"))
        assertNull(QuizGenerator.parse("{\"title\":\"cut off\",\"questions\":[", "x"))
        assertNull(QuizGenerator.parse("", "x"))
    }

    @Test
    fun a_missing_title_gets_a_default_and_a_long_one_is_cut() {
        assertEquals("Quiz", QuizGenerator.parse("""{"questions":[${q()},${q()},${q()}]}""", "x")!!.title)
        assertEquals(60, QuizGenerator.parse(reply(q(), q(), q(), title = "t".repeat(200)), "x")!!.title.length)
    }

    @Test
    fun stored_quizzes_survive_a_round_trip() {
        val quiz = QuizGenerator.parse(reply(q(0), q(3), q(2)), "quiz_gen_9")!!
        val back = GeneratedQuizStore.fromJson(GeneratedQuizStore.toJson(listOf(quiz)))
        assertEquals(listOf(quiz), back)
        assertNotNull(back.first().questions.first().prompt.id)
    }

    @Test
    fun a_corrupt_entry_is_skipped_not_fatal() {
        val good = QuizGenerator.parse(reply(q(), q(), q()), "ok")!!
        val json = GeneratedQuizStore.toJson(listOf(good)).dropLast(1) + ",{\"id\":\"broken\"}]"
        assertEquals(listOf(good), GeneratedQuizStore.fromJson(json))
    }
}
