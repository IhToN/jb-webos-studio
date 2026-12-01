package com.atalgaba.jbwebosstudio.cli

import com.atalgaba.jbwebosstudio.actions.AppProperties
import com.atalgaba.jbwebosstudio.apps.AppInfo
import com.atalgaba.jbwebosstudio.apps.AppPackages
import com.atalgaba.jbwebosstudio.devices.DeviceListParser
import com.atalgaba.jbwebosstudio.settings.AppSettings
import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.execution.process.CapturingProcessHandler
import com.intellij.execution.process.ProcessOutput
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.nio.file.Files
import java.nio.file.Path

/**
 * Runs the commands webOS Studio builds against a real `@webos-tools/cli`.
 *
 * Skipped unless the `WEBOS_CLI_DIR` environment variable points at an installed package and Node.js is on the
 * `PATH`. The CLI gets a temporary home folder, so the device list of the machine is not read or changed.
 */
class RealCliIntegrationTest : BasePlatformTestCase() {
    private lateinit var cliHome: Path
    private lateinit var workspace: Path
    private var cliAvailable = false

    override fun setUp() {
        super.setUp()
        val cliDirectory = System.getenv("WEBOS_CLI_DIR")
        val node = PathEnvironmentVariableUtil.findInPath("node")
        cliAvailable = cliDirectory != null && node != null
        if (!cliAvailable) return
        AppSettings.getInstance().cliPath = cliDirectory
        AppSettings.getInstance().nodeInterpreterRefName = node!!.absolutePath
        cliHome = Files.createTempDirectory("cli-home")
        workspace = Files.createTempDirectory("work space").toRealPath()
    }

    override fun tearDown() {
        try {
            AppSettings.getInstance().loadState(AppSettings.State())
        } finally {
            super.tearDown()
        }
    }

    fun `test creates an app from the dialog properties in a folder with spaces`() {
        if (!cliAvailable) return
        val appDirectory = workspace.resolve("first app")

        val output = generate(appDirectory, AppProperties("first app", "com.domain.app", "First App", "1.2.0"))

        assertEquals(output.stderr, 0, output.exitCode)
        assertEquals(AppInfo("com.domain.app", "1.2.0"), AppInfo.read(appDirectory))
    }

    fun `test packages an app under the name the run configuration looks for`() {
        if (!cliAvailable) return
        val appDirectory = workspace.resolve("app")
        generate(appDirectory, AppProperties("app", "com.domain.app", "First App", "1.2.0"))

        val output = run(AresCommand.PACKAGE, listOf(appDirectory.toString(), "--outdir", workspace.toString()))

        assertEquals(output.stderr, 0, output.exitCode)
        assertEquals(
            workspace.resolve("com.domain.app_1.2.0_all.ipk"),
            AppPackages.findNewest(workspace, AppInfo("com.domain.app", "1.2.0")),
        )
    }

    fun `test lists devices in the format the parser reads`() {
        if (!cliAvailable) return
        val output = run(AresCommand.SETUP_DEVICE, listOf("--listfull"))

        assertEquals(output.stderr, 0, output.exitCode)
        assertTrue(DeviceListParser.parse(output.stdout).isNotEmpty())
    }

    fun `test fails with a non-zero exit code for an unknown device`() {
        if (!cliAvailable) return
        val output = run(AresCommand.LAUNCH, listOf("--device", "no-such-device", "com.domain.app"))

        assertTrue(output.exitCode != 0)
    }

    private fun generate(appDirectory: Path, properties: AppProperties): ProcessOutput =
        run(AresCommand.GENERATE, properties.toArguments() + appDirectory.toString())

    private fun run(command: AresCommand, arguments: List<String>): ProcessOutput {
        val commandLine = AresCli.getInstance().commandLine(command, arguments, workspace)
            .withEnvironment(mapOf("HOME" to cliHome.toString(), "APPDATA" to cliHome.toString()))
        return CapturingProcessHandler(commandLine).runProcess(TIMEOUT_MS)
    }

    private companion object {
        const val TIMEOUT_MS = 60_000
    }
}
