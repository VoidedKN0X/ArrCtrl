package com.vknxworks.arrctrl.data.notify

import android.content.Context
import android.content.SharedPreferences
import com.vknxworks.arrctrl.data.crypto.DataKeyStore
import com.vknxworks.arrctrl.data.crypto.SealedFile
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.io.File

/**
 * What the notification checks saw on each server last time ([NotifyChecker.Seen]): torrent hashes, download
 * ids, health messages and disk paths. Kept in one file, `notify_seen.json`, encrypted at rest with the app's
 * data key ([SealedFile]). An ordinary file from before that is encrypted at the start of the app ([sealOld]). While
 * there is no key to be had, the file is left alone and what a check sees is only remembered until the app ends.
 *
 * Earlier versions kept the same data as `seen_<server id>` entries in the `notify_state` preferences. Those
 * are read once, and only removed after the file holding them was written, read back and compared.
 *
 * This is a memory of things the servers can tell again, not something you typed in: if the file can't be
 * opened (the key is gone, or the file is damaged) it's deleted and every server starts from a fresh
 * starting point, exactly as when notifications are first turned on.
 *
 * Loading and saving ask the secure hardware for the key the first time, so they belong on a background
 * thread (the checks run in WorkManager). [clear] never does, and is safe on the main thread.
 */
class SeenStore(dir: File, private val keys: DataKeyStore, private val prefs: () -> SharedPreferences) {
    constructor(context: Context, keys: DataKeyStore) :
        this(context.filesDir, keys, { context.getSharedPreferences(NotifyChecker.PREFS, Context.MODE_PRIVATE) })

    private val file = File(dir, FILE)
    private val tmp = File(dir, "$FILE.tmp")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val serializer = MapSerializer(String.serializer(), NotifyChecker.Seen.serializer())
    private val lock = Any()

    /** Everything that's remembered, once it has been read in this run. */
    private var map: MutableMap<String, NotifyChecker.Seen>? = null

    /** What was seen while there was no key; never saved, and forgotten once there is one. */
    private val unsaved = HashMap<String, NotifyChecker.Seen>()

    /** The old preference entries may still be there; they go once the file is known to be good. */
    private var legacyPending = true

    /** What was seen on server [id] at the last check, or null when it was never checked. */
    fun load(id: String): NotifyChecker.Seen? {
        val key = key()
        return synchronized(lock) { if (key == null) unsaved[id] else all(key)[id] }
    }

    fun save(id: String, seen: NotifyChecker.Seen) {
        val key = key()
        synchronized(lock) {
            if (key == null) {
                unsaved[id] = seen
                return
            }
            all(key)[id] = seen
            persist(key)
        }
    }

    /**
     * At the start of the app, also with notifications off: what a version from before left readable (an ordinary file,
     * entries in the preferences) is written encrypted now, instead of at the next check, which may never come. When
     * that can't be saved, everything stays as it was and the next start tries again.
     */
    fun sealOld() {
        val readable = synchronized(lock) { (file.exists() && !startsSealed()) || hasLegacy() }
        if (!readable) return
        val key = key() ?: return
        synchronized(lock) {
            all(key)
            // A check may have sealed it in the meantime.
            if ((file.exists() && !startsSealed()) || hasLegacy()) persist(key, outOfDate = false)
        }
    }

    private fun startsSealed(): Boolean = try {
        SealedFile.isSealed(file.readBytes())
    } catch (e: Exception) {
        // Not to be read now: left alone.
        true
    }

    private fun hasLegacy(): Boolean = legacyPending && try {
        prefs().all.keys.any { it.startsWith(LEGACY_PREFIX) }
    } catch (e: Exception) {
        false
    }

    /** Forgets every server that isn't in [ids] (servers that were removed). */
    fun retain(ids: Set<String>) {
        val key = key() ?: return
        synchronized(lock) {
            if (all(key).keys.retainAll(ids)) persist(key)
        }
    }

    /** Forgets everything, so every server starts from a fresh starting point. */
    fun clear() {
        synchronized(lock) {
            map = HashMap()
            unsaved.clear()
            try {
                file.delete()
                tmp.delete()
            } catch (ignored: Exception) {
            }
            dropLegacy()
            legacyPending = false
        }
    }

    /** The data key, made the first time. Null while the secure hardware can't give one. */
    private fun key(): ByteArray? = keys.get()

    private fun all(key: ByteArray): MutableMap<String, NotifyChecker.Seen> {
        map?.let { return it }
        val m = readFile(key) ?: fromPrefs()
        map = m
        return m
    }

    /** The file's contents; null when there is no file yet. A file that can't be opened is deleted (see above). */
    private fun readFile(key: ByteArray): MutableMap<String, NotifyChecker.Seen>? {
        if (!file.exists()) return null
        return try {
            val bytes = file.readBytes()
            val plain = if (SealedFile.isSealed(bytes)) {
                SealedFile.open(key, bytes)
            } else {
                bytes
            }
            HashMap(json.decodeFromString(serializer, String(plain, Charsets.UTF_8)))
        } catch (e: Exception) {
            try {
                file.delete()
            } catch (ignored: Exception) {
            }
            // Never fall back to the older copy in the preferences: it would report old events again.
            dropLegacy()
            legacyPending = false
            HashMap()
        }
    }

    /** What an earlier version (or a save that couldn't write the file) left in the preferences. */
    private fun fromPrefs(): MutableMap<String, NotifyChecker.Seen> {
        val out = HashMap<String, NotifyChecker.Seen>()
        try {
            for ((k, v) in prefs().all) {
                if (!k.startsWith(LEGACY_PREFIX) || v !is String) continue
                val seen = try {
                    json.decodeFromString(NotifyChecker.Seen.serializer(), v)
                } catch (e: Exception) {
                    null
                }
                if (seen != null) out[k.removePrefix(LEGACY_PREFIX)] = seen
            }
        } catch (e: Exception) {
        }
        return out
    }

    private fun dropLegacy() {
        try {
            val p = prefs()
            val old = p.all.keys.filter { it.startsWith(LEGACY_PREFIX) }
            if (old.isNotEmpty()) p.edit().apply { old.forEach { remove(it) } }.apply()
        } catch (e: Exception) {
        }
    }

    /**
     * Writes everything to the file in one step (temp file, synced, then renamed over the old one). The old
     * preference entries are removed only after the new file was read back and holds exactly what was written.
     * If the file can't be written and is [outOfDate], the old one goes: it would report old events again.
     */
    private fun persist(key: ByteArray, outOfDate: Boolean = true) {
        val m = map ?: return
        val plain = try {
            json.encodeToString(serializer, m).toByteArray(Charsets.UTF_8)
        } catch (e: Exception) {
            return
        }
        try {
            val bytes = checkNotNull(SealedFile.sealChecked(key, plain))
            SealedFile.writeAtomic(file, tmp, bytes)
            if (legacyPending) {
                val back = file.readBytes()
                if (SealedFile.open(key, back).contentEquals(plain)) {
                    dropLegacy()
                    legacyPending = false
                }
            }
        } catch (e: Exception) {
            if (!outOfDate) return
            // The file is out of date now, and so are entries from before: with them, old events would be reported again.
            try {
                file.delete()
                tmp.delete()
                dropLegacy()
                legacyPending = false
            } catch (ignored: Exception) {
            }
        }
    }

    companion object {
        const val FILE = "notify_seen.json"
        private const val LEGACY_PREFIX = "seen_"
    }
}
