package com.vknxworks.arrctrl.data.api

import com.vknxworks.arrctrl.data.net.Http
import com.vknxworks.arrctrl.data.server.Server
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.ConcurrentHashMap

// ---------- Models ----------

data class Torrent(
    val server: Server,
    val hash: String,
    val name: String,
    val state: String,
    val progress: Double,
    val dlSpeed: Long,
    val upSpeed: Long,
    val ratio: Double,
    val seeds: Int,
    val seedsTotal: Int,
    val peers: Int,
    val peersTotal: Int,
    val category: String,
    val tags: List<String>,
    val size: Long,
    val eta: Long?,
    /** Queue position; 0 or less when queueing is off or the torrent isn't queued. */
    val priority: Int,
    val dlLimit: Long,
    val upLimit: Long,
    val addedOn: Long,
    val forceStart: Boolean,
    val savePath: String?,
    /** Share limits: -2 = use the global limit, -1 = unlimited. Ratio as a number, times in minutes. */
    val ratioLimit: Double = QbitApi.LIMIT_GLOBAL.toDouble(),
    val seedingTimeLimit: Int = QbitApi.LIMIT_GLOBAL,
    val inactiveSeedingTimeLimit: Int = QbitApi.LIMIT_GLOBAL,
) {
    val key: String get() = "${server.id}:$hash"
    val kind: TorrentKind get() = TorrentKind.of(state)
}

/** qBittorrent states grouped the way people think about them. 4.x says "paused", 5.x says "stopped". */
enum class TorrentKind {
    DOWNLOADING, SEEDING, STOPPED, QUEUED, CHECKING, STALLED, ERROR, OTHER;

    val isStopped: Boolean get() = this == STOPPED

    companion object {
        fun of(state: String): TorrentKind = when (state) {
            "downloading", "forcedDL", "metaDL", "forcedMetaDL" -> DOWNLOADING
            "uploading", "forcedUP" -> SEEDING
            "pausedDL", "pausedUP", "stoppedDL", "stoppedUP" -> STOPPED
            "queuedDL", "queuedUP" -> QUEUED
            "checkingDL", "checkingUP", "checkingResumeData", "moving", "allocating" -> CHECKING
            "stalledDL", "stalledUP" -> STALLED
            "error", "missingFiles" -> ERROR
            else -> OTHER
        }
    }
}

/** Global speed limits in bytes per second; 0 = unlimited. */
data class SpeedLimits(val download: Long, val upload: Long, val altDownload: Long, val altUpload: Long, val defaultSavePath: String? = null)

data class Transfer(val dlSpeed: Long, val upSpeed: Long, val altSpeed: Boolean, val freeSpace: Long?)

data class TorrentFile(val index: Int, val name: String, val size: Long, val progress: Double, val priority: Int)

/** [peers], [seeds] and [leeches] are null while the tracker hasn't said. */
data class Tracker(val url: String, val status: Int, val message: String?, val peers: Int?, val seeds: Int?, val leeches: Int?)

data class Peer(val address: String, val client: String?, val country: String?, val progress: Double, val dlSpeed: Long, val upSpeed: Long, val flags: String?)

data class TorrentProperties(
    val savePath: String?,
    val totalSize: Long?,
    val downloaded: Long?,
    val uploaded: Long?,
    val timeElapsed: Long?,
    val seedingTime: Long?,
    val addedOn: Long?,
    val completionOn: Long?,
    val comment: String?,
    val piecesHave: Int?,
    val piecesNum: Int?,
    val pieceSize: Long?,
    val shareRatio: Double?,
)

/** qBittorrent writes -1 for what it doesn't know (yet): a full or missing disk, a magnet link without its data, a tracker that hasn't answered. */
internal fun <T : Number> known(n: T?): T? = n?.takeIf { it.toLong() >= 0 }

// ---------- Client ----------

/**
 * qBittorrent WebUI API. Signs in again by itself when the session expires (403), and works with both
 * 4.x (pause/resume) and 5.x (stop/start).
 */
class QbitApi(private val http: Http, val server: Server) {
    private val client get() = http.client(server)
    private fun url(path: String) = server.api(path)

