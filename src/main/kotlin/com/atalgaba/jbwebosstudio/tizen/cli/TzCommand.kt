package com.atalgaba.jbwebosstudio.tizen.cli

/** The commands of the Tizen SDK's `tz` tool BigScreen Studio runs. */
internal enum class TzCommand(val commandName: String) {
    BUILD("build"),
    PACK("pack"),
    INSTALL("install"),
    RUN("run"),
}
