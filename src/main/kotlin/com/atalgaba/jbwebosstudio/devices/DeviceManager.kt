package com.atalgaba.jbwebosstudio.devices

import com.atalgaba.jbwebosstudio.cli.AresCli
import com.atalgaba.jbwebosstudio.cli.AresCliConfigurationException
import com.atalgaba.jbwebosstudio.cli.AresCommand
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

    companion object {
        fun getInstance(): DeviceManager = service()
    }
}
