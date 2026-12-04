package com.resonant.app.content

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TeacherLessonsTest {

    private fun lesson(
        quiz: JSONArray = JSONArray().put(question("Q1?", listOf("a", "b", "c", "d"), 2)),
        lang: String = "en"
    ) = JSONObject()
        .put("id", "ab12cd34ef")
        .put("title", "Photosynthesis")
        .put("lang", lang)
        .put("approved_at", 1000)
        .put("sections", JSONArray(
            (1..5).map { JSONObject().put("heading", if (it == 5) "Key takeaway" else "Part $it").put("body", "Body $it. More $it.") }
        ))
        .put("quiz", quiz)

    private fun question(q: String, opts: List<String>, correct: Int) =
        JSONObject().put("question", q).put("options", JSONArray(opts)).put("correct", correct)

    @Test
    fun parses_a_lesson() {
        val r = TeacherLessons.parse(lesson())!!
        assertEquals("ab12cd34ef", r.id)
        assertEquals("en", r.language)
        assertEquals(5, r.sections.size)
        assertEquals(1, r.questions.size)
    }

    @Test
    fun rejects_a_lesson_without_an_id_or_text() {
        assertNull(TeacherLessons.parse(lesson().put("id", "")))
        assertNull(TeacherLessons.parse(lesson().put("id", "../x")))
        assertNull(TeacherLessons.parse(lesson().put("sections", JSONArray())))
        assertNull(TeacherLessons.parse(JSONObject()))
    }

    @Test
    fun empty_sections_are_dropped() {
        val o = lesson().put("sections", JSONArray()
            .put(JSONObject().put("heading", "A").put("body", "One."))
            .put(JSONObject().put("heading", "B").put("body", "   ")))
        assertEquals(1, TeacherLessons.parse(o)!!.sections.size)
    }

    @Test
    fun material_text_reads_back_as_five_sections_with_the_same_titles() {
        val r = TeacherLessons.parse(lesson())!!
        val parsed = MaterialParser.parse("m1", TeacherLessons.title(r), TeacherLessons.materialText(r))!!
        assertEquals(5, parsed.sections.size)
        assertEquals("Key takeaway", parsed.sections.last().title)
        assertEquals("Part 1", parsed.sections.first().title)
        assertTrue(parsed.sections.first().units.size >= 2)
    }

    @Test
    fun a_hash_in_the_teachers_text_cannot_make_a_new_section() {
        val o = lesson().put("sections", JSONArray()
            .put(JSONObject().put("heading", "# Big").put("body", "# Not a heading.\nSecond line.")))
        val r = TeacherLessons.parse(o)!!
        val parsed = MaterialParser.parse("m1", "T", TeacherLessons.materialText(r))!!
        assertEquals(1, parsed.sections.size)
        assertEquals("Big", parsed.sections[0].title)
    }

    @Test
    fun a_blank_heading_becomes_part_n() {
        val o = lesson().put("sections", JSONArray().put(JSONObject().put("heading", "").put("body", "One.")))
        assertTrue(TeacherLessons.materialText(TeacherLessons.parse(o)!!).startsWith("# Part 1"))
    }

    @Test
    fun titles_say_who_it_is_from_in_both_languages() {
        assertEquals("From your teacher: Photosynthesis", TeacherLessons.title(TeacherLessons.parse(lesson())!!))
        assertEquals("Nga mësuesi: Photosynthesis", TeacherLessons.title(TeacherLessons.parse(lesson(lang = "sq"))!!))
    }

    @Test
    fun the_lesson_name_has_no_prefix_because_the_group_already_says_it() {
        assertEquals("Photosynthesis.md", TeacherLessons.fileName(TeacherLessons.parse(lesson())!!))
        assertEquals("Photosynthesis.md", TeacherLessons.fileName(TeacherLessons.parse(lesson(lang = "sq"))!!))
        assertEquals("A B.md", TeacherLessons.fileName(TeacherLessons.parse(lesson().put("title", "A/B"))!!))
    }

    @Test
    fun a_prefix_from_an_older_filing_is_stripped_for_display() {
        assertEquals("Photosynthesis", TeacherLessons.withoutPrefix("From your teacher: Photosynthesis"))
        assertEquals("Photosynthesis", TeacherLessons.withoutPrefix("Nga mësuesi: Photosynthesis"))
        assertEquals("Photosynthesis", TeacherLessons.withoutPrefix("Photosynthesis"))
    }

    @Test
    fun missed_questions_are_reported_by_their_position_in_the_quiz() {
        val quiz = JSONArray()
            .put(question("Q1?", listOf("a", "b"), 0))
            .put(question("Q2?", listOf("a", "b"), 1))
            .put(question("Q3?", listOf("a", "b"), 0))
        val set = TeacherLessons.quiz(TeacherLessons.parse(lesson(quiz))!!)!!
        assertEquals(listOf(0, 2), TeacherLessons.missedIndices(set, listOf(set.questions[2], set.questions[0])))
        assertEquals(emptyList<Int>(), TeacherLessons.missedIndices(set, emptyList()))
    }

    @Test
    fun quiz_keeps_the_right_answer() {
        val q = TeacherLessons.quiz(TeacherLessons.parse(lesson())!!)!!
        assertEquals("t_ab12cd34ef", q.id)
        assertEquals(4, q.questions[0].options.size)
        assertEquals(2, q.questions[0].correctIndex)
        assertEquals('C', q.questions[0].options[2].letter)
        assertTrue(q.questions[0].explanation.contains("C: c"))
    }

    @Test
    fun blank_options_are_dropped_and_the_answer_moves_with_its_option() {
        val quiz = JSONArray().put(question("Q?", listOf("", "b", "", "d"), 3))
        val q = TeacherLessons.quiz(TeacherLessons.parse(lesson(quiz))!!)!!.questions[0]
        assertEquals(listOf("b", "d"), q.options.map { it.text })
        assertEquals(1, q.correctIndex)
    }

    @Test
    fun unusable_questions_are_skipped() {
        val quiz = JSONArray()
            .put(question("", listOf("a", "b"), 0))
            .put(question("Blank answer?", listOf("a", "", "c"), 1))
            .put(question("One option?", listOf("a", "", ""), 0))
            .put(question("Out of range?", listOf("a", "b"), 5))
            .put(question("Fine?", listOf("a", "b"), 1))
        val r = TeacherLessons.parse(lesson(quiz))!!
        assertEquals(listOf("Fine?"), r.questions.map { it.prompt })
    }

    @Test
    fun no_questions_means_no_quiz() {
        assertNull(TeacherLessons.quiz(TeacherLessons.parse(lesson(JSONArray()))!!))
    }

    @Test
    fun quiz_ids_round_trip() {
        assertEquals("ab12", TeacherLessons.remoteIdOf(TeacherLessons.quizId("ab12")))
        assertNull(TeacherLessons.remoteIdOf("q_binary_search"))
        assertNull(TeacherLessons.remoteIdOf("t_"))
    }

    @Test
    fun announcement_is_spoken_in_the_lessons_language() {
        val en = TeacherLessons.parse(lesson())!!
        val sq = TeacherLessons.parse(lesson(lang = "sq"))!!
        assertTrue(TeacherLessons.announcement(listOf(en)).startsWith("New lesson from your teacher: Photosynthesis"))
        assertTrue(TeacherLessons.announcement(listOf(sq)).startsWith("Mësim i ri nga mësuesi"))
        assertTrue(TeacherLessons.announcement(listOf(en, en)).startsWith("2 new lessons"))
        assertNotNull(TeacherLessons.announcement(listOf(sq, sq)))
    }
}
