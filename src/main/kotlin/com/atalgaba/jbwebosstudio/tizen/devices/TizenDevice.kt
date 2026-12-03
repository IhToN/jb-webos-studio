package com.atalgaba.jbwebosstudio.tizen.devices

/**
 * A device or emulator that `sdb` is connected to.
 *
 * @property serial what the SDK's commands take to address it, for example `192.168.1.20:26101`
 * @property state `device` when it is ready; `offline` and others when it is not
 * @property name the model name the device reports, when `sdb` shows one
 */
internal data class TizenDevice(val serial: String, val state: String, val name: String?) {
    val isReady: Boolean
        get() = state == READY_STATE

    /** How the device is shown where the user picks one: its name when it reports one, and its serial. */
    val presentableName: String
        get() = name?.let { "$it — $serial" } ?: serial

    private companion object {
        const val READY_STATE = "device"
    }
}
