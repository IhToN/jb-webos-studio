package com.atalgaba.jbwebosstudio.webos.actions

import com.atalgaba.jbwebosstudio.webos.cli.AresCli
import com.atalgaba.jbwebosstudio.webos.cli.AresCliConfigurationException
import com.atalgaba.jbwebosstudio.webos.cli.AresCommand
import com.atalgaba.jbwebosstudio.cli.AresConsoleRunner
import com.atalgaba.jbwebosstudio.notifications.WebOSNotifier
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import org.jetbrains.annotations.Nls
import java.nio.file.Path

/** An action available on a single file or folder selected in the Project view. */
internal abstract class WebOSFileAction : DumbAwareAction() {

    protected abstract fun isApplicable(file: VirtualFile): Boolean

    protected abstract fun perform(project: Project, file: VirtualFile)

    final override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    final override fun update(event: AnActionEvent) {
        val file = event.getData(CommonDataKeys.VIRTUAL_FILE)
        event.presentation.isEnabledAndVisible = event.project != null && file != null && isApplicable(file)
    }

    final override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val file = event.getData(CommonDataKeys.VIRTUAL_FILE) ?: return
        perform(project, file)
    }

    /** Runs [command] in a console, or tells the user what to configure when the CLI is not set up. */
    protected fun runInConsole(
        project: Project,
        title: @Nls String,
        command: AresCommand,
        arguments: List<String>,
        workingDirectory: Path,
    ) {
        val commandLine = try {
            AresCli.getInstance().commandLine(command, arguments, workingDirectory)
        } catch (e: AresCliConfigurationException) {
            WebOSNotifier.configurationError(project, e.localizedMessage)
            return
        }
        AresConsoleRunner.run(project, title, commandLine, workingDirectory)
    }
}
