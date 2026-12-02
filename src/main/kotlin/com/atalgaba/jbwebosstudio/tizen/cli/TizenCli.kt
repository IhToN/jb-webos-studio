package com.atalgaba.jbwebosstudio.tizen.cli

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.tizen.sdk.TizenSdk
import com.atalgaba.jbwebosstudio.tizen.settings.TizenSettings
import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.CapturingProcessHandler
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import java.nio.file.Path

/** Entry point to the Tizen SDK configured in Settings. */
@Service(Service.Level.APP)
internal class TizenCli {

    @Throws(TizenSdkConfigurationException::class)
    fun commandLine(command: TzCommand, arguments: List<String>, workingDirectory: Path? = null): GeneralCommandLine =
        TzCommandLines.create(sdk().tz, command, arguments, workingDirectory)

    /**
     * Runs [command] to completion and returns what it printed. Blocks, so call it from a background thread.
     *
     * @throws ExecutionException when the command cannot be started, times out or exits with an error
     */
    @Throws(TizenSdkConfigurationException::class, ExecutionException::class)
    fun execute(command: TzCommand, arguments: List<String>): String {
        val output = CapturingProcessHandler(commandLine(command, arguments)).runProcess(TIMEOUT_MS)
        if (output.isTimeout) {
            throw ExecutionException(WebOSStudioBundle.message("cli.error.timeout", "tz ${command.commandName}"))
        }
        if (output.exitCode != 0) throw ExecutionException((output.stderr + output.stdout).trim())
        return output.stdout
    }

    /** The SDK configured in Settings, or the one in the default folder when none is set. */
    @Throws(TizenSdkConfigurationException::class)
    fun sdk(): TizenSdk {
        val settings = TizenSettings.getInstance()
        val folder = settings.sdkFolder()
        return folder?.let(TizenSdk::find)
            ?: throw TizenSdkConfigurationException(
                WebOSStudioBundle.message("tizen.error.sdk.not.found", folder?.toString() ?: settings.sdkPath.orEmpty())
            )
    }

    companion object {
        private const val TIMEOUT_MS = 30_000

        fun getInstance(): TizenCli = service()
    }
}
