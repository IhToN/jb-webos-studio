package com.atalgaba.jbwebosstudio.actions

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogPanel
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.util.io.FileUtil
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.ui.dsl.builder.COLUMNS_MEDIUM
import com.intellij.ui.dsl.builder.bindText
import com.intellij.ui.dsl.builder.columns
import com.intellij.ui.dsl.builder.panel

/** Asks for the properties of a new app created inside [parentDirectory]. */
internal class GenerateAppDialog(project: Project, private val parentDirectory: VirtualFile) : DialogWrapper(project) {
    private var directoryName = DEFAULT_DIRECTORY_NAME
    private var id = DEFAULT_ID
    private var appTitle = DEFAULT_TITLE
    private var version = DEFAULT_VERSION

    val properties: AppProperties
        get() = AppProperties(directoryName.trim(), id.trim(), appTitle.trim(), version.trim())

    init {
        title = WebOSStudioBundle.message("dialog.generate.title")
        setOKButtonText(WebOSStudioBundle.message("dialog.generate.ok"))
        init()
    }

    override fun createCenterPanel(): DialogPanel = panel {
        row(WebOSStudioBundle.message("dialog.generate.directory.label")) {
            textField()
                .columns(COLUMNS_MEDIUM)
                .bindText(::directoryName)
                .focused()
                .comment(WebOSStudioBundle.message("dialog.generate.directory.comment", parentDirectory.presentableUrl))
                .validationOnInput { validateDirectoryName(it.text.trim())?.let(::error) }
                .validationOnApply { validateDirectoryName(it.text.trim())?.let(::error) }
        }
        row(WebOSStudioBundle.message("dialog.generate.id.label")) {
            textField()
                .columns(COLUMNS_MEDIUM)
                .bindText(::id)
                .validationOnApply {
                    if (AppProperties.isValidId(it.text.trim())) null
                    else error(WebOSStudioBundle.message("dialog.generate.id.invalid"))
                }
        }
        row(WebOSStudioBundle.message("dialog.generate.app.title.label")) {
            textField()
                .columns(COLUMNS_MEDIUM)
                .bindText(::appTitle)
                .validationOnApply {
                    if (it.text.isNotBlank()) null else error(WebOSStudioBundle.message("dialog.generate.app.title.empty"))
                }
        }
        row(WebOSStudioBundle.message("dialog.generate.version.label")) {
            textField()
                .bindText(::version)
                .validationOnApply {
                    if (AppProperties.isValidVersion(it.text.trim())) null
                    else error(WebOSStudioBundle.message("dialog.generate.version.invalid"))
                }
        }
    }

    private fun validateDirectoryName(name: String): String? = when {
        name.isEmpty() || !FileUtil.sanitizeFileName(name, true).equals(name) ->
            WebOSStudioBundle.message("dialog.generate.directory.invalid")
        parentDirectory.findChild(name) != null ->
            WebOSStudioBundle.message("dialog.generate.directory.exists", name)
        else -> null
    }

    private companion object {
        const val DEFAULT_DIRECTORY_NAME = "app"
        const val DEFAULT_ID = "com.domain.app"
        const val DEFAULT_TITLE = "New App"
        const val DEFAULT_VERSION = "1.0.0"
    }
}
