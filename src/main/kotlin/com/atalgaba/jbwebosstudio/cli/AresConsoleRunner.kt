package com.atalgaba.jbwebosstudio.cli

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.notifications.WebOSNotifier
import com.intellij.execution.ExecutionException
import com.intellij.execution.RunContentExecutor
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.ColoredProcessHandler
import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessListener
import com.intellij.execution.process.ProcessTerminatedListener
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VfsUtil
import org.jetbrains.annotations.Nls
import java.nio.file.Path
import java.util.concurrent.atomic.AtomicBoolean

/** Runs a CLI command in a Run tool window console, so its output and progress stay visible without blocking the IDE. */
internal object AresConsoleRunner {

    /**
     * Must be called on the EDT.
     *
     * @param outputDirectory folder the command writes to; it is refreshed once the command ends
     * @param outputListener gets what the command prints, for commands whose output the IDE acts on
     */
    fun run(
        project: Project,
        title: @Nls String,
        commandLine: GeneralCommandLine,
        outputDirectory: Path?,
        outputListener: ProcessListener? = null,
    ) {
        val processHandler = try {
            ColoredProcessHandler(commandLine)
        } catch (e: ExecutionException) {
            thisLogger().warn("Cannot start ${commandLine.exePath}", e)
            WebOSNotifier.error(
                project,
                WebOSStudioBundle.message("notification.command.failed.title", title),
                e.localizedMessage.orEmpty(),
            )
            return
        }
        val stoppedByUser = AtomicBoolean(false)
        ProcessTerminatedListener.attach(processHandler)
        processHandler.addProcessListener(CompletionListener(project, title, outputDirectory, stoppedByUser))
        outputListener?.let(processHandler::addProcessListener)

        RunContentExecutor(project, processHandler)
            .withTitle(title)
            .withActivateToolWindow(true)
            .withFocusToolWindow(false)
            .withStop(
                {
                    stoppedByUser.set(true)
                    processHandler.destroyProcess()
                },
                { !processHandler.isProcessTerminated },
            )
            .run()
    }

    private class CompletionListener(
        private val project: Project,
        private val title: @Nls String,
        private val outputDirectory: Path?,
        private val stoppedByUser: AtomicBoolean,
    ) : ProcessListener {

        override fun processTerminated(event: ProcessEvent) {
            outputDirectory?.let { VfsUtil.markDirtyAndRefresh(true, true, true, it.toFile()) }
            if (event.exitCode != 0 && !stoppedByUser.get()) {
                WebOSNotifier.error(
                    project,
                    WebOSStudioBundle.message("notification.command.failed.title", title),
                    WebOSStudioBundle.message("notification.command.failed.content", event.exitCode),
                )
            }
        }
    }
}
