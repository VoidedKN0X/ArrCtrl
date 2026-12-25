package com.vknxworks.arrctrl.data.server

import androidx.datastore.preferences.core.stringPreferencesKey
import com.vknxworks.arrctrl.data.lock.LockVault
import com.vknxworks.arrctrl.data.settings.SafePrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** The [ServerStore] on the phone. */
fun ServerStore(safe: SafePrefs, scope: CoroutineScope, vault: LockVault, dropFiles: () -> Boolean) = ServerStore(
    safe,
    scope,
    SavedServers(
        KeystoreCrypto,
        object : Sealer {
            override val isOpen get() = vault.isOpen
            override fun isSealed(plain: String) = LockVault.isSealed(plain)
            override fun seal(plain: String) = vault.seal(plain)
            override fun open(sealed: String) = vault.open(sealed)
        },
    ),
    dropFiles,
)

/**
 * All configured servers, in the order they were added. While the app lock is locked, sealed API keys
 * and passwords read as empty: they can only be decrypted again after unlocking. A server whose saved
 * login can't be opened at all is still listed, with [Server.loginLost].
 */
class ServerStore(private val safe: SafePrefs, scope: CoroutineScope, private val saved: SavedServers, private val dropFiles: () -> Boolean) {
    private val key = stringPreferencesKey("servers_v1")
    /** Whether secrets are sealed with the app lock's vault key when they're saved (set by AppContainer). */
    @Volatile
    var sealPolicy: suspend () -> Boolean = { false }

    @Volatile private var lastRaw: String? = null
    private val _servers = MutableStateFlow<List<Server>>(emptyList())
    val servers: StateFlow<List<Server>> = _servers.asStateFlow()

    /** True once the saved servers have been read after start-up, so [servers] is no longer the empty placeholder. */
    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    /** There is a saved list but it can't be read. It stays as it is, and nothing is saved over it. */
    private val _damaged = MutableStateFlow(false)
    val damaged: StateFlow<Boolean> = _damaged.asStateFlow()

    private val state = Any()
    private var locks = 0
    private var sealedIds = emptySet<String>()
    private val reading = Mutex()

    init {
        scope.launch {
            try {
                // While the file can't be read there is a list, damaged like one whose text is no list.
                safe.dataOrCautious.map { (if (it === safe.cautious) UNREAD else it[key]) }.distinctUntilChanged().collect { raw ->
                    lastRaw = raw
                    refresh()
                    _loaded.value = true
                }
            } finally {
                // Even if storage can't be read, screens waiting for the list must not wait forever.
                _loaded.value = true
            }
        }
    }

    init {
        // The secure storage may only have been busy: asked again a few times, and the servers come back by themselves.
        scope.launch {
            servers.map { list -> list.any { it.loginLost } }.distinctUntilChanged().collectLatest { lost ->
                if (lost) for (wait in RETRY_MS) {
                    delay(wait)
                    refresh()
                }
            }
        }
    }

    /** Reads the servers again: after unlocking (sealed secrets can be read) or locking (they can't). */
    suspend fun refresh() = reading.withLock {
        withContext(Dispatchers.IO) {
            val before = synchronized(state) { locks }
            val now = saved.reading(lastRaw)
            synchronized(state) {
                // Locked while it was being read: what was read may hold secrets. Locking reads the list again itself.
                if (before == locks) {
                    sealedIds = now.sealed
                    _damaged.value = now.damaged
                    _servers.value = now.servers
                }
            }
        }
    }

    /** Locked: takes the sealed secrets out of memory at once, without asking the secure storage. */
    fun dropSealed() = synchronized(state) {
        locks++
        _servers.value = _servers.value.map { if (it.id in sealedIds) it.copy(apiKey = "", password = "") else it }
    }

    /** Puts a list that can't be read aside, still as it is, so that servers can be added again. */
    suspend fun setAside() {
        safe.edit { p ->
            val raw = p[key] ?: return@edit
            if (!saved.reading(raw).damaged) return@edit
            p[stringPreferencesKey("servers_v1_unreadable_" + System.currentTimeMillis())] = raw
            p.remove(key)
        }
    }

    /** Whether any saved secret is sealed with the app lock, so it can't be read while locked. */
    suspend fun anySealed(): Boolean = withContext(Dispatchers.IO) { saved.anySealed(safe.dataOrCautious.first()[key]) }

    /** Whether the secure storage doesn't answer for a saved secret right now, though it may later. */
    suspend fun anyBusy(): Boolean = withContext(Dispatchers.IO) { saved.anyBusy(safe.dataOrCautious.first()[key]) }

    /**
     * Seals or unseals every saved secret to match [sealPolicy], and moves it to the newest Keystore key. Only while
     * unlocked. A secret that is already right, or can't be read, stays as it is.
     */
    suspend fun applySealing() = edit { it }

    /** Removes every server and its secrets ("Forgot PIN?"). */
    suspend fun removeAll() {
        safe.edit { it.remove(key) }
        lastRaw = null
        _servers.value = emptyList()
        _loaded.value = true
    }

    /** Reads the stored list directly; for background work, where [servers] may not have loaded yet. */
    suspend fun current(): List<Server> = readNow().servers

    /** The same, with whether the list could be read at all: an empty one that couldn't says nothing about the servers. */
    suspend fun readNow(): SavedServers.Reading = withContext(Dispatchers.IO) {
        val p = safe.dataOrCautious.first()
        saved.reading(if (p === safe.cautious) UNREAD else p[key])
    }

    fun byId(id: String): Server? = servers.value.firstOrNull { it.id == id }
    fun ofType(type: ServiceType): List<Server> = servers.value.filter { it.type == type }

    /** Adds [server], or replaces the one with the same id. */
    suspend fun save(server: Server) = edit { list ->
        val i = list.indexOfFirst { it.id == server.id }
        if (i >= 0) list.toMutableList().also { it[i] = server } else list + server
    }

    /**
     * Throws when that can't be saved; the server is still there then. With the last one everything that was set aside goes
     * too ([dropFiles]: whole settings files), because its key may be in there. False when some of that is left.
     */
    suspend fun remove(id: String): Boolean {
        var last = false
        edit { list -> list.filterNot { it.id == id }.also { last = it.isEmpty() } }
        if (!last) return true
        val entries = runCatching {
            safe.edit { p -> p.asMap().keys.filter { it.name.startsWith("servers_v1_unreadable_") }.forEach { p.remove(it) } }
        }.isSuccess
        return withContext(Dispatchers.IO) { dropFiles() } && entries
    }

    /**
     * Adds imported servers. One that points at the same service and address as an existing
     * server replaces its credentials instead of adding a duplicate; its trusted certificate is kept
     * unless the import names another one.
     */
    suspend fun import(incoming: List<Server>) = edit { list ->
        val out = list.toMutableList()
        for (s in incoming) {
            val i = out.indexOfFirst { it.sameEndpoint(s) }
            if (i >= 0) out[i] = s.copy(id = out[i].id, certSha256 = s.certSha256.ifBlank { out[i].certSha256 }) else out += s
        }
        out
    }

    private suspend fun edit(transform: (List<Server>) -> List<Server>) {
        val seal = sealPolicy()
        safe.edit { p ->
            val before = p[key]
            val after = saved.edit(before, seal, transform)
            if (before != null || after != "[]") p[key] = after
        }
    }

    private companion object {
        /** No JSON, so [SavedServers] takes it for a damaged list. Never saved. */
        const val UNREAD = "\u0000"
        val RETRY_MS = longArrayOf(2_000, 10_000, 60_000)
    }
}
