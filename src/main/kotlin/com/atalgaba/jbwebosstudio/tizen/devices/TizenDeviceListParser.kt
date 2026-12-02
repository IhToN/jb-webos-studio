package com.atalgaba.jbwebosstudio.tizen.devices

/**
 * Reads what `sdb devices` prints: a heading, then one line per device with its serial, state and name.
 *
 * When `sdb` has to start its server first, it prints notices that begin with `*` before the list.
 */
internal object TizenDeviceListParser {
    private const val HEADING = "List of devices attached"
    private const val NOTICE_PREFIX = "*"
    private val SEPARATOR = Regex("\\s+")

    fun parse(output: String): List<TizenDevice> =
        output.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith(NOTICE_PREFIX) && !it.startsWith(HEADING) }
            .mapNotNull(::parseLine)
            .toList()

    private fun parseLine(line: String): TizenDevice? {
        val parts = line.split(SEPARATOR, limit = 3)
        if (parts.size < 2) return null
        return TizenDevice(parts[0], parts[1], parts.getOrNull(2)?.ifBlank { null })
    }
}
