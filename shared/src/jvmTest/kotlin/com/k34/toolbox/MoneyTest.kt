package com.k34.toolbox

import com.k34.toolbox.core.util.formatAsCurrency
import com.k34.toolbox.core.util.formatHourMinute
import com.k34.toolbox.core.util.parseAmountToCents
import com.k34.toolbox.core.util.parseDateTimeOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/// [M-7] importes con separadores de miles sin Double; [M-8] formato HH:mm.
class MoneyTest {
    @Test
    fun `plain and decimal amounts`() {
        assertEquals(1200L, parseAmountToCents("12"))
        assertEquals(1250L, parseAmountToCents("12,5"))
        assertEquals(1250L, parseAmountToCents("12.50"))
        assertEquals(10L, parseAmountToCents("0,10"))
        assertEquals(50L, parseAmountToCents(",50"))
        assertEquals(-320L, parseAmountToCents("-3,2"))
        assertEquals(1999L, parseAmountToCents(" 19,99 € "))
    }

    @Test
    fun `thousands separators in both conventions`() {
        assertEquals(123456L, parseAmountToCents("1.234,56"))
        assertEquals(123456L, parseAmountToCents("1,234.56"))
        assertEquals(123400L, parseAmountToCents("1.234"))
        assertEquals(123400L, parseAmountToCents("1,234"))
        assertEquals(123456700L, parseAmountToCents("1.234.567"))
        assertEquals(123456L, parseAmountToCents("1 234,56"))
        assertEquals(123456L, parseAmountToCents("1 234,56"))
    }

    @Test
    fun `invalid amounts are rejected`() {
        assertNull(parseAmountToCents(""))
        assertNull(parseAmountToCents("abc"))
        assertNull(parseAmountToCents("12,345,6"))
        assertNull(parseAmountToCents("1,2345"))
        assertNull(parseAmountToCents("12.3.4"))
        assertNull(parseAmountToCents("1..5"))
        assertNull(parseAmountToCents("5€x"))
        assertNull(parseAmountToCents("-"))
        assertNull(parseAmountToCents("1234567890123456"))
    }

    @Test
    fun `currency formatting`() {
        assertEquals("1234,56 €", 123456L.formatAsCurrency())
        assertEquals("-0,05 €", (-5L).formatAsCurrency())
    }

    @Test
    fun `hour minute formatting matches what the user typed`() {
        assertEquals("09:05", formatHourMinute(parseDateTimeOrNull("2026-09-15", "09:05")!!))
        assertEquals("23:59", formatHourMinute(parseDateTimeOrNull("2026-12-31", "23:59")!!))
    }
}
