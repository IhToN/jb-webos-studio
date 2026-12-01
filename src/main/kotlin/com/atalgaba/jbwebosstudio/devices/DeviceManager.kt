package com.atalgaba.jbwebosstudio.devices

import com.atalgaba.jbwebosstudio.cli.AresCli
import com.atalgaba.jbwebosstudio.cli.AresCliConfigurationException
import com.atalgaba.jbwebosstudio.cli.AresCommand
import com.atalgaba.jbwebosstudio.cli.AresPrompt
import com.intellij.execution.ExecutionException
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
    fun list(indicator: ProgressIndicator? = null): List<Device> {
        val output = AresCli.getInstance().execute(AresCommand.SETUP_DEVICE, listOf("--listfull"), indicator = indicator)
        return DeviceListParser.parse(output.stdout)
    }

    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun add(settings: DeviceSettings) {
        setupDevice(listOf("--add", settings.name) + settings.toInfoArguments())
    }

    /** Changes the device named [DeviceSettings.name]; the CLI cannot rename a device. */
    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun modify(settings: DeviceSettings) {
        setupDevice(listOf("--modify", settings.name) + settings.toInfoArguments())
    }

    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun remove(deviceName: String) {
        setupDevice(listOf("--remove", deviceName))
    }

    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun setDefault(deviceName: String) {
        setupDevice(listOf("--default", deviceName))
    }

    /**
     * Downloads the SSH key of a TV, which the CLI needs to connect to it.
     *
     * @param passphrase the one shown by the Developer Mode app on the TV while its Key Server is on
     */
    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun fetchKey(deviceName: String, passphrase: String) {
        AresCli.getInstance().execute(
            AresCommand.NOVACOM,
            listOf("--device", deviceName, "--getkey"),
            prompt = AresPrompt(PASSPHRASE_QUESTION, passphrase),
        )
    }

    private fun setupDevice(arguments: List<String>) {
        AresCli.getInstance().execute(AresCommand.SETUP_DEVICE, arguments)
    }

    companion object {
        /** What `ares-novacom --getkey` prints once it has downloaded the key and waits for the passphrase. */
        private const val PASSPHRASE_QUESTION = "input passphrase:"

        fun getInstance(): DeviceManager = service()
    }
}
