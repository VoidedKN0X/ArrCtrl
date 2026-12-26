package com.vknxworks.arrctrl

import android.content.Context
import com.vknxworks.arrctrl.data.api.ArrApi
import com.vknxworks.arrctrl.data.api.AutobrrApi
import com.vknxworks.arrctrl.data.api.BazarrApi
import com.vknxworks.arrctrl.data.api.CleanuparrApi
import com.vknxworks.arrctrl.data.api.ProwlarrApi
import com.vknxworks.arrctrl.data.api.QbitApi
import com.vknxworks.arrctrl.data.api.RadarrApi
import com.vknxworks.arrctrl.data.api.SonarrApi
import com.vknxworks.arrctrl.data.net.Http
import com.vknxworks.arrctrl.data.net.SignIns
import com.vknxworks.arrctrl.data.server.Server
import com.vknxworks.arrctrl.data.server.ServerStatus
import com.vknxworks.arrctrl.data.server.ServerStore
import com.vknxworks.arrctrl.data.settings.SettingsRepository
import com.vknxworks.arrctrl.data.lock.LockReset
import com.vknxworks.arrctrl.data.lock.LockVault
import com.vknxworks.arrctrl.data.crypto.DataKeyStore
import com.vknxworks.arrctrl.data.crypto.KeystoreWrapper
import com.vknxworks.arrctrl.data.notify.Notifications
import com.vknxworks.arrctrl.data.notify.RefusedNotice
import com.vknxworks.arrctrl.data.notify.SeenStore
import com.vknxworks.arrctrl.ui.lock.AppLock
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow

