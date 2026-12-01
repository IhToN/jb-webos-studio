package com.atalgaba.jbwebosstudio.webos.devices

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A target device registered in the CLI, as printed by `ares-setup-device --listfull`. */
@Serializable
internal data class Device(
    val name: String,
    val default: Boolean = false,
    val profile: String? = null,
    @SerialName("deviceinfo") val connection: DeviceConnection = DeviceConnection(),
    val details: DeviceDetails = DeviceDetails(),
) {
    /** `user@host:port` when the CLI knows all three, otherwise `null`. */
    val address: String?
        get() = with(connection) { if (user != null && ip != null && port != null) "$user@$ip:$port" else null }
}

@Serializable
internal data class DeviceConnection(
    val ip: String? = null,
    val port: String? = null,
    val user: String? = null,
)

/** Only the description is read: the CLI also prints the password and passphrase here, which the IDE has no use for. */
@Serializable
internal data class DeviceDetails(
    val description: String? = null,
)
