package com.atalgaba.jbwebosstudio.tizen.devices

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SdbOutputTest {

    @Test
    fun `takes the reason from an error line`() {
        assertEquals(
            "Failed to connect to remote target '10.0.0.9'",
            SdbOutput.errorMessage("error: failed to connect to remote target '10.0.0.9'\n"),
        )
    }

    @Test
    fun `finds the error after other lines`() {
        assertEquals("Target not found", SdbOutput.errorMessage("* Server has started successfully *\nerror: target not found\n"))
    }

    @Test
    fun `output without an error line reports none`() {
        assertNull(SdbOutput.errorMessage("List of devices attached \n"))
    }
}
