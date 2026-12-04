package com.resonant.app.network

import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

/**
 * Talks to the teacher site (the Netlify functions in `teacher/`). The student side needs no key:
 * the class code is the secret. Blocking calls: run them off the main thread.
 * Every failure is a [TeacherException] with words that can be spoken as they are.
 */
object TeacherClient {

    class TeacherException(message: String) : Exception(message)

    data class Joined(val studentId: String, val className: String)

    /** [now] is the server's clock; ask for `after = now` next time to get only newer lessons. */
    data class Batch(val now: Long, val lessons: List<JSONObject>)

    /** "my-site.netlify.app/" becomes "https://my-site.netlify.app". Null when blank. */
    internal fun normalizeBase(address: String): String? {
        val a = address.trim().trimEnd('/')
        if (a.isEmpty()) return null
        return if (a.startsWith("http://") || a.startsWith("https://")) a else "https://$a"
    }

    fun join(site: String, code: String, name: String): Joined {
        val c = code.trim()
        if (c.isEmpty()) throw TeacherException("Enter the class code first.")
        if (name.isBlank()) throw TeacherException("Enter your name first.")
        val r = call("POST", site, "/api/join", JSONObject().put("code", c).put("name", name.trim()))
        return Joined(r.getString("student_id"), r.optString("class_name"))
    }

    fun lessons(site: String, studentId: String, after: Long): Batch {
        val r = call("GET", site, "/api/student/$studentId/lessons?after=$after", null)
        val arr = r.optJSONArray("lessons")
        val list = if (arr == null) emptyList() else (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
        return Batch(r.optLong("now"), list)
    }

    fun opened(site: String, studentId: String, lessonId: String) {
        call("POST", site, "/api/student/$studentId/lessons/$lessonId/opened", JSONObject())
    }

    /** [missed] are the 0-based numbers of the questions answered wrongly; the teacher page shows the most missed. */
    fun quiz(site: String, studentId: String, lessonId: String, score: Int, total: Int, missed: List<Int> = emptyList()) {
        call(
            "POST", site, "/api/student/$studentId/lessons/$lessonId/quiz",
            JSONObject().put("score", score).put("total", total).put("missed", JSONArray(missed))
        )
    }

    private fun call(method: String, site: String, path: String, body: JSONObject?): JSONObject {
        val base = normalizeBase(site) ?: throw TeacherException("Enter the teacher site address first.")
        val conn = try {
            (URL(base + path).openConnection() as HttpURLConnection)
        } catch (e: IOException) {
            throw TeacherException("The teacher site address does not look right.")
        }
        try {
            conn.requestMethod = method
            conn.connectTimeout = 10_000
            conn.readTimeout = 15_000
            conn.setRequestProperty("Accept", "application/json")
            if (body != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
            val status = conn.responseCode
            val text = (if (status in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            val json = try { JSONObject(text) } catch (e: Exception) { null }
            if (status !in 200..299) {
                throw TeacherException(json?.optString("detail")?.takeIf { it.isNotBlank() } ?: "The teacher site answered with error $status.")
            }
            return json ?: throw TeacherException("The teacher site sent something unreadable.")
        } catch (e: TeacherException) {
            throw e
        } catch (e: UnknownHostException) {
            throw TeacherException("Cannot find the teacher site. Check the address and the internet.")
        } catch (e: SocketTimeoutException) {
            throw TeacherException("The teacher site is too slow to answer.")
        } catch (e: IOException) {
            throw TeacherException("Cannot reach the teacher site. Check the internet.")
        } finally {
            conn.disconnect()
        }
    }
}
