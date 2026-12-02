package com.atalgaba.jbwebosstudio.tizen.project

/**
 * What the New Project wizard asks about a Tizen TV app.
 *
 * @property platform the platform and version of the SDK, for example `tv-samsung-10.0`
 */
internal data class TizenProjectSettings(val name: String, val platform: String, val template: String) {
    companion object {
        private val NAME = Regex("[a-zA-Z][a-zA-Z0-9]*")

        /** The SDK accepts only letters and digits in an app name. */
        fun isValidName(name: String): Boolean = NAME.matches(name)
    }
}
