package com.atalgaba.jbwebosstudio.actions

/** The values `ares-generate` needs to create an app without asking questions. */
internal data class AppProperties(
    val directoryName: String,
    val id: String,
    val title: String,
    val version: String,
) {
    /** `--property` arguments for `ares-generate`; each value is passed as its own argument, so no quoting is needed. */
    fun toArguments(): List<String> =
        listOf("--property", "id=$id", "--property", "title=$title", "--property", "version=$version")

    companion object {
        private val APP_ID = Regex("[a-z0-9][a-z0-9+.-]*")
        private val VERSION = Regex("\\d+\\.\\d+\\.\\d+")

        /** webOS app IDs are reverse-domain style: lowercase letters, digits, `+`, `-` and `.`. */
        fun isValidId(id: String): Boolean = APP_ID.matches(id)

        /** webOS app versions are three dot-separated numbers. */
        fun isValidVersion(version: String): Boolean = VERSION.matches(version)
    }
}
