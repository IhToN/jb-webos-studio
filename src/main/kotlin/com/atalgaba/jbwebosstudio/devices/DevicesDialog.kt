package com.atalgaba.jbwebosstudio.devices

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.cli.AresCliConfigurationException
import com.intellij.execution.ExecutionException
import com.intellij.icons.AllIcons
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.MessageDialogBuilder
import com.intellij.openapi.ui.Messages
import com.intellij.ui.ToolbarDecorator
import com.intellij.ui.table.TableView
import com.intellij.util.ui.ColumnInfo
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.ListTableModel
import org.jetbrains.annotations.Nls
import javax.swing.Action
import javax.swing.Icon
import javax.swing.JComponent
import javax.swing.ListSelectionModel

/**
 * Lists the devices registered in the CLI and lets the user add, change and remove them.
 *
 * Every change is applied by the CLI right away, so the dialog only has a Close button.
 */
// The titles start with the product name, which begins with a lowercase letter.
@Suppress("DialogTitleCapitalization")
internal class DevicesDialog(project: Project) : DialogWrapper(project) {
    private val model = ListTableModel<Device>(
        column("dialog.devices.column.name") { if (it.default) WebOSStudioBundle.message("popup.choose.device.default", it.name) else it.name },
        column("dialog.devices.column.address") { it.address.orEmpty() },
        column("dialog.devices.column.description") { it.details.description.orEmpty() },
    )
    private val table = TableView(model).apply {
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION)
        emptyText.text = WebOSStudioBundle.message("dialog.devices.empty")
    }
    private var busy = false

    init {
        title = WebOSStudioBundle.message("dialog.devices.title")
        setOKButtonText(WebOSStudioBundle.message("dialog.devices.close"))
        init()
        reload()
    }

    override fun createActions(): Array<Action> = arrayOf(okAction)

    override fun getPreferredFocusedComponent(): JComponent = table

    override fun createCenterPanel(): JComponent =
        ToolbarDecorator.createDecorator(table)
            .disableUpDownActions()
            .setAddAction { addDevice() }
            .setEditAction { selectedDevice()?.let(::editDevice) }
            .setRemoveAction { selectedDevice()?.let(::removeDevice) }
            .setAddActionUpdater { !busy }
            .setEditActionUpdater { !busy && selectedDevice() != null }
            .setRemoveActionUpdater { !busy && selectedDevice() != null }
            .addExtraAction(DeviceAction("dialog.devices.action.default", AllIcons.Actions.SetDefault, { !it.default }, ::setDefaultDevice))
            .addExtraAction(DeviceAction("dialog.devices.action.key", AllIcons.Nodes.KeymapOther, { true }, ::fetchKey))
            .addExtraAction(RefreshAction())
            .createPanel()
            .apply { preferredSize = JBUI.size(PREFERRED_WIDTH, PREFERRED_HEIGHT) }

    private fun selectedDevice(): Device? = table.selectedObject

    private fun addDevice() {
        val form = DeviceFormDialog(table, null, model.items.map { it.name }.toSet())
        if (form.showAndGet()) change { it.add(form.settings) }
    }

    private fun editDevice(device: Device) {
        val form = DeviceFormDialog(table, DeviceSettings.of(device), emptySet())
        if (form.showAndGet()) change { it.modify(form.settings) }
    }

    private fun removeDevice(device: Device) {
        val confirmed = MessageDialogBuilder
            .yesNo(
                WebOSStudioBundle.message("dialog.devices.remove.title"),
                WebOSStudioBundle.message("dialog.devices.remove.message", device.name),
            )
            .yesText(WebOSStudioBundle.message("dialog.devices.remove.yes"))
            .ask(table)
        if (confirmed) change { it.remove(device.name) }
    }

    private fun setDefaultDevice(device: Device) = change { it.setDefault(device.name) }

    private fun fetchKey(device: Device) {
        val passphrase = Messages.showInputDialog(
            table,
            WebOSStudioBundle.message("dialog.devices.key.message", device.name),
            WebOSStudioBundle.message("dialog.devices.key.title"),
            null,
        )
        if (passphrase.isNullOrBlank()) return
        change(
            onSuccess = {
                Messages.showInfoMessage(
                    table,
                    WebOSStudioBundle.message("dialog.devices.key.success", device.name),
                    WebOSStudioBundle.message("dialog.devices.key.title"),
                )
            },
        ) { it.fetchKey(device.name, passphrase.trim()) }
    }

    private fun reload() = change { }

    /** Runs [operation] in the background, then shows the device list as the CLI now has it. */
    private fun change(onSuccess: () -> Unit = {}, operation: (DeviceManager) -> Unit) {
        setBusy(true)
        ApplicationManager.getApplication().executeOnPooledThread {
            val manager = DeviceManager.getInstance()
            val failure = attempt { operation(manager) }
            val devices = try {
                manager.list()
            } catch (e: AresCliConfigurationException) {
                null
            } catch (e: ExecutionException) {
                null
            }
            ApplicationManager.getApplication().invokeLater(
                {
                    setBusy(false)
                    devices?.let { model.items = it }
                    if (failure == null) onSuccess() else showError(failure)
                },
                ModalityState.stateForComponent(table),
                { isDisposed },
            )
        }
    }

    /** Returns why [operation] failed, or `null` when it succeeded. */
    private fun attempt(operation: () -> Unit): @Nls String? =
        try {
            operation()
            null
        } catch (e: AresCliConfigurationException) {
            WebOSStudioBundle.message("dialog.devices.error.not.configured", e.localizedMessage)
        } catch (e: ExecutionException) {
            thisLogger().warn("A webOS device command failed", e)
            e.localizedMessage
        }

    private fun setBusy(value: Boolean) {
        busy = value
        table.setPaintBusy(value)
    }

    private fun showError(message: @Nls String) {
        Messages.showErrorDialog(table, message, WebOSStudioBundle.message("dialog.devices.error.title"))
    }

    private fun column(titleKey: String, text: (Device) -> String): ColumnInfo<Device, String> =
        object : ColumnInfo<Device, String>(WebOSStudioBundle.message(titleKey)) {
            override fun valueOf(device: Device): String = text(device)
        }

    /** A toolbar button that acts on the selected device. */
    private inner class DeviceAction(
        textKey: String,
        icon: Icon,
        private val isApplicable: (Device) -> Boolean,
        private val perform: (Device) -> Unit,
    ) : DumbAwareAction(WebOSStudioBundle.message(textKey), null, icon) {

        override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.EDT

        override fun update(event: AnActionEvent) {
            event.presentation.isEnabled = !busy && selectedDevice()?.let(isApplicable) == true
        }

        override fun actionPerformed(event: AnActionEvent) {
            selectedDevice()?.let(perform)
        }
    }

    private inner class RefreshAction :
        DumbAwareAction(WebOSStudioBundle.message("dialog.devices.action.refresh"), null, AllIcons.Actions.Refresh) {

        override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.EDT

        override fun update(event: AnActionEvent) {
            event.presentation.isEnabled = !busy
        }

        override fun actionPerformed(event: AnActionEvent) = reload()
    }

    private companion object {
        const val PREFERRED_WIDTH = 640
        const val PREFERRED_HEIGHT = 300
    }
}
