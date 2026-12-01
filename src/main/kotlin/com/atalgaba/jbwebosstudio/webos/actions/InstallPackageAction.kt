package com.atalgaba.jbwebosstudio.webos.actions

import com.atalgaba.jbwebosstudio.webos.WebOSFiles
import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.webos.cli.AresCliConfigurationException
import com.atalgaba.jbwebosstudio.webos.cli.AresCommand
import com.atalgaba.jbwebosstudio.webos.devices.Device
import com.atalgaba.jbwebosstudio.webos.devices.DeviceManager
import com.atalgaba.jbwebosstudio.notifications.WebOSNotifier
import com.intellij.execution.ExecutionException
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.ui.SimpleListCellRenderer
import org.jetbrains.annotations.Nls

/** Installs an `.ipk` file on a device the user picks from the ones registered in the CLI. */
internal class InstallPackageAction : WebOSFileAction() {

    override fun isApplicable(file: VirtualFile): Boolean = WebOSFiles.isPackageFile(file) && file.parent != null

    override fun perform(project: Project, file: VirtualFile) {
        LoadDevicesTask(project) { devices -> chooseDevice(project, devices) { install(project, file, it) } }.queue()
    }

    private fun chooseDevice(project: Project, devices: List<Device>, onChosen: (Device) -> Unit) {
        if (devices.isEmpty()) {
            WebOSNotifier.warning(
                project,
                WebOSStudioBundle.message("notification.no.devices.title"),
                WebOSStudioBundle.message("notification.no.devices.content"),
            )
            return
        }
        JBPopupFactory.getInstance()
            .createPopupChooserBuilder(devices)
            .setTitle(WebOSStudioBundle.message("popup.choose.device.title"))
            .setRenderer(SimpleListCellRenderer.create("", ::presentableName))
            .setNamerForFiltering(Device::name)
            .setItemChosenCallback(onChosen)
            .createPopup()
            .showCenteredInCurrentWindow(project)
    }

    private fun install(project: Project, file: VirtualFile, device: Device) {
        if (!file.isValid) return
        runInConsole(
            project,
            WebOSStudioBundle.message("console.install.title", file.name, device.name),
            AresCommand.INSTALL,
            listOf("--device", device.name, file.path),
            file.parent.toNioPath(),
        )
    }

    private fun presentableName(device: Device): @Nls String {
        val name = if (device.default) WebOSStudioBundle.message("popup.choose.device.default", device.name) else device.name
        return device.address?.let { WebOSStudioBundle.message("popup.choose.device.with.address", name, it) } ?: name
    }

    private class LoadDevicesTask(project: Project, private val onLoaded: (List<Device>) -> Unit) :
        Task.Backgroundable(project, WebOSStudioBundle.message("progress.loading.devices"), true) {

        private var devices: List<Device> = emptyList()

        override fun run(indicator: ProgressIndicator) {
            indicator.isIndeterminate = true
            devices = DeviceManager.getInstance().list(indicator)
        }

        override fun onSuccess() = onLoaded(devices)

        override fun onThrowable(error: Throwable) {
            when (error) {
                is AresCliConfigurationException -> WebOSNotifier.configurationError(project, error.localizedMessage)
                is ExecutionException -> {
                    thisLogger().warn("Cannot load webOS devices", error)
                    WebOSNotifier.error(
                        project,
                        WebOSStudioBundle.message("notification.devices.failed.title"),
                        error.localizedMessage.orEmpty(),
                    )
                }
                else -> super.onThrowable(error)
            }
        }
    }
}
