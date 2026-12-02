package com.atalgaba.jbwebosstudio.tizen.run

import com.atalgaba.jbwebosstudio.tizen.TizenFiles
import com.intellij.execution.actions.ConfigurationContext
import com.intellij.execution.actions.LazyRunConfigurationProducer
import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.runConfigurationType
import com.intellij.openapi.util.Ref
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiElement

/** Offers to run an app from its folder or its `config.xml`. */
internal class TizenAppRunConfigurationProducer : LazyRunConfigurationProducer<TizenAppRunConfiguration>() {

    override fun getConfigurationFactory(): ConfigurationFactory = runConfigurationType<TizenAppConfigurationType>()

    override fun setupConfigurationFromContext(
        configuration: TizenAppRunConfiguration,
        context: ConfigurationContext,
        sourceElement: Ref<PsiElement>,
    ): Boolean {
        val appDirectory = findAppDirectory(context) ?: return false
        configuration.appDirectory = appDirectory.path
        configuration.name = appDirectory.name
        return true
    }

    override fun isConfigurationFromContext(configuration: TizenAppRunConfiguration, context: ConfigurationContext): Boolean =
        findAppDirectory(context)?.path == configuration.appDirectory

    private fun findAppDirectory(context: ConfigurationContext): VirtualFile? {
        val file = context.location?.virtualFile ?: return null
        return when {
            TizenFiles.isAppDirectory(file) -> file
            TizenFiles.isTizenConfig(file) -> file.parent
            else -> null
        }
    }
}
