package com.atalgaba.jbwebosstudio.webos.run

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.webos.apps.AppInfo
import com.atalgaba.jbwebosstudio.webos.apps.AppPackages
import com.atalgaba.jbwebosstudio.webos.cli.AresCli
import com.atalgaba.jbwebosstudio.webos.cli.AresCliConfigurationException
import com.atalgaba.jbwebosstudio.webos.cli.AresCommand
import com.atalgaba.jbwebosstudio.cli.AresStep
import com.atalgaba.jbwebosstudio.cli.AresStepsProcessHandler
import com.atalgaba.jbwebosstudio.webos.inspect.WebInspector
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
 * Packages the app next to its folder, installs the package and, if asked, launches the app or opens its Web
 * Inspector. An inspector session keeps the run alive until the user stops it.
 *
 * When the configuration targets the simulator, the app folder is started there as it is.
 */
internal class WebOSAppRunState(
    environment: ExecutionEnvironment,
    private val configuration: WebOSAppRunConfiguration,
) : CommandLineState(environment) {

    @Throws(ExecutionException::class)
    override fun startProcess(): ProcessHandler {
        val (appDirectory, appInfo) = try {
            configuration.requireApp()
        } catch (e: RuntimeConfigurationError) {
            throw ExecutionException(e.localizedMessage)
        }
        val outputDirectory = appDirectory.toAbsolutePath().parent
            ?: throw ExecutionException(WebOSStudioBundle.message("run.configuration.error.no.app.folder"))

        val processHandler = AresStepsProcessHandler(createSteps(appDirectory, outputDirectory, appInfo))
        ProcessTerminatedListener.attach(processHandler)
        if (inspects()) processHandler.addProcessListener(WebInspector.urlListener())
        processHandler.addProcessListener(object : ProcessListener {
            override fun processTerminated(event: ProcessEvent) {
                VfsUtil.markDirtyAndRefresh(true, false, true, outputDirectory.toFile())
            }
        })
        return processHandler
    }

    private fun createSteps(appDirectory: Path, outputDirectory: Path, appInfo: AppInfo): List<AresStep> =
        if (configuration.runInSimulator) listOf(simulatorStep(appDirectory))
        else deviceSteps(appDirectory, outputDirectory, appInfo)

    /** The simulator runs the app folder as it is, so there is nothing to package or install. */
    private fun simulatorStep(appDirectory: Path): AresStep {
        val version = configuration.simulatorVersion
            ?: throw ExecutionException(WebOSStudioBundle.message("run.configuration.error.no.simulator.version"))
        return AresStep(WebOSStudioBundle.message("run.step.simulator", appDirectory.fileName, version)) {
            commandLine(AresCommand.LAUNCH, simulatorArguments(version, configuration.simulatorDirectory, appDirectory))
        }
    }

    private fun deviceSteps(appDirectory: Path, outputDirectory: Path, appInfo: AppInfo): List<AresStep> {
        val deviceArguments = configuration.deviceName?.let { listOf("--device", it) }.orEmpty()
        val steps = mutableListOf(
            AresStep(WebOSStudioBundle.message("run.step.package", appDirectory.fileName)) {
                commandLine(AresCommand.PACKAGE, listOf(appDirectory.toString(), "--outdir", outputDirectory.toString()))
            },
            AresStep(WebOSStudioBundle.message("run.step.install", appInfo.id)) {
                val appPackage = AppPackages.findNewest(outputDirectory, appInfo)
                    ?: throw ExecutionException(WebOSStudioBundle.message("run.error.package.not.found", outputDirectory))
                commandLine(AresCommand.INSTALL, deviceArguments + appPackage.toString())
            },
        )
        when {
            inspects() -> steps += AresStep(WebOSStudioBundle.message("run.step.inspect", appInfo.id)) {
                commandLine(AresCommand.INSPECT, WebInspector.arguments(appInfo.id, configuration.deviceName))
            }
            configuration.launchAfterInstall -> steps += AresStep(WebOSStudioBundle.message("run.step.launch", appInfo.id)) {
                commandLine(AresCommand.LAUNCH, deviceArguments + appInfo.id)
            }
        }
        return steps
    }

    /** The inspector command launches the app itself, so it replaces the launch step. */
    private fun inspects(): Boolean =
        !configuration.runInSimulator && configuration.launchAfterInstall && configuration.inspectAfterLaunch

    private fun commandLine(command: AresCommand, arguments: List<String>): GeneralCommandLine =
        try {
            AresCli.getInstance().commandLine(command, arguments)
        } catch (e: AresCliConfigurationException) {
            throw ExecutionException(e.localizedMessage)
        }

    internal companion object {
        /**
         * The arguments of `ares-launch` that start an app folder in the simulator. Without a simulator folder the
         * CLI uses the one it remembers for that webOS TV version.
         */
        fun simulatorArguments(version: String, simulatorDirectory: String?, appDirectory: Path): List<String> = buildList {
            add("--simulator")
            add(version)
            if (simulatorDirectory != null) {
                add("--simulator-path")
                add(simulatorDirectory)
            }
            add(appDirectory.toString())
        }
    }
}
