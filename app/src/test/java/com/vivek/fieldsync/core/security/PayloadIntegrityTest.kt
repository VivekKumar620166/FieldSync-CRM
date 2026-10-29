package com.vivek.fieldsync.core.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class PayloadIntegrityTest {

    private val integrity = PayloadIntegrity()

    @Test
    fun `produces deterministic 64-char SHA256 hex digest`() {
        val a = integrity.sha256Hex("DrSharma|Chandigarh|SamplesDelivered|100")
        val b = integrity.sha256Hex("DrSharma|Chandigarh|SamplesDelivered|100")
        val c = integrity.sha256Hex("DrSharma|Delhi|SamplesDelivered|100")

        assertEquals(64, a.length)
        assertEquals(a, b)
        assertNotEquals(a, c)
    }
}
