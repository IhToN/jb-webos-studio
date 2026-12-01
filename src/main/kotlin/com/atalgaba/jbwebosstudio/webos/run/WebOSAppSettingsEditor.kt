package com.atalgaba.jbwebosstudio.webos.run

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.ui.FolderFields
import com.atalgaba.jbwebosstudio.webos.cli.AresCliConfigurationException
import com.atalgaba.jbwebosstudio.webos.devices.DeviceManager
import com.intellij.execution.ExecutionException
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.util.io.FileUtil
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBRadioButton
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.layout.selected
import javax.swing.JComponent

internal class WebOSAppSettingsEditor : SettingsEditor<WebOSAppRunConfiguration>() {
    private val appDirectoryField = FolderFields.create(WebOSStudioBundle.message("run.editor.app.folder.chooser.title"))
    private val deviceComboBox = ComboBox<String>().apply { isEditable = true }
    private val launchCheckBox = JBCheckBox(WebOSStudioBundle.message("run.editor.launch.checkbox"))
    private val inspectCheckBox = JBCheckBox(WebOSStudioBundle.message("run.editor.inspect.checkbox"))
    private val deviceRadioButton = JBRadioButton(WebOSStudioBundle.message("run.editor.target.device"), true)
    private val simulatorRadioButton = JBRadioButton(WebOSStudioBundle.message("run.editor.target.simulator"))
    private val simulatorVersionComboBox = ComboBox(SIMULATOR_VERSIONS).apply { isEditable = true }
    private val simulatorDirectoryField =
        FolderFields.create(WebOSStudioBundle.message("run.editor.simulator.folder.chooser.title"))

    override fun createEditor(): JComponent {
        loadDeviceNames()
        return panel {
            row(WebOSStudioBundle.message("run.editor.app.folder.label")) {
                cell(appDirectoryField)
                    .align(AlignX.FILL)
                    .comment(WebOSStudioBundle.message("run.editor.app.folder.comment"))
            }
            buttonsGroup {
                row(WebOSStudioBundle.message("run.editor.target.label")) {
                    cell(deviceRadioButton)
                    cell(simulatorRadioButton)
                }
            }
            rowsRange {
                row(WebOSStudioBundle.message("run.editor.device.label")) {
                    cell(deviceComboBox)
                        .align(AlignX.FILL)
                        .comment(WebOSStudioBundle.message("run.editor.device.comment"))
                }
                row {
                    cell(launchCheckBox)
                }
                indent {
                    row {
                        cell(inspectCheckBox)
                            .comment(WebOSStudioBundle.message("run.editor.inspect.comment"))
                            .enabledIf(launchCheckBox.selected)
                    }
                }
            }.visibleIf(deviceRadioButton.selected)
            rowsRange {
                row(WebOSStudioBundle.message("run.editor.simulator.version.label")) {
                    cell(simulatorVersionComboBox)
                        .comment(WebOSStudioBundle.message("run.editor.simulator.version.comment"))
                }
                row(WebOSStudioBundle.message("run.editor.simulator.folder.label")) {
                    cell(simulatorDirectoryField)
                        .align(AlignX.FILL)
                        .comment(WebOSStudioBundle.message("run.editor.simulator.folder.comment"))
                }
            }.visibleIf(simulatorRadioButton.selected)
        }
    }

    override fun resetEditorFrom(configuration: WebOSAppRunConfiguration) {
        appDirectoryField.text = configuration.appDirectory?.let(FileUtil::toSystemDependentName).orEmpty()
        deviceComboBox.editor.item = configuration.deviceName.orEmpty()
        launchCheckBox.isSelected = configuration.launchAfterInstall
        inspectCheckBox.isSelected = configuration.inspectAfterLaunch
        simulatorRadioButton.isSelected = configuration.runInSimulator
        deviceRadioButton.isSelected = !configuration.runInSimulator
        simulatorVersionComboBox.editor.item = configuration.simulatorVersion.orEmpty()
        simulatorDirectoryField.text = configuration.simulatorDirectory?.let(FileUtil::toSystemDependentName).orEmpty()
    }

    override fun applyEditorTo(configuration: WebOSAppRunConfiguration) {
        configuration.appDirectory = appDirectoryField.text
        configuration.deviceName = deviceComboBox.editor.item as? String
        configuration.launchAfterInstall = launchCheckBox.isSelected
        configuration.inspectAfterLaunch = inspectCheckBox.isSelected
        configuration.runInSimulator = simulatorRadioButton.isSelected
        configuration.simulatorVersion = simulatorVersionComboBox.editor.item as? String
        configuration.simulatorDirectory = simulatorDirectoryField.text
    }

    /** Fills the device suggestions in the background; the field stays usable, as a name can also be typed. */
    private fun loadDeviceNames() {
        ApplicationManager.getApplication().executeOnPooledThread {
            val names = try {
                DeviceManager.getInstance().list().map { it.name }
            } catch (e: AresCliConfigurationException) {
                emptyList()
            } catch (e: ExecutionException) {
                thisLogger().warn("Cannot load webOS devices for the run configuration editor", e)
                emptyList()
            }
            ApplicationManager.getApplication().invokeLater({ showDeviceNames(names) }, ModalityState.any())
        }
    }

    private fun showDeviceNames(names: List<String>) {
        val typedName = deviceComboBox.editor.item
        names.forEach(deviceComboBox::addItem)
        deviceComboBox.editor.item = typedName
    }

    private companion object {
        /** The webOS TV versions LG publishes a simulator for, newest first; another one can be typed. */
        val SIMULATOR_VERSIONS = arrayOf("26", "25", "24", "23", "22", "6.0")
    }
}
