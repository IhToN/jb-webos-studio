package com.atalgaba.jbwebosstudio.webos.cli

import com.intellij.execution.process.ProcessOutput

/** Reads what a finished CLI command printed. */
internal object AresOutput {
    private const val ERROR_MARKER = "ERR!"
    private val ERROR_PREFIX = Regex("^ares\\S*\\s+ERR!\\s+(\\[[^]]*]:\\s*)?")

    /**
     * Returns the reason a command failed, as the CLI states it.
     *
     * The CLI reports errors as `ares-<command> ERR! [Tips]: <reason>`; the prefix is dropped. When there is no
     * such line, everything the command printed is returned.
     */
    fun errorMessage(output: ProcessOutput): String {
        val everything = (output.stderr + "\n" + output.stdout).lines().map { it.trim() }.filter { it.isNotEmpty() }
        val reasons = everything.filter { ERROR_MARKER in it }.map { it.replace(ERROR_PREFIX, "") }
        return reasons.ifEmpty { everything }.joinToString("\n")
    }
}
