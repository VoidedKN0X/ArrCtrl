package com.vknxworks.arrctrl.data.server

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.vknxworks.arrctrl.data.settings.SafePrefs
import com.vknxworks.arrctrl.data.settings.dropAsides
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The list in the settings file: what couldn't be read, and what goes with the last server. */
class ServerStoreTest {
    private val dir: File = Files.createTempDirectory("servers").toFile()
    private val file = File(dir, "arrctrl.preferences_pb")
    private val key = stringPreferencesKey("servers_v1")
    private val a = Server("a", ServiceType.RADARR, "Movies", "http://10.0.0.2:7878", apiKey = "key-one")
    private val b = Server("b", ServiceType.SONARR, "Series", "http://10.0.0.2:8989", apiKey = "key-two")

    @After fun clean() { dir.deleteRecursively() }

    private object Box : SecretBox {
        override fun encrypt(plain: String) = if (plain.isEmpty()) "" else "x:$plain"
        override fun decrypt(encoded: String) = Secret.Text(encoded.removePrefix("x:"))
        override fun isOld(encoded: String) = false
        override fun pause() = Unit
    }

    private object NoLock : Sealer {
        override val isOpen = false
        override fun isSealed(plain: String) = false
        override fun seal(plain: String): String? = null
        override fun open(sealed: String): String? = null
    }

    /** One start of the app; [first] is in the settings file before anything reads it. */
    private fun start(first: String? = null, block: suspend (ServerStore, SafePrefs) -> Unit) = runBlocking {
        val job = Job()
        val scope = CoroutineScope(Dispatchers.IO + job)
        try {
            withTimeout(20_000) {
                val data = PreferenceDataStoreFactory.create(scope = scope) { file }
                if (first != null) data.edit { it[key] = first }
                val safe = SafePrefs(data, file) { }
                block(ServerStore(safe, scope, SavedServers(Box, NoLock)) { dropAsides(dir) }, safe)
            }
        } finally {
            job.cancelAndJoin()
        }
    }

    private suspend fun entries(safe: SafePrefs) = safe.data.first().asMap().keys.count { "_unreadable_" in it.name }
    private fun files() = dir.list()!!.count { ".unreadable-" in it }

    @Test
    fun theLastServerTakesWhatWasSetAsideAlong() = start(first = "not a list") { s, safe ->
        assertTrue(s.readNow().damaged)
        s.setAside()
        assertFalse(s.readNow().damaged)
        File(dir, "arrctrl.preferences_pb.unreadable-1").writeText("an earlier settings file")
        s.save(a)
        s.save(b)
        assertTrue(s.remove("a"))
        assertEquals("one is left, so they stay", listOf(1, 1), listOf(entries(safe), files()))
        assertTrue(s.remove("b"))
        assertEquals(listOf(0, 0), listOf(entries(safe), files()))
        assertEquals(emptyList<Server>(), s.current())
    }

    @Test
    fun oneThatCantBeDeletedIsSaidAndTheServerIsGone() = start { s, _ ->
        s.save(a)
        // A folder with something in it can't be deleted like a file.
        File(dir, "arrctrl.preferences_pb.unreadable-1/x").apply { parentFile!!.mkdirs(); writeText("in the way") }
        assertFalse(s.remove("a"))
        assertEquals(emptyList<Server>(), s.current())
    }

    /** As the background check at a cold start: the first reading already says that the list is damaged. */
    @Test
    fun aSettingsFileThatCantBeReadIsNotAnEmptyList() {
        start { s, _ -> s.save(a) }
        file.writeBytes(ByteArray(0))
        start { s, _ ->
            val now = s.readNow()
            assertTrue(now.servers.isEmpty() && now.damaged)
        }
    }
}
