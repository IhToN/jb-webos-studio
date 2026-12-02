package com.atalgaba.jbwebosstudio.tizen.run

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.cli.CliStep
import com.atalgaba.jbwebosstudio.cli.CliStepsProcessHandler
import com.atalgaba.jbwebosstudio.tizen.cli.TizenCli
import com.atalgaba.jbwebosstudio.tizen.cli.TizenSdkConfigurationException
import com.atalgaba.jbwebosstudio.tizen.cli.TzArguments
import com.atalgaba.jbwebosstudio.tizen.cli.TzCommand
import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.CommandLineState
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.configurations.RuntimeConfigurationError
import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessHandler
import com.intellij.execution.process.ProcessListener
import com.intellij.execution.process.ProcessTerminatedListener
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.openapi.vfs.VfsUtil
import java.nio.file.Path

/**
 * Builds the app, packages and signs it, installs the package and launches the app on a device. A certificate
 * profile chosen in the configuration is recorded in the project file of the app first.
 *
 * When the configuration targets the simulator, the app folder is started there as it is.
 */
internal class TizenAppRunState(
    environment: ExecutionEnvironment,
    private val configuration: TizenAppRunConfiguration,
) : CommandLineState(environment) {

    @Throws(ExecutionException::class)
    override fun startProcess(): ProcessHandler {
        val appDirectory = try {
            configuration.requireAppDirectory()
        } catch (e: RuntimeConfigurationError) {
            throw ExecutionException(e.localizedMessage)
        }
        val steps = if (configuration.runInSimulator) listOf(simulatorStep(appDirectory)) else deviceSteps(appDirectory)

        val processHandler = CliStepsProcessHandler(steps)
        ProcessTerminatedListener.attach(processHandler)
        // The SDK writes its project file and the build folder into the app folder.
        processHandler.addProcessListener(object : ProcessListener {
            override fun processTerminated(event: ProcessEvent) {
                VfsUtil.markDirtyAndRefresh(true, true, true, appDirectory.toFile())
            }
        })
        return processHandler
    }

    private fun simulatorStep(appDirectory: Path): CliStep =
        step("tizen.run.step.simulator", appDirectory, TzCommand.RUN, TzArguments.runInSimulator(appDirectory))

    private fun deviceSteps(appDirectory: Path): List<CliStep> {
        val serial = configuration.deviceSerial
        val signingStep = configuration.signingProfile?.let { profile ->
            CliStep(WebOSStudioBundle.message("tizen.run.step.signing.profile", profile)) {
                commandLine(TzCommand.SET, TzArguments.setSigningProfile(appDirectory, profile))
            }
        }
        return listOfNotNull(
            signingStep,
            step("tizen.run.step.build", appDirectory, TzCommand.BUILD, TzArguments.build(appDirectory)),
            step("tizen.run.step.package", appDirectory, TzCommand.PACK, TzArguments.pack(appDirectory)),
            step("tizen.run.step.install", appDirectory, TzCommand.INSTALL, TzArguments.install(appDirectory, serial)),
            step(
                "tizen.run.step.launch", appDirectory, TzCommand.RUN,
                TzArguments.run(appDirectory, serial, configuration.openWebInspector),
            ),
        )
    }

    private fun step(titleKey: String, appDirectory: Path, command: TzCommand, arguments: List<String>): CliStep =
        CliStep(WebOSStudioBundle.message(titleKey, appDirectory.fileName)) { commandLine(command, arguments) }

    private fun commandLine(command: TzCommand, arguments: List<String>): GeneralCommandLine =
        try {
            TizenCli.getInstance().commandLine(command, arguments)
        } catch (e: TizenSdkConfigurationException) {
            throw ExecutionException(e.localizedMessage)
        }
}
