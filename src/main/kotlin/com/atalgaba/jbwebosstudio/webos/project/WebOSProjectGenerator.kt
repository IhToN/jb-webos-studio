package com.atalgaba.jbwebosstudio.webos.project

import com.atalgaba.jbwebosstudio.webos.WebOSFiles
import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.WebOSStudioIcons
import com.atalgaba.jbwebosstudio.webos.cli.AresCli
import com.atalgaba.jbwebosstudio.webos.cli.AresCommand
import com.atalgaba.jbwebosstudio.webos.cli.AresFailure
import com.atalgaba.jbwebosstudio.notifications.WebOSNotifier
import com.atalgaba.jbwebosstudio.webos.run.WebOSAppConfigurationType
import com.atalgaba.jbwebosstudio.webos.run.WebOSAppRunConfiguration
import com.intellij.execution.RunManager
import com.intellij.execution.configurations.runConfigurationType
import com.intellij.ide.util.projectWizard.WebProjectTemplate
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.module.Module
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.ProjectGeneratorPeer
import org.jetbrains.annotations.Nls
import javax.swing.Icon

/**
 * Offers a webOS app in the New Project wizard.
 *
 * The app is created by `ares-generate` from the default template of the CLI, in the project folder.
 */
internal class WebOSProjectGenerator : WebProjectTemplate<WebOSProjectSettings>() {
    // The name starts with the product name, which begins with a lowercase letter.
    @Suppress("DialogTitleCapitalization")
    override fun getName(): String = WebOSStudioBundle.message("project.generator.name")

    override fun getDescription(): String = WebOSStudioBundle.message("project.generator.description")

    override fun getIcon(): Icon = WebOSStudioIcons.WebOS

    override fun createPeer(): ProjectGeneratorPeer<WebOSProjectSettings> = WebOSProjectGeneratorPeer()

    override fun generateProject(project: Project, baseDir: VirtualFile, settings: WebOSProjectSettings, module: Module) {
        val title = WebOSStudioBundle.message("console.generate.title", baseDir.name)
        val failure = generateApp(project, baseDir, settings, title)
        VfsUtil.markDirtyAndRefresh(false, true, true, baseDir)
        if (failure != null) {
            WebOSNotifier.error(project, WebOSStudioBundle.message("notification.command.failed.title", title), failure)
            return
        }
        addRunConfiguration(project, baseDir)
        openAppInfo(project, baseDir)
    }

    /** Returns why the app could not be created, or `null` when it was. */
    private fun generateApp(project: Project, baseDir: VirtualFile, settings: WebOSProjectSettings, title: @Nls String): @Nls String? {
        var failure: String? = null
        ProgressManager.getInstance().runProcessWithProgressSynchronously(
            { failure = AresFailure.of { AresCli.getInstance().execute(AresCommand.GENERATE, arguments(baseDir, settings)) } },
            title,
            false,
            project,
        )
        return failure
    }

    private fun addRunConfiguration(project: Project, baseDir: VirtualFile) {
        val runManager = RunManager.getInstance(project)
        val settings = runManager.createConfiguration(baseDir.name, runConfigurationType<WebOSAppConfigurationType>())
        (settings.configuration as WebOSAppRunConfiguration).appDirectory = baseDir.path
        runManager.addConfiguration(settings)
        runManager.selectedConfiguration = settings
    }

    /** The wizard may still be setting the project up, so the file is opened once the IDE is idle. */
    private fun openAppInfo(project: Project, baseDir: VirtualFile) {
        val appInfo = baseDir.findChild(WebOSFiles.APP_INFO_FILE_NAME) ?: return
        ApplicationManager.getApplication().invokeLater(
            { FileEditorManager.getInstance(project).openFile(appInfo, true) },
            project.disposed,
        )
    }

    internal companion object {
        /**
         * The arguments of `ares-generate` for a project folder. The wizard has already created the folder, so the
         * CLI is told to write into it instead of asking; files it does not generate are left alone.
         */
        fun arguments(baseDir: VirtualFile, settings: WebOSProjectSettings): List<String> = buildList {
            add("--overwrite")
            addAll(settings.toAppProperties(baseDir.name).toArguments())
            add(baseDir.path)
        }
    }
}
