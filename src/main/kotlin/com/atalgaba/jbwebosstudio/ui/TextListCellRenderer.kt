package com.atalgaba.jbwebosstudio.ui

import com.intellij.ui.ColoredListCellRenderer
import org.jetbrains.annotations.Nls
import javax.swing.JList

/** Shows every item of a list or combo box as the text [text] gives for it; an empty selection shows nothing. */
internal class TextListCellRenderer<T>(private val text: (T) -> @Nls String) : ColoredListCellRenderer<T>() {
    override fun customizeCellRenderer(list: JList<out T>, value: T?, index: Int, selected: Boolean, hasFocus: Boolean) {
        if (value != null) append(text(value))
    }
}
