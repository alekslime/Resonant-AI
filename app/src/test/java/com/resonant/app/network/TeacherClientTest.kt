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
}
