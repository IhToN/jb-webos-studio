package com.atalgaba.jbwebosstudio.tizen.devices

import org.junit.Assert.assertEquals
import org.junit.Test

class TizenDeviceTest {

    @Test
    fun `is shown with its name and serial`() {
        assertEquals("UE55TU7000 — 192.168.1.20:26101", TizenDevice("192.168.1.20:26101", "device", "UE55TU7000").presentableName)
    }

    @Test
    fun `is shown with its serial alone when it reports no name`() {
        assertEquals("192.168.1.20:26101", TizenDevice("192.168.1.20:26101", "device", null).presentableName)
    }
}
