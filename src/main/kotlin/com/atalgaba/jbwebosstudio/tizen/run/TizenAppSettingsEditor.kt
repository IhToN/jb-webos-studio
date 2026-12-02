package com.atalgaba.jbwebosstudio.tizen.run

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.ui.FolderFields
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.util.io.FileUtil
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBRadioButton
import com.intellij.ui.components.JBTextField
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.layout.selected
import javax.swing.JComponent

internal class TizenAppSettingsEditor : SettingsEditor<TizenAppRunConfiguration>() {
    private val appDirectoryField =
        FolderFields.create(WebOSStudioBundle.message("tizen.run.editor.app.folder.chooser.title"))
    private val deviceRadioButton = JBRadioButton(WebOSStudioBundle.message("tizen.run.editor.target.device"), true)
    private val simulatorRadioButton = JBRadioButton(WebOSStudioBundle.message("tizen.run.editor.target.simulator"))
    private val deviceSerialField = JBTextField()
    private val webInspectorCheckBox = JBCheckBox(WebOSStudioBundle.message("tizen.run.editor.debug.checkbox"))

    override fun createEditor(): JComponent = panel {
        row(WebOSStudioBundle.message("tizen.run.editor.app.folder.label")) {
            cell(appDirectoryField)
                .align(AlignX.FILL)
                .comment(WebOSStudioBundle.message("tizen.run.editor.app.folder.comment"))
        }
        buttonsGroup {
            row(WebOSStudioBundle.message("tizen.run.editor.target.label")) {
                cell(deviceRadioButton)
                cell(simulatorRadioButton)
            }
        }
        rowsRange {
            row(WebOSStudioBundle.message("tizen.run.editor.device.label")) {
                cell(deviceSerialField)
                    .align(AlignX.FILL)
                    .comment(WebOSStudioBundle.message("tizen.run.editor.device.comment"))
            }
            row {
                cell(webInspectorCheckBox)
                    .comment(WebOSStudioBundle.message("tizen.run.editor.debug.comment"))
            }
        }.visibleIf(deviceRadioButton.selected)
        row {
            comment(WebOSStudioBundle.message("tizen.run.editor.simulator.comment"))
        }.visibleIf(simulatorRadioButton.selected)
    }

    override fun resetEditorFrom(configuration: TizenAppRunConfiguration) {
        appDirectoryField.text = configuration.appDirectory?.let(FileUtil::toSystemDependentName).orEmpty()
        deviceSerialField.text = configuration.deviceSerial.orEmpty()
        webInspectorCheckBox.isSelected = configuration.openWebInspector
        simulatorRadioButton.isSelected = configuration.runInSimulator
        deviceRadioButton.isSelected = !configuration.runInSimulator
    }

    override fun applyEditorTo(configuration: TizenAppRunConfiguration) {
        configuration.appDirectory = appDirectoryField.text
        configuration.deviceSerial = deviceSerialField.text
        configuration.openWebInspector = webInspectorCheckBox.isSelected
        configuration.runInSimulator = simulatorRadioButton.isSelected
    }
}
