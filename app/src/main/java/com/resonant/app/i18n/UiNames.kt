package com.resonant.app.i18n

import com.resonant.app.content.LessonBrowse

object UiNames {

    fun subject(language: UiLanguage, subject: String): String = when (subject) {
        "English" -> Str.SUBJECT_ENGLISH.text(language)
        "Math" -> Str.SUBJECT_MATH.text(language)
        "Biology" -> Str.SUBJECT_BIOLOGY.text(language)
        "Physics" -> Str.SUBJECT_PHYSICS.text(language)
        "Chemistry" -> Str.SUBJECT_CHEMISTRY.text(language)
        "History" -> Str.SUBJECT_HISTORY.text(language)
        "Geography" -> Str.SUBJECT_GEOGRAPHY.text(language)
        "Civics" -> Str.SUBJECT_CIVICS.text(language)
        "Music" -> Str.SUBJECT_MUSIC.text(language)
        "Computer science" -> Str.SUBJECT_COMPUTER_SCIENCE.text(language)
        else -> subject
    }

    fun groupLabel(language: UiLanguage, key: String): String = when (key) {
        LessonBrowse.OWN -> Str.MY_MATERIAL.text(language)
        LessonBrowse.TEACHER -> Str.FROM_YOUR_TEACHER.text(language)
        LessonBrowse.MORE -> Str.MORE_LESSONS.text(language)
        else -> if (key.toIntOrNull() != null) Str.GRADE.format(language, key) else Str.LESSONS.text(language)
    }

    fun groupSummary(language: UiLanguage, group: LessonBrowse.Group): String {
        val own = group.key == LessonBrowse.OWN
        val count = if (own) {
            counted(language, group.lessons, Str.COUNT_ITEM_ONE, Str.COUNT_ITEM_MANY)
        } else {
            counted(language, group.lessons, Str.COUNT_LESSON_ONE, Str.COUNT_LESSON_MANY)
        }
        if (own || group.subjects == 0) return count
        val subjects = counted(language, group.subjects, Str.COUNT_SUBJECT_ONE, Str.COUNT_SUBJECT_MANY)
        return Str.COUNT_IN.format(language, count, subjects)
    }

    fun groupSpoken(language: UiLanguage, group: LessonBrowse.Group): String =
        "${groupLabel(language, group.key)}. ${groupSummary(language, group)}."

    fun entrySpoken(language: UiLanguage, entry: LessonBrowse.Entry): String =
        if (entry.subject.isBlank()) entry.title else "${subject(language, entry.subject)}: ${entry.title}"

    private fun counted(language: UiLanguage, n: Int, one: Str, many: Str): String =
        if (n == 1) one.text(language) else many.format(language, n)
}
