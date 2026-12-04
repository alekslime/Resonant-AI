package com.resonant.app.content

/**
 * How the Lessons screens group the library: one group per grade (7 to 9), then the earlier lessons
 * that have no grade ("More lessons"), then the person's own material. Inside a group, lessons are
 * ordered by subject ([Curriculum.sortKey]), so every subject's lessons sit together.
 * Pure Kotlin, no Android: tested on the JVM.
 */
object LessonBrowse {

    const val MORE = "more"
    const val OWN = "own"
    const val TEACHER = "teacher"

    data class Own(val id: String, val title: String, val teacher: Boolean = false)

    data class Group(val key: String, val label: String, val lessons: Int, val subjects: Int) {

        val summary: String
            get() = when {
                key == OWN -> count(lessons, "item")
                subjects > 0 -> "${count(lessons, "lesson")} in ${count(subjects, "subject")}"
                else -> count(lessons, "lesson")
            }

        val spoken: String get() = "$label. $summary."
    }

    data class Entry(val id: String, val title: String, val subject: String, val own: Boolean) {

        val spoken: String get() = if (subject.isBlank()) title else "$subject: $title"
    }

    fun groups(allBuiltIn: List<Lesson>, own: List<Own>, language: String? = null): List<Group> {
        val builtIn = inLanguage(allBuiltIn, language)
        val result = mutableListOf<Group>()
        val fromTeacher = own.filter { it.teacher }
        val mine = own.filter { !it.teacher }
        if (fromTeacher.isNotEmpty()) result += Group(TEACHER, "From your teacher", fromTeacher.size, 0)
        for (grade in Curriculum.grades) {
            val lessons = builtIn.filter { it.grade == grade }
            if (lessons.isNotEmpty()) result += Group(grade.toString(), "Grade $grade", lessons.size, subjectCount(lessons))
        }
        val more = builtIn.filter { it.grade !in Curriculum.grades }
        if (more.isNotEmpty()) result += Group(MORE, "More lessons", more.size, subjectCount(more))
        if (mine.isNotEmpty()) result += Group(OWN, "My material", mine.size, 0)
        return result
    }

    fun entries(key: String, allBuiltIn: List<Lesson>, own: List<Own>, language: String? = null): List<Entry> {
        val builtIn = inLanguage(allBuiltIn, language)
        return when (key) {
            OWN -> own.filter { !it.teacher }.map { Entry(it.id, it.title, "", own = true) }
            TEACHER -> own.filter { it.teacher }.map { Entry(it.id, TeacherLessons.withoutPrefix(it.title), "", own = true) }
            MORE -> ordered(builtIn.filter { it.grade !in Curriculum.grades })
            else -> ordered(builtIn.filter { it.grade.toString() == key && it.grade in Curriculum.grades })
        }
    }

    private fun inLanguage(lessons: List<Lesson>, language: String?) =
        if (language == null) lessons else lessons.filter { it.language == language }

    fun label(key: String): String = when (key) {
        OWN -> "My material"
        TEACHER -> "From your teacher"
        MORE -> "More lessons"
        else -> if (key.toIntOrNull() in Curriculum.grades) "Grade $key" else "Lessons"
    }

    private fun ordered(lessons: List<Lesson>): List<Entry> =
        lessons.sortedBy { Curriculum.sortKey(Curriculum.subjectOf(it), it.grade) }
            .map { Entry(it.id, it.title, Curriculum.subjectOf(it), own = false) }

    private fun subjectCount(lessons: List<Lesson>) =
        lessons.map { Curriculum.subjectOf(it) }.filter { it.isNotBlank() }.toSet().size

    private fun count(n: Int, noun: String) = if (n == 1) "1 $noun" else "$n ${noun}s"
}
