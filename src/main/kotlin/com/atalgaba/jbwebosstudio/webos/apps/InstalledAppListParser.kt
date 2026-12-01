package com.atalgaba.jbwebosstudio.webos.apps

/**
 * Parses the output of `ares-install --listfull`.
 *
 * The CLI prints every app as a block of `key : value` lines that starts with its `id`; the values of nested
 * objects are printed on lines that start with a hyphen.
 */
internal object InstalledAppListParser {
    private const val SEPARATOR = " : "
    private const val ID = "id"
    private const val TITLE = "title"
    private const val VERSION = "version"

    /** Returns the apps in the order the CLI printed them, or an empty list when [output] holds no app. */
    fun parse(output: String): List<InstalledApp> {
        val apps = mutableListOf<InstalledApp>()
        for (line in output.lineSequence()) {
            val key = line.substringBefore(SEPARATOR, "")
            val value = line.substringAfter(SEPARATOR, "").trim()
            when {
                key == ID && value.isNotEmpty() -> apps += InstalledApp(value)
                apps.isEmpty() -> continue
                key == TITLE -> apps[apps.lastIndex] = apps.last().copy(title = value.ifEmpty { null })
                key == VERSION -> apps[apps.lastIndex] = apps.last().copy(version = value.ifEmpty { null })
            }
        }
        return apps
    }
}
