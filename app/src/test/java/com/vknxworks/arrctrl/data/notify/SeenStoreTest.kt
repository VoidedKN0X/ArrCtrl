package com.vknxworks.arrctrl.data.notify

import android.content.SharedPreferences
import com.vknxworks.arrctrl.data.crypto.DataKeyStore
import com.vknxworks.arrctrl.data.crypto.KeyWrapper
import com.vknxworks.arrctrl.data.crypto.SealedFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.lang.reflect.Proxy

/** The notes an earlier version left readable are encrypted at the start, and never lost by trying to. */
class SeenStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val old = """{"one":{"lastHistoryId":7,"attention":["abc"]}}"""
    private val entries = HashMap<String, Any>()
    private var works = true

    private val wrapper = object : KeyWrapper {
        override fun wrap(plain: ByteArray) = if (works) plain.reversedArray() else error("busy")
        override fun unwrap(wrapped: ByteArray) = if (works) wrapped.reversedArray() else error("busy")
        override fun isOld(wrapped: ByteArray) = false
        override fun isBusy(error: Throwable) = true
        override fun cleanUp(keep: ByteArray) = Unit
    }

    /** Only what [SeenStore] asks of the preferences: all entries, and removing some. */
    private val prefs: SharedPreferences = run {
        val loader = javaClass.classLoader
        val editor = Proxy.newProxyInstance(loader, arrayOf(SharedPreferences.Editor::class.java)) { self, m, a ->
            if (m.name == "remove") entries.remove(a[0] as String)
            if (m.returnType == SharedPreferences.Editor::class.java) self else null
        }
        Proxy.newProxyInstance(loader, arrayOf(SharedPreferences::class.java)) { _, m, _ ->
            when (m.name) {
                "getAll" -> HashMap(entries)
                "edit" -> editor
                else -> error(m.name)
            }
        } as SharedPreferences
    }

    private lateinit var file: File

    @Before
    fun setUp() {
        file = File(folder.root, SeenStore.FILE)
    }

    private fun store() = SeenStore(folder.root, DataKeyStore(folder.root, wrapper) {}) { prefs }

    @Test
    fun `a readable file is encrypted and says the same`() {
        file.writeText(old)
        store().sealOld()
        assertTrue(SealedFile.isSealed(file))
        assertEquals(7, store().load("one")?.lastHistoryId)
        assertEquals(setOf("abc"), store().load("one")?.attention)
    }

    @Test
    fun `entries in the preferences move to the encrypted file`() {
        entries["seen_one"] = """{"lastHistoryId":7}"""
        entries["other"] = "stays"
        store().sealOld()
        assertTrue(SealedFile.isSealed(file))
        assertEquals(setOf("other"), entries.keys)
        assertEquals(7, store().load("one")?.lastHistoryId)
    }

    @Test
    fun `without a key nothing changes, and the next start does it`() {
        file.writeText(old)
        works = false
        store().sealOld()
        assertEquals(old, file.readText())
        works = true
        store().sealOld()
        assertTrue(SealedFile.isSealed(file))
    }

    @Test
    fun `when it can't be saved the readable file stays`() {
        file.writeText(old)
        // A folder with something in it where the temporary file goes: writing fails, as on a full phone.
        File(folder.root, "${SeenStore.FILE}.tmp/x").mkdirs()
        store().sealOld()
        assertEquals(old, file.readText())
    }

    @Test
    fun `nothing to do makes no file and touches no encrypted one`() {
        store().sealOld()
        assertFalse(file.exists())
        file.writeText(old)
        store().sealOld()
        val sealed = file.readBytes()
        store().sealOld()
        assertTrue(sealed.contentEquals(file.readBytes()))
    }
}
