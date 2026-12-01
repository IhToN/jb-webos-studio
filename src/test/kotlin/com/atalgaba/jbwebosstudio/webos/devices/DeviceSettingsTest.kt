package com.atalgaba.jbwebosstudio.webos.devices

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceSettingsTest {

    @Test
    fun `passes each property as its own info argument`() {
        val settings = DeviceSettings("living room", "192.168.0.10", 9922, "prisoner", "Living room TV")

        assertEquals(
            listOf(
                "--info", "host=192.168.0.10",
                "--info", "port=9922",
                "--info", "username=prisoner",
                "--info", "description=Living room TV",
            ),
            settings.toInfoArguments(),
        )
    }

    @Test
    fun `defaults to the port and user of a tv in developer mode`() {
        val settings = DeviceSettings("tv", "192.168.0.10")

        assertEquals(9922, settings.port)
        assertEquals("prisoner", settings.username)
    }

    @Test
    fun `is filled from a registered device`() {
        val device = Device(
            name = "tv",
            connection = DeviceConnection(ip = "192.168.0.10", port = "9922", user = "prisoner"),
            details = DeviceDetails(description = "Living room"),
        )

        assertEquals(DeviceSettings("tv", "192.168.0.10", 9922, "prisoner", "Living room"), DeviceSettings.of(device))
    }

    @Test
    fun `accepts names with letters, digits, spaces, dots, hyphens and underscores`() {
        assertTrue(DeviceSettings.isValidName("tv"))
        assertTrue(DeviceSettings.isValidName("Living room TV-2_a.b"))
    }

    @Test
    fun `rejects names that are empty or that the cli reserves`() {
        assertFalse(DeviceSettings.isValidName(""))
        assertFalse(DeviceSettings.isValidName("\$internal"))
        assertFalse(DeviceSettings.isValidName("%other"))
        assertFalse(DeviceSettings.isValidName("tv/2"))
    }

    @Test
    fun `accepts only ports a device can listen on`() {
        assertTrue(DeviceSettings.isValidPort("9922"))
        assertFalse(DeviceSettings.isValidPort("0"))
        assertFalse(DeviceSettings.isValidPort("65536"))
        assertFalse(DeviceSettings.isValidPort("ssh"))
    }
}
