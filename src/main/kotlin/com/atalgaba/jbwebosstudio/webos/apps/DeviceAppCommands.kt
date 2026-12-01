package com.atalgaba.jbwebosstudio.webos.apps

import com.atalgaba.jbwebosstudio.webos.cli.AresCommand
import com.atalgaba.jbwebosstudio.webos.devices.DeviceCommand

/** The CLI commands that read and change the apps of the device named `deviceName`. */
internal object DeviceAppCommands {
    fun listInstalled(deviceName: String) = command(AresCommand.INSTALL, deviceName, "--listfull")

    fun listRunning(deviceName: String) = command(AresCommand.LAUNCH, deviceName, "--running")

    fun launch(appId: String, deviceName: String) = command(AresCommand.LAUNCH, deviceName, appId)

    fun close(appId: String, deviceName: String) = command(AresCommand.LAUNCH, deviceName, "--close", appId)

    /** Uninstalls the app from the device. */
    fun remove(appId: String, deviceName: String) = command(AresCommand.INSTALL, deviceName, "--remove", appId)

    private fun command(command: AresCommand, deviceName: String, vararg arguments: String) =
        DeviceCommand(command, listOf("--device", deviceName) + arguments)
}
