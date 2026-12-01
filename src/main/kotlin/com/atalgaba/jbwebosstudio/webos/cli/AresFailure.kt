package com.atalgaba.jbwebosstudio.webos.cli

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.intellij.execution.ExecutionException
import com.intellij.openapi.diagnostic.logger
import org.jetbrains.annotations.Nls

/** Tells the user why work that runs CLI commands failed. */
internal object AresFailure {
    private val log = logger<AresFailure>()

    /** Runs [operation] and returns why it failed, or `null` when it succeeded. */
    fun of(operation: () -> Unit): @Nls String? =
        try {
            operation()
            null
        } catch (e: AresCliConfigurationException) {
            WebOSStudioBundle.message("cli.error.not.configured.hint", e.localizedMessage)
        } catch (e: ExecutionException) {
            log.warn("A webOS CLI command failed", e)
            e.localizedMessage
        }
}
