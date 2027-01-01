package com.vknxworks.arrctrl.data.api

import com.vknxworks.arrctrl.ui.servers.clipped
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReasonsTest {
    private fun said(code: Int, body: String) = ApiException(code, "Bad Request", body).reasons()

    @Test
    fun `the server's own reasons`() {
        val two = """[{"propertyName":"","errorMessage":"Unable to connect"},{"errorMessage":"Name taken"},{"errorMessage":"Name taken"},{"x":1}]"""
        assertEquals(listOf("Unable to connect", "Name taken"), said(400, two))
        assertEquals(listOf("No such profile"), said(400, """{"message":"No such profile","description":"at Radarr.Api"}"""))
        assertEquals(listOf("Cannot make save path"), said(409, "Cannot make save path\n"))
        for ((code, body) in listOf(400 to "", 400 to "Bad Request", 400 to "<html>no</html>", 400 to "[{", 400 to "{}", 409 to "one\ntwo", 500 to two, 404 to """{"message":"NotFound"}""")) {
            assertEquals("$code $body", emptyList<String>(), said(code, body))
        }
    }

    @Test
    fun `a long reason ends at a word`() {
        val long = clipped("word ".repeat(80), 160)
        assertTrue(long, long.endsWith("word…") && long.length <= 161)
        assertEquals("short", clipped("short", 160))
    }
}
