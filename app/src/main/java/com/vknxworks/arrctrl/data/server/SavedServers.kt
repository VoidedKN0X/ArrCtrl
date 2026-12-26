package com.vknxworks.arrctrl.data.server

import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/** What a saved secret says when it's opened. */
sealed interface Secret {
    data class Text(val value: String) : Secret

    /** Sealed with the app lock, which is locked. */
    data object Locked : Secret

    /** It can't be opened now. [busy]: the phone's secure storage didn't answer, so later may be different. */
    data class Unreadable(val busy: Boolean) : Secret
}

/** The phone's secure storage, as [KeystoreCrypto] uses it. */
interface SecretBox {
    fun encrypt(plain: String): String
    fun decrypt(encoded: String): Secret

    /** Made with the key of an earlier version. */
    fun isOld(encoded: String): Boolean

    /** Waits a moment: the secure storage is sometimes busy. */
    fun pause()
}

/** The app lock's vault key. [seal] and [open] give null while locked. */
interface Sealer {
    val isOpen: Boolean
    fun isSealed(plain: String): Boolean
    fun seal(plain: String): String?
    fun open(sealed: String): String?
}

/**
 * On-disk form of a [Server]. API key and password are AES-GCM encrypted with a Keystore key, and with
 * the app lock on (and notifications off) also sealed with the lock's vault key first.
 */
@Serializable
internal data class StoredServer(
    val id: String,
    val type: String,
    val name: String,
    val url: String,
    val apiKeyEnc: String = "",
    val username: String = "",
    val passwordEnc: String = "",
    val certSha256: String = "",
)

/**
 * Reads and writes the text the servers are saved in. What can't be read is never written back empty: the saved text
 * stays exactly as it is until the user types a new key or password for that server. A secret that didn't change isn't
 * encrypted again either, unless it has to be sealed, unsealed or moved to a newer Keystore key.
 */
class SavedServers(private val box: SecretBox, private val lock: Sealer) {
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
    private val serializer = ListSerializer(StoredServer.serializer())

    /** One saved secret: its text as saved, what it says, and whether it is sealed with the app lock. */
    private inner class Field(val saved: String) {
        val sealed: Boolean
        val secret: Secret

        init {
            val outer = box.decrypt(saved)
            sealed = outer is Secret.Text && lock.isSealed(outer.value)
            secret = when {
                !sealed -> outer
                !lock.isOpen -> Secret.Locked
                else -> lock.open((outer as Secret.Text).value)?.let(Secret::Text)
                    ?: if (lock.isOpen) Secret.Unreadable(busy = false) else Secret.Locked
            }
        }

        val text: String get() = (secret as? Secret.Text)?.value.orEmpty()
        val unreadable: Boolean get() = secret is Secret.Unreadable
    }

    private inner class Entry(val stored: StoredServer, before: Entry? = null) {
        val key: Field = before?.key?.takeUnless { it.unreadable } ?: Field(stored.apiKeyEnc)
        val password: Field = before?.password?.takeUnless { it.unreadable } ?: Field(stored.passwordEnc)
        val fields: List<Field> get() = listOf(key, password)
        val sealed: Boolean get() = fields.any { it.sealed }
        val unreadable: Boolean get() = fields.any { it.unreadable }
        val server: Server? = ServiceType.of(stored.type)?.let { type ->
            Server(
                id = stored.id,
                type = type,
                name = stored.name,
                url = stored.url,
                apiKey = key.text,
                username = stored.username,
                password = password.text,
                certSha256 = stored.certSha256,
                // One of the two that does open is enough to sign in with.
                loginLost = (key.unreadable && password.text.isEmpty()) || (password.unreadable && key.text.isEmpty()),
            )
        }
    }

    /** Throws when the text isn't a list of servers: saving over it would lose them all. */
    private fun entries(raw: String?): List<Entry> {
        if (raw.isNullOrBlank()) return emptyList()
        val first = json.decodeFromString(serializer, raw).map { Entry(it) }
        if (first.none { it.unreadable }) return first
        // One wait for the whole list, however many can't be opened.
        box.pause()
        return first.map { if (it.unreadable) Entry(it.stored, it) else it }
    }

