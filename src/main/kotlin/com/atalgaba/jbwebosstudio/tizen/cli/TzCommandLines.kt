package com.atalgaba.jbwebosstudio.tizen.cli

import com.intellij.execution.configurations.GeneralCommandLine
import java.nio.file.Path

/** Builds command lines that run the `tz` tool, without going through a shell. */
internal object TzCommandLines {

    fun create(
        tz: Path,
        command: TzCommand,
        arguments: List<String>,
        workingDirectory: Path? = null,
    ): GeneralCommandLine =
        GeneralCommandLine(tz.toString())
            .withParameters(command.commandName)
            .withParameters(arguments)
            .withCharset(Charsets.UTF_8)
            .withWorkDirectory(workingDirectory?.toFile())
}
