package com.atalgaba.jbwebosstudio.webos.apps

import com.atalgaba.jbwebosstudio.webos.cli.AresCli
import com.atalgaba.jbwebosstudio.webos.cli.AresCliConfigurationException
import com.atalgaba.jbwebosstudio.webos.devices.DeviceCommand
import com.intellij.execution.ExecutionException
import com.intellij.execution.process.ProcessOutput
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service

/**
 * The apps installed on a device.
 *
 * Every function runs a CLI command that connects to the device and blocks until it ends, so call them from a
 * background thread.
 */
@Service(Service.Level.APP)
internal class DeviceApps {

    /** Returns the installed apps sorted by name, each with whether it is running. */
    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun list(deviceName: String): List<DeviceApp> {
        val installed = InstalledAppListParser.parse(run(DeviceAppCommands.listInstalled(deviceName)).stdout)
        val running = RunningAppListParser.parse(run(DeviceAppCommands.listRunning(deviceName)).stdout)
        return installed
            .map { DeviceApp(it, it.id in running) }
            .sortedBy { it.displayName.lowercase() }
    }

    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun launch(appId: String, deviceName: String) {
        run(DeviceAppCommands.launch(appId, deviceName))
    }

    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun close(appId: String, deviceName: String) {
        run(DeviceAppCommands.close(appId, deviceName))
    }

    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun remove(appId: String, deviceName: String) {
        run(DeviceAppCommands.remove(appId, deviceName))
    }

    private fun run(command: DeviceCommand): ProcessOutput =
        AresCli.getInstance().execute(command.command, command.arguments, command.prompt)

    companion object {
        fun getInstance(): DeviceApps = service()
    }
}
