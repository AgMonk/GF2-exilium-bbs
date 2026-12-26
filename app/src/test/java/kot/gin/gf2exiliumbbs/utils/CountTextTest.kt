package kot.gin.gf2exiliumbbs.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CountTextTest {
    @Test
    fun parseCountTextHandlesPlainNumberAndWanText() {
        assertEquals(14230L, parseCountText("14230"))
        assertEquals(14000L, parseCountText("1.4万"))
        assertEquals(55000L, parseCountText("5.5万"))
        assertEquals(null, parseCountText(""))
        assertEquals(null, parseCountText("未知"))
    }

    @Test
    fun adjustCountTextOnlyChangesPlainNumbers() {
        assertEquals("79", adjustCountText("78", 1))
        assertEquals("77", adjustCountText("78", -1))
        assertEquals("0", adjustCountText("0", -1))
        assertEquals("1.4万", adjustCountText("1.4万", 1))
        assertEquals("1.4万", adjustCountText("1.4万", -1))
    }

    @Test
    fun countTextGreaterThanSupportsWanText() {
        assertTrue(countTextGreaterThan("3", 2))
        assertTrue(countTextGreaterThan("1.4万", 2))
        assertFalse(countTextGreaterThan("2", 2))
        assertFalse(countTextGreaterThan("", 0))
    }
}