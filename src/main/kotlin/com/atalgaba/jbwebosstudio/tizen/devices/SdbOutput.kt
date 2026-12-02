package com.atalgaba.jbwebosstudio.tizen.devices

/** Reads the result of an `sdb` command, which reports failures as `error: reason` lines and still exits with 0. */
internal object SdbOutput {
    private const val ERROR_PREFIX = "error:"

    /** The reason `sdb` gave for failing, or `null` when the output reports no error. */
    fun errorMessage(output: String): String? =
        output.lineSequence()
            .map { it.trim() }
            .firstOrNull { it.startsWith(ERROR_PREFIX) }
            ?.removePrefix(ERROR_PREFIX)
            ?.trim()
            ?.replaceFirstChar { it.uppercase() }
}
