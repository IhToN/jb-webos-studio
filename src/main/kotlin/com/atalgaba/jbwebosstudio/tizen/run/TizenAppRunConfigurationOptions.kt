package com.atalgaba.jbwebosstudio.tizen.run

import com.intellij.execution.configurations.LocatableRunConfigurationOptions

internal class TizenAppRunConfigurationOptions : LocatableRunConfigurationOptions() {
    var appDirectory by string()
    var deviceSerial by string()
    var signingProfile by string()
    var openWebInspector by property(false)
    var runInSimulator by property(false)
}
