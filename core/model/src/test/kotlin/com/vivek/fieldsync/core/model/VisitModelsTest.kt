package com.vivek.fieldsync.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class VisitModelsTest {
    @Test
    fun `visit note captures SHA256 digest and initial state`() {
        val note = VisitNote("1", "Apex Clinic", "Pune", "Sample drop", null, "abc123", 0, SyncState.PENDING, 10L)
        assertEquals(SyncState.PENDING, note.syncState)
        assertEquals("abc123", note.payloadHashSha256)
    }
}
