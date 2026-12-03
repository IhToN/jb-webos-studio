package com.atalgaba.jbwebosstudio.tizen.actions

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.cli.CliConsoleRunner
import com.atalgaba.jbwebosstudio.notifications.WebOSNotifier
import com.atalgaba.jbwebosstudio.tizen.TizenFiles
import com.atalgaba.jbwebosstudio.tizen.cli.TizenCli
import com.atalgaba.jbwebosstudio.tizen.cli.TizenSdkConfigurationException
import com.atalgaba.jbwebosstudio.tizen.cli.TzCommand
import com.atalgaba.jbwebosstudio.tizen.devices.TizenDevice
import com.atalgaba.jbwebosstudio.tizen.devices.TizenDevices
import com.atalgaba.jbwebosstudio.ui.TextListCellRenderer
import com.intellij.execution.ExecutionException
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.vfs.VirtualFile
import org.jetbrains.annotations.Nls
import java.nio.file.Path

/**
 * An action on a Tizen app that is on a device. It is available on the folder of the app and on its
 * `config.xml`, and runs one `tz` command in a console.
 *
 * The device is the connected one; the user picks when there are several.
 */
internal abstract class TizenAppDeviceAction(private val command: TzCommand) : DumbAwareAction() {

    protected abstract fun arguments(appDirectory: Path, serial: String): List<String>

    protected abstract fun consoleTitle(appName: String, device: String): @Nls String

    final override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    final override fun update(event: AnActionEvent) {
        val file = event.getData(CommonDataKeys.VIRTUAL_FILE)
        event.presentation.isEnabledAndVisible = event.project != null && file != null && appDirectory(file) != null
    }

    final override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val directory = event.getData(CommonDataKeys.VIRTUAL_FILE)?.let(::appDirectory) ?: return
        val title = templatePresentation.text
        LoadDevicesTask(project, title) { devices -> chooseDevice(project, title, devices) { run(project, directory, it) } }.queue()
    }

    private fun chooseDevice(project: Project, title: @Nls String, devices: List<TizenDevice>, onChosen: (TizenDevice) -> Unit) {
        when (devices.size) {
            0 -> WebOSNotifier.warning(
                project,
                WebOSStudioBundle.message("tizen.notification.no.devices.title"),
                WebOSStudioBundle.message("tizen.notification.no.devices.content"),
            )
            1 -> onChosen(devices.single())
            else -> JBPopupFactory.getInstance()
                .createPopupChooserBuilder(devices)
                .setTitle(title)
                .setRenderer(TextListCellRenderer(TizenDevice::presentableName))
                .setNamerForFiltering(TizenDevice::presentableName)
                .setItemChosenCallback(onChosen)
                .createPopup()
                .showCenteredInCurrentWindow(project)
        }
    }

    private fun run(project: Project, directory: VirtualFile, device: TizenDevice) {
        if (!directory.isValid) return
        val appDirectory = directory.toNioPath()
        val commandLine = try {
            TizenCli.getInstance().commandLine(command, arguments(appDirectory, device.serial), appDirectory)
        } catch (e: TizenSdkConfigurationException) {
            reportMissingSdk(project, e.localizedMessage)
            return
        }
        CliConsoleRunner.run(project, consoleTitle(directory.name, device.presentableName), commandLine, appDirectory)
    }

    private class LoadDevicesTask(project: Project, title: @Nls String, private val onLoaded: (List<TizenDevice>) -> Unit) :
        Task.Backgroundable(project, title, true) {

        private var devices: List<TizenDevice> = emptyList()

        override fun run(indicator: ProgressIndicator) {
            indicator.isIndeterminate = true
            devices = TizenDevices.getInstance().list().filter(TizenDevice::isReady)
        }

        override fun onSuccess() = onLoaded(devices)

        override fun onThrowable(error: Throwable) {
            when (error) {
                is TizenSdkConfigurationException -> reportMissingSdk(project, error.localizedMessage)
                is ExecutionException -> WebOSNotifier.error(
                    project,
                    WebOSStudioBundle.message("tizen.notification.devices.failed.title"),
                    error.localizedMessage.orEmpty(),
                )
                else -> super.onThrowable(error)
            }
        }
    }

    private companion object {
        /** The folder of the Tizen app [file] stands for: itself, or the folder of a Tizen `config.xml`. */
        fun appDirectory(file: VirtualFile): VirtualFile? = when {
            TizenFiles.isAppDirectory(file) -> file
            TizenFiles.isTizenConfig(file) -> file.parent
            else -> null
        }

        fun reportMissingSdk(project: Project, reason: String) {
            WebOSNotifier.error(
                project,
                WebOSStudioBundle.message("tizen.notification.sdk.not.found.title"),
                reason,
                listOf(WebOSNotifier.configureAction(project)),
            )
        }
    }
}
