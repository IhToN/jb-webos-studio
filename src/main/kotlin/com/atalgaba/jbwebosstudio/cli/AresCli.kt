package com.atalgaba.jbwebosstudio.cli

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.devices.Device
import com.atalgaba.jbwebosstudio.devices.DeviceListParser
import com.atalgaba.jbwebosstudio.settings.AppSettings
import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.CapturingProcessHandler
import com.intellij.javascript.nodejs.NodeCommandLineUtil
import com.intellij.javascript.nodejs.interpreter.NodeJsInterpreterRef
import com.intellij.javascript.nodejs.interpreter.local.NodeJsLocalInterpreter
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.project.ProjectManager
import java.nio.file.InvalidPathException
import java.nio.file.Path

/** Entry point to the `@webos-tools/cli` installation configured in Settings. */
@Service(Service.Level.APP)
internal class AresCli {

    @Throws(AresCliConfigurationException::class)
    fun commandLine(command: AresCommand, arguments: List<String>, workingDirectory: Path? = null): GeneralCommandLine {
        val commandLine =
            AresCommandLines.create(resolveNodePath(), resolveCliDirectory(), command, arguments, workingDirectory)
        NodeCommandLineUtil.configureUsefulEnvironment(commandLine)
        return commandLine
    }

    /** Asks the CLI for its registered devices. Blocks, so call it from a background thread. */
    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun loadDevices(indicator: ProgressIndicator): List<Device> {
        val commandLine = commandLine(AresCommand.SETUP_DEVICE, listOf("--listfull"))
        val output = CapturingProcessHandler(commandLine).runProcessWithProgressIndicator(indicator, DEVICE_LIST_TIMEOUT_MS)
        if (output.isTimeout || output.exitCode != 0) {
            throw ExecutionException(output.stderr.ifBlank { output.stdout }.trim())
        }
        return DeviceListParser.parse(output.stdout)
    }

    private fun resolveCliDirectory(): AresCliDirectory {
        val configuredPath = AppSettings.getInstance().cliPath
            ?: throw AresCliConfigurationException(WebOSStudioBundle.message("cli.error.folder.not.set"))
        val directory = try {
            AresCliDirectory(Path.of(configuredPath))
        } catch (e: InvalidPathException) {
            null
        }
        if (directory == null || !directory.isValid()) {
            throw AresCliConfigurationException(WebOSStudioBundle.message("cli.error.folder.invalid", configuredPath))
        }
        return directory
    }

    private fun resolveNodePath(): String {
        val interpreterRef = NodeJsInterpreterRef.create(AppSettings.getInstance().nodeInterpreterRefName)
        val interpreter = NodeJsLocalInterpreter.tryCast(interpreterRef.resolve(ProjectManager.getInstance().defaultProject))
            ?: throw AresCliConfigurationException(WebOSStudioBundle.message("cli.error.node.not.set"))
        return interpreter.interpreterSystemDependentPath
    }

    companion object {
        private const val DEVICE_LIST_TIMEOUT_MS = 30_000

        fun getInstance(): AresCli = service()
    }
}
