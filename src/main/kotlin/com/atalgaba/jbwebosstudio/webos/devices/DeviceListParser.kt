package com.atalgaba.jbwebosstudio.webos.devices

import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** Parses the JSON array printed by `ares-setup-device --listfull`. */
internal object DeviceListParser {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /** The CLI reserves names starting with these characters for internal entries and hides them from its own lists. */
    private val RESERVED_NAME_PREFIXES = charArrayOf('$', '%')

    /** Returns the devices with the default one first, or an empty list when [output] holds no device list. */
    fun parse(output: String): List<Device> {
        val start = output.indexOf('[')
        val end = output.lastIndexOf(']')
        if (start == -1 || end < start) return emptyList()

        val devices = try {
            json.decodeFromString(ListSerializer(Device.serializer()), output.substring(start, end + 1))
        } catch (e: SerializationException) {
            return emptyList()
        } catch (e: IllegalArgumentException) {
            return emptyList()
        }
        return devices
            .filter { it.name.isNotEmpty() && it.name.first() !in RESERVED_NAME_PREFIXES }
            .sortedByDescending { it.default }
    }
}
