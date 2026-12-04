package com.resonant.app.network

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

}
