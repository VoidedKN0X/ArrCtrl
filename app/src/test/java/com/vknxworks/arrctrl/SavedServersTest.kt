package com.vknxworks.arrctrl

import com.vknxworks.arrctrl.data.server.LockedException
import com.vknxworks.arrctrl.data.server.SavedServers
import com.vknxworks.arrctrl.data.server.Sealer
import com.vknxworks.arrctrl.data.server.Secret
import com.vknxworks.arrctrl.data.server.SecretBox
import com.vknxworks.arrctrl.data.server.Server
import com.vknxworks.arrctrl.data.server.ServiceType
import com.vknxworks.arrctrl.data.server.StorageBusyException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** What can't be read is never written back: the saved text stays as it is, whatever is done with the list. */
class SavedServersTest {
    /** Every text it makes is different, like the real one, so a secret that was written again shows. */
    private class Box : SecretBox {
        var made = 0
        var failures = 0

        /** From this reading on, the storage doesn't answer; counted from [readings]. */
        var busyFrom = Int.MAX_VALUE
        var readings = 0
        var dead = emptySet<String>()
        override fun encrypt(plain: String) = if (plain.isEmpty()) "" else "new${++made}:$plain"
        override fun decrypt(encoded: String): Secret = when {
            encoded.isEmpty() -> Secret.Text("")
            failures > 0 -> { failures--; Secret.Unreadable(busy = true) }
            ++readings >= busyFrom -> Secret.Unreadable(busy = true)
            encoded in dead -> Secret.Unreadable(busy = false)
            else -> Secret.Text(encoded.substringAfter(':'))
        }
        override fun isOld(encoded: String) = encoded.startsWith("old")
        var pauses = 0
        override fun pause() { pauses++ }
    }

    private class Lock(override var isOpen: Boolean = true, var key: String = "a") : Sealer {
        override fun isSealed(plain: String) = plain.startsWith("sealed-")
        override fun seal(plain: String) = if (isOpen) "sealed-$key-$plain" else null
        override fun open(sealed: String) = if (isOpen && sealed.startsWith("sealed-$key-")) sealed.removePrefix("sealed-$key-") else null
    }

    private val box = Box()
    private val lock = Lock()
    private val saved = SavedServers(box, lock)
    private val radarr = Server("1", ServiceType.RADARR, "Movies", "http://10.0.0.2:7878", apiKey = "key-one")
    private val qbit = Server("2", ServiceType.QBITTORRENT, "Torrents", "http://10.0.0.2:8080", username = "tester", password = "word-two")

    private fun text(seal: Boolean = false) = saved.edit(null, seal) { listOf(radarr, qbit) }
    private fun enc(raw: String, field: String) = Regex("\"$field\":\"(.*?)\"").findAll(raw).map { it.groupValues[1] }.toList()

    @Test
    fun storageThatFailsOnceAtTheStartChangesNothing() {
        for (seal in listOf(false, true)) {
            val before = text(seal)
            // At every place in the reading where it can fail.
            for (failures in 1..2) for (want in listOf(false, true)) {
                box.failures = failures
                val after = saved.edit(before, want) { it }
                box.failures = 0
                assertEquals(listOf(radarr, qbit), saved.read(after))
                if (want == seal) assertEquals(before, after)
            }
            // Failing longer than one more try: said, not written.
            box.failures = 4
            assertTrue(saved.read(before).first().loginLost)
            box.failures = 0
            assertEquals(listOf(radarr, qbit), saved.read(before))
        }
    }

    @Test
    fun aDeadKeyKeepsTheSavedText() {
        val before = text()
        box.dead = (enc(before, "apiKeyEnc") + enc(before, "passwordEnc")).toSet()
        for (seal in listOf(false, true)) assertEquals(before, saved.edit(before, seal) { it })
        // Renamed, another one added, one removed: the rest keeps its text, and is there again when the key works.
        val renamed = saved.edit(before, false) { l -> l.map { it.copy(name = it.name + "!") } + radarr.copy(id = "3", apiKey = "key-three") }
        assertEquals(enc(before, "passwordEnc"), enc(renamed, "passwordEnc"))
        box.dead = emptySet()
        assertEquals(listOf("key-one", "", "key-three"), saved.read(renamed).map { it.apiKey })
        assertEquals("word-two", saved.read(renamed)[1].password)
    }

    @Test
    fun aNewlyTypedLoginReplacesWhatCouldNotBeRead() {
        val before = text()
        box.dead = (enc(before, "apiKeyEnc") + enc(before, "passwordEnc")).toSet()
        val after = saved.edit(before, false) { l -> l.map { if (it.id == "2") it.copy(username = "", apiKey = "typed") else it.copy(apiKey = "again") } }
        box.dead = emptySet()
        assertEquals(listOf(radarr.copy(apiKey = "again"), qbit.copy(username = "", apiKey = "typed", password = "")), saved.read(after))
    }