/** Manual dependency container; one per process. */
class AppContainer(val context: Context) {
    /**
     * Background work for the whole process. A failure in one job (a storage or network error nobody waits for)
     * is dropped instead of crashing the app; every job that can fail in an expected way handles it itself.
     */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default + CoroutineExceptionHandler { _, _ -> })

    val settings = SettingsRepository(context, appScope)

    private val refusals by lazy { context.getSharedPreferences(SignIns.PREFS, Context.MODE_PRIVATE) }
    val refusedNotice = RefusedNotice(
        refused = { refusals.getStringSet(SignIns.KEY, null).orEmpty() },
        told = { refusals.getStringSet(RefusedNotice.KEY, null).orEmpty() },
        keep = { refusals.edit().putStringSet(RefusedNotice.KEY, it).apply() },
        cancel = { Notifications.signInWorks(context, it) },
    )
    val http = Http(
        SignIns(
            load = { refusals.getStringSet(SignIns.KEY, null).orEmpty() },
            save = {
                refusals.edit().putStringSet(SignIns.KEY, it).apply()
                refusedNotice.changed(it)
            },
        ),
    )

    /** The app lock's PIN, fingerprint key and the key that seals API keys and passwords while locked. */
    val vault = LockVault(context, "arrctrl")

    val servers = ServerStore(settings.safe, appScope, vault, settings::dropAsides).apply {
        // Background checks and push sign in while the app is locked, so with notifications on the
        // secrets stay encrypted with the Keystore only (as without the app lock).
        sealPolicy = { vault.enabled && settings.current().let { !it.notifyEnabled && !it.pushEnabled } }
    }
    val status = ServerStatus(http, appScope)

    /**
     * The key that encrypts what the notification checks remember at rest. Separate from the key for API keys
     * and passwords and from the app lock; it's first asked for on a background thread, by a check.
     */
    val dataKey = DataKeyStore(context.filesDir, KeystoreWrapper("arrctrl_data_at_rest"))

    /** What the notification checks saw on each server last time. */
    val seen = SeenStore(context, dataKey)

    /**
     * Background work (notification checks) can't read the API keys and passwords right
     * now: they're sealed with the app lock, and ArrCtrl is locked.
     */
    suspend fun backgroundBlocked(): Boolean = vault.enabled && !vault.isOpen && servers.anySealed()

    /** Turns the app lock on with [pin]. */
    suspend fun enableLock(pin: String) {
        // Unlocked first, so the lock screen doesn't flash up while the PIN is being saved.
        AppLock.markUnlocked()
        withContext(Dispatchers.Default) { vault.setUp(pin) }
        runCatching { servers.applySealing() }
    }

    /**
     * The PIN's key is lost and the phone's owner chose a new [pin]: it takes the place of the old one in one step.
     * Servers and settings stay; keys and passwords sealed with the lost lock are asked for again.
     */
    suspend fun resetLostLock(pin: String) {
        withContext(Dispatchers.Default) { vault.setUp(pin) }
        // Locked while the PIN was being saved: the new PIN counts, and it is asked for now.
        if (vault.isOpen) onUnlocked() else AppLock.lock()
    }

    /** Turns the app lock off (after the PIN was confirmed): secrets go back to Keystore-only encryption. */
    suspend fun disableLock() {
        val sealed = servers.sealPolicy
        try {
            withContext(Dispatchers.Default) {
                // What the secure storage doesn't open just now may open later, but not without the lock's key: then the lock stays on.
                vault.turnOff(
                    // Still on: sealed again at once. What can't be saved now either is sealed at the next unlock.
                    sealAgain = {
                        servers.sealPolicy = sealed
                        withContext(NonCancellable) { runCatching { servers.applySealing() } }
                    },
                ) {
                    // A server saved meanwhile isn't sealed again.
                    servers.sealPolicy = { false }
                    servers.unseal()
                }
            }
        } finally {
            servers.sealPolicy = sealed
        }
    }

    /**
     * "Forgot PIN?": the PIN can't be recovered, and skipping it would make the lock pointless, so everything the app
     * keeps in its own storage is erased with it (Android does that in one go and closes the app). Nothing outside
     * that storage is touched.
     * It is written down before anything goes and finished at the next start when it is cut off ([LockReset]).
     */
    fun resetLock() {
        appScope.launch { runReset() }
    }

    /** At the start, before anything is shown: finishes a reset that was cut off. */
    fun finishReset() {
        if (vault.unfinishedReset != null) appScope.launch { runReset() }
    }

    private suspend fun runReset() {
        // The push address stops working before it's forgotten here.
        // Can't be written down (a full phone): nothing is touched, and the lock stays on.
        if (runCatching { vault.startReset(LockReset.ERASE) }.isFailure) return LockReset.tellFailed(context)
        runCatching { com.vknxworks.arrctrl.data.notify.UnifiedPush.unregister(context) }
        val ok = LockReset.run(vault, LockReset.ERASE, eraseAll = { LockReset.eraseApp(context) }) { error("ArrCtrl erases everything") }
        if (!ok) LockReset.tellFailed(context)
    }

    /** Locked: wipe the key from memory, and with sealed secrets drop them and every qBittorrent session too. */
    fun onLocked() {
        vault.close()
        servers.dropSealed()
        http.forgetAll()
        appScope.launch { servers.refresh() }
    }

    /** The vault is open. The servers are read before the app shows, so that no page asks them without their login. */
    suspend fun onUnlocked() {
        servers.refresh()
        // Locked again meanwhile.
        if (!vault.isOpen) return
        AppLock.markUnlocked()
        appScope.launch {
            // Notifications may have been turned on or off since the secrets were last sealed.
            runCatching { servers.applySealing() }
        }
    }

    init {
        AppLock.onLocked = { onLocked() }
        // Without the lock nothing else moves saved keys and passwords to the newest Keystore key.
        if (!vault.enabled) appScope.launch { runCatching { servers.applySealing() } }
        // Turning notifications on unseals the secrets (background checks sign in while locked), and
        // turning them off seals them again. Only possible while unlocked.
        appScope.launch {
            settings.changes.map { it.notifyEnabled || it.pushEnabled }.distinctUntilChanged().drop(1).collect {
                if (vault.isOpen) runCatching { servers.applySealing() }
            }
        }
    }

    fun arr(server: Server) = ArrApi(http, server)
    fun qbit(server: Server) = QbitApi(http, server)
    fun radarr(server: Server) = RadarrApi(http, server)
    fun sonarr(server: Server) = SonarrApi(http, server)
    fun lidarr(server: Server) = com.vknxworks.arrctrl.data.api.LidarrApi(http, server)
    fun prowlarr(server: Server) = ProwlarrApi(http, server)
    fun bazarr(server: Server) = BazarrApi(http, server)
    fun autobrr(server: Server) = AutobrrApi(http, server)
    fun cleanuparr(server: Server) = CleanuparrApi(http, server)

    /** A magnet link or .torrent file handed to the app (share sheet, magnet: link), waiting to be added. */
    val pendingTorrent = MutableStateFlow<IncomingTorrent?>(null)

    /**
     * The servers of the configuration backup restored last (this session only). Those that aren't set up on
     * this phone are offered in Settings, each through the normal Add server screen.
     */
    val restoreOffers = MutableStateFlow<List<com.vknxworks.arrctrl.data.settings.BackupServer>>(emptyList())

    /** Where a tapped notification wants to go (see Alert.open), waiting for the UI. */
    val pendingOpen = MutableStateFlow<String?>(null)
}

/** What another app gave us to add: a magnet/URL, or a .torrent file's content URI. */
data class IncomingTorrent(val link: String? = null, val fileUri: String? = null)

val Context.container: AppContainer
    get() = (applicationContext as ArrCtrlApp).container
