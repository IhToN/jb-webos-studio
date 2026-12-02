package com.atalgaba.jbwebosstudio.tizen.cli

/**
 * Reads the profile names from what `tz security-profiles list` prints: a line naming the active profile, then
 * each profile name on a line of its own, followed by indented lines with its certificates.
 */
internal object SigningProfileListParser {
    private const val ACTIVE_PROFILE_PREFIX = "Current Active Profile:"

    fun parse(output: String): List<String> =
        output.lineSequence()
            .filter { it.isNotBlank() && !it.first().isWhitespace() && !it.startsWith(ACTIVE_PROFILE_PREFIX) }
            .map { it.trim() }
            .toList()
}
