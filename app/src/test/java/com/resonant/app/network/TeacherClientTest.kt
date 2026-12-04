package com.resonant.app.network

import com.sun.net.httpserver.HttpServer
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetSocketAddress

class TeacherClientTest {

    private var server: HttpServer? = null
    private val seen = mutableListOf<String>()

    /** A throwaway local server: path to (status, body). Returns its address. */
    private fun serve(vararg replies: Pair<String, Pair<Int, String>>): String {
        val s = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        s.createContext("/") { ex ->
            val body = ex.requestBody.readBytes().toString(Charsets.UTF_8)
            seen += "${ex.requestMethod} ${ex.requestURI} $body".trim()
            val (status, text) = replies.firstOrNull { ex.requestURI.path == it.first }?.second ?: (404 to """{"detail":"Not found"}""")
            val bytes = text.toByteArray()
            ex.sendResponseHeaders(status, bytes.size.toLong())
            ex.responseBody.use { it.write(bytes) }
        }
        s.start()
        server = s
        return "127.0.0.1:${s.address.port}".let { "http://$it" }
    }

    @After
    fun stop() { server?.stop(0) }

    @Test
    fun addresses_are_tidied() {
        assertEquals("https://a.netlify.app", TeacherClient.normalizeBase(" a.netlify.app/ "))
        assertEquals("http://10.0.0.2:8788", TeacherClient.normalizeBase("http://10.0.0.2:8788/"))
        assertNull(TeacherClient.normalizeBase("   "))
    }

    @Test
    fun join_sends_the_code_and_name_and_reads_the_student() {
        val site = serve("/api/join" to (200 to """{"student_id":"s1","class_name":"7A"}"""))
        val j = TeacherClient.join(site, " 123456 ", " Elira ")
        assertEquals("s1", j.studentId)
        assertEquals("7A", j.className)
        val body = JSONObject(seen.single().substringAfter("{").let { "{$it" })
        assertEquals("123456", body.getString("code"))
        assertEquals("Elira", body.getString("name"))
    }

    @Test
    fun the_servers_own_words_are_what_gets_spoken() {
        val site = serve("/api/join" to (404 to """{"detail":"That code is not right"}"""))
        try { TeacherClient.join(site, "000000", "Elira"); throw AssertionError("should fail") }
        catch (e: TeacherClient.TeacherException) { assertEquals("That code is not right", e.message) }
    }

    @Test
    fun empty_code_or_name_never_reaches_the_server() {
        val site = serve()
        for ((code, name) in listOf("" to "Elira", "123456" to "  ")) {
            try { TeacherClient.join(site, code, name); throw AssertionError("should fail") }
            catch (e: TeacherClient.TeacherException) { assertTrue(e.message!!.startsWith("Enter")) }
        }
        assertTrue(seen.isEmpty())
    }

    @Test
    fun lessons_come_back_with_the_servers_clock() {
        val site = serve("/api/student/s1/lessons" to (200 to """{"now":500,"lessons":[{"id":"a"},{"id":"b"}]}"""))
        val b = TeacherClient.lessons(site, "s1", 42)
        assertEquals(500L, b.now)
        assertEquals(listOf("a", "b"), b.lessons.map { it.getString("id") })
        assertEquals("GET /api/student/s1/lessons?after=42", seen.single())
    }

    @Test
    fun opened_and_quiz_post_to_the_right_places() {
        val site = serve(
            "/api/student/s1/lessons/L/opened" to (200 to """{"ok":true}"""),
            "/api/student/s1/lessons/L/quiz" to (200 to """{"ok":true}""")
        )
        TeacherClient.opened(site, "s1", "L")
        TeacherClient.quiz(site, "s1", "L", 2, 3)
        assertTrue(seen[0].startsWith("POST /api/student/s1/lessons/L/opened"))
        assertTrue(seen[1].contains("\"score\":2") && seen[1].contains("\"total\":3"))
    }

    @Test
    fun a_dead_address_is_a_spoken_error_not_a_crash() {
        try { TeacherClient.lessons("http://127.0.0.1:1", "s1", 0); throw AssertionError("should fail") }
        catch (e: TeacherClient.TeacherException) { assertTrue(e.message!!.contains("teacher site")) }
        try { TeacherClient.lessons("", "s1", 0); throw AssertionError("should fail") }
        catch (e: TeacherClient.TeacherException) { assertTrue(e.message!!.contains("address")) }
    }
}
