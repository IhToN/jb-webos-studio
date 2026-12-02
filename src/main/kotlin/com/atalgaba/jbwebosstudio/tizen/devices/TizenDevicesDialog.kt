package com.atalgaba.jbwebosstudio.tizen.devices

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.intellij.icons.AllIcons
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.Messages
import com.intellij.ui.ToolbarDecorator
import com.intellij.ui.table.TableView
import com.intellij.util.ui.ColumnInfo
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.ListTableModel
import org.jetbrains.annotations.Nls
import javax.swing.Action
import javax.swing.JComponent
import javax.swing.ListSelectionModel

/**
 * Lists the devices `sdb` is connected to and lets the user connect a TV by its address or disconnect one.
 *
 * Every change is applied by `sdb` right away, so the dialog only has a Close button.
 */
internal class TizenDevicesDialog(project: Project) : DialogWrapper(project) {
    private val model = ListTableModel<TizenDevice>(
        column("tizen.dialog.devices.column.serial") { it.serial },
        column("tizen.dialog.devices.column.name") { it.name.orEmpty() },
        column("tizen.dialog.devices.column.state") { it.state },
    )
    private val table = TableView(model).apply {
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION)
        emptyText.text = WebOSStudioBundle.message("tizen.dialog.devices.empty")
    }
    private var busy = false

    init {
        title = WebOSStudioBundle.message("tizen.dialog.devices.title")
        setOKButtonText(WebOSStudioBundle.message("dialog.devices.close"))
        init()
        reload()
    }

    override fun createActions(): Array<Action> = arrayOf(okAction)

    override fun getPreferredFocusedComponent(): JComponent = table

    override fun createCenterPanel(): JComponent =
        ToolbarDecorator.createDecorator(table)
            .disableUpDownActions()
            .setAddAction { connectDevice() }
            .setRemoveAction { table.selectedObject?.let { device -> change { it.disconnect(device.serial) } } }
            .setAddActionUpdater { !busy }
            .setRemoveActionUpdater { !busy && table.selectedObject != null }
            .setAddActionName(WebOSStudioBundle.message("tizen.dialog.devices.action.connect"))
            .setRemoveActionName(WebOSStudioBundle.message("tizen.dialog.devices.action.disconnect"))
            .addExtraAction(RefreshAction())
            .createPanel()
            .apply { preferredSize = JBUI.size(PREFERRED_WIDTH, PREFERRED_HEIGHT) }

    private fun connectDevice() {
        val address = Messages.showInputDialog(
            table,
            WebOSStudioBundle.message("tizen.dialog.devices.connect.message"),
            WebOSStudioBundle.message("tizen.dialog.devices.connect.title"),
            null,
        )
        if (address.isNullOrBlank()) return
        change { it.connect(address.trim()) }
    }

    private fun reload() = change { }

    /** Runs [operation] in the background, then shows the device list as `sdb` now has it. */
    private fun change(operation: (TizenDevices) -> Unit) {
        setBusy(true)
        ApplicationManager.getApplication().executeOnPooledThread {
            val devices = TizenDevices.getInstance()
            val failure = TizenDevices.failureOf { operation(devices) }
            var connected: List<TizenDevice>? = null
            val listFailure = TizenDevices.failureOf { connected = devices.list() }
            ApplicationManager.getApplication().invokeLater(
                {
                    setBusy(false)
                    connected?.let { model.items = it }
                    (failure ?: listFailure)?.let(::showError)
                },
                ModalityState.stateForComponent(table),
                { isDisposed },
            )
        }
    }

    private fun setBusy(value: Boolean) {
        busy = value
        table.setPaintBusy(value)
    }

    private fun showError(message: @Nls String) {
        Messages.showErrorDialog(table, message, WebOSStudioBundle.message("tizen.dialog.devices.title"))
    }

    private fun column(titleKey: String, text: (TizenDevice) -> String): ColumnInfo<TizenDevice, String> =
        object : ColumnInfo<TizenDevice, String>(WebOSStudioBundle.message(titleKey)) {
            override fun valueOf(device: TizenDevice): String = text(device)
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
        const val PREFERRED_WIDTH = 560
        const val PREFERRED_HEIGHT = 260
    }
}
