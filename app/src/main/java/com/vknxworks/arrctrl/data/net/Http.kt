package com.vknxworks.arrctrl.data.net

import com.vknxworks.arrctrl.BuildConfig
import com.vknxworks.arrctrl.data.server.AuthKind
import com.vknxworks.arrctrl.data.server.Server
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

/**
 * HTTP for every server. One shared connection pool; each server gets a light client on top with
 * its own certificate pin, credentials and (for qBittorrent) cookie session.
 */
class Http {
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
        val client = build(server, jar)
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

    /** Forgets a server's qBittorrent session and saved client, e.g. after its password changed or it was removed. */
    fun forget(server: Server) {
        jars.keys.filter { it.startsWith(server.id + "|") }.forEach { jars.remove(it) }
        clients.keys.filter { it.startsWith(server.id + "|") }.forEach { clients.remove(it) }
    }

    private fun build(server: Server, jar: SessionJar): OkHttpClient {
        val b = base.newBuilder().addNetworkInterceptor(AuthInterceptor(server))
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
