package com.atalgaba.jbwebosstudio.cli

import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.GeneralCommandLine
import org.jetbrains.annotations.Nls

/**
 * One CLI command in a sequence run by [CliStepsProcessHandler].
 *
 * The command line is created only when the step starts, so it can depend on what earlier steps produced.
 */
internal class CliStep(
    val title: @Nls String,
    private val commandLineFactory: () -> GeneralCommandLine,
) {
    @Throws(ExecutionException::class)
    fun createCommandLine(): GeneralCommandLine = commandLineFactory()
}
