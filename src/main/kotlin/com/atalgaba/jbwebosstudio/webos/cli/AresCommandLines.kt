package com.atalgaba.jbwebosstudio.webos.cli

import com.intellij.execution.configurations.GeneralCommandLine
import java.nio.file.Path

/** Builds command lines that run CLI scripts with Node.js, without going through a shell. */
internal object AresCommandLines {

    fun create(
        nodePath: String,
        cliDirectory: AresCliDirectory,
        command: AresCommand,
        arguments: List<String>,
        workingDirectory: Path? = null,
    ): GeneralCommandLine =
        GeneralCommandLine(nodePath)
            .withParameters(cliDirectory.script(command).toString())
            .withParameters(arguments)
            .withCharset(Charsets.UTF_8)
            .withWorkDirectory(workingDirectory?.toFile())
}
