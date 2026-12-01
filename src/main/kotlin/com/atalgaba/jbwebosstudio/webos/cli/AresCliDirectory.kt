package com.atalgaba.jbwebosstudio.webos.cli

import java.nio.file.Files
import java.nio.file.Path

/** The folder an `@webos-tools/cli` package is installed in. */
internal class AresCliDirectory(private val path: Path) {

    fun script(command: AresCommand): Path = path.resolve(command.scriptPath)

    fun isValid(): Boolean = AresCommand.entries.all { Files.isRegularFile(script(it)) }
}
