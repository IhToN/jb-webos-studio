package com.atalgaba.jbwebosstudio.tizen.project

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.tizen.cli.TizenCli
import com.atalgaba.jbwebosstudio.tizen.cli.TizenSdkConfigurationException
import com.atalgaba.jbwebosstudio.tizen.cli.TzArguments
import com.atalgaba.jbwebosstudio.tizen.cli.TzCommand
import com.atalgaba.jbwebosstudio.tizen.cli.WebTemplateListParser
import com.intellij.execution.ExecutionException
import com.intellij.ide.util.projectWizard.SettingsStep
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.platform.ProjectGeneratorPeer
import com.intellij.ui.DocumentAdapter
import com.intellij.ui.components.JBTextField
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.panel
import javax.swing.JComponent
import javax.swing.event.DocumentEvent

/**
 * The fields of the New Project wizard for a Tizen TV app.
 *
 * The platforms and templates come from the installed SDK, which is asked in the background.
 *
 * @param loadTemplates returns the templates of each platform, or throws when the SDK is missing or cannot list
 * them; replaced in tests, which have no SDK
 */
internal class TizenProjectGeneratorPeer(
    private val loadTemplates: () -> Map<String, List<String>> = ::templatesOfSdk,
) : ProjectGeneratorPeer<TizenProjectSettings> {
    private val nameField = JBTextField(DEFAULT_NAME)
    private val platformComboBox = ComboBox<String>()
    private val templateComboBox = ComboBox<String>()
    private val listeners = mutableListOf<ProjectGeneratorPeer.SettingsListener>()
    private var templates: Map<String, List<String>>? = null

    /** Why the SDK could not be asked for its templates, or `null` when it answered. */
    private var problem: String? = null

    init {
        platformComboBox.addActionListener { showTemplatesOfSelectedPlatform() }
        ApplicationManager.getApplication().executeOnPooledThread {
            var failure: String? = null
            val loaded = try {
                loadTemplates()
            } catch (e: TizenSdkConfigurationException) {
                failure = e.localizedMessage
                emptyMap()
            } catch (e: ExecutionException) {
                failure = WebOSStudioBundle.message("tizen.project.templates.failed", e.localizedMessage)
                emptyMap()
            }
            ApplicationManager.getApplication().invokeLater({ showTemplates(loaded, failure) }, ModalityState.any())
        }
    }

    override fun getComponent(): JComponent = panel {
        row(WebOSStudioBundle.message("tizen.project.name.label")) { cell(nameField).align(AlignX.FILL) }
        row(WebOSStudioBundle.message("tizen.project.platform.label")) { cell(platformComboBox).align(AlignX.FILL) }
        row(WebOSStudioBundle.message("tizen.project.template.label")) { cell(templateComboBox).align(AlignX.FILL) }
    }

    override fun buildUI(settingsStep: SettingsStep) {
        settingsStep.addSettingsField(WebOSStudioBundle.message("tizen.project.name.label"), nameField)
        settingsStep.addSettingsField(WebOSStudioBundle.message("tizen.project.platform.label"), platformComboBox)
        settingsStep.addSettingsField(WebOSStudioBundle.message("tizen.project.template.label"), templateComboBox)
    }

    override fun getSettings(): TizenProjectSettings = TizenProjectSettings(
        nameField.text.trim(),
        platformComboBox.selectedItem as? String ?: "",
        templateComboBox.selectedItem as? String ?: "",
    )

    override fun validate(): ValidationInfo? {
        val loaded = templates
        val failure = problem
        return when {
            loaded == null -> ValidationInfo(WebOSStudioBundle.message("tizen.project.templates.loading"), platformComboBox)
            failure != null -> ValidationInfo(failure, platformComboBox)
            loaded.isEmpty() -> ValidationInfo(WebOSStudioBundle.message("tizen.project.templates.none"), platformComboBox)
            !TizenProjectSettings.isValidName(settings.name) ->
                ValidationInfo(WebOSStudioBundle.message("tizen.project.name.invalid"), nameField)
            else -> null
        }
    }

    override fun isBackgroundJobRunning(): Boolean = templates == null

    override fun addSettingsListener(listener: ProjectGeneratorPeer.SettingsListener) {
        listeners += listener
        nameField.document.addDocumentListener(object : DocumentAdapter() {
            override fun textChanged(event: DocumentEvent) = listener.stateChanged(validate() == null)
        })
    }

    /** Shows what the SDK offers; the wizard is told, since it could not create anything before. */
    internal fun showTemplates(loaded: Map<String, List<String>>, failure: String? = null) {
        templates = loaded
        problem = failure
        platformComboBox.removeAllItems()
        loaded.keys.forEach(platformComboBox::addItem)
        showTemplatesOfSelectedPlatform()
        listeners.forEach { it.stateChanged(validate() == null) }
    }

    private fun showTemplatesOfSelectedPlatform() {
        templateComboBox.removeAllItems()
        templates?.get(platformComboBox.selectedItem as? String).orEmpty().forEach(templateComboBox::addItem)
    }

    internal companion object {
        const val DEFAULT_NAME = "TizenApp"

        /** An SDK without a TV version answers with no templates, which is not a failure of the command. */
        @Throws(TizenSdkConfigurationException::class, ExecutionException::class)
        private fun templatesOfSdk(): Map<String, List<String>> =
            WebTemplateListParser.parse(TizenCli.getInstance().execute(TzCommand.LIST, TzArguments.listWebTemplates()))
    }
}
