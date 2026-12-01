package com.atalgaba.jbwebosstudio.webos.settings

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.ui.FolderFields
import com.atalgaba.jbwebosstudio.webos.cli.AresCliDirectory
import com.intellij.javascript.nodejs.interpreter.NodeJsInterpreterField
import com.intellij.javascript.nodejs.interpreter.NodeJsInterpreterRef
import com.intellij.openapi.project.ProjectManager
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.MutableProperty
import com.intellij.ui.dsl.builder.Panel
import com.intellij.ui.dsl.builder.bindText
import com.intellij.util.ui.UIUtil
import java.nio.file.InvalidPathException
import java.nio.file.Path

/** The webOS part of the plugin's settings page: the Node.js interpreter and the `@webos-tools/cli` folder. */
internal object WebOSSettingsSection {
    // The section is titled after the platform, whose name starts with a lowercase letter.
    @Suppress("DialogTitleCapitalization")
    fun addTo(panel: Panel) {
        val settings = WebOSSettings.getInstance()
        val interpreterField = NodeJsInterpreterField(ProjectManager.getInstance().defaultProject, false)
        panel.group(WebOSStudioBundle.message("settings.webos.group")) {
            row(nodeInterpreterLabel()) {
                cell(interpreterField)
                    .align(AlignX.FILL)
                    .bind(
                        { field -> field.interpreterRef.takeUnless { it.isProjectRef }?.referenceName },
                        { field, refName -> field.interpreterRef = NodeJsInterpreterRef.create(refName) },
                        MutableProperty(settings::nodeInterpreterRefName) { settings.nodeInterpreterRefName = it },
                    )
            }
            row(WebOSStudioBundle.message("settings.cli.folder.label")) {
                cell(FolderFields.create(WebOSStudioBundle.message("settings.cli.folder.chooser.title")))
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

    /** The JavaScript plugin marks the label's mnemonic with a control character; the UI DSL expects `&`. */
    private fun nodeInterpreterLabel(): String =
        NodeJsInterpreterField.getLabelTextForComponent().replace(UIUtil.MNEMONIC, '&')

    private fun isCliDirectory(path: String): Boolean =
        try {
            AresCliDirectory(Path.of(path.trim())).isValid()
        } catch (e: InvalidPathException) {
            false
        }
}
