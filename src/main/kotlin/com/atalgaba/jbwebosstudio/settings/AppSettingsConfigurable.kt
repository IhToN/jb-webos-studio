package com.atalgaba.jbwebosstudio.settings

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.cli.AresCliDirectory
import com.intellij.javascript.nodejs.interpreter.NodeJsInterpreterField
import com.intellij.javascript.nodejs.interpreter.NodeJsInterpreterRef
import com.intellij.openapi.fileChooser.FileChooser
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.BoundConfigurable
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.ui.DialogPanel
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.MutableProperty
import com.intellij.ui.dsl.builder.bindText
import com.intellij.ui.dsl.builder.panel
import java.nio.file.InvalidPathException
import java.nio.file.Path

// The page is named after the product, whose name starts with a lowercase letter.
@Suppress("DialogTitleCapitalization")
internal class AppSettingsConfigurable : BoundConfigurable(WebOSStudioBundle.message("settings.display.name")) {

    override fun createPanel(): DialogPanel {
        val settings = AppSettings.getInstance()
        val interpreterField = NodeJsInterpreterField(ProjectManager.getInstance().defaultProject, false)

        return panel {
            row(NodeJsInterpreterField.getLabelTextForComponent()) {
                cell(interpreterField)
                    .align(AlignX.FILL)
                    .bind(
                        { field -> field.interpreterRef.takeUnless { it.isProjectRef }?.referenceName },
                        { field, refName -> field.interpreterRef = NodeJsInterpreterRef.create(refName) },
                        MutableProperty(settings::nodeInterpreterRefName) { settings.nodeInterpreterRefName = it },
                    )
            }
            row(WebOSStudioBundle.message("settings.cli.folder.label")) {
                cell(createCliFolderField())
                    .align(AlignX.FILL)
                    .bindText({ settings.cliPath.orEmpty() }, { settings.cliPath = it })
                    .comment(WebOSStudioBundle.message("settings.cli.folder.comment"))
                    .validationOnInput { field ->
                        if (field.text.isBlank() || isCliDirectory(field.text)) null
                        else warning(WebOSStudioBundle.message("settings.cli.folder.invalid"))
                    }
            }
        }
    }

    private fun createCliFolderField(): TextFieldWithBrowseButton {
        val field = TextFieldWithBrowseButton()
        field.addActionListener {
            val descriptor = FileChooserDescriptorFactory.createSingleFolderDescriptor()
                .withTitle(WebOSStudioBundle.message("settings.cli.folder.chooser.title"))
            FileChooser.chooseFile(descriptor, field, null, null)?.let { field.text = it.presentableUrl }
        }
        return field
    }

    private fun isCliDirectory(path: String): Boolean =
        try {
            AresCliDirectory(Path.of(path.trim())).isValid()
        } catch (e: InvalidPathException) {
            false
        }
}
