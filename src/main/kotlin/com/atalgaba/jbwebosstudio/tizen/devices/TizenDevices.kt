package com.atalgaba.jbwebosstudio.tizen.devices

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.tizen.cli.TizenCli
import com.atalgaba.jbwebosstudio.tizen.cli.TizenSdkConfigurationException
import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.CapturingProcessHandler
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service

/**
 * Lists, connects and disconnects devices with the `sdb` command of the Tizen SDK.
 *
 * Every function blocks while `sdb` runs, so call them from a background thread.
 */
@Service(Service.Level.APP)
internal class TizenDevices {

    @Throws(TizenSdkConfigurationException::class, ExecutionException::class)
    fun list(): List<TizenDevice> = TizenDeviceListParser.parse(run("devices"))

    /** Connects to a TV in Developer Mode at [address], an IP address with an optional port. */
    @Throws(TizenSdkConfigurationException::class, ExecutionException::class)
    fun connect(address: String) {
        run("connect", address)
    }

    @Throws(TizenSdkConfigurationException::class, ExecutionException::class)
    fun disconnect(serial: String) {
        run("disconnect", serial)
    }

    private fun run(vararg arguments: String): String {
        val commandLine = GeneralCommandLine(TizenCli.getInstance().sdk().sdb.toString())
            .withParameters(*arguments)
            .withCharset(Charsets.UTF_8)
        val output = CapturingProcessHandler(commandLine).runProcess(TIMEOUT_MS)
        if (output.isTimeout) {
            throw ExecutionException(WebOSStudioBundle.message("cli.error.timeout", "sdb ${arguments.first()}"))
        }
        val text = output.stdout + "\n" + output.stderr
        SdbOutput.errorMessage(text)?.let { throw ExecutionException(it) }
        if (output.exitCode != 0) {
            throw ExecutionException(text.trim().ifEmpty { WebOSStudioBundle.message("tizen.devices.error.exit", output.exitCode) })
        }
        return output.stdout
    }

    companion object {
        // Connecting to an address nobody answers on takes sdb a while to give up.
        private const val TIMEOUT_MS = 30_000

        fun getInstance(): TizenDevices = service()

        /**
         * Runs [operation] and returns the message to show when it failed, or `null` when it worked.
         */
        fun failureOf(operation: () -> Unit): String? =
            try {
                operation()
                null
            } catch (e: TizenSdkConfigurationException) {
                e.localizedMessage
            } catch (e: ExecutionException) {
                e.localizedMessage
            }
    }
}
