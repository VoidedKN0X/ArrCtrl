package com.vknxworks.arrctrl.data.net

import com.sun.net.httpserver.HttpServer
import com.vknxworks.arrctrl.data.api.Api
import com.vknxworks.arrctrl.data.api.ApiException
import com.vknxworks.arrctrl.data.server.Server
import com.vknxworks.arrctrl.data.server.ServiceType
import kotlinx.coroutines.runBlocking
import okhttp3.FormBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList

/** Counts what reaches a server that refuses the saved key or password. */
class RefusedSignInTest {
    private val got = CopyOnWriteArrayList<String>()
    private var answer = 401 to "no"
    private var asks: String? = null
    private val web = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
        createContext("/") { x ->
            got += x.requestMethod + " " + x.requestURI.path
            val body = answer.second.toByteArray()
            asks?.let { x.responseHeaders.add("WWW-Authenticate", it) }
            x.sendResponseHeaders(answer.first, body.size.toLong())
            x.responseBody.use { it.write(body) }
        }
        start()
    }
    private val url = "http://127.0.0.1:${web.address.port}"
    private val http = Http()

    @After fun stop() = web.stop(0)

    private fun ask(s: Server, path: String, form: FormBody? = null): Int = runBlocking {
        try {
            if (form == null) Api.text(http.client(s), Api.get(url + path)) else Api.text(http.client(s), Api.post(url + path, form))
            200
        } catch (e: ApiException) {
            e.code
        }
    }

    @Test
    fun aRefusedKeyIsSentOnce() {
        val s = Server("1", ServiceType.RADARR, "Movies", url, apiKey = "key-one")
        repeat(3) { assertEquals(401, ask(s, "/api/v3/queue")) }
        assertEquals(401, ask(s, "/api/v3/command", FormBody.Builder().build()))
        // The small question went first, and its answer counts for the rest.
        assertEquals(listOf("GET /api/v3/system/status"), got)
        http.signIns.tryAgain("1")
        // A change never is the one that tries.
        assertEquals(401, ask(s, "/api/v3/command", FormBody.Builder().build()))
        repeat(2) { ask(s, "/api/v3/queue") }
        assertEquals(2, got.size)
        // Another key was saved.
        answer = 200 to "[]"
        http.savedAnew(s)
        repeat(2) { assertEquals(200, ask(s.copy(apiKey = "key-two"), "/api/v3/queue")) }
        assertEquals(5, got.size)
    }

    /** A sign-in page or a proxy in between says nothing about the key: the next check asks again. */
    @Test
    fun onlyTheServersOwnNoCounts() {
        val s = Server("3", ServiceType.SONARR, "Series", url, apiKey = "key-one")
        answer = 401 to "<html>Sign in to continue</html>"
        repeat(3) { assertEquals(401, ask(s, "/api/v3/queue")) }
        answer = 401 to ""
        asks = "Basic realm=\"home\""
        repeat(3) { assertEquals(401, ask(s, "/api/v3/queue")) }
        assertEquals(7, got.size)
        asks = null
        answer = 200 to "[]"
        assertEquals(200, ask(s, "/api/v3/queue"))
        answer = 401 to ""
        repeat(3) { assertEquals(401, ask(s, "/api/v3/queue")) }
        assertEquals(9, got.size)
        // Bazarr's own no.
        val b = Server("4", ServiceType.BAZARR, "Subtitles", url, apiKey = "key-one")
        answer = 401 to "{\"message\": \"The server could not verify that you are authorized\"}\n"
        repeat(3) { assertEquals(401, ask(b, "/api/system/status")) }
        assertEquals(10, got.size)
    }

    /** A page asks for six things at once. */
    @Test
    fun aPageSendsARefusedKeyOnce() {
        val s = Server("5", ServiceType.LIDARR, "Music", url, apiKey = "key-one")
        val codes = CopyOnWriteArrayList<Int>()
        List(6) { n -> kotlin.concurrent.thread { codes += ask(s, "/api/v1/part$n") } }.forEach { it.join() }
        assertEquals(List(6) { 401 }, codes)
        assertEquals(1, got.size)
    }

    @Test
    fun qBittorrentsPasswordIsSentOnceAndTheSessionGoesOn() {
        val s = Server("2", ServiceType.QBITTORRENT, "Torrents", url, username = "tester", password = "word-two")
        val login = FormBody.Builder().add("username", s.username).add("password", s.password).build()
        // The older way to refuse one.
        answer = 200 to "Fails."
        assertEquals(200, ask(s, "/api/v2/auth/login", login))
        repeat(3) { assertEquals(401, ask(s, "/api/v2/auth/login", login)) }
        assertEquals(1, got.size)
        // Without the password: these go on.
        answer = 403 to "Forbidden"
        repeat(2) { assertEquals(403, ask(s, "/api/v2/torrents/info")) }
        assertEquals(3, got.size)
        // A ban isn't an answer about the password.
        http.savedAnew(s)
        repeat(2) { assertEquals(403, ask(s, "/api/v2/auth/login", login)) }
        assertEquals(5, got.size)
    }
}
