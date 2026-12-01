package com.atalgaba.jbwebosstudio.webos.project

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.webos.actions.AppProperties
import com.intellij.ide.util.projectWizard.SettingsStep
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.platform.ProjectGeneratorPeer
import com.intellij.ui.DocumentAdapter
import com.intellij.ui.components.JBTextField
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.panel
import javax.swing.JComponent
import javax.swing.event.DocumentEvent

/** The fields of the New Project wizard for a webOS app. */
internal class WebOSProjectGeneratorPeer : ProjectGeneratorPeer<WebOSProjectSettings> {
    private val defaults = WebOSProjectSettings()
    private val idField = JBTextField(defaults.id)
    private val titleField = JBTextField(defaults.title)
    private val versionField = JBTextField(defaults.version)
    private val fields = listOf(
        "dialog.generate.id.label" to idField,
        "dialog.generate.app.title.label" to titleField,
        "dialog.generate.version.label" to versionField,
    )

    override fun getComponent(): JComponent = panel {
        fields.forEach { (labelKey, field) ->
            row(WebOSStudioBundle.message(labelKey)) { cell(field).align(AlignX.FILL) }
        }
    }

    override fun buildUI(settingsStep: SettingsStep) {
        fields.forEach { (labelKey, field) -> settingsStep.addSettingsField(WebOSStudioBundle.message(labelKey), field) }
    }

    override fun getSettings(): WebOSProjectSettings =
        WebOSProjectSettings(idField.text.trim(), titleField.text.trim(), versionField.text.trim())

    override fun validate(): ValidationInfo? {
        val settings = settings
        return when {
            !AppProperties.isValidId(settings.id) ->
                ValidationInfo(WebOSStudioBundle.message("dialog.generate.id.invalid"), idField)
            settings.title.isEmpty() ->
                ValidationInfo(WebOSStudioBundle.message("dialog.generate.app.title.empty"), titleField)
            !AppProperties.isValidVersion(settings.version) ->
                ValidationInfo(WebOSStudioBundle.message("dialog.generate.version.invalid"), versionField)
            else -> null
        }
    }

    override fun isBackgroundJobRunning(): Boolean = false

    override fun addSettingsListener(listener: ProjectGeneratorPeer.SettingsListener) {
        val notifier = object : DocumentAdapter() {
            override fun textChanged(event: DocumentEvent) = listener.stateChanged(validate() == null)
        }
        fields.forEach { (_, field) -> field.document.addDocumentListener(notifier) }
    }
}
