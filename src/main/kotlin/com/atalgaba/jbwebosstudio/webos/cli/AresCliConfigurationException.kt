package com.atalgaba.jbwebosstudio.webos.cli

import org.jetbrains.annotations.Nls

/** The CLI cannot run until the user fixes the BigScreen Studio settings. */
internal class AresCliConfigurationException(message: @Nls String) : Exception(message)
