package com.vknxworks.arrctrl.data.api

import com.vknxworks.arrctrl.data.net.ConnectionTest
import com.vknxworks.arrctrl.data.net.LoginLostException
import com.vknxworks.arrctrl.data.net.RedirectBlockedException
import com.vknxworks.arrctrl.data.net.TestResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException

/** A server answered with an HTTP error. */
class ApiException(val code: Int, message: String, private val body: String = "") : Exception(message) {
    /**
     * Why the server refused a change, in its own words: the *arr apps send a list of checks that failed or a message,
     * qBittorrent one line of text. Empty when it says nothing, or for any other kind of error.
     */
    fun reasons(): List<String> {
        if (code !in listOf(400, 409, 422)) return emptyList()
        val text = body.trim()
        val json = if (text.startsWith("[") || text.startsWith("{")) runCatching { ApiJson.parseToJsonElement(text) }.getOrNull() else null
        return when {
            json is JsonArray -> json.objects().mapNotNull { it.str("errorMessage") }
            json is JsonObject -> listOfNotNull(json.str("message") ?: json.str("errorMessage"))
            text.isEmpty() || text == message || text.length > 300 || '\n' in text || text[0] in "<{[" -> emptyList()
            else -> listOf(text)
        }.distinct().take(5)
    }
}

/** A change went out and no answer came: the server may have carried it out, or not. */
class NoAnswerException(cause: IOException) : IOException("no answer", cause)

/**
 * A change was answered with a web page, such as the sign-in page of a proxy in front of the server: the server itself
 * most likely never got it. None of these servers answers a change with a page.
 */
class WebPageException : Exception("a web page instead of an answer")

/**
 * The server sent a change on to [host] with a 301, 302 or 303, and OkHttp asked there with a GET: the change itself
 * went nowhere, whatever that address answers.
 */
class SentOnException(val host: String) : Exception("the change was sent on to another address")

private fun isWebPage(r: Response): Boolean =
    r.isSuccessful && (r.body?.contentType()?.subtype?.contains("html") == true || r.peekBody(64).string().trimStart().startsWith("<"))

/**
 * Sends [request] and reads its answer. Everything but a GET goes out once ([Once]); when no answer comes after
 * that, [NoAnswerException] says that it isn't known whether it was done. A server that answers that it moved
 * (307 or 308, e.g. from http to https) did nothing yet, so the change goes to the new address, once as well.
 */
internal fun <T> OkHttpClient.once(request: Request, read: (Response) -> T): T {
    if (request.method == "GET" || request.method == "HEAD") return newCall(request).execute().use(read)
    val client = forChanges()
    var next = request
    var moves = 0
    while (true) {
        val once = Once(request.body ?: ByteArray(0).toRequestBody())
        try {
            client.newCall(next.newBuilder().method(request.method, once).build()).execute().use { r ->
                val asked = r.request.method == request.method
                val to = if (asked && (r.code == 307 || r.code == 308)) r.header("Location")?.let { r.request.url.resolve(it) } else null
                if (to == null || moves == MAX_MOVES) {
                    if (isWebPage(r)) throw WebPageException()
                    if (!asked) throw SentOnException(r.request.url.host)
                    return read(r)
                }
                next = next.newBuilder().url(to).build()
                moves++
            }
        } catch (e: IOException) {
            // The next address was refused before anything went there.
            throw if (once.sent && e !is RedirectBlockedException && e !is LoginLostException) NoAnswerException(e) else e
        }
    }
}

private const val MAX_MOVES = 5

/** As much of a refusal as is read, in bytes. */
private const val MAX_REASON = 65_536L

private val JSON_TYPE = "application/json; charset=utf-8".toMediaType()

/** Small helpers over OkHttp for JSON APIs. All run on the IO dispatcher. */
object Api {
    suspend fun json(client: OkHttpClient, request: Request): JsonElement? = withContext(Dispatchers.IO) {
        client.once(request) { r ->
            check(r)
            val text = r.body?.string().orEmpty()
            if (text.isBlank()) null else runCatching { ApiJson.parseToJsonElement(text) }.getOrNull()
        }
    }

    /**
     * [json] for the few answers that can be many megabytes (a whole movie, series or artist library): the
     * JSON is read from the connection as it arrives instead of first being kept as one long text. Only an
     * answer that is UTF-8 and starts with `[` or `{` is read this way; anything else (another character
     * set, a byte order mark, leading blanks, an empty or non-JSON answer) goes exactly the way [json] does.
     */
    suspend fun jsonLarge(client: OkHttpClient, request: Request): JsonElement? = withContext(Dispatchers.IO) {
        client.once(request) { r ->
            check(r)
            val body = r.body
            if (body == null) {
                null
            } else {
                val charset = body.contentType()?.charset()
                val source = body.source()
                // Looks at the first byte without taking it, so the ordinary way below still gets everything.
                val streamed = (charset == null || charset == Charsets.UTF_8) && source.request(1) &&
                    source.buffer[0L].let { it == '['.code.toByte() || it == '{'.code.toByte() }
                if (streamed) {
                    parseJsonStream(source.inputStream())
                } else {
                    val text = body.string()
                    if (text.isBlank()) null else runCatching { ApiJson.parseToJsonElement(text) }.getOrNull()
                }
            }
        }
    }

    suspend fun text(client: OkHttpClient, request: Request): String = withContext(Dispatchers.IO) {
        client.once(request) { r ->
            check(r)
            r.body?.string().orEmpty()
        }
    }

    suspend fun send(client: OkHttpClient, request: Request) {
        withContext(Dispatchers.IO) { client.once(request) { check(it) } }
    }

    fun get(url: String): Request = Request.Builder().url(url).header("Accept", "application/json").get().build()

    fun delete(url: String): Request = Request.Builder().url(url).delete().build()

    fun postJson(url: String, body: JsonObject): Request =
        Request.Builder().url(url).post(body.toString().toRequestBody(JSON_TYPE)).build()

    fun post(url: String, body: RequestBody): Request = Request.Builder().url(url).post(body).build()

    private fun check(r: Response) {
        if (!r.isSuccessful) throw ApiException(r.code, r.message.ifBlank { "HTTP ${r.code}" }, runCatching { r.peekBody(MAX_REASON).string() }.getOrDefault(""))
    }
}

/** Maps any failure to the same results the connection test uses, so errors read the same everywhere. */
fun Throwable.toTestResult(): TestResult = when (this) {
    is ApiException -> if (code == 401 || code == 403) TestResult.BadKey else TestResult.HttpError(code)
    else -> ConnectionTest.classify(this)
}
