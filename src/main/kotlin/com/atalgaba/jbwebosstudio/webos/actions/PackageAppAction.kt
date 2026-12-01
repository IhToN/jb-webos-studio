package com.atalgaba.jbwebosstudio.webos.actions

import com.atalgaba.jbwebosstudio.webos.WebOSFiles
import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.webos.cli.AresCommand
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile

/** Packages an app folder into an `.ipk` file placed next to it. */
internal class PackageAppAction : WebOSFileAction() {

    override fun isApplicable(file: VirtualFile): Boolean = WebOSFiles.isAppDirectory(file) && file.parent != null

    override fun perform(project: Project, file: VirtualFile) {
        runInConsole(
            project,
            WebOSStudioBundle.message("console.package.title", file.name),
            AresCommand.PACKAGE,
            listOf(file.path),
            file.parent.toNioPath(),
        )
    }
}
