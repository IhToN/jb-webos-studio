package com.atalgaba.jbwebosstudio.tizen.sdk

import com.intellij.execution.configurations.GeneralCommandLine
import java.nio.file.Path

/** Builds the command line that opens a graphical tool of the SDK. */
internal object TizenToolCommandLines {

    /** On macOS the tool is an application bundle, which `open` starts; elsewhere it is the executable itself. */
    fun create(program: Path, host: SdkHost = SdkHost.current()): GeneralCommandLine =
        when (host) {
            SdkHost.MAC -> GeneralCommandLine("open", program.toString())
            else -> GeneralCommandLine(program.toString()).withWorkDirectory(program.parent?.toFile())
        }
}
