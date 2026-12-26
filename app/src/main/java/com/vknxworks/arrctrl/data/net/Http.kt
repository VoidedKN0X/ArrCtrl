package com.vknxworks.arrctrl.data.net

import com.vknxworks.arrctrl.BuildConfig
import com.vknxworks.arrctrl.data.server.AuthKind
import com.vknxworks.arrctrl.data.server.Server
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

/**
 * HTTP for every server. One shared connection pool; each server gets a light client on top with
 * its own certificate pin, credentials and (for qBittorrent) cookie session.
 */
class Http(
    /** Which saved API keys and passwords were refused: those aren't sent again by themselves. */
    val signIns: SignIns = SignIns(),
) {
    val base: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder().header("User-Agent", "ArrCtrl/${BuildConfig.VERSION_NAME} (Android)").build())
        }
        .build()

    private val jars = ConcurrentHashMap<String, SessionJar>()

    /**
     * The client built for each saved server, kept so its connections (and for a pinned certificate its
     * TLS setup) are reused instead of being set up again for every call. An entry is only used while the
     * server is exactly as it was when the client was built (address, API key, sign-in, pinned certificate)
     * and its qBittorrent session is still the current one; otherwise a new client is built, as before.
     */
    private class Built(val server: Server, val jar: SessionJar, val client: OkHttpClient)

    private val clients = ConcurrentHashMap<String, Built>()

    /** Per server id: how many requests that can change something were started or finished (see [writeMark]). */
    private val writes = ConcurrentHashMap<String, AtomicLong>()

    /**
     * A number that changes whenever a request other than GET or HEAD is sent to this server from the app
     * (once when it starts, once when it ends, whatever the outcome). Two equal values mean nothing was
     * added, edited, deleted or started on the server through ArrCtrl in between.
     */
    fun writeMark(serverId: String): Long = writes[serverId]?.get() ?: 0L

    private fun noteWrite(serverId: String) {
        writes.getOrPut(serverId) { AtomicLong() }.incrementAndGet()
    }

    /** Client for a saved server; its qBittorrent session is kept between calls. */
    fun client(server: Server): OkHttpClient {
        val key = server.id + "|" + server.url
        val jar = jars.getOrPut(key) { SessionJar(server.httpUrl) }
        val cached = clients[key]
        if (cached != null && cached.jar === jar && cached.server == server) return cached.client
        val client = build(server, jar, signIns.of(server.id))
        clients[key] = Built(server, jar, client)
        // The session was forgotten (lock, edit, removal) while this client was being built: don't keep it.
        if (jars[key] !== jar) clients.remove(key)
        return client
    }

    /** Client for a draft (connection test before saving): a fresh session every time. */
    fun draftClient(server: Server): OkHttpClient = build(server, SessionJar(server.httpUrl))

    /** Forgets every qBittorrent session and saved client (the app locked, or every server was removed). */
    fun forgetAll() {
        jars.clear()
        clients.clear()
    }

    /** Another key or password was saved for [server], or it was removed: what was refused before says nothing about it now. */
    fun savedAnew(server: Server) {
        signIns.savedAnew(server.id)
        forget(server)
    }

    /** Forgets a server's qBittorrent session and saved client, e.g. after its password changed or it was removed. */
    fun forget(server: Server) {
        jars.keys.filter { it.startsWith(server.id + "|") }.forEach { jars.remove(it) }
        clients.keys.filter { it.startsWith(server.id + "|") }.forEach { clients.remove(it) }
    }

    private fun build(server: Server, jar: SessionJar, signIn: SignIns.SignIn? = null): OkHttpClient {
        val b = base.newBuilder().addNetworkInterceptor(AuthInterceptor(server))
        // First, so that what isn't sent doesn't count as a change either.
        if (signIn != null) b.addInterceptor(RefusedSignIn(server, signIn))
        // Counts the requests that can change something (see writeMark). The request itself is passed on untouched.
        val id = server.id
        b.addInterceptor { chain ->
            val req = chain.request()
            if (req.method == "GET" || req.method == "HEAD") {
                chain.proceed(req)
            } else {
                noteWrite(id)
                try {
                    chain.proceed(req)
                } finally {
                    noteWrite(id)
                }
            }
        }
        if (server.type.auth == AuthKind.QBITTORRENT) b.cookieJar(jar)
        val pin = server.certSha256
        val host = server.httpUrl?.host
        if (pin.isNotBlank() && host != null) {
            val tm = Tls.PinnedTrustManager(pin) {}
            b.sslSocketFactory(Tls.sslContext(tm).socketFactory, tm)
            b.hostnameVerifier(Tls.pinnedHostnameVerifier(host, pin))
        }
        return b.build()
    }
}

