package com.atalgaba.jbwebosstudio.tizen.project

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.WebOSStudioIcons
import com.atalgaba.jbwebosstudio.notifications.WebOSNotifier
import com.atalgaba.jbwebosstudio.tizen.TizenFiles
import com.atalgaba.jbwebosstudio.tizen.cli.TizenCli
import com.atalgaba.jbwebosstudio.tizen.cli.TizenSdkConfigurationException
import com.atalgaba.jbwebosstudio.tizen.cli.TzArguments
import com.atalgaba.jbwebosstudio.tizen.cli.TzCommand
import com.atalgaba.jbwebosstudio.tizen.run.TizenAppConfigurationType
import com.atalgaba.jbwebosstudio.tizen.run.TizenAppRunConfiguration
import com.intellij.execution.ExecutionException
import com.intellij.execution.RunManager
import com.intellij.execution.configurations.runConfigurationType
import com.intellij.ide.util.projectWizard.WebProjectTemplate
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileEditor.OpenFileDescriptor
import com.intellij.openapi.module.Module
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.io.FileUtil
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.ProjectGeneratorPeer
import org.jetbrains.annotations.Nls
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import javax.swing.Icon

/**
 * Offers a Tizen TV app in the New Project wizard.
 *
 * The app is created by `tz new` from a template of the SDK. `tz` only creates a new folder, and the wizard has
 * already made the project folder, so the app is created in a temporary folder and copied from there.
 */
internal class TizenProjectGenerator : WebProjectTemplate<TizenProjectSettings>() {
    override fun getName(): String = WebOSStudioBundle.message("tizen.project.generator.name")

    override fun getDescription(): String = WebOSStudioBundle.message("tizen.project.generator.description")

    override fun getIcon(): Icon = WebOSStudioIcons.Tizen

    override fun createPeer(): ProjectGeneratorPeer<TizenProjectSettings> = TizenProjectGeneratorPeer()

    override fun generateProject(project: Project, baseDir: VirtualFile, settings: TizenProjectSettings, module: Module) {
        val title = WebOSStudioBundle.message("tizen.project.console.title", settings.name)
        var failure: String? = null
        ProgressManager.getInstance().runProcessWithProgressSynchronously(
            { failure = createApp(baseDir.toNioPath(), settings) },
            title,
            false,
            project,
        )
        VfsUtil.markDirtyAndRefresh(false, true, true, baseDir)
        failure?.let {
            WebOSNotifier.error(project, WebOSStudioBundle.message("notification.command.failed.title", title), it)
            return
        }
        addRunConfiguration(project, baseDir)
        openConfig(project, baseDir)
    }

    /** Returns why the app could not be created in [projectDirectory], or `null` when it was. */
    private fun createApp(projectDirectory: Path, settings: TizenProjectSettings): @Nls String? {
        val workspace = try {
            Files.createTempDirectory("tizen-new-project")
        } catch (e: IOException) {
            return e.localizedMessage
        }
        return try {
            TizenCli.getInstance().execute(
                TzCommand.NEW,
                TzArguments.newWebApp(workspace, settings.name, settings.template, settings.platform),
            )
            val created = workspace.resolve(settings.name)
            if (!Files.isDirectory(created)) return WebOSStudioBundle.message("tizen.project.error.nothing.created")
            FileUtil.copyDir(created.toFile(), projectDirectory.toFile())
            null
        } catch (e: TizenSdkConfigurationException) {
            e.localizedMessage
        } catch (e: ExecutionException) {
            e.localizedMessage
        } catch (e: IOException) {
            e.localizedMessage
        } finally {
            FileUtil.delete(workspace.toFile())
        }
    }

    private fun addRunConfiguration(project: Project, baseDir: VirtualFile) {
        val runManager = RunManager.getInstance(project)
        val settings = runManager.createConfiguration(baseDir.name, runConfigurationType<TizenAppConfigurationType>())
        (settings.configuration as TizenAppRunConfiguration).appDirectory = baseDir.path
        runManager.addConfiguration(settings)
        runManager.selectedConfiguration = settings
    }

    /** The wizard may still be setting the project up, so the file is opened once the IDE is idle. */
    private fun openConfig(project: Project, baseDir: VirtualFile) {
        val config = baseDir.findChild(TizenFiles.CONFIG_FILE_NAME) ?: return
        ApplicationManager.getApplication().invokeLater(
            { OpenFileDescriptor(project, config).navigate(true) },
            project.disposed,
        )
    }
}
