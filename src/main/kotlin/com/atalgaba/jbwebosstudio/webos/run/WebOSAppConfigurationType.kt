package com.atalgaba.jbwebosstudio.webos.run

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.WebOSStudioIcons
import com.intellij.execution.configurations.RunConfiguration
import com.intellij.execution.configurations.SimpleConfigurationType
import com.intellij.openapi.components.BaseState
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.NotNullLazyValue

/**
 * The "webOS App" run configuration type: run an app on a device or in the simulator.
 *
 * It only runs CLI commands, so it can be edited and run while the IDE is indexing.
 */
internal class WebOSAppConfigurationType : SimpleConfigurationType(
    ID,
    WebOSStudioBundle.message("run.configuration.type.name"),
    WebOSStudioBundle.message("run.configuration.type.description"),
    NotNullLazyValue.createValue { WebOSStudioIcons.WebOS },
),
    DumbAware {
    override fun createTemplateConfiguration(project: Project): RunConfiguration =
        WebOSAppRunConfiguration(project, this, "")

    override fun getOptionsClass(): Class<out BaseState> = WebOSAppRunConfigurationOptions::class.java

    private companion object {
        const val ID = "WebOSAppRunConfiguration"
    }
}
