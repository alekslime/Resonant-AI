package com.resonant.app.i18n

import com.resonant.app.content.LessonBrowse
import com.resonant.app.content.LessonData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StrTest {

    private fun placeholders(text: String) = Regex("%s").findAll(text).count()

    @Test
    fun every_text_exists_in_both_languages() {
        for (s in Str.entries) {
            assertTrue("${s.name} en", s.en.isNotBlank())
            assertTrue("${s.name} sq", s.sq.isNotBlank())
        }
    }

    @Test
    fun both_languages_have_the_same_placeholders() {
        for (s in Str.entries) assertEquals(s.name, placeholders(s.en), placeholders(s.sq))
    }

    @Test
    fun no_text_has_a_stray_percent_or_dollar() {
        for (s in Str.entries) for (t in listOf(s.en, s.sq)) {
            assertEquals("${s.name} percent", placeholders(t), t.count { it == '%' })
            assertFalse("${s.name} dollar", t.contains('$'))
        }
    }

    @Test
    fun albanian_texts_differ_from_english_except_the_shared_ones() {
        val shared = setOf("LANGUAGE_ROW", "MODE_MANUAL_LABEL")
        for (s in Str.entries) if (s.name !in shared) assertFalse(s.name, s.en == s.sq)
    }

    @Test
    fun format_fills_placeholders_in_order() {
        assertEquals("Opening Lessons.", Str.OPENING.format(UiLanguage.EN, "Lessons"))
        assertEquals("Po hap Mësimet.", Str.OPENING.format(UiLanguage.SQ, "Mësimet"))
        assertEquals("Chat", Str.HOME_CHAT.format(UiLanguage.EN))
    }

    @Test
    fun language_ids_round_trip_and_unknown_means_english() {
        for (l in UiLanguage.entries) assertEquals(l, UiLanguage.byId(l.id))
        assertEquals(UiLanguage.EN, UiLanguage.byId(null))
        assertEquals(UiLanguage.EN, UiLanguage.byId("de"))
        assertEquals("sq", UiLanguage.SQ.locale.language)
        assertEquals("AL", UiLanguage.SQ.locale.country)
    }

    @Test
    fun every_subject_has_a_name_in_both_languages() {
        for (s in com.resonant.app.content.Curriculum.subjects) {
            assertFalse(s.name, UiNames.subject(UiLanguage.SQ, s.name) == s.name)
            assertEquals(s.name, UiNames.subject(UiLanguage.EN, s.name))
        }
    }

    @Test
    fun group_names_and_counts_read_right_in_both_languages() {
        val g = LessonBrowse.Group("7", "Grade 7", 6, 3)
        assertEquals("Grade 7", UiNames.groupLabel(UiLanguage.EN, "7"))
        assertEquals("Klasa 7", UiNames.groupLabel(UiLanguage.SQ, "7"))
        assertEquals("6 lessons in 3 subjects", UiNames.groupSummary(UiLanguage.EN, g))
        assertEquals("6 mësime në 3 lëndë", UiNames.groupSummary(UiLanguage.SQ, g))
        assertEquals("Klasa 7. 6 mësime në 3 lëndë.", UiNames.groupSpoken(UiLanguage.SQ, g))
        val one = LessonBrowse.Group("8", "Grade 8", 1, 1)
        assertEquals("1 lesson in 1 subject", UiNames.groupSummary(UiLanguage.EN, one))
        assertEquals("1 mësim në 1 lëndë", UiNames.groupSummary(UiLanguage.SQ, one))
        val own = LessonBrowse.Group(LessonBrowse.OWN, "My material", 2, 0)
        assertEquals("2 items", UiNames.groupSummary(UiLanguage.EN, own))
        assertEquals("Materialet e mia", UiNames.groupLabel(UiLanguage.SQ, LessonBrowse.OWN))
        assertEquals("Mësime të tjera", UiNames.groupLabel(UiLanguage.SQ, LessonBrowse.MORE))
        assertEquals("Nga mësuesi", UiNames.groupLabel(UiLanguage.SQ, LessonBrowse.TEACHER))
    }

    @Test
    fun the_english_group_texts_match_the_ones_in_lesson_browse() {
        val groups = LessonBrowse.groups(LessonData.allLessons, listOf(LessonBrowse.Own("a", "b"), LessonBrowse.Own("t", "u", teacher = true)))
        for (g in groups) {
            assertEquals(g.key, g.label, UiNames.groupLabel(UiLanguage.EN, g.key))
            assertEquals(g.key, g.summary, UiNames.groupSummary(UiLanguage.EN, g))
            assertEquals(g.key, g.spoken, UiNames.groupSpoken(UiLanguage.EN, g))
        }
    }

    @Test
    fun a_lesson_is_spoken_with_its_subject_in_the_chosen_language() {
        val entry = LessonBrowse.Entry("x", "Bones and Muscles", "Biology", own = false)
        assertEquals("Biology: Bones and Muscles", UiNames.entrySpoken(UiLanguage.EN, entry))
        assertEquals("Biologji: Bones and Muscles", UiNames.entrySpoken(UiLanguage.SQ, entry))
        assertEquals("notes", UiNames.entrySpoken(UiLanguage.SQ, LessonBrowse.Entry("m", "notes", "", own = true)))
        assertEquals(entry.spoken, UiNames.entrySpoken(UiLanguage.EN, entry))
    }
}
