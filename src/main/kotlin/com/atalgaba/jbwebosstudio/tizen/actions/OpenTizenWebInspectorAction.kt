package com.atalgaba.jbwebosstudio.tizen.actions

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.tizen.cli.TzArguments
import com.atalgaba.jbwebosstudio.tizen.cli.TzCommand
import java.nio.file.Path

/**
 * Launches the app of the selected folder in debug mode on a connected device, where it is already installed,
 * and lets `tz` open the web inspector. Nothing is built or installed, unlike with a run configuration.
 */
internal class OpenTizenWebInspectorAction : TizenAppDeviceAction(TzCommand.RUN) {

    override fun arguments(appDirectory: Path, serial: String): List<String> =
        TzArguments.run(appDirectory, serial, debug = true)

    override fun consoleTitle(appName: String, device: String): String =
        WebOSStudioBundle.message("tizen.console.inspect.title", appName, device)
}
