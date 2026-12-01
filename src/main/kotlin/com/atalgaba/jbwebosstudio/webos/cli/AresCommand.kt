package com.atalgaba.jbwebosstudio.webos.cli

/** The `@webos-tools/cli` commands BigScreen Studio runs. */
internal enum class AresCommand(val commandName: String) {
    GENERATE("ares-generate"),
    PACKAGE("ares-package"),
    INSTALL("ares-install"),
    LAUNCH("ares-launch"),
    INSPECT("ares-inspect"),
    SETUP_DEVICE("ares-setup-device"),
    NOVACOM("ares-novacom");

    /** Path of the command's script, relative to the CLI package folder. */
    val scriptPath: String
        get() = "bin/$commandName.js"
}
