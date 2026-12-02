package com.atalgaba.jbwebosstudio.tizen.run

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.tizen.cli.SigningProfileListParser
import com.atalgaba.jbwebosstudio.tizen.cli.TizenCli
import com.atalgaba.jbwebosstudio.tizen.cli.TizenSdkConfigurationException
import com.atalgaba.jbwebosstudio.tizen.cli.TzArguments
import com.atalgaba.jbwebosstudio.tizen.cli.TzCommand
import com.atalgaba.jbwebosstudio.tizen.devices.TizenDevices
import com.atalgaba.jbwebosstudio.ui.FolderFields
import com.intellij.execution.ExecutionException
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.util.io.FileUtil
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBRadioButton
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.layout.selected
import javax.swing.JComponent

internal class TizenAppSettingsEditor : SettingsEditor<TizenAppRunConfiguration>() {
    private val appDirectoryField =
        FolderFields.create(WebOSStudioBundle.message("tizen.run.editor.app.folder.chooser.title"))
    private val deviceRadioButton = JBRadioButton(WebOSStudioBundle.message("tizen.run.editor.target.device"), true)
    private val simulatorRadioButton = JBRadioButton(WebOSStudioBundle.message("tizen.run.editor.target.simulator"))
    private val deviceComboBox = ComboBox<String>().apply { isEditable = true }
    private val signingProfileComboBox = ComboBox<String>().apply { isEditable = true }
    private val webInspectorCheckBox = JBCheckBox(WebOSStudioBundle.message("tizen.run.editor.debug.checkbox"))

    override fun createEditor(): JComponent {
        loadSuggestions()
        return panel {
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
                    cell(deviceComboBox)
                        .align(AlignX.FILL)
                        .comment(WebOSStudioBundle.message("tizen.run.editor.device.comment"))
                }
                row(WebOSStudioBundle.message("tizen.run.editor.signing.profile.label")) {
                    cell(signingProfileComboBox)
                        .align(AlignX.FILL)
                        .comment(WebOSStudioBundle.message("tizen.run.editor.signing.profile.comment"))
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
    }

    override fun resetEditorFrom(configuration: TizenAppRunConfiguration) {
        appDirectoryField.text = configuration.appDirectory?.let(FileUtil::toSystemDependentName).orEmpty()
        deviceComboBox.editor.item = configuration.deviceSerial.orEmpty()
        signingProfileComboBox.editor.item = configuration.signingProfile.orEmpty()
        webInspectorCheckBox.isSelected = configuration.openWebInspector
        simulatorRadioButton.isSelected = configuration.runInSimulator
        deviceRadioButton.isSelected = !configuration.runInSimulator
    }

    override fun applyEditorTo(configuration: TizenAppRunConfiguration) {
        configuration.appDirectory = appDirectoryField.text
        configuration.deviceSerial = deviceComboBox.editor.item as? String
        configuration.signingProfile = signingProfileComboBox.editor.item as? String
        configuration.openWebInspector = webInspectorCheckBox.isSelected
        configuration.runInSimulator = simulatorRadioButton.isSelected
    }

    /**
     * Fills the device and profile suggestions in the background; the fields stay usable, as both can be typed.
     * Without an SDK, devices or profiles there is nothing to suggest, which is not an error here.
     */
    private fun loadSuggestions() {
        ApplicationManager.getApplication().executeOnPooledThread {
            // A device that is offline cannot take an app, so it is not suggested.
            val serials = suggestions { TizenDevices.getInstance().list().filter { it.isReady }.map { it.serial } }
            val profiles = suggestions {
                val output = TizenCli.getInstance().execute(TzCommand.SECURITY_PROFILES, TzArguments.listSigningProfiles())
                SigningProfileListParser.parse(output)
            }
            ApplicationManager.getApplication().invokeLater(
                {
                    show(deviceComboBox, serials)
                    show(signingProfileComboBox, profiles)
                },
                ModalityState.any(),
            )
        }
    }

    private fun suggestions(load: () -> List<String>): List<String> =
        try {
            load()
        } catch (e: TizenSdkConfigurationException) {
            emptyList()
        } catch (e: ExecutionException) {
            emptyList()
        }

    private fun show(comboBox: ComboBox<String>, items: List<String>) {
        val typed = comboBox.editor.item
        items.forEach(comboBox::addItem)
        comboBox.editor.item = typed
    }
}
