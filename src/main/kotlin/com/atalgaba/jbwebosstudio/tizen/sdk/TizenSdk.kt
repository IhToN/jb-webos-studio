package com.atalgaba.jbwebosstudio.tizen.sdk

import com.intellij.openapi.util.SystemInfo
import java.nio.file.Files
import java.nio.file.Path

/**
 * A Tizen SDK as Samsung's "Tizen Extension" for Visual Studio Code installs it.
 *
 * The extension keeps the SDK in `server/sdktools` under the folder the user chose for it, by default
 * [defaultFolder]. The command line tools are in `data/tools` of the SDK.
 */
internal class TizenSdk private constructor(private val tools: Path, private val windows: Boolean) {

    /** The `tz` command, which creates, builds, signs, installs and runs applications. */
    val tz: Path
        get() = tools.resolve(TZ_DIRECTORY).resolve(executableName(TZ_NAME, windows))

    companion object {
        private const val TZ_DIRECTORY = "tizen-core"
        private const val TZ_NAME = "tz"
        private val TOOLS: Path = Path.of("data", "tools")
        private val SDK_IN_EXTENSION_FOLDER: Path = Path.of("server", "sdktools")

        /** Where the Visual Studio Code extension installs the SDK unless the user chooses another folder. */
        fun defaultFolder(userHome: Path = Path.of(System.getProperty("user.home"))): Path =
            userHome.resolve(".tizen-extension-platform")

        /**
         * Finds the SDK in [folder], which is either the SDK itself or the folder the extension keeps it in.
         *
         * @return `null` when neither has the `tz` command
         */
        fun find(folder: Path, windows: Boolean = SystemInfo.isWindows): TizenSdk? =
            sequenceOf(folder, folder.resolve(SDK_IN_EXTENSION_FOLDER))
                .map { TizenSdk(it.resolve(TOOLS), windows) }
                .firstOrNull { Files.isRegularFile(it.tz) }

        private fun executableName(name: String, windows: Boolean): String = if (windows) "$name.exe" else name
    }
}