    private suspend fun login() {
        if (!server.usesLogin) return
        val form = FormBody.Builder().add("username", server.username).add("password", server.password).build()
        // A sign-in changes nothing: without an answer it only failed.
        val answer = try { Api.text(client, Api.post(url("/auth/login"), form)) } catch (e: NoAnswerException) { throw e.cause ?: e }
        val body = answer.trim()
        if (body.startsWith("Fails", ignoreCase = true)) throw ApiException(401, "Login failed")
    }

    /** Runs [block]; on 403 (session expired or never started) signs in once and tries again. */
    private suspend fun <T> authed(block: suspend () -> T): T = try {
        block()
    } catch (e: ApiException) {
        if (e.code != 403 || !server.usesLogin) throw e
        login()
        block()
    }

    private suspend fun getJson(path: String): JsonElement? = authed { Api.json(client, Api.get(url(path))) }

    private suspend fun postForm(path: String, vararg fields: Pair<String, String>) = authed {
        val form = FormBody.Builder().apply { fields.forEach { (k, v) -> add(k, v) } }.build()
        Api.send(client, Api.post(url(path), form))
    }

    // ---------- Sync ----------

    /** Incremental /sync/maindata state for one server. */
    class SyncState {
        var rid: Long = 0
        val torrents = LinkedHashMap<String, MutableMap<String, JsonElement>>()
        val serverState = mutableMapOf<String, JsonElement>()
        val categories = sortedSetOf<String>()
        val tags = sortedSetOf<String>()
    }

    /** Fetches what changed since the last call and folds it into [state]. */
    suspend fun sync(state: SyncState) {
        val o = getJson("/sync/maindata?rid=${state.rid}") as? JsonObject ?: return
        if (o.bool("full_update") == true) {
            state.torrents.clear()
            state.serverState.clear()
            state.categories.clear()
            state.tags.clear()
        }
        o.obj("torrents")?.forEach { (hash, el) ->
            val patch = el as? JsonObject ?: return@forEach
            state.torrents.getOrPut(hash) { mutableMapOf() }.putAll(patch)
        }
        o.arr("torrents_removed").strings().forEach { state.torrents.remove(it) }
        o.obj("server_state")?.let { state.serverState.putAll(it) }
        o.obj("categories")?.keys?.let { state.categories.addAll(it) }
        o.arr("categories_removed").strings().forEach { state.categories.remove(it) }
        o.arr("tags").strings().let { state.tags.addAll(it) }
        o.arr("tags_removed").strings().forEach { state.tags.remove(it) }
        state.rid = o.long("rid") ?: state.rid
    }

    fun torrents(state: SyncState): List<Torrent> = state.torrents.map { (hash, fields) -> toTorrent(hash, JsonObject(fields)) }

    /** One torrent, fresh from the server; null when it's gone. */
    suspend fun info(hash: String): Torrent? =
        getJson("/torrents/info?hashes=$hash").objects().firstOrNull()?.let { toTorrent(it.str("hash") ?: hash, it) }

