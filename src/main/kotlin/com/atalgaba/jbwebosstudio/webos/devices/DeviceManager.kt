package com.atalgaba.jbwebosstudio.webos.devices

import com.atalgaba.jbwebosstudio.webos.cli.AresCli
import com.atalgaba.jbwebosstudio.webos.cli.AresCliConfigurationException
import com.intellij.execution.ExecutionException
import com.intellij.execution.process.ProcessOutput
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.progress.ProgressIndicator

/**
 * The devices registered in the CLI.
 *
 * Every function runs a CLI command and blocks until it ends, so call them from a background thread.
 */
@Service(Service.Level.APP)
internal class DeviceManager {

    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun list(indicator: ProgressIndicator? = null): List<Device> =
        DeviceListParser.parse(run(DeviceCommands.list(), indicator).stdout)

    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun add(settings: DeviceSettings) {
        run(DeviceCommands.add(settings))
    }

    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun modify(settings: DeviceSettings) {
        run(DeviceCommands.modify(settings))
    }

    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun remove(deviceName: String) {
        run(DeviceCommands.remove(deviceName))
    }

    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun setDefault(deviceName: String) {
        run(DeviceCommands.setDefault(deviceName))
    }

    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun fetchKey(deviceName: String, passphrase: String) {
        run(DeviceCommands.fetchKey(deviceName, passphrase))
    }

    private fun run(command: DeviceCommand, indicator: ProgressIndicator? = null): ProcessOutput =
        AresCli.getInstance().execute(command.command, command.arguments, command.prompt, indicator)

    companion object {
        fun getInstance(): DeviceManager = service()
    }
}
