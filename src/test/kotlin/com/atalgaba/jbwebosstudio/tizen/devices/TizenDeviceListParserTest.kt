package com.atalgaba.jbwebosstudio.tizen.devices

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TizenDeviceListParserTest {

    @Test
    fun `reads the serial state and name of each device`() {
        val output = "List of devices attached \n" +
            "192.168.1.20:26101\tdevice\tUE55TU7000\n" +
            "emulator-26101     \toffline   \tT-samsung-10.0-x86_64\n"

        assertEquals(
            listOf(
                TizenDevice("192.168.1.20:26101", "device", "UE55TU7000"),
                TizenDevice("emulator-26101", "offline", "T-samsung-10.0-x86_64"),
            ),
            TizenDeviceListParser.parse(output),
        )
    }

    @Test
    fun `finds no devices under the heading alone`() {
        assertEquals(emptyList<TizenDevice>(), TizenDeviceListParser.parse("List of devices attached \n"))
    }

    @Test
    fun `skips the notices sdb prints while it starts its server`() {
        val output = "* Server is not running. Start it now on port 26099 *\n" +
            "* Server has started successfully *\n" +
            "List of devices attached \n" +
            "192.168.1.20:26101\tdevice\tTV\n"

        assertEquals("192.168.1.20:26101", TizenDeviceListParser.parse(output).single().serial)
    }

    @Test
    fun `a device without a name has none`() {
        assertEquals(TizenDevice("tv", "device", null), TizenDeviceListParser.parse("tv\tdevice\n").single())
    }

    @Test
    fun `only a device in the device state is ready`() {
        assertTrue(TizenDevice("tv", "device", null).isReady)
        assertFalse(TizenDevice("tv", "offline", null).isReady)
    }
}
