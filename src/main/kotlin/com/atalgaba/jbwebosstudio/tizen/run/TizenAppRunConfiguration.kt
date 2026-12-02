package com.atalgaba.jbwebosstudio.tizen.run

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.tizen.TizenFiles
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

internal class TizenAppRunConfiguration(project: Project, factory: ConfigurationFactory, name: String) :
    LocatableConfigurationBase<TizenAppRunConfigurationOptions>(project, factory, name) {

    override fun getOptions(): TizenAppRunConfigurationOptions = super.getOptions() as TizenAppRunConfigurationOptions

    /** System-independent path of the app folder, the one holding `config.xml`. */
    var appDirectory: String?
        get() = options.appDirectory
        set(value) {
            options.appDirectory = value?.trim()?.ifEmpty { null }?.let(FileUtil::toSystemIndependentName)
        }

    /** Serial of the target device as `sdb devices` lists it, or `null` to use the only connected device. */
    var deviceSerial: String?
        get() = options.deviceSerial
        set(value) {
            options.deviceSerial = value?.trim()?.ifEmpty { null }
        }

    /**
     * Name of the certificate profile that signs the package, or `null` to leave the choice to the SDK: the
     * profile recorded in the project file of the app, else the active one.
     */
    var signingProfile: String?
        get() = options.signingProfile
        set(value) {
            options.signingProfile = value?.trim()?.ifEmpty { null }
        }

    /** Launches the app in debug mode and opens the web inspector; has no effect in the simulator. */
    var openWebInspector: Boolean
        get() = options.openWebInspector
        set(value) {
            options.openWebInspector = value
        }

    /** Runs the app folder in the TV simulator of the SDK instead of installing it on a device. */
    var runInSimulator: Boolean
        get() = options.runInSimulator
        set(value) {
            options.runInSimulator = value
        }

    override fun getConfigurationEditor(): SettingsEditor<out RunConfiguration> = TizenAppSettingsEditor()

    override fun suggestedName(): String? = appDirectoryPath()?.fileName?.toString()

    @Throws(RuntimeConfigurationError::class)
    override fun checkConfiguration() {
        requireAppDirectory()
    }

    override fun getState(executor: Executor, environment: ExecutionEnvironment): RunProfileState =
        TizenAppRunState(environment, this)

    /** Returns the app folder, or explains what is wrong with the configuration. */
    @Throws(RuntimeConfigurationError::class)
    fun requireAppDirectory(): Path {
        val directory = appDirectoryPath()
            ?: throw RuntimeConfigurationError(WebOSStudioBundle.message("tizen.run.configuration.error.no.app.folder"))
        if (!TizenFiles.isAppDirectory(directory)) {
            throw RuntimeConfigurationError(WebOSStudioBundle.message("tizen.run.configuration.error.no.config", directory))
        }
        return directory
    }

    private fun appDirectoryPath(): Path? =
        try {
            appDirectory?.let(Path::of)
        } catch (e: InvalidPathException) {
            null
        }
}