    private fun toTorrent(hash: String, o: JsonObject): Torrent =
        Torrent(
            server = server,
            hash = hash,
            name = o.str("name") ?: hash,
            state = o.str("state").orEmpty(),
            progress = o.dbl("progress") ?: 0.0,
            dlSpeed = o.long("dlspeed") ?: 0,
            upSpeed = o.long("upspeed") ?: 0,
            ratio = o.dbl("ratio") ?: 0.0,
            seeds = o.int("num_seeds") ?: 0,
            seedsTotal = o.int("num_complete") ?: 0,
            peers = o.int("num_leechs") ?: 0,
            peersTotal = o.int("num_incomplete") ?: 0,
            category = o.str("category").orEmpty(),
            tags = o.str("tags").orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() },
            size = o.long("size") ?: o.long("total_size") ?: 0,
            eta = o.long("eta"),
            priority = o.int("priority") ?: 0,
            dlLimit = o.long("dl_limit") ?: 0,
            upLimit = o.long("up_limit") ?: 0,
            addedOn = o.long("added_on") ?: 0,
            forceStart = o.bool("force_start") ?: false,
            savePath = o.str("save_path"),
            ratioLimit = o.dbl("ratio_limit") ?: LIMIT_GLOBAL.toDouble(),
            seedingTimeLimit = o.int("seeding_time_limit") ?: LIMIT_GLOBAL,
            inactiveSeedingTimeLimit = o.int("inactive_seeding_time_limit") ?: LIMIT_GLOBAL,
        )

    fun transfer(state: SyncState): Transfer {
        val o = JsonObject(state.serverState)
        return Transfer(
            dlSpeed = o.long("dl_info_speed") ?: 0,
            upSpeed = o.long("up_info_speed") ?: 0,
            altSpeed = o.bool("use_alt_speed_limits") ?: false,
            freeSpace = known(o.long("free_space_on_disk")),
        )
    }

    // ---------- Actions ----------

    @Volatile private var legacyPause: Boolean? = null

    /** Stop (5.x) or pause (4.x); remembers which one this server understands. */
    suspend fun stop(hashes: List<String>) = startStop(hashes, start = false)

    suspend fun start(hashes: List<String>) = startStop(hashes, start = true)

    private suspend fun startStop(hashes: List<String>, start: Boolean) {
        val h = hashes.joinToString("|")
        val modern = if (start) "/torrents/start" else "/torrents/stop"
        val legacy = if (start) "/torrents/resume" else "/torrents/pause"
        val known = legacyPause ?: LEGACY.get(server.id)
        if (known == true) { postForm(legacy, "hashes" to h); return }
        try {
            postForm(modern, "hashes" to h)
            legacyPause = false
        } catch (e: ApiException) {
            if (e.code != 404) throw e
            postForm(legacy, "hashes" to h)
            legacyPause = true
            LEGACY[server.id] = true
        }
    }

    suspend fun forceStart(hashes: List<String>, value: Boolean) = postForm("/torrents/setForceStart", "hashes" to hashes.joinToString("|"), "value" to value.toString())
    suspend fun recheck(hashes: List<String>) = postForm("/torrents/recheck", "hashes" to hashes.joinToString("|"))
    suspend fun reannounce(hashes: List<String>) = postForm("/torrents/reannounce", "hashes" to hashes.joinToString("|"))
    suspend fun delete(hashes: List<String>, deleteFiles: Boolean) =
        postForm("/torrents/delete", "hashes" to hashes.joinToString("|"), "deleteFiles" to deleteFiles.toString())

    suspend fun setCategory(hashes: List<String>, category: String) =
        postForm("/torrents/setCategory", "hashes" to hashes.joinToString("|"), "category" to category)

    suspend fun addTags(hashes: List<String>, tags: List<String>) =
        postForm("/torrents/addTags", "hashes" to hashes.joinToString("|"), "tags" to tags.joinToString(","))

    suspend fun removeTags(hashes: List<String>, tags: List<String>) =
        postForm("/torrents/removeTags", "hashes" to hashes.joinToString("|"), "tags" to tags.joinToString(","))

    enum class Move(val path: String) { TOP("/torrents/topPrio"), UP("/torrents/increasePrio"), DOWN("/torrents/decreasePrio"), BOTTOM("/torrents/bottomPrio") }

    /** Queue position. qBittorrent answers 409 when queueing is turned off. */
    suspend fun move(hashes: List<String>, move: Move) {
        val before = places(hashes)
        try {
            postForm(move.path, "hashes" to hashes.joinToString("|"))
        } catch (e: NoAnswerException) {
            // One place up or down a second time is one too many: look where they are now instead of sending it again.
            if (before == null || (places(hashes) ?: before) == before) throw e
        }
    }

    /** The places in the queue, or null when they can't be read. */
    private suspend fun places(hashes: List<String>): Map<String, Int>? = try {
        getJson("/torrents/info?hashes=" + hashes.joinToString("%7C")).objects()
            .mapNotNull { o -> o.str("hash")?.let { h -> o.int("priority")?.let { h to it } } }.toMap()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    /** Bytes per second; 0 = unlimited. */
    suspend fun setDownloadLimit(hashes: List<String>, limit: Long) =
        postForm("/torrents/setDownloadLimit", "hashes" to hashes.joinToString("|"), "limit" to limit.coerceAtLeast(0).toString())

    suspend fun setUploadLimit(hashes: List<String>, limit: Long) =
        postForm("/torrents/setUploadLimit", "hashes" to hashes.joinToString("|"), "limit" to limit.coerceAtLeast(0).toString())

    /** Turns the alternative speed limits [on] or off. qBittorrent only knows "the other way round", so the state is read first. */
    suspend fun setAltSpeed(on: Boolean) {
        if (altSpeedActive() == on) return
        try {
            postForm("/transfer/toggleSpeedLimitsMode")
        } catch (e: NoAnswerException) {
            // A second one would undo the first: read the state instead.
            val now = try { altSpeedActive() } catch (c: CancellationException) { throw c } catch (_: Exception) { throw e }
            if (now != on) throw e
        }
    }

    /**
     * Moves the torrents' files to [location] (POST /torrents/setLocation). qBittorrent creates the folder if
     * needed and turns automatic torrent management off for them; it answers 409 when it can't create it.
     */
    suspend fun setLocation(hashes: List<String>, location: String) =
        postForm("/torrents/setLocation", "hashes" to hashes.joinToString("|"), "location" to location.trim())

    /**
     * One torrent's share limits (POST /torrents/setShareLimits). For each value [LIMIT_GLOBAL] means "use the
     * global limit" and [LIMIT_NONE] "unlimited"; times are in minutes. qBittorrent sets everything that belongs to
     * them at once: what the app doesn't show (the action when a limit is reached, since 5.2; one or all of them,
     * since 5.3) goes back as the torrent has it now.
     */
    suspend fun setShareLimits(hash: String, ratio: Double, seedingMinutes: Int, inactiveMinutes: Int) {
        val now = getJson("/torrents/info?hashes=$hash").objects().firstOrNull()
        val form = mutableListOf(
            "hashes" to hash,
            "ratioLimit" to java.math.BigDecimal.valueOf(ratio).toPlainString(),
            "seedingTimeLimit" to seedingMinutes.toString(),
            "inactiveSeedingTimeLimit" to inactiveMinutes.toString(),
            "shareLimitAction" to (now?.str("share_limit_action") ?: "Default"),
            "shareLimitsMode" to (now?.str("share_limits_mode") ?: "Default"),
        )
        // (Not in a release yet; it is refused without it.)
        now?.str("min_seed_count_limit")?.let { form += "minSeedCountLimit" to it }
        postForm("/torrents/setShareLimits", *form.toTypedArray())
    }

    // ---------- Global speed limits ----------

    /** True while the alternative speed limits are in use (GET /transfer/speedLimitsMode answers 1). */
    suspend fun altSpeedActive(): Boolean = authed { Api.text(client, Api.get(url("/transfer/speedLimitsMode"))) }.trim() == "1"

    /** The normal and alternative global limits in bytes per second (0 = unlimited), from app/preferences. */
    suspend fun speedLimits(): SpeedLimits {
        val o = getJson("/app/preferences") as? JsonObject
        return SpeedLimits(
            download = (o.long("dl_limit") ?: 0).coerceAtLeast(0),
            upload = (o.long("up_limit") ?: 0).coerceAtLeast(0),
            altDownload = (o.long("alt_dl_limit") ?: 0).coerceAtLeast(0),
            altUpload = (o.long("alt_up_limit") ?: 0).coerceAtLeast(0),
            defaultSavePath = o.str("save_path"),
        )
    }

    /**
     * Saves the global limits. The normal ones go through transfer/setDownloadLimit and setUploadLimit, which
     * change whichever set is in use, so they're only used while the alternative limits are off; otherwise
     * (and always for the alternative ones) app/setPreferences sets them directly.
     */
    suspend fun setSpeedLimits(limits: SpeedLimits, altActive: Boolean) {
        if (!altActive) {
            postForm("/transfer/setDownloadLimit", "limit" to limits.download.coerceAtLeast(0).toString())
            postForm("/transfer/setUploadLimit", "limit" to limits.upload.coerceAtLeast(0).toString())
        }
        val prefs = buildJsonObject {
            if (altActive) {
                put("dl_limit", limits.download.coerceAtLeast(0))
                put("up_limit", limits.upload.coerceAtLeast(0))
            }
            put("alt_dl_limit", limits.altDownload.coerceAtLeast(0))
            put("alt_up_limit", limits.altUpload.coerceAtLeast(0))
        }
        postForm("/app/setPreferences", "json" to prefs.toString())
    }

    /** 0 = don't download, 1 = normal, 6 = high, 7 = maximum. */
    suspend fun setFilePriority(hash: String, indexes: List<Int>, priority: Int) =
        postForm("/torrents/filePrio", "hash" to hash, "id" to indexes.joinToString("|"), "priority" to priority.toString())

    // ---------- Details ----------

    suspend fun properties(hash: String): TorrentProperties {
        val o = getJson("/torrents/properties?hash=$hash") as? JsonObject
        return TorrentProperties(
            savePath = o.str("save_path"),
            totalSize = known(o.long("total_size")),
            downloaded = o.long("total_downloaded"),
            uploaded = o.long("total_uploaded"),
            timeElapsed = o.long("time_elapsed"),
            seedingTime = o.long("seeding_time"),
            addedOn = known(o.long("addition_date")),
            completionOn = o.long("completion_date")?.takeIf { it > 0 },
            comment = o.str("comment"),
            piecesHave = o.int("pieces_have"),
            piecesNum = known(o.int("pieces_num")),
            pieceSize = known(o.long("piece_size")),
            shareRatio = o.dbl("share_ratio"),
        )
    }

    suspend fun files(hash: String): List<TorrentFile> = getJson("/torrents/files?hash=$hash").objects().mapIndexed { i, o ->
        TorrentFile(
            index = o.int("index") ?: i,
            name = o.str("name").orEmpty(),
            size = o.long("size") ?: 0,
            progress = o.dbl("progress") ?: 0.0,
            priority = o.int("priority") ?: 1,
        )
    }

    suspend fun trackers(hash: String): List<Tracker> = getJson("/torrents/trackers?hash=$hash").objects().map { o ->
        Tracker(
            url = o.str("url").orEmpty(),
            status = o.int("status") ?: 0,
            message = o.str("msg"),
            peers = known(o.int("num_peers")),
            seeds = known(o.int("num_seeds")),
            leeches = known(o.int("num_leeches")),
        )
    }

    suspend fun peers(hash: String): List<Peer> {
        val o = getJson("/sync/torrentPeers?hash=$hash&rid=0") as? JsonObject
        return o.obj("peers")?.mapNotNull { (addr, el) ->
            val p = el as? JsonObject ?: return@mapNotNull null
            Peer(
                address = addr,
                client = p.str("client"),
                country = p.str("country"),
                progress = p.dbl("progress") ?: 0.0,
                dlSpeed = p.long("dl_speed") ?: 0,
                upSpeed = p.long("up_speed") ?: 0,
                flags = p.str("flags"),
            )
        }.orEmpty().sortedByDescending { it.dlSpeed + it.upSpeed }
    }

    suspend fun categories(): List<String> =
        (getJson("/torrents/categories") as? JsonObject)?.keys?.sortedBy { it.lowercase() }.orEmpty()

    // ---------- Adding ----------
    // qBittorrent up to 5.1 says "Fails." for what isn't a torrent and for one it already has; newer ones say 415 for
    // the first and 409 for the second.

    /** Adds magnet links or http(s) .torrent URLs (one per line). */
    suspend fun addLinks(links: List<String>, category: String?, stopped: Boolean) = authed {
        val body = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("urls", links.joinToString("\n"))
            .apply { addOptions(this, category, stopped) }
            .build()
        val text = Api.text(client, Api.post(url("/torrents/add"), body))
        if (text.trim().startsWith("Fails", ignoreCase = true)) throw ApiException(409, "Nothing added")
    }

    /** Adds a .torrent file's contents. */
    suspend fun addFile(name: String, bytes: ByteArray, category: String?, stopped: Boolean) = authed {
        val body = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("torrents", name.ifBlank { "file.torrent" }, bytes.toRequestBody(TORRENT_TYPE))
            .apply { addOptions(this, category, stopped) }
            .build()
        val text = Api.text(client, Api.post(url("/torrents/add"), body))
        if (text.trim().startsWith("Fails", ignoreCase = true)) throw ApiException(409, "Nothing added")
    }

    private fun addOptions(b: MultipartBody.Builder, category: String?, stopped: Boolean) {
        if (!category.isNullOrBlank()) b.addFormDataPart("category", category)
        // 5.x reads "stopped", 4.x reads "paused"; each ignores the other.
        b.addFormDataPart("stopped", stopped.toString())
        b.addFormDataPart("paused", stopped.toString())
    }

    companion object {
        /** Share limit values qBittorrent understands: use the global limit, or no limit. */
        const val LIMIT_GLOBAL = -2
        const val LIMIT_NONE = -1

        private val TORRENT_TYPE = "application/x-bittorrent".toMediaType()

        /** Servers known to need pause/resume instead of stop/start, remembered for the session. */
        private val LEGACY = ConcurrentHashMap<String, Boolean>()
    }
}
