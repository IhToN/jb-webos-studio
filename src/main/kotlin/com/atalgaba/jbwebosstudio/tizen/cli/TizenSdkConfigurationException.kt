package com.atalgaba.jbwebosstudio.tizen.cli

import org.jetbrains.annotations.Nls

/** The Tizen SDK cannot be used until the user installs it or fixes the BigScreen Studio settings. */
internal class TizenSdkConfigurationException(message: @Nls String) : Exception(message)