    /** [sealed]: the ids of the servers sealed with the app lock. [damaged]: there is a saved list, but it can't be read. [unknown]: how many are of a kind this version doesn't know. */
    class Reading(val servers: List<Server>, val sealed: Set<String>, val damaged: Boolean, val unknown: Int = 0)

    /** Asks the secure storage, and waits when it doesn't answer: off the main thread. */
    fun reading(raw: String?): Reading {
        val all = runCatching { entries(raw) }.getOrElse { return Reading(emptyList(), emptySet(), damaged = true) }
        return Reading(all.mapNotNull { it.server }, all.filter { it.sealed }.map { it.stored.id }.toSet(), damaged = false, unknown = all.count { it.server == null })
    }

    fun read(raw: String?): List<Server> = reading(raw).servers

    /** Whether a secret in [raw] is sealed with the app lock. */
    fun anySealed(raw: String?): Boolean = runCatching { entries(raw) }.getOrDefault(emptyList()).any { it.sealed }

    /**
     * [raw] without the app lock's seal, before the lock and its key go for good: also for servers of a type this version doesn't
     * know. Throws when a secret can't be opened just now: it might be later, but not without the lock. What nothing opens any
     * more, such as a secret from a lock whose key was lost, stays as it is.
     */
    fun unseal(raw: String): String {
        fun open(field: Field): String = when (val now = field.secret) {
            Secret.Locked -> throw LockedException()
            is Secret.Unreadable -> if (now.busy) throw StorageBusyException() else field.saved
            is Secret.Text -> if (field.sealed) box.encrypt(now.value) else field.saved
        }
        return json.encodeToString(serializer, entries(raw).map { it.stored.copy(apiKeyEnc = open(it.key), passwordEnc = open(it.password)) })
    }

    /** The new text after [transform], with the secrets sealed or not as [seal] says. Throws rather than losing something. */
    fun edit(raw: String?, seal: Boolean, transform: (List<Server>) -> List<Server>): String {
        val old = entries(raw)
        if (old.any { e -> e.fields.any { it.secret == Secret.Locked } }) throw LockedException()
        val byId = old.associateBy { it.stored.id }
        val next = transform(old.mapNotNull { it.server }).map { s ->
            val was = byId[s.id]
            // A key or password typed in now takes the place of whatever couldn't be read.
            val typed = (s.apiKey.isNotEmpty() && s.apiKey != was?.key?.text) || (s.password.isNotEmpty() && s.password != was?.password?.text)
            // Another host: a login that can't be read now must not go there when it can be read again.
            val moved = was != null && !sameOrigin(was.stored.url, s.url)
            StoredServer(
                id = s.id,
                type = s.type.id,
                name = s.name,
                url = s.url,
                apiKeyEnc = write(s.apiKey, was?.key, typed || moved, seal),
                username = s.username,
                passwordEnc = write(s.password, was?.password, typed || moved, seal),
                certSha256 = s.certSha256,
            )
        }
        // Servers of a type this version doesn't know stay as they are.
        return json.encodeToString(serializer, next + old.filter { it.server == null }.map { it.stored })
    }

    private fun write(plain: String, was: Field?, typed: Boolean, seal: Boolean): String {
        if (was != null && was.unreadable && plain.isEmpty() && !typed) return was.saved
        if (plain.isEmpty()) return ""
        if (was != null && was.text == plain && was.sealed == seal && !box.isOld(was.saved)) return was.saved
        return box.encrypt(if (seal) lock.seal(plain) ?: throw LockedException() else plain)
    }
}

/** Scheme, host and port: a login saved for one of these is for no other. Null when [url] isn't an address. */
fun originKey(url: String?): String? = url?.toHttpUrlOrNull()?.let { "${it.scheme}://${it.host.lowercase()}:${it.port}" }

fun sameOrigin(a: String?, b: String?): Boolean = a == b || originKey(a).let { it != null && it == originKey(b) }

/** Saving was refused because the secrets are sealed and ArrCtrl is locked (it would write them back empty). */
class LockedException : IllegalStateException("locked")

/** The phone's secure storage doesn't answer right now; trying again can help. */
class StorageBusyException : IllegalStateException("secure storage busy")
