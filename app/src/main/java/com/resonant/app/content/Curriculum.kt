package com.resonant.app.content

/**
 * How built-in lessons are grouped: learning area, then subject, then grade.
 *
 * The areas follow the learning areas of the Albanian core curriculum (languages and communication,
 * mathematics, natural sciences, society and environment, the arts). The subject-to-area split and the
 * grade given to each lesson are PROVISIONAL: check them against the current Albanian programs and a
 * teacher before calling any lesson aligned. Pure Kotlin, no Android: tested on the JVM.
 */
object Curriculum {

    const val LANGUAGES = "Languages and communication"
    const val MATHEMATICS = "Mathematics"
    const val NATURAL_SCIENCES = "Natural sciences"
    const val SOCIETY = "Society and environment"
    const val ARTS = "The arts"
    const val OTHER = "Other lessons"

    data class Subject(val name: String, val area: String)

    /** In display order: area first, then subject. */
    val subjects: List<Subject> = listOf(
        Subject("English", LANGUAGES),
        Subject("Math", MATHEMATICS),
        Subject("Biology", NATURAL_SCIENCES),
        Subject("Physics", NATURAL_SCIENCES),
        Subject("Chemistry", NATURAL_SCIENCES),
        Subject("History", SOCIETY),
        Subject("Geography", SOCIETY),
        Subject("Civics", SOCIETY),
        Subject("Music", ARTS),
        Subject("Computer science", OTHER)
    )

    val grades: IntRange = 7..9

    /** Subjects for the first lessons, written before grades existed: subject only, no grade. */
    private val earlierLessons: Map<String, String> = mapOf(
        "lesson_photosynthesis" to "Biology", "lesson_cells" to "Biology", "lesson_ecosystems" to "Biology",
        "lesson_plant_adaptations" to "Biology", "lesson_heart" to "Biology", "lesson_digestion" to "Biology",
        "lesson_sound" to "Physics", "lesson_newton" to "Physics",
        "lesson_plate_tectonics" to "Geography", "lesson_water_cycle" to "Geography",
        "lesson_continents_oceans" to "Geography", "lesson_solar_system" to "Geography",
        "lesson_fractions" to "Math", "lesson_percentages" to "Math",
        "lesson_parts_of_speech" to "English", "lesson_ancient_egypt" to "History",
        "lesson_binary_search" to "Computer science", "lesson_sorting" to "Computer science"
    )

    fun areaOf(subject: String): String? = subjects.firstOrNull { it.name == subject }?.area

    fun subjectOf(lesson: Lesson): String = lesson.subject.ifBlank { earlierLessons[lesson.id] ?: "" }

    /** Position for sorting: area and subject by [subjects], then grade. Unknown subjects sort last. */
    fun sortKey(subject: String, grade: Int): Int {
        val i = subjects.indexOfFirst { it.name == subject }
        return (if (i < 0) subjects.size else i) * 100 + grade
    }

    /** What the list shows and speaks for a lesson, e.g. "Grade 7 Biology: Classifying living things". */
    fun listTitle(lesson: Lesson): String {
        val subject = subjectOf(lesson)
        return when {
            subject.isBlank() -> lesson.title
            lesson.grade > 0 -> "Grade ${lesson.grade} $subject: ${lesson.title}"
            else -> "$subject: ${lesson.title}"
        }
    }

    /** Spoken category for a quiz, e.g. "Biology, grade 7". */
    fun categoryFor(subject: String, grade: Int): String = if (grade > 0) "$subject, grade $grade" else subject
}
