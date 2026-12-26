package com.vknxworks.arrctrl

import com.vknxworks.arrctrl.data.api.Api
import com.vknxworks.arrctrl.data.api.NoAnswerException
import com.vknxworks.arrctrl.data.api.QbitApi
import com.vknxworks.arrctrl.data.api.SentOnException
import com.vknxworks.arrctrl.data.api.WebPageException
import com.vknxworks.arrctrl.data.net.Http
import com.vknxworks.arrctrl.data.server.Server
import com.vknxworks.arrctrl.data.server.ServiceType
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

/** A stand-in server (this computer only) that carries out a change and hangs up without an answer: it must have come once. */
class OnceTest {
    private val taken = CopyOnWriteArrayList<String>()
    private val listener = ServerSocket(0, 20, InetAddress.getLoopbackAddress())
    private val url = "http://127.0.0.1:${listener.localPort}"
    private val http = Http()

    /** Whether the stand-in does what it takes before it hangs up. */
    @Volatile private var does = true
    /** Whether it ends the connection after every answer, without having said so. */
    @Volatile private var ends = false
    @Volatile private var alt = false
    @Volatile private var place = 5

    @Before fun start() {
        thread(isDaemon = true) {
            runCatching {
                while (true) {
                    val s = listener.accept()
                    thread(isDaemon = true) { runCatching { s.use(::serve) } }
                }
            }
        }
    }

    @After fun stop() = listener.close()

    @Test fun everyChangeWithoutAnAnswerGoesOutOnce() = runBlocking {
        val client = http.client(Server(id = "r", type = ServiceType.RADARR, name = "Films", url = url, apiKey = "made-up"))
        val changes = mapOf(
            "POST command" to Api.postJson("$url/command", JsonObject(emptyMap())),
            "PUT movie" to Request.Builder().url("$url/movie").put("{}".toRequestBody()).build(),
            "PATCH search" to Request.Builder().url("$url/search").patch(ByteArray(0).toRequestBody(null)).build(),
            "DELETE queue" to Api.delete("$url/queue"),
        )
        for ((name, change) in changes) {
            // Answered first: the connection is kept, which is when the library repeats a request.
            Api.json(client, Api.get("$url/status"))
            val e = runCatching { Api.send(client, change) }.exceptionOrNull()
            assertTrue("$name: $e", e is NoAnswerException)
        }
        assertEquals(changes.keys.toList(), taken)
    }

    /** Many servers end a kept connection after a few idle seconds without a word: a change must not get lost on it. */
    @Test fun aChangeDoesNotGoOutOnAConnectionTheServerHasEnded() = runBlocking {
        ends = true
        val client = http.client(Server(id = "r", type = ServiceType.RADARR, name = "Films", url = url, apiKey = "made-up"))
        for (change in listOf(Api.postJson("$url/fine", JsonObject(emptyMap())), Request.Builder().url("$url/fine").put("{}".toRequestBody()).build(), Api.delete("$url/fine"))) {
            Api.json(client, Api.get("$url/status"))
            Thread.sleep(200)
            Api.send(client, change)
        }
        assertEquals(listOf("POST fine", "PUT fine", "DELETE fine"), taken)
    }

    @Test fun aChangeFollowsAServerThatMoved() = runBlocking {
        val client = http.client(Server(id = "r", type = ServiceType.RADARR, name = "Films", url = url, apiKey = "made-up"))
        Api.send(client, Api.postJson("$url/moved", JsonObject(emptyMap())))
        assertEquals(listOf("POST moved", "POST fine"), taken)
    }

    @Test fun aWebPageIsNotAnAnswerToAChange() = runBlocking {
        val client = http.client(Server(id = "r", type = ServiceType.RADARR, name = "Films", url = url, apiKey = "made-up"))
        assertTrue(runCatching { Api.send(client, Api.delete("$url/page")) }.exceptionOrNull() is WebPageException)
        // A sign-in page behind a redirect: the library fetches it with a GET, so the delete is gone.
        assertTrue(runCatching { Api.send(client, Api.delete("$url/away")) }.exceptionOrNull() is WebPageException)
        for (answer in listOf("fine", "empty", "word")) Api.send(client, Api.delete("$url/$answer"))
    }

