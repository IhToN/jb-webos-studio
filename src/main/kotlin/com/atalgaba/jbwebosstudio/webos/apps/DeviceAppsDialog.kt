package com.atalgaba.jbwebosstudio.webos.apps

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.webos.cli.AresFailure
import com.atalgaba.jbwebosstudio.webos.devices.Device
import com.atalgaba.jbwebosstudio.webos.devices.DeviceManager
import com.atalgaba.jbwebosstudio.webos.inspect.WebInspector
import com.intellij.icons.AllIcons
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.MessageDialogBuilder
import com.intellij.openapi.ui.Messages
import com.intellij.ui.CollectionComboBoxModel
import com.intellij.ui.SimpleListCellRenderer
import com.intellij.ui.ToolbarDecorator
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.table.TableView
import com.intellij.util.ui.ColumnInfo
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.ListTableModel
import com.intellij.util.ui.components.BorderLayoutPanel
import org.jetbrains.annotations.Nls
import javax.swing.Action
import javax.swing.Icon
import javax.swing.JComponent
import javax.swing.ListSelectionModel

/**
 * Lists the apps installed on a device and lets the user launch, close and uninstall them.
 *
 * Every change is applied on the device right away, so the dialog only has a Close button.
 */
// The titles start with the product name, which begins with a lowercase letter.
@Suppress("DialogTitleCapitalization")
internal class DeviceAppsDialog(private val project: Project) : DialogWrapper(project) {
    private val deviceModel = CollectionComboBoxModel<Device>()
    private val deviceChooser = ComboBox(deviceModel).apply {
        renderer = SimpleListCellRenderer.create("") { device ->
            if (device.default) WebOSStudioBundle.message("popup.choose.device.default", device.name) else device.name
        }
        addActionListener { if (!fillingDevices) showAppsOfSelectedDevice() }
    }
    private val model = ListTableModel<DeviceApp>(
        column("dialog.apps.column.name") { it.displayName },
        column("dialog.apps.column.id") { it.id },
        column("dialog.apps.column.version") { it.app.version.orEmpty() },
        column("dialog.apps.column.state") { if (it.running) WebOSStudioBundle.message("dialog.apps.state.running") else "" },
    )
    private val table = TableView(model).apply {
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION)
    }
    private var busy = false
    private var fillingDevices = false

    init {
        title = WebOSStudioBundle.message("dialog.apps.title")
        setOKButtonText(WebOSStudioBundle.message("dialog.apps.close"))
        init()
        loadDevices()
    }

    override fun createActions(): Array<Action> = arrayOf(okAction)

    override fun getPreferredFocusedComponent(): JComponent = table

    override fun createCenterPanel(): JComponent {
        val apps = ToolbarDecorator.createDecorator(table)
            .disableUpDownActions()
            .disableAddAction()
            .setRemoveAction { selectedApp()?.let(::uninstall) }
            .setRemoveActionName(WebOSStudioBundle.message("dialog.apps.action.uninstall"))
            .setRemoveActionUpdater { !busy && selectedApp() != null }
            .addExtraAction(AppAction("dialog.apps.action.launch", AllIcons.Actions.Execute, { true }, ::launch))
            .addExtraAction(AppAction("dialog.apps.action.close", AllIcons.Actions.Suspend, { it.running }, ::close))
            .addExtraAction(AppAction("dialog.apps.action.inspect", AllIcons.Actions.StartDebugger, { true }, ::inspect))
            .addExtraAction(RefreshAction())
            .createPanel()
        val device = panel {
            row(WebOSStudioBundle.message("dialog.apps.device")) { cell(deviceChooser) }
        }
        return BorderLayoutPanel(0, JBUI.scale(VERTICAL_GAP))
            .addToTop(device)
            .addToCenter(apps)
            .apply { preferredSize = JBUI.size(PREFERRED_WIDTH, PREFERRED_HEIGHT) }
    }

    private fun selectedDevice(): Device? = deviceModel.selected

    private fun selectedApp(): DeviceApp? = table.selectedObject

    private fun launch(app: DeviceApp) = change { apps, deviceName -> apps.launch(app.id, deviceName) }

    private fun close(app: DeviceApp) = change { apps, deviceName -> apps.close(app.id, deviceName) }

    /** The inspector session runs in the Run tool window, which this dialog would cover, so the dialog closes. */
    private fun inspect(app: DeviceApp) {
        val deviceName = selectedDevice()?.name ?: return
        close(OK_EXIT_CODE)
        WebInspector.inspect(project, app.id, deviceName)
    }

    private fun uninstall(app: DeviceApp) {
        val device = selectedDevice() ?: return
        val confirmed = MessageDialogBuilder
            .yesNo(
                WebOSStudioBundle.message("dialog.apps.uninstall.title"),
                WebOSStudioBundle.message("dialog.apps.uninstall.message", app.displayName, device.name),
            )
            .yesText(WebOSStudioBundle.message("dialog.apps.action.uninstall"))
            .ask(table)
        if (confirmed) change { apps, deviceName -> apps.remove(app.id, deviceName) }
    }

    private fun reload() = change { _, _ -> }

    /** The apps of the device chosen before are not those of the new one, so they are cleared while it loads. */
    private fun showAppsOfSelectedDevice() {
        model.items = emptyList()
        reload()
    }

    /** Fills the device chooser with the devices of the CLI, then shows the apps of the default one. */
    private fun loadDevices() {
        setBusy(true)
        ApplicationManager.getApplication().executeOnPooledThread {
            var devices = emptyList<Device>()
            val failure = AresFailure.of { devices = DeviceManager.getInstance().list() }
            onEdt {
                setBusy(false)
                fillingDevices = true
                deviceModel.replaceAll(devices)
                deviceModel.selectedItem = devices.firstOrNull()
                fillingDevices = false
                when {
                    failure != null -> explainEmptyList(failure)
                    devices.isEmpty() -> explainEmptyList(WebOSStudioBundle.message("dialog.apps.empty.no.devices"))
                    else -> reload()
                }
            }
        }
    }

    /** Runs [operation] on the selected device in the background, then shows the apps the device now has. */
    private fun change(operation: (DeviceApps, String) -> Unit) {
        val deviceName = selectedDevice()?.name ?: return
        setBusy(true)
        ApplicationManager.getApplication().executeOnPooledThread {
            val deviceApps = DeviceApps.getInstance()
            val failure = AresFailure.of { operation(deviceApps, deviceName) }
            var apps = emptyList<DeviceApp>()
            val listFailure = AresFailure.of { apps = deviceApps.list(deviceName) }
            onEdt {
                setBusy(false)
                if (selectedDevice()?.name == deviceName) {
                    show(apps)
                    explainEmptyList(listFailure ?: WebOSStudioBundle.message("dialog.apps.empty"))
                }
                failure?.let(::showError)
            }
        }
    }

    private fun onEdt(update: () -> Unit) =
        ApplicationManager.getApplication().invokeLater(update, ModalityState.stateForComponent(table)) { isDisposed }

    /** Replaces the listed apps and keeps the selected one selected when the device still has it. */
    private fun show(apps: List<DeviceApp>) {
        val selectedId = selectedApp()?.id
        model.items = apps
        apps.firstOrNull { it.id == selectedId }?.let { table.selection = listOf(it) }
    }

    /** Sets the text shown in place of the apps when there are none; the CLI can give its reason on several lines. */
    private fun explainEmptyList(reason: @Nls String) {
        table.emptyText.clear()
        reason.lines().filter { it.isNotBlank() }.forEach { table.emptyText.appendLine(it) }
    }

    private fun setBusy(value: Boolean) {
        busy = value
        table.setPaintBusy(value)
        deviceChooser.isEnabled = !value
        if (value) explainEmptyList(WebOSStudioBundle.message("dialog.apps.loading"))
    }

    private fun showError(message: @Nls String) {
        Messages.showErrorDialog(table, message, WebOSStudioBundle.message("dialog.apps.title"))
    }

    private fun column(titleKey: String, text: (DeviceApp) -> String): ColumnInfo<DeviceApp, String> =
        object : ColumnInfo<DeviceApp, String>(WebOSStudioBundle.message(titleKey)) {
            override fun valueOf(app: DeviceApp): String = text(app)
        }

    /** A toolbar button that acts on the selected app. */
    private inner class AppAction(
        textKey: String,
        icon: Icon,
        private val isApplicable: (DeviceApp) -> Boolean,
        private val perform: (DeviceApp) -> Unit,
    ) : DumbAwareAction(WebOSStudioBundle.message(textKey), null, icon) {
        override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.EDT

        override fun update(event: AnActionEvent) {
            event.presentation.isEnabled = !busy && selectedApp()?.let(isApplicable) == true
        }

        override fun actionPerformed(event: AnActionEvent) {
            selectedApp()?.let(perform)
        }
    }

    private inner class RefreshAction :
        DumbAwareAction(WebOSStudioBundle.message("dialog.apps.action.refresh"), null, AllIcons.Actions.Refresh) {
        override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.EDT

        override fun update(event: AnActionEvent) {
            event.presentation.isEnabled = !busy && selectedDevice() != null
        }

        override fun actionPerformed(event: AnActionEvent) = reload()
    }

    private companion object {
        const val PREFERRED_WIDTH = 640
        const val PREFERRED_HEIGHT = 340
        const val VERTICAL_GAP = 8
    }
}
