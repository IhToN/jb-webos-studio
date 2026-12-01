package com.atalgaba.jbwebosstudio.webos.devices

/** What the user enters to register a device or change one. */
internal data class DeviceSettings(
    val name: String,
    val host: String,
    val port: Int = DEFAULT_PORT,
    val username: String = DEFAULT_USERNAME,
    val description: String = "",
) {
    /** `--info` arguments for `ares-setup-device`; each value is its own argument, so no quoting is needed. */
    fun toInfoArguments(): List<String> =
        listOf("host=$host", "port=$port", "username=$username", "description=$description")
            .flatMap { listOf("--info", it) }

    companion object {
        /** The SSH port and user of a webOS TV in Developer Mode. */
        const val DEFAULT_PORT = 9922
        const val DEFAULT_USERNAME = "prisoner"

        private val PORT_RANGE = 1..65535

        /** The CLI hides names starting with `$` or `%`, and a name becomes part of the key file name. */
        private val NAME = Regex("[A-Za-z0-9][A-Za-z0-9 ._-]*")

        fun isValidName(name: String): Boolean = NAME.matches(name)

        fun isValidPort(port: String): Boolean = port.toIntOrNull() in PORT_RANGE

        fun of(device: Device): DeviceSettings = DeviceSettings(
            name = device.name,
            host = device.connection.ip.orEmpty(),
            port = device.connection.port?.toIntOrNull() ?: DEFAULT_PORT,
            username = device.connection.user ?: DEFAULT_USERNAME,
            description = device.details.description.orEmpty(),
        )
    }
}
