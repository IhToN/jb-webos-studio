package com.atalgaba.jbwebosstudio.webos.devices

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceListParserTest {

    @Test
    fun `parses the output of ares-setup-device --listfull`() {
        val devices = DeviceListParser.parse(LIST_FULL_OUTPUT)

        assertEquals(listOf("tv", "emulator"), devices.map { it.name })
        assertTrue(devices.first().default)
        assertEquals("prisoner@192.168.0.10:9922", devices.first().address)
        assertEquals("tv", devices.first().profile)
    }

    @Test
    fun `reads the description`() {
        assertEquals("Living room", DeviceListParser.parse(LIST_FULL_OUTPUT).first().details.description)
    }

    @Test
    fun `puts the default device first`() {
        assertEquals("tv", DeviceListParser.parse(LIST_FULL_OUTPUT).first().name)
    }

    @Test
    fun `hides the entries the CLI reserves for itself`() {
        val output = """[{"name": "${'$'}internal"}, {"name": "%other"}, {"name": "tv"}]"""

        assertEquals(listOf("tv"), DeviceListParser.parse(output).map { it.name })
    }

    @Test
    fun `ignores text printed around the list`() {
        val output = "warning: something\n[{\"name\": \"tv\"}]\n"

        assertEquals(listOf("tv"), DeviceListParser.parse(output).map { it.name })
    }

    @Test
    fun `has no address when connection details are missing`() {
        assertNull(DeviceListParser.parse("""[{"name": "usb", "deviceinfo": {"uid": "abc"}}]""").single().address)
    }

    @Test
    fun `returns no devices for output without a valid list`() {
        assertTrue(DeviceListParser.parse("").isEmpty())
        assertTrue(DeviceListParser.parse("ares-setup-device ERR! something failed").isEmpty())
        assertTrue(DeviceListParser.parse("[not json]").isEmpty())
    }

    private companion object {
        val LIST_FULL_OUTPUT = """
            [
                {
                    "profile": "tv",
                    "name": "emulator",
                    "default": false,
                    "deviceinfo": { "ip": "127.0.0.1", "port": "6622", "user": "developer" },
                    "connection": [ "ssh" ],
                    "details": { "platform": "starfish", "privatekey": "webos_emul", "description": "LG webOS TV Emulator" }
                },
                {
                    "profile": "tv",
                    "name": "tv",
                    "default": true,
                    "deviceinfo": { "ip": "192.168.0.10", "port": "9922", "user": "prisoner" },
                    "connection": [ "ssh" ],
                    "details": { "platform": "starfish", "privatekey": "tv_webos", "passphrase": "ABC123", "description": "Living room" }
                }
            ]
        """.trimIndent()
    }
}
