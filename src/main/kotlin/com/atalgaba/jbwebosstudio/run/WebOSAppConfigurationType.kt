package com.atalgaba.jbwebosstudio.run

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.WebOSStudioIcons
import com.intellij.execution.configurations.RunConfiguration
import com.intellij.execution.configurations.SimpleConfigurationType
import com.intellij.openapi.components.BaseState
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.NotNullLazyValue

/** The "webOS App" run configuration type: package an app, install it on a device and launch it. */
internal class WebOSAppConfigurationType : SimpleConfigurationType(
    ID,
    WebOSStudioBundle.message("run.configuration.type.name"),
    WebOSStudioBundle.message("run.configuration.type.description"),
    NotNullLazyValue.createValue { WebOSStudioIcons.WebOS },
) {
    override fun createTemplateConfiguration(project: Project): RunConfiguration =
        WebOSAppRunConfiguration(project, this, "")

    override fun getOptionsClass(): Class<out BaseState> = WebOSAppRunConfigurationOptions::class.java

    private companion object {
        const val ID = "WebOSAppRunConfiguration"
    }
}
