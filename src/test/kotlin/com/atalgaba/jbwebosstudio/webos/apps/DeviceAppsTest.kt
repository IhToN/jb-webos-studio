package com.atalgaba.jbwebosstudio.webos.apps

import com.atalgaba.jbwebosstudio.webos.cli.AresCliDirectory
import com.atalgaba.jbwebosstudio.webos.cli.AresCommand
import com.atalgaba.jbwebosstudio.webos.settings.WebOSSettings
import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.nio.file.Files
import java.nio.file.Path

/**
 * Runs the app commands against a stand-in CLI that records its arguments, using the Node.js found on this
 * machine; the tests pass without checking anything when there is none.
 */
class DeviceAppsTest : BasePlatformTestCase() {
    private val nodePath: String? = PathEnvironmentVariableUtil.findInPath("node")?.absolutePath
    private lateinit var cliPath: Path
    private lateinit var argumentsFile: Path

    override fun setUp() {
        super.setUp()
        if (nodePath == null) return
        cliPath = Files.createTempDirectory("fake-cli")
        argumentsFile = cliPath.resolve("arguments.json")
        Files.createDirectories(cliPath.resolve("bin"))
        AresCommand.entries.forEach { Files.writeString(AresCliDirectory(cliPath).script(it), "") }
        WebOSSettings.getInstance().nodeInterpreterRefName = nodePath
        WebOSSettings.getInstance().cliPath = cliPath.toString()
    }

    override fun tearDown() {
        try {
            WebOSSettings.getInstance().loadState(WebOSSettings.State())
        } finally {
            super.tearDown()
        }
    }

    fun `test lists the installed apps by name and marks the running ones`() {
        if (nodePath == null) return
        script(
            AresCommand.INSTALL,
            "console.log('[Info] Set target device : tv\\nid : com.b\\ntitle : Weather\\nversion : 0.4.1\\n\\nid : com.a\\nversion : 1.0.0');",
        )
        script(AresCommand.LAUNCH, "console.log('[Info] Set target device : tv\\ncom.b\\ncom.system.app');")

        assertEquals(
            listOf(
                DeviceApp(InstalledApp("com.a", version = "1.0.0"), running = false),
                DeviceApp(InstalledApp("com.b", "Weather", "0.4.1"), running = true),
            ),
            DeviceApps.getInstance().list("tv"),
        )
    }

    fun `test asks the device for its installed and running apps`() {
        if (nodePath == null) return
        script(AresCommand.INSTALL, RECORD_ARGUMENTS)
        script(AresCommand.LAUNCH, "")

        DeviceApps.getInstance().list("living room")

        assertEquals("""["--device","living room","--listfull"]""", recordedArguments())

        script(AresCommand.INSTALL, "")
        script(AresCommand.LAUNCH, RECORD_ARGUMENTS)

        DeviceApps.getInstance().list("living room")

        assertEquals("""["--device","living room","--running"]""", recordedArguments())
    }

    fun `test launches and closes an app on the device`() {
        if (nodePath == null) return
        script(AresCommand.LAUNCH, RECORD_ARGUMENTS)

        DeviceApps.getInstance().launch("com.domain.app", "tv")
        assertEquals("""["--device","tv","com.domain.app"]""", recordedArguments())

        DeviceApps.getInstance().close("com.domain.app", "tv")
        assertEquals("""["--device","tv","--close","com.domain.app"]""", recordedArguments())
    }

    fun `test uninstalls an app from the device`() {
        if (nodePath == null) return
        script(AresCommand.INSTALL, RECORD_ARGUMENTS)

        DeviceApps.getInstance().remove("com.domain.app", "tv")

        assertEquals("""["--device","tv","--remove","com.domain.app"]""", recordedArguments())
    }

    fun `test reports why the device refused`() {
        if (nodePath == null) return
        script(
            AresCommand.LAUNCH,
            "console.error('ares-launch ERR! [com.webos.applicationManager failure]: luna-send command failed <com.domain.app is not running>');" +
                "console.error('ares-launch ERR! [Tips]: Please check the list of running apps using ares-launch -r');" +
                "process.exit(255);",
        )

        try {
            DeviceApps.getInstance().close("com.domain.app", "tv")
            fail("Expected an ExecutionException")
        } catch (expected: ExecutionException) {
            assertEquals(
                "luna-send command failed <com.domain.app is not running>\n" +
                    "Please check the list of running apps using ares-launch -r",
                expected.message,
            )
        }
    }

    private fun script(command: AresCommand, body: String) {
        val prelude = "const record = value => require('fs').writeFileSync(${quoted(argumentsFile)}, JSON.stringify(value));\n"
        Files.writeString(AresCliDirectory(cliPath).script(command), prelude + body)
    }

    private fun recordedArguments(): String = Files.readString(argumentsFile)

    private fun quoted(path: Path): String = "'" + path.toString().replace("\\", "\\\\") + "'"

    private companion object {
        const val RECORD_ARGUMENTS = "record(process.argv.slice(2));"
    }
}
