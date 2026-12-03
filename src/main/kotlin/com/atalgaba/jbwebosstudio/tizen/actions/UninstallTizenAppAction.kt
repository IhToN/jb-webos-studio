package com.atalgaba.jbwebosstudio.tizen.actions

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.tizen.cli.TzArguments
import com.atalgaba.jbwebosstudio.tizen.cli.TzCommand
import java.nio.file.Path

/** Removes the app of the selected folder from a connected device. */
internal class UninstallTizenAppAction : TizenAppDeviceAction(TzCommand.UNINSTALL) {

    override fun arguments(appDirectory: Path, serial: String): List<String> = TzArguments.uninstall(appDirectory, serial)

    override fun consoleTitle(appName: String, device: String): String =
        WebOSStudioBundle.message("tizen.console.uninstall.title", appName, device)
}
