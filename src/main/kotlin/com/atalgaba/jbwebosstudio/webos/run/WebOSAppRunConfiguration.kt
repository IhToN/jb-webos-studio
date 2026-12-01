package com.atalgaba.jbwebosstudio.webos.run

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.webos.apps.AppInfo
import com.intellij.execution.Executor
import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.LocatableConfigurationBase
import com.intellij.execution.configurations.RunConfiguration
import com.intellij.execution.configurations.RunProfileState
import com.intellij.execution.configurations.RuntimeConfigurationError
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.io.FileUtil
import java.nio.file.InvalidPathException
import java.nio.file.Path

internal class WebOSAppRunConfiguration(project: Project, factory: ConfigurationFactory, name: String) :
    LocatableConfigurationBase<WebOSAppRunConfigurationOptions>(project, factory, name) {

    override fun getOptions(): WebOSAppRunConfigurationOptions = super.getOptions() as WebOSAppRunConfigurationOptions

    /** System-independent path of the app folder, the one holding `appinfo.json`. */
    var appDirectory: String?
        get() = options.appDirectory
        set(value) {
            options.appDirectory = value?.trim()?.ifEmpty { null }?.let(FileUtil::toSystemIndependentName)
        }

    /** Name of the target device, or `null` to use the default device of the CLI. */
    var deviceName: String?
        get() = options.deviceName
        set(value) {
            options.deviceName = value?.trim()?.ifEmpty { null }
        }

    var launchAfterInstall: Boolean
        get() = options.launchAfterInstall
        set(value) {
            options.launchAfterInstall = value
        }

    /** Opens the Web Inspector once the app is launched; has no effect unless [launchAfterInstall] is set. */
    var inspectAfterLaunch: Boolean
        get() = options.inspectAfterLaunch
        set(value) {
            options.inspectAfterLaunch = value
        }

    /** Runs the app folder in the webOS TV Simulator instead of installing it on a device. */
    var runInSimulator: Boolean
        get() = options.runInSimulator
        set(value) {
            options.runInSimulator = value
        }

    /** The webOS TV version of the simulator, for example `24`. */
    var simulatorVersion: String?
        get() = options.simulatorVersion
        set(value) {
            options.simulatorVersion = value?.trim()?.ifEmpty { null }
        }

    /** Folder that holds the simulator app, or `null` to use the one the CLI remembers for [simulatorVersion]. */
    var simulatorDirectory: String?
        get() = options.simulatorDirectory
        set(value) {
            options.simulatorDirectory = value?.trim()?.ifEmpty { null }
        }

    override fun getConfigurationEditor(): SettingsEditor<out RunConfiguration> = WebOSAppSettingsEditor()

    override fun suggestedName(): String? = appDirectoryPath()?.fileName?.toString()

    @Throws(RuntimeConfigurationError::class)
    override fun checkConfiguration() {
        requireApp()
        if (runInSimulator && simulatorVersion == null) {
            throw RuntimeConfigurationError(WebOSStudioBundle.message("run.configuration.error.no.simulator.version"))
        }
    }

    override fun getState(executor: Executor, environment: ExecutionEnvironment): RunProfileState =
        WebOSAppRunState(environment, this)

    /** Returns the app folder and its `appinfo.json` contents, or explains what is wrong with the configuration. */
    @Throws(RuntimeConfigurationError::class)
    fun requireApp(): Pair<Path, AppInfo> {
        val directory = appDirectoryPath()
            ?: throw RuntimeConfigurationError(WebOSStudioBundle.message("run.configuration.error.no.app.folder"))
        val appInfo = AppInfo.read(directory)
            ?: throw RuntimeConfigurationError(WebOSStudioBundle.message("run.configuration.error.no.app.info", directory))
        return directory to appInfo
    }

    private fun appDirectoryPath(): Path? =
        try {
            appDirectory?.let(Path::of)
        } catch (e: InvalidPathException) {
            null
        }
}