    /** A 301, 302 or 303 turns the change into a GET. That it's answered with "200 OK" says nothing about the change. */
    @Test fun aChangeThatIsSentOnIsNotDone() = runBlocking {
        val client = http.client(Server(id = "r", type = ServiceType.RADARR, name = "Films", url = url, apiKey = "made-up"))
        for (code in listOf("301", "302", "303")) {
            for (change in listOf(Api.postJson("$url/$code", JsonObject(emptyMap())), Request.Builder().url("$url/$code").put("{}".toRequestBody()).build(), Api.delete("$url/$code"))) {
                taken.clear()
                val e = runCatching { Api.send(client, change) }.exceptionOrNull()
                assertEquals("${change.method} $code: $e", "127.0.0.1", (e as? SentOnException)?.host)
                assertEquals("never sent again", listOf("${change.method} $code"), taken)
            }
            // Reading follows it, as before.
            assertEquals(JsonObject(emptyMap()), Api.json(client, Api.get("$url/$code")))
        }
        // Sent on by the next address too, with a 307 this time: the change still doesn't go out again.
        taken.clear()
        assertTrue(runCatching { Api.send(client, Api.delete("$url/twice")) }.exceptionOrNull() != null)
        assertEquals(listOf("DELETE twice"), taken)
    }

    private fun qbit() = QbitApi(http, Server(id = "q", type = ServiceType.QBITTORRENT, name = "Torrents", url = url, apiKey = "made-up"))

    @Test fun theSpeedSwitchReadsTheStateInsteadOfSendingAgain() = runBlocking {
        qbit().setAltSpeed(true)
        assertEquals(true, alt)
        qbit().setAltSpeed(true)
        assertEquals("already on: nothing sent", listOf("POST toggleSpeedLimitsMode"), taken)
        does = false
        assertTrue(runCatching { qbit().setAltSpeed(false) }.exceptionOrNull() is NoAnswerException)
        assertEquals(2, taken.size)
    }

    @Test fun aMoveInTheQueueReadsThePlaceInsteadOfSendingAgain() = runBlocking {
        qbit().move(listOf("abc"), QbitApi.Move.UP)
        assertEquals(4, place)
        does = false
        assertTrue(runCatching { qbit().move(listOf("abc"), QbitApi.Move.UP) }.exceptionOrNull() is NoAnswerException)
        assertEquals(listOf("POST increasePrio", "POST increasePrio"), taken)
    }

    private fun serve(s: Socket) {
        val input = s.getInputStream()
        while (true) {
            val head = StringBuilder()
            while (!head.endsWith("\r\n\r\n")) { val b = input.read(); if (b < 0) return; head.append(b.toChar()) }
            input.readNBytes(Regex("(?i)content-length: (\\d+)").find(head)?.groupValues?.get(1)?.toInt() ?: 0)
            val method = "$head".substringBefore(" ")
            val last = "$head".substringBefore(" HTTP/").substringBefore('?').substringAfterLast("/")
            var first = "HTTP/1.1 200 OK"
            if (last in setOf("301", "302", "303")) first = "HTTP/1.1 $last Moved\r\nLocation: /fine"
            if (last == "hop") first = "HTTP/1.1 307 Moved\r\nLocation: /fine"
            if (method != "GET") {
                taken += "$method $last"
                when (last) {
                    "moved" -> first = "HTTP/1.1 307 Moved\r\nLocation: /fine"
                    "away" -> first = "HTTP/1.1 302 Found\r\nLocation: /page"
                    "twice" -> first = "HTTP/1.1 302 Found\r\nLocation: /hop"
                    "fine", "page", "empty", "word", "301", "302", "303" -> {}
                    else -> {
                        if (does && last == "toggleSpeedLimitsMode") alt = !alt
                        if (does && last == "increasePrio") place--
                        return
                    }
                }
            }
            val body = when (last) {
                "speedLimitsMode" -> if (alt) "1" else "0"
                "info" -> """[{"hash":"abc","priority":$place}]"""
                "page" -> "<!DOCTYPE html><html>Sign in</html>"
                "empty" -> ""
                "word" -> "Ok."
                else -> "{}"
            }
            s.getOutputStream().apply { write("$first\r\nContent-Length: ${body.length}\r\n\r\n$body".toByteArray()); flush() }
            if (ends) return
        }
    }
}
