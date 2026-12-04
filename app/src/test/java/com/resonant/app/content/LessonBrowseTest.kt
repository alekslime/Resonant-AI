package com.resonant.app.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonBrowseTest {

    private val builtIn = LessonData.allLessons
    private val own = listOf(LessonBrowse.Own("m1", "notes"), LessonBrowse.Own("m2", "chapter"))

    @Test
    fun grades_come_first_then_more_lessons_then_own_material() {
        assertEquals(listOf("7", "8", "9", "more", "own"), LessonBrowse.groups(builtIn, own).map { it.key })
        assertEquals(listOf("7", "8", "9", "more"), LessonBrowse.groups(builtIn, emptyList()).map { it.key })
    }

    @Test
    fun every_built_in_lesson_is_in_exactly_one_group() {
        val groups = LessonBrowse.groups(builtIn, emptyList())
        assertEquals(builtIn.size, groups.sumOf { it.lessons })
        val ids = groups.flatMap { LessonBrowse.entries(it.key, builtIn, emptyList()) }.map { it.id }
        assertEquals(builtIn.map { it.id }.sorted(), ids.sorted())
        for (g in groups) assertEquals(g.key, g.lessons, LessonBrowse.entries(g.key, builtIn, emptyList()).size)
    }

    @Test
    fun a_grade_holds_only_its_own_lessons() {
        for (grade in 7..9) {
            val ids = LessonBrowse.entries(grade.toString(), builtIn, emptyList()).map { it.id }
            assertTrue(ids.isNotEmpty())
            assertTrue(builtIn.filter { it.id in ids }.all { it.grade == grade })
        }
    }

    @Test
    fun more_lessons_are_the_ones_without_a_grade() {
        val ids = LessonBrowse.entries(LessonBrowse.MORE, builtIn, emptyList()).map { it.id }
        assertEquals(builtIn.filter { it.grade == 0 }.map { it.id }.sorted(), ids.sorted())
    }

    @Test
    fun a_subject_never_appears_twice_in_one_group() {
        for (key in listOf("7", "8", "9", LessonBrowse.MORE)) {
            val subjects = LessonBrowse.entries(key, builtIn, emptyList()).map { it.subject }
            val runs = subjects.filterIndexed { i, s -> i == 0 || subjects[i - 1] != s }
            assertEquals(key, runs.size, runs.toSet().size)
            assertTrue(key, subjects.all { it.isNotBlank() })
        }
    }

    @Test
    fun subjects_follow_the_curriculum_order() {
        for (key in listOf("7", "8", "9", LessonBrowse.MORE)) {
            val order = LessonBrowse.entries(key, builtIn, emptyList()).map { e -> Curriculum.subjects.indexOfFirst { it.name == e.subject } }
            assertEquals(key, order.sorted(), order)
            assertTrue(key, order.all { it >= 0 })
        }
    }

    @Test
    fun own_material_keeps_its_order_and_is_marked_own() {
        val entries = LessonBrowse.entries(LessonBrowse.OWN, builtIn, own)
        assertEquals(listOf("m1", "m2"), entries.map { it.id })
        assertTrue(entries.all { it.own && it.subject.isBlank() })
        assertEquals("notes", entries[0].spoken)
    }

    @Test
    fun teacher_lessons_get_their_own_group_first_and_leave_my_material() {
        val mixed = listOf(LessonBrowse.Own("m1", "notes"), LessonBrowse.Own("m2", "Geography", teacher = true))
        val groups = LessonBrowse.groups(builtIn, mixed)
        assertEquals(listOf("teacher", "7", "8", "9", "more", "own"), groups.map { it.key })
        assertEquals("From your teacher. 1 lesson.", groups.first().spoken)
        assertEquals(listOf("m2"), LessonBrowse.entries(LessonBrowse.TEACHER, builtIn, mixed).map { it.id })
        assertEquals(listOf("m1"), LessonBrowse.entries(LessonBrowse.OWN, builtIn, mixed).map { it.id })
        assertEquals("From your teacher", LessonBrowse.label("teacher"))
    }

    @Test
    fun teacher_entries_drop_the_prefix_an_older_filing_gave_them() {
        val mixed = listOf(
            LessonBrowse.Own("m1", "From your teacher: Geography", teacher = true),
            LessonBrowse.Own("m2", "Nga mësuesi: Gjeografia", teacher = true),
            LessonBrowse.Own("m3", "Biology", teacher = true)
        )
        assertEquals(
            listOf("Geography", "Gjeografia", "Biology"),
            LessonBrowse.entries(LessonBrowse.TEACHER, builtIn, mixed).map { it.title }
        )
    }

    @Test
    fun there_is_no_teacher_group_without_teacher_lessons() {
        assertTrue(LessonBrowse.groups(builtIn, own).none { it.key == LessonBrowse.TEACHER })
        assertTrue(LessonBrowse.entries(LessonBrowse.TEACHER, builtIn, own).isEmpty())
    }

    @Test
    fun an_unknown_group_is_empty() {
        assertTrue(LessonBrowse.entries("6", builtIn, own).isEmpty())
        assertTrue(LessonBrowse.entries("nope", builtIn, own).isEmpty())
    }

    @Test
    fun the_spoken_forms_name_the_subject_and_count() {
        val entry = LessonBrowse.entries("8", builtIn, emptyList()).first { it.id == "lesson_breathing" }
        assertEquals("Biology: Breathing and the Lungs", entry.spoken)
        assertEquals("Grade 7. 2 lessons in 1 subject.", LessonBrowse.Group("7", "Grade 7", 2, 1).spoken)
        assertEquals("Grade 7. 1 lesson in 1 subject.", LessonBrowse.Group("7", "Grade 7", 1, 1).spoken)
        assertEquals("My material. 1 item.", LessonBrowse.Group(LessonBrowse.OWN, "My material", 1, 0).spoken)
        assertEquals("My material. 3 items.", LessonBrowse.Group(LessonBrowse.OWN, "My material", 3, 0).spoken)
        assertEquals("Grade 9", LessonBrowse.label("9"))
        assertEquals("More lessons", LessonBrowse.label("more"))
        assertEquals("My material", LessonBrowse.label("own"))
    }

    @Test
    fun a_language_keeps_only_its_own_lessons() {
        val sq = LessonBrowse.groups(builtIn, emptyList(), "sq")
        assertEquals(listOf("7", "8"), sq.map { it.key })
        assertEquals(builtIn.count { it.language == "sq" }, sq.sumOf { it.lessons })
        assertTrue(LessonBrowse.entries("8", builtIn, emptyList(), "sq").all { e -> builtIn.first { it.id == e.id }.language == "sq" })
        assertTrue(LessonBrowse.entries("8", builtIn, emptyList(), "en").none { e -> builtIn.first { it.id == e.id }.language == "sq" })
        assertEquals(builtIn.count { it.language == "en" }, LessonBrowse.groups(builtIn, emptyList(), "en").sumOf { it.lessons })
    }
}
