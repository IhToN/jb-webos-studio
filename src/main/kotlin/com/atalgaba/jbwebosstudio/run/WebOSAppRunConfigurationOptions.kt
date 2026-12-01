package com.atalgaba.jbwebosstudio.run

import com.intellij.execution.configurations.LocatableRunConfigurationOptions

internal class WebOSAppRunConfigurationOptions : LocatableRunConfigurationOptions() {
    var appDirectory by string()
    var deviceName by string()
    var launchAfterInstall by property(true)
    var inspectAfterLaunch by property(false)
}
