package com.atalgaba.jbwebosstudio.tizen.settings

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.tizen.sdk.TizenSdk
import com.atalgaba.jbwebosstudio.ui.FolderFields
import com.intellij.ui.components.JBTextField
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.Panel
import com.intellij.ui.dsl.builder.bindText
import java.nio.file.InvalidPathException
import java.nio.file.Path

/** The Tizen part of the plugin's settings page: the folder of the Tizen SDK. */
internal object TizenSettingsSection {
    fun addTo(panel: Panel) {
        val settings = TizenSettings.getInstance()
        panel.group(WebOSStudioBundle.message("settings.tizen.group")) {
            row(WebOSStudioBundle.message("settings.tizen.sdk.folder.label")) {
                val field = FolderFields.create(WebOSStudioBundle.message("settings.tizen.sdk.folder.chooser.title"))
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
        }
    }

    private fun isSdkFolder(path: String): Boolean =
        try {
            TizenSdk.find(Path.of(path.trim())) != null
        } catch (e: InvalidPathException) {
            false
        }
}
