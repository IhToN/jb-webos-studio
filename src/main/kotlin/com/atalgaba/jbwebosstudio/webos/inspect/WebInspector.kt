package com.atalgaba.jbwebosstudio.webos.inspect

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.webos.cli.AresCli
import com.atalgaba.jbwebosstudio.webos.cli.AresCliConfigurationException
import com.atalgaba.jbwebosstudio.webos.cli.AresCommand
import com.atalgaba.jbwebosstudio.cli.AresConsoleRunner
import com.atalgaba.jbwebosstudio.notifications.WebOSNotifier
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.ide.BrowserUtil
import com.intellij.openapi.project.Project

/** Opens the Web Inspector of an app that runs on a device. */
internal object WebInspector {
    /** The arguments of `ares-inspect` for an app; without a device name the CLI uses its default device. */
    fun arguments(appId: String, deviceName: String?): List<String> =
        deviceName?.let { listOf("--device", it) }.orEmpty() + listOf("--app", appId)

    /** Opens the Web Inspector in the browser as soon as the CLI prints its address. */
    fun urlListener(): InspectorUrlListener = InspectorUrlListener(BrowserUtil::browse)

    /**
     * Starts the inspector session in the Run tool window; the app is launched when it is not running. The
     * session lasts until the user stops it. Must be called on the EDT.
     */
    fun inspect(project: Project, appId: String, deviceName: String?) {
        val title = WebOSStudioBundle.message("inspect.title", appId)
        val commandLine: GeneralCommandLine = try {
            AresCli.getInstance().commandLine(AresCommand.INSPECT, arguments(appId, deviceName))
        } catch (e: AresCliConfigurationException) {
            WebOSNotifier.configurationError(project, e.localizedMessage)
            return
        }
        AresConsoleRunner.run(project, title, commandLine, null, urlListener())
    }
}
