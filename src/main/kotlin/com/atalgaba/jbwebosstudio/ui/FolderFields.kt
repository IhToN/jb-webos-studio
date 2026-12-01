package com.atalgaba.jbwebosstudio.ui

import com.intellij.openapi.fileChooser.FileChooser
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import org.jetbrains.annotations.Nls

internal object FolderFields {

    /** Creates a text field whose browse button opens a folder chooser titled [chooserTitle]. */
    fun create(chooserTitle: @Nls String): TextFieldWithBrowseButton {
        val field = TextFieldWithBrowseButton()
        field.addActionListener {
            val descriptor = FileChooserDescriptorFactory.createSingleFolderDescriptor().withTitle(chooserTitle)
            FileChooser.chooseFile(descriptor, field, null, null)?.let { field.text = it.presentableUrl }
        }
        return field
    }
}
