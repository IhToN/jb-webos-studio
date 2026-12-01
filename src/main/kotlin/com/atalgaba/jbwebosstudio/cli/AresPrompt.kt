package com.atalgaba.jbwebosstudio.cli

import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessHandler
import com.intellij.execution.process.ProcessListener
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.util.Key
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean

/**
 * A question a CLI command asks while it runs, and the answer to give.
 *
 * The answer is typed only once the question appears: the CLI discards input that arrives earlier.
 */
internal class AresPrompt(private val question: String, private val answer: String) {

    fun answerOn(processHandler: ProcessHandler) {
        val answered = AtomicBoolean(false)
        val printed = StringBuffer()
        processHandler.addProcessListener(object : ProcessListener {
            override fun onTextAvailable(event: ProcessEvent, outputType: Key<*>) {
                printed.append(event.text)
                if (question in printed && answered.compareAndSet(false, true)) type(processHandler)
            }
        })
    }

    private fun type(processHandler: ProcessHandler) {
        try {
            processHandler.processInput?.run {
                write((answer + "\n").toByteArray(Charsets.UTF_8))
                flush()
            }
        } catch (e: IOException) {
            thisLogger().warn("Cannot answer '$question'", e)
        }
    }
}
