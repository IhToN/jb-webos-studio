package com.atalgaba.jbwebosstudio.webos.actions

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.webos.cli.AresCommand
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile

/**
 * Creates a web app in a new folder inside the selected one.
 *
 * No template is passed, so the CLI uses the default app template of its current profile.
 */
internal class GenerateAppAction : WebOSFileAction() {

    override fun isApplicable(file: VirtualFile): Boolean = file.isValid && file.isDirectory && file.isInLocalFileSystem

    override fun perform(project: Project, file: VirtualFile) {
        val dialog = GenerateAppDialog(project, file)
        if (!dialog.showAndGet()) return

        val properties = dialog.properties
        val appDirectory = file.toNioPath().resolve(properties.directoryName)
        runInConsole(
            project,
            WebOSStudioBundle.message("console.generate.title", properties.directoryName),
            AresCommand.GENERATE,
            properties.toArguments() + appDirectory.toString(),
            file.toNioPath(),
        )
    }
}
