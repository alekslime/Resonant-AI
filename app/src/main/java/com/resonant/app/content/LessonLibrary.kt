package com.resonant.app.content

/**
 * The built-in lessons followed by the person's own material, in that order.
 * Built-in titles carry the subject and grade ("Grade 7 Biology: ..."), see [Curriculum.listTitle].
 * The list screen only needs ids and titles, so [items] reads the small index and never parses.
 */
object LessonLibrary {

    data class Item(val id: String, val title: String, val own: Boolean)

    fun items(store: MaterialStore): List<Item> =
        LessonData.allLessons.map { Item(it.id, Curriculum.listTitle(it), own = false) } +
            store.list().map { Item(it.id, it.title, own = true) }

    /** The person's own material with this id, or null for a built-in lesson, no id or a missing file. */
    fun active(store: MaterialStore, id: String?): Lesson? {
        if (id == null || LessonData.allLessons.any { it.id == id }) return null
        return store.lesson(id)
    }

    /** Null when no lesson has this id. Parses the material when it is the person's own. */
    fun find(store: MaterialStore, id: String?): Lesson? {
        if (id == null) return null
        return LessonData.allLessons.firstOrNull { it.id == id } ?: store.lesson(id)
    }
}
