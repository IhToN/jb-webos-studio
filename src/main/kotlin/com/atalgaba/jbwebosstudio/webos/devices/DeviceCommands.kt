package com.atalgaba.jbwebosstudio.webos.devices

import com.atalgaba.jbwebosstudio.webos.cli.AresCommand
import com.atalgaba.jbwebosstudio.cli.AresPrompt

/** A CLI command with its arguments and, when it asks a question, the answer to give. */
internal class DeviceCommand(val command: AresCommand, val arguments: List<String>, val prompt: AresPrompt? = null)

/** The CLI commands that read and change the registered devices. */
internal object DeviceCommands {
    /** What `ares-novacom --getkey` prints once it has downloaded the key and waits for the passphrase. */
    private const val PASSPHRASE_QUESTION = "input passphrase:"

    fun list() = setupDevice("--listfull")

    fun add(settings: DeviceSettings) = setupDevice("--add", settings.name, *settings.toInfoArguments().toTypedArray())

    /** Changes the device named [DeviceSettings.name]; the CLI cannot rename a device. */
    fun modify(settings: DeviceSettings) =
        setupDevice("--modify", settings.name, *settings.toInfoArguments().toTypedArray())

    fun remove(deviceName: String) = setupDevice("--remove", deviceName)

    fun setDefault(deviceName: String) = setupDevice("--default", deviceName)

    /**
     * Downloads the SSH key of a TV, which the CLI needs to connect to it.
     *
     * @param passphrase the one shown by the Developer Mode app on the TV while its Key Server is on
     */
    fun fetchKey(deviceName: String, passphrase: String) = DeviceCommand(
        AresCommand.NOVACOM,
        listOf("--device", deviceName, "--getkey"),
        AresPrompt(PASSPHRASE_QUESTION, passphrase),
    )

    private fun setupDevice(vararg arguments: String) = DeviceCommand(AresCommand.SETUP_DEVICE, arguments.toList())
}
