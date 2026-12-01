package com.atalgaba.jbwebosstudio.webos.apps

/**
 * Parses the output of `ares-launch --running`: one app id per line, followed by ` - display <number>` on devices
 * with several displays.
 */
internal object RunningAppListParser {
    private const val DISPLAY_SUFFIX = " - display "
    private val APP_ID = Regex("[A-Za-z0-9][A-Za-z0-9._-]*")

    /** Returns the ids of the running apps; lines that are not an app id, such as CLI messages, are ignored. */
    fun parse(output: String): Set<String> =
        output.lineSequence()
            .map { it.substringBefore(DISPLAY_SUFFIX).trim() }
            .filter(APP_ID::matches)
            .toSet()
}
