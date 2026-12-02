package com.atalgaba.jbwebosstudio.tizen.run

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.WebOSStudioIcons
import com.intellij.execution.configurations.RunConfiguration
import com.intellij.execution.configurations.SimpleConfigurationType
import com.intellij.openapi.components.BaseState
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.NotNullLazyValue

/**
 * The "Tizen App" run configuration type: run a TV web app on a device or in the simulator.
 *
 * It only runs commands of the Tizen SDK, so it can be edited and run while the IDE is indexing.
 */
internal class TizenAppConfigurationType : SimpleConfigurationType(
    ID,
    WebOSStudioBundle.message("tizen.run.configuration.type.name"),
    WebOSStudioBundle.message("tizen.run.configuration.type.description"),
    NotNullLazyValue.createValue { WebOSStudioIcons.Tizen },
),
    DumbAware {
    override fun createTemplateConfiguration(project: Project): RunConfiguration =
        TizenAppRunConfiguration(project, this, "")

    override fun getOptionsClass(): Class<out BaseState> = TizenAppRunConfigurationOptions::class.java

    private companion object {
        const val ID = "TizenAppRunConfiguration"
    }
}
