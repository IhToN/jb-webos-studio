package com.atalgaba.jbwebosstudio.tizen.settings

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.tizen.sdk.TizenSdk
import com.atalgaba.jbwebosstudio.ui.FolderFields
import com.intellij.ui.DocumentAdapter
import com.intellij.ui.components.JBTextField
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.DEFAULT_COMMENT_WIDTH
import com.intellij.ui.dsl.builder.Panel
import com.intellij.ui.dsl.builder.bindText
import java.nio.file.InvalidPathException
import java.nio.file.Path
import javax.swing.event.DocumentEvent

/**
 * The Tizen part of the plugin's settings page: the folder of the Tizen SDK, and which SDK is used while the
 * folder is left empty.
 */
internal object TizenSettingsSection {
    fun addTo(panel: Panel) {
        val settings = TizenSettings.getInstance()
        panel.group(WebOSStudioBundle.message("settings.tizen.group")) {
            val field = FolderFields.create(WebOSStudioBundle.message("settings.tizen.sdk.folder.chooser.title"))
            row(WebOSStudioBundle.message("settings.tizen.sdk.folder.label")) {
                // Shown while the field is empty: the folder that is used when none is set.
                (field.textField as? JBTextField)?.emptyText?.text = TizenSdk.defaultFolder().toString()
                cell(field)
                    .align(AlignX.FILL)
                    .bindText({ settings.sdkPath.orEmpty() }, { settings.sdkPath = it })
                    .comment(WebOSStudioBundle.message("settings.tizen.sdk.folder.comment"))
                    .validationOnInput {
                        if (it.text.isBlank() || isSdkFolder(it.text)) null
                        else warning(WebOSStudioBundle.message("settings.tizen.sdk.folder.invalid"))
                    }
            }
            row("") {
                // Wraps like the comment of the field above; a comment of a row is not wrapped by default.
                val status = comment(detectedSdkText(field.text), DEFAULT_COMMENT_WIDTH).component
                field.textField.document.addDocumentListener(object : DocumentAdapter() {
                    override fun textChanged(event: DocumentEvent) {
                        status.text = detectedSdkText(field.text)
                    }
                })
            }
        }
    }

    /**
     * What an empty folder field stands for: the SDK found in one of [defaultFolders], or where to get one when
     * there is none. A folder that was typed is judged by the field itself, so nothing is said about it.
     */
    internal fun detectedSdkText(typedFolder: String, defaultFolders: List<Path> = TizenSdk.defaultFolders()): String {
        if (typedFolder.isNotBlank()) return ""
        val found = defaultFolders.firstOrNull { TizenSdk.find(it) != null }
        return if (found != null) WebOSStudioBundle.message("settings.tizen.sdk.detected", found.toString())
        else WebOSStudioBundle.message("settings.tizen.sdk.missing")
    }

    private fun isSdkFolder(path: String): Boolean =
        try {
            TizenSdk.find(Path.of(path.trim())) != null
        } catch (e: InvalidPathException) {
            false
        }
}
