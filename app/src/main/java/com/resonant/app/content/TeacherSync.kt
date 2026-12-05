package com.resonant.app.content

import android.content.Context
import com.resonant.app.network.TeacherClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * The student side of the teacher site. A student joins a class once; after that [sync] pulls the
 * lessons the teacher approved and files each one as the person's own material (so it shows in
 * My material, Chat can answer from it) plus a quiz in the Quizzes list. [reportOpened] and
 * [reportQuiz] tell the teacher. Plain SharedPreferences, like the other small stores.
 * Every function is safe to call when not joined or offline: it just does nothing.
 */
object TeacherSync {

    /** The teacher site the app asks first. The person can change it on the Join a class screen. */
    const val DEFAULT_SITE = "https://resonantai.netlify.app"

    private const val PREFS = "resonant_teacher"
    private const val K_SITE = "site"
    private const val K_STUDENT = "student_id"
    private const val K_CLASS = "class_name"
    private const val K_LAST = "last_now"
    private const val K_IMPORTED = "imported"      // { remoteLessonId: materialId }
    private const val K_OPENED = "opened"          // [ remoteLessonId ] already reported
    private const val K_PENDING = "pending_quiz"   // [ { lesson, score, total } ] not yet delivered
    private const val OVERLAP_SECONDS = 10L

    private val lock = Any()

    data class Membership(val site: String, val studentId: String, val className: String)

    private fun sp(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun site(c: Context): String = sp(c).getString(K_SITE, null)?.takeIf { it.isNotBlank() } ?: DEFAULT_SITE

    fun membership(c: Context): Membership? {
        val p = sp(c)
        val id = p.getString(K_STUDENT, null) ?: return null
        return Membership(site(c), id, p.getString(K_CLASS, "").orEmpty())
    }

    /** Joins by class code. Throws [TeacherClient.TeacherException] with a speakable message. */
    suspend fun join(c: Context, site: String, code: String, name: String): TeacherClient.Joined =
        withContext(Dispatchers.IO) {
            val joined = TeacherClient.join(site, code, name)
            synchronized(lock) {
                sp(c).edit()
                    .putString(K_SITE, site.trim())
                    .putString(K_STUDENT, joined.studentId)
                    .putString(K_CLASS, joined.className)
                    .remove(K_LAST)
                    .apply()
            }
            TeacherWork.schedule(c)
            joined
        }

    /** Leaves the class. Lessons already filed stay; they are the person's material now. */
    fun leave(c: Context) {
        synchronized(lock) { sp(c).edit().remove(K_STUDENT).remove(K_CLASS).remove(K_LAST).apply() }
        TeacherWork.cancel(c)
    }

    /**
     * Files any newly approved lessons. Returns the new ones (for the spoken announcement), or an
     * empty list when not joined, offline, or nothing is new. Never throws.
     */
    suspend fun sync(c: Context): List<TeacherLessons.Remote> = withContext(Dispatchers.IO) {
        synchronized(lock) {
            val m = membership(c) ?: return@synchronized emptyList()
            val p = sp(c)
            val batch = try {
                TeacherClient.lessons(m.site, m.studentId, (p.getLong(K_LAST, 0L) - OVERLAP_SECONDS).coerceAtLeast(0L))
            } catch (e: Exception) {
                return@synchronized emptyList()
            }
            val imported = readMap(p.getString(K_IMPORTED, null))
            val store = MaterialStore.forContext(c)
            val fresh = mutableListOf<TeacherLessons.Remote>()
            for (json in batch.lessons) {
                val r = TeacherLessons.parse(json) ?: continue
                if (imported.has(r.id)) continue
                val entry = store.add(TeacherLessons.fileName(r), TeacherLessons.materialText(r), language = r.language, teacher = true) ?: continue
                TeacherLessons.quiz(r)?.let { GeneratedQuizStore.add(c, it) }
                imported.put(r.id, entry.id)
                fresh += r
            }
            p.edit().putString(K_IMPORTED, imported.toString()).putLong(K_LAST, batch.now).apply()
            flushPending(c, m)
            fresh
        }
    }

    /** The teacher sees who opened a lesson. Quiet on any failure; the next open tries again. */
    suspend fun reportOpened(c: Context, materialId: String) = withContext(Dispatchers.IO) {
        synchronized(lock) {
            val m = membership(c) ?: return@synchronized
            val imported = readMap(sp(c).getString(K_IMPORTED, null))
            val remote = imported.keys().asSequence().firstOrNull { imported.optString(it) == materialId } ?: return@synchronized
            val done = readArray(sp(c).getString(K_OPENED, null))
            if ((0 until done.length()).any { done.optString(it) == remote }) return@synchronized
            try {
                TeacherClient.opened(m.site, m.studentId, remote)
                sp(c).edit().putString(K_OPENED, done.put(remote).toString()).apply()
            } catch (e: Exception) { /* try again next time */ }
        }
    }

    /** Sends a finished teacher quiz. If the phone is offline the result waits and goes with the next [sync]. */
    suspend fun reportQuiz(c: Context, quizId: String, correct: Int, total: Int, missed: List<Int> = emptyList()) = withContext(Dispatchers.IO) {
        synchronized(lock) {
            val remote = TeacherLessons.remoteIdOf(quizId) ?: return@synchronized
            val m = membership(c) ?: return@synchronized
            try {
                TeacherClient.quiz(m.site, m.studentId, remote, correct, total, missed)
            } catch (e: Exception) {
                val pending = readArray(sp(c).getString(K_PENDING, null))
                pending.put(JSONObject().put("lesson", remote).put("score", correct).put("total", total).put("missed", JSONArray(missed)))
                sp(c).edit().putString(K_PENDING, pending.toString()).apply()
            }
        }
    }

    private fun flushPending(c: Context, m: Membership) {
        val pending = readArray(sp(c).getString(K_PENDING, null))
        if (pending.length() == 0) return
        val left = JSONArray()
        for (i in 0 until pending.length()) {
            val o = pending.optJSONObject(i) ?: continue
            try {
                val missed = o.optJSONArray("missed")?.let { a -> (0 until a.length()).map { a.optInt(it) } } ?: emptyList()
                TeacherClient.quiz(m.site, m.studentId, o.getString("lesson"), o.getInt("score"), o.getInt("total"), missed)
            } catch (e: Exception) {
                left.put(o)
            }
        }
        sp(c).edit().putString(K_PENDING, left.toString()).apply()
    }

    private fun readMap(s: String?) = try { JSONObject(s ?: "{}") } catch (e: Exception) { JSONObject() }
    private fun readArray(s: String?) = try { JSONArray(s ?: "[]") } catch (e: Exception) { JSONArray() }
}