/**
 * Adds the server's credentials, but only to requests for that server's own host. This runs for every
 * hop of a redirect, and a redirect that leaves the server (another site, another port, or from https
 * down to plain http) is refused before anything is sent there: no API key, sign-in form (qBittorrent
 * password), uploaded .torrent file or other change, and not even a plain request that would tell
 * another host your IP address and what ArrCtrl was asking for.
 */
private class AuthInterceptor(private val server: Server) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request()
        val base = server.httpUrl ?: return chain.proceed(req)
        if (!sameServer(base, req.url)) throw RedirectBlockedException()
        // Without it a server counts failed sign-ins, and qBittorrent bans the phone for them.
        if (server.loginLost) throw LoginLostException()
        val key = server.apiKey
        if (key.isBlank()) return chain.proceed(req)
        return chain.proceed(req.newBuilder().header(server.type.authHeader, server.type.authValue(key)).build())
    }
}

/**
 * An API key or password this server refused isn't sent again by itself ([SignIns]): the request is answered here with
 * the same 401, and nothing goes out. A qBittorrent password only goes along with its sign-in, everything else there
 * uses the session.
 */
private class RefusedSignIn(private val server: Server, private val signIn: SignIns.SignIn) : Interceptor {
    private class Refused(val answer: Response) : Exception()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val login = server.type.auth == AuthKind.QBITTORRENT && request.url.encodedPath.endsWith("/auth/login")
        if (!login && server.apiKey.isBlank()) return chain.proceed(request)
        // A sign-in is a small request of its own, and there is only one at a time.
        val first = if (login || request.header("Upgrade") != null) null else SignIns.First({ it is IOException }) {
            try {
                chain.proceed(Request.Builder().url(server.api(server.type.smallPath)).build()).use { if (refused(it, false)) throw Refused(it) }
            } catch (e: IOException) {
                // The page that asked was left: that says nothing to the others who wait, one of them asks now.
                throw if (chain.call().isCanceled()) CancellationException() else e
            }
        }
        return try {
            runBlocking {
                signIn.send(
                    refusal = { Refused(notSent(request)) },
                    isRefusal = { it is Refused },
                    writes = !login && request.method != "GET" && request.method != "HEAD",
                    first = first,
                ) { chain.proceed(request).also { if (refused(it, login)) throw Refused(it) } }
            }
        } catch (e: Refused) {
            e.answer
        } catch (e: CancellationException) {
            throw IOException("Canceled", e)
        }
    }

    /** A 403 to a qBittorrent sign-in is a ban of this address: it says nothing about the password. Older versions refuse it with "Fails." and a 200. */
    private fun refused(r: Response, login: Boolean): Boolean = when {
        !fromServer(r) -> false
        r.code == 401 -> true
        login -> r.isSuccessful && r.peekBody(16).string().trimStart().startsWith("Fails", ignoreCase = true)
        else -> r.code == 403 && server.type.auth == AuthKind.QBITTORRENT
    }

    /**
     * A proxy or a VPN's sign-in page in between answers with a 401 as well, but says nothing about the key: that is a web
     * page or asks for a name and password. None of these servers does so itself: they answer with JSON, a word or nothing.
     */
    private fun fromServer(r: Response): Boolean {
        val asks = r.header("WWW-Authenticate")
        if (asks != null && !asks.startsWith("Bearer", ignoreCase = true)) return false
        return !r.peekBody(256).string().trimStart().startsWith("<")
    }

    private fun notSent(request: Request): Response =
        Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(401).message("Refused before, not sent again").body(ByteArray(0).toResponseBody()).build()
}

/**
 * True when [url] is the server at [base]: the same host and port, or an http -> https upgrade on the same
 * host (reverse proxies do this). Never https -> http.
 */
private fun sameServer(base: HttpUrl, url: HttpUrl): Boolean {
    if (!url.host.equals(base.host, ignoreCase = true)) return false
    if (base.isHttps && !url.isHttps) return false
    return url.port == base.port || (!base.isHttps && url.isHttps)
}

/**
 * In-memory cookie store for one qBittorrent server. Cookies are only taken from and sent to that server's
 * own address (cookies alone don't care about the port or, without the Secure flag, about https).
 */
private class SessionJar(private val base: HttpUrl?) : CookieJar {
    private val cookies = ConcurrentHashMap<String, Cookie>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (base == null || !sameServer(base, url)) return
        for (c in cookies) this.cookies[c.domain + "|" + c.path + "|" + c.name] = c
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        if (base == null || !sameServer(base, url)) return emptyList()
        val now = System.currentTimeMillis()
        cookies.entries.removeAll { it.value.expiresAt < now }
        return cookies.values.filter { it.matches(url) }
    }
}

/** The saved API key or password can't be opened, so nothing was sent. */
class LoginLostException : IOException("saved login can't be opened")

/** A request was redirected to another address; it was stopped before anything was sent there. */
class RedirectBlockedException : IOException("redirect to another host blocked")
