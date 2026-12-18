package com.nelyousry.masareef

import com.nelyousry.masareef.sms.SmsSenders
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SendersTest {

    @Test
    fun stripsLikeWildcardsAndUppercases() {
        assertEquals("CIB", SmsSenders.clean("cib"))
        assertEquals("BANK", SmsSenders.clean("%BANK%"))
        assertEquals("AB", SmsSenders.clean("a_b"))
        assertEquals("", SmsSenders.clean("%"))
        assertEquals("", SmsSenders.clean(" "))
        assertEquals("", SmsSenders.clean(null))
    }

    @Test
    fun dropsTooShortAndDuplicatesAndCaps() {
        val cleaned = SmsSenders.cleanAll(listOf("CIB", "%", "_", "cib", "VALU"))
        assertEquals(listOf("CIB", "VALU"), cleaned)
        assertTrue(SmsSenders.cleanAll((1..100).map { "B$it" }).size <= SmsSenders.MAX)
    }

    @Test
    fun selectionOnlyEverUsesSenderLikes() {
        val args = ArrayList<String>()
        val sel = SmsSenders.selection(listOf("CIB", "VALU"), 0, args)
        assertEquals("(address LIKE ? OR address LIKE ?)", sel)
        assertEquals(listOf("%CIB%", "%VALU%"), args)

        val args2 = ArrayList<String>()
        val sel2 = SmsSenders.selection(listOf("CIB"), 1700000000000, args2)
        assertEquals("(address LIKE ?) AND date >= ?", sel2)
        assertEquals(listOf("%CIB%", "1700000000000"), args2)
    }
}
