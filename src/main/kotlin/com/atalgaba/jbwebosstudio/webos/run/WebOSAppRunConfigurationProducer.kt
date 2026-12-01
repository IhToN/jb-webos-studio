package com.atalgaba.jbwebosstudio.webos.run

import com.atalgaba.jbwebosstudio.webos.WebOSFiles
import com.intellij.execution.actions.ConfigurationContext
import com.intellij.execution.actions.LazyRunConfigurationProducer
import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.runConfigurationType
import com.intellij.openapi.util.Ref
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiElement

/** Offers to run an app from its folder or its `appinfo.json`. */
internal class WebOSAppRunConfigurationProducer : LazyRunConfigurationProducer<WebOSAppRunConfiguration>() {

    override fun getConfigurationFactory(): ConfigurationFactory = runConfigurationType<WebOSAppConfigurationType>()

    override fun setupConfigurationFromContext(
        configuration: WebOSAppRunConfiguration,
        context: ConfigurationContext,
        sourceElement: Ref<PsiElement>,
    ): Boolean {
        val appDirectory = findAppDirectory(context) ?: return false
        configuration.appDirectory = appDirectory.path
        configuration.name = appDirectory.name
        return true
    }

    override fun isConfigurationFromContext(configuration: WebOSAppRunConfiguration, context: ConfigurationContext): Boolean =
        findAppDirectory(context)?.path == configuration.appDirectory

    private fun findAppDirectory(context: ConfigurationContext): VirtualFile? {
        val file = context.location?.virtualFile ?: return null
        return when {
            WebOSFiles.isAppDirectory(file) -> file
            file.name == WebOSFiles.APP_INFO_FILE_NAME -> file.parent
            else -> null
        }
    }
}
