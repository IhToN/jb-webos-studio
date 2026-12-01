package com.atalgaba.jbwebosstudio.webos.inspect

import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessListener
import com.intellij.openapi.util.Key
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Watches the output of `ares-inspect` and hands the address of the Web Inspector to [open] once.
 *
 * The CLI keeps running after it prints the address, because it forwards the inspector port of the device.
 */
internal class InspectorUrlListener(private val open: (String) -> Unit) : ProcessListener {
    private val opened = AtomicBoolean(false)
    private val pendingLine = StringBuilder()

    override fun onTextAvailable(event: ProcessEvent, outputType: Key<*>) {
        if (opened.get()) return
        val url = synchronized(pendingLine) {
            pendingLine.append(event.text)
            val text = pendingLine.toString()
            val lastLineStart = text.lastIndexOf('\n') + 1
            pendingLine.setLength(0)
            pendingLine.append(text, lastLineStart, text.length)
            InspectorOutput.url(text.substring(0, lastLineStart))
        }
        if (url != null && opened.compareAndSet(false, true)) open(url)
    }
}