    @Test
    fun whatALostLockSealedStaysToo() {
        val before = text(seal = true)
        lock.key = "b"
        assertTrue(saved.read(before).all { it.loginLost })
        assertEquals(before, saved.edit(before, true) { it })
        lock.key = "a"
        assertEquals(listOf(radarr, qbit), saved.read(before))
    }

    @Test
    fun lockedMeansNoWriting() {
        val before = text(seal = true)
        lock.isOpen = false
        assertFalse(saved.read(before).any { it.loginLost })
        assertThrows(LockedException::class.java) { saved.edit(before, true) { it } }
        // Locked in the middle of it: never saved without the lock.
        lock.isOpen = true
        assertThrows(LockedException::class.java) { saved.edit(text(), true) { lock.isOpen = false; it } }
    }

    /** The lock goes off and its key with it: everything opened first, each once, or nothing changes. */
    @Test
    fun theLockGoingOffTakesTheSealOffEverythingOrNothing() {
        // One of a type a later version knows, sealed there.
        val before = text(seal = true).dropLast(1) + ",{\"id\":\"9\",\"type\":\"not-yet-known\",\"name\":\"Later\",\"url\":\"http://10.0.0.2:1\",\"apiKeyEnc\":\"new0:sealed-a-key-nine\"}]"
        // Two secrets each, of which the empty ones aren't asked for.
        box.readings = 0
        val after = saved.unseal(before)
        assertEquals(3, box.readings)
        assertFalse("sealed-" in after)
        assertTrue(enc(after, "apiKeyEnc").last().endsWith(":key-nine"))
        lock.isOpen = false
        assertEquals(listOf(radarr, qbit), saved.read(after))
        assertThrows(LockedException::class.java) { saved.unseal(before) }
        lock.isOpen = true
        // Whichever reading fails and goes on failing: the first, the second or the last.
        for (n in 1..3) {
            box.readings = 0
            box.busyFrom = n
            assertThrows("from reading $n", StorageBusyException::class.java) { saved.unseal(before) }
        }
        box.busyFrom = Int.MAX_VALUE
        // From a lock whose key was lost: nothing is lost with this one, and it must not keep it on for good.
        lock.key = "b"
        assertEquals(before, saved.unseal(before).replace(",\"username\":\"\"", ""))
    }

    @Test
    fun oldTextsMoveAndUnknownOnesStay() {
        val old = "[{\"id\":\"1\",\"type\":\"radarr\",\"name\":\"Movies\",\"url\":\"http://10.0.0.2:7878\",\"apiKeyEnc\":\"old:key-one\"}," +
            "{\"id\":\"9\",\"type\":\"not-yet-known\",\"name\":\"Later\",\"url\":\"http://10.0.0.2:1\",\"apiKeyEnc\":\"old:key-nine\"}]"
        assertEquals("the backup says that one isn't in it", 1, saved.reading(old).unknown)
        val moved = saved.edit(old, false) { it }
        assertNotEquals(old, moved)
        assertEquals(listOf("new1:key-one", "old:key-nine"), enc(moved, "apiKeyEnc"))
        assertEquals(moved, saved.edit(moved, false) { it })
        assertThrows(Exception::class.java) { saved.edit("not a list", false) { it } }
    }

    @Test
    fun oneWaitHoweverManyCannotBeOpened() {
        val ten = List(10) { radarr.copy(id = "$it") }
        val raw = saved.edit(null, false) { ten }
        assertEquals(ten, saved.read(raw))
        assertEquals(0, box.pauses)
        box.dead = enc(raw, "apiKeyEnc").toSet()
        assertEquals(10, saved.read(raw).count { it.loginLost })
        assertEquals(1, box.pauses)
    }

    @Test
    fun aLostLoginNeverGoesToAnotherHost() {
        val before = text()
        box.dead = (enc(before, "apiKeyEnc") + enc(before, "passwordEnc")).toSet()
        val renamed = saved.edit(before, false) { l -> l.map { it.copy(name = "New", url = it.url + "/base") } }
        assertEquals(enc(before, "apiKeyEnc"), enc(renamed, "apiKeyEnc"))
        val moved = saved.edit(before, false) { l -> l.map { it.copy(url = it.url.replace("10.0.0.2", "10.0.0.3")) } }
        box.dead = emptySet()
        assertEquals(listOf("key-one", ""), saved.read(renamed).map { it.apiKey })
        assertEquals(listOf("", ""), saved.read(moved).map { it.apiKey + it.password })
    }

    @Test
    fun aListThatCannotBeReadIsSaidSo() {
        assertTrue(saved.reading("[{broken").damaged)
        assertTrue("what ServerStore passes while the whole file can't be read", saved.reading("\u0000").damaged)
        for (empty in listOf(null, "", "[]", text())) assertFalse(saved.reading(empty).damaged)
        assertEquals(setOf("1", "2"), saved.reading(text(seal = true)).sealed)
        assertEquals(emptySet<String>(), saved.reading(text()).sealed)
        assertEquals(0, saved.reading(text()).unknown)
    }
}
