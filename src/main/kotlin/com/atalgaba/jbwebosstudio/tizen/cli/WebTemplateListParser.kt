package com.atalgaba.jbwebosstudio.tizen.cli

/**
 * Reads what `tz list templates --type web` prints: a line with a platform and a colon, then one indented line
 * per template with its kind in brackets.
 */
internal object WebTemplateListParser {
    private const val PLATFORM_SUFFIX = ":"
    private const val KIND_START = " ["

    /** The templates of each platform, newest platform version first. */
    fun parse(output: String): Map<String, List<String>> {
        val templates = linkedMapOf<String, MutableList<String>>()
        var platform: String? = null
        for (line in output.lineSequence()) {
            when {
                line.isBlank() -> Unit
                !line.first().isWhitespace() -> platform = line.trim().takeIf { it.endsWith(PLATFORM_SUFFIX) }?.removeSuffix(PLATFORM_SUFFIX)
                else -> platform?.let { templates.getOrPut(it) { mutableListOf() } += line.trim().substringBefore(KIND_START) }
            }
        }
        return templates.toSortedMap(compareByDescending<String> { version(it) }.thenBy { it })
    }

    /** `tv-samsung-10.0` is newer than `tv-samsung-9.0`, which comparing the names as text gets wrong. */
    private fun version(platform: String): Double = platform.substringAfterLast('-').toDoubleOrNull() ?: 0.0
}
