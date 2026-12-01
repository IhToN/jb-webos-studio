package com.atalgaba.jbwebosstudio.webos.actions

import com.intellij.util.PathUtil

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
        const val DEFAULT_ID = "com.domain.app"
        const val DEFAULT_TITLE = "New App"
        const val DEFAULT_VERSION = "1.0.0"

        private val APP_ID = Regex("[a-z0-9][a-z0-9+.-]*")
        private val VERSION = Regex("\\d+\\.\\d+\\.\\d+")

        /** A single path segment the file system accepts; spaces are fine, as the CLI gets the path as one argument. */
        fun isValidDirectoryName(name: String): Boolean =
            name.isNotBlank() && name != "." && name != ".." && PathUtil.isValidFileName(name)

        /** webOS app IDs are reverse-domain style: lowercase letters, digits, `+`, `-` and `.`. */
        fun isValidId(id: String): Boolean = APP_ID.matches(id)

        /** webOS app versions are three dot-separated numbers. */
        fun isValidVersion(version: String): Boolean = VERSION.matches(version)
    }
}
