package com.atalgaba.jbwebosstudio.webos.cli

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.cli.CliPrompt
import com.atalgaba.jbwebosstudio.webos.settings.WebOSSettings
import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.CapturingProcessHandler
import com.intellij.execution.process.ProcessOutput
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

    /**
     * Runs [command] to completion and returns what it printed. Blocks, so call it from a background thread.
     *
     * @param prompt a question the command asks on its output, and the answer to type when it does
     * @param indicator lets the user cancel the command; without one it runs until it ends or times out
     * @throws ExecutionException when the command cannot be started, times out or exits with an error
     */
    @Throws(AresCliConfigurationException::class, ExecutionException::class)
    fun execute(
        command: AresCommand,
        arguments: List<String>,
        prompt: CliPrompt? = null,
        indicator: ProgressIndicator? = null,
    ): ProcessOutput {
        val processHandler = CapturingProcessHandler(commandLine(command, arguments))
        prompt?.answerOn(processHandler)
        val output = when (indicator) {
            null -> processHandler.runProcess(TIMEOUT_MS)
            else -> processHandler.runProcessWithProgressIndicator(indicator, TIMEOUT_MS)
        }
        if (output.isTimeout) {
            throw ExecutionException(WebOSStudioBundle.message("cli.error.timeout", command.commandName))
        }
        if (output.exitCode != 0) throw ExecutionException(AresOutput.errorMessage(output))
        return output
    }

    private fun resolveCliDirectory(): AresCliDirectory {
        val configuredPath = WebOSSettings.getInstance().cliPath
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
        val interpreterRef = NodeJsInterpreterRef.create(WebOSSettings.getInstance().nodeInterpreterRefName)
        val interpreter = NodeJsLocalInterpreter.tryCast(interpreterRef.resolve(ProjectManager.getInstance().defaultProject))
            ?: throw AresCliConfigurationException(WebOSStudioBundle.message("cli.error.node.not.set"))
        return interpreter.interpreterSystemDependentPath
    }

    companion object {
        private const val TIMEOUT_MS = 60_000

        fun getInstance(): AresCli = service()
    }
}
