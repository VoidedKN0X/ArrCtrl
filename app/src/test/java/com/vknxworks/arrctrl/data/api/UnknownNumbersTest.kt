package com.vknxworks.arrctrl.data.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UnknownNumbersTest {
    @Test
    fun `minus one is how qBittorrent says that it does not know`() {
        assertNull(known(-1L))
        assertNull(known(-1))
        assertNull(known(null as Long?))
        assertEquals(0L, known(0L))
        assertEquals(1024, known(1024))
    }
}
