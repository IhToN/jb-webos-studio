package com.atalgaba.jbwebosstudio.cli

import com.atalgaba.jbwebosstudio.actions.AppProperties
import com.atalgaba.jbwebosstudio.apps.AppInfo
import com.atalgaba.jbwebosstudio.apps.AppPackages
import com.atalgaba.jbwebosstudio.devices.Device
import com.atalgaba.jbwebosstudio.devices.DeviceCommand
import com.atalgaba.jbwebosstudio.devices.DeviceCommands
import com.atalgaba.jbwebosstudio.devices.DeviceListParser
import com.atalgaba.jbwebosstudio.devices.DeviceSettings
import com.atalgaba.jbwebosstudio.settings.AppSettings
import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.execution.process.CapturingProcessHandler
import com.intellij.execution.process.ProcessOutput
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.sun.net.httpserver.HttpServer
import java.io.IOException
import java.net.InetSocketAddress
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

    fun `test registers, changes and removes a device`() {
        if (!cliAvailable) return
        val settings = DeviceSettings("living room", "192.168.0.10", 9922, "prisoner", "Living room TV")

        assertSucceeds(run(DeviceCommands.add(settings)))
        assertEquals(settings, DeviceSettings.of(listedDevice("living room")!!))

        assertSucceeds(run(DeviceCommands.modify(settings.copy(host = "192.168.0.99", description = "Bedroom"))))
        assertEquals("192.168.0.99", listedDevice("living room")!!.connection.ip)
        assertEquals("Bedroom", listedDevice("living room")!!.details.description)

        assertSucceeds(run(DeviceCommands.setDefault("living room")))
        assertTrue(listedDevice("living room")!!.default)

        assertSucceeds(run(DeviceCommands.remove("living room")))
        assertNull(listedDevice("living room"))
    }

    fun `test explains why a device cannot be added twice`() {
        if (!cliAvailable) return
        val settings = DeviceSettings("tv", "192.168.0.10")
        run(DeviceCommands.add(settings))

        val output = run(DeviceCommands.add(settings))

        assertTrue(output.exitCode != 0)
        assertEquals("The specified value already exists <DEVICE_NAME> : tv", AresOutput.errorMessage(output))
    }

    /** Serves a key on the port the Developer Mode app uses; skipped when that port is taken. */
    fun `test fetches the key of a tv and answers the passphrase prompt`() {
        if (!cliAvailable) return
        val keyServer = try {
            HttpServer.create(InetSocketAddress("127.0.0.1", KEY_SERVER_PORT), 0)
        } catch (e: IOException) {
            return
        }
        keyServer.createContext("/webos_rsa") { exchange ->
            val key = "-----BEGIN RSA PRIVATE KEY-----\nstand-in\n-----END RSA PRIVATE KEY-----\n".toByteArray()
            exchange.sendResponseHeaders(200, key.size.toLong())
            exchange.responseBody.use { it.write(key) }
        }
        keyServer.start()
        try {
            run(DeviceCommands.add(DeviceSettings("local-tv", "127.0.0.1")))

            val output = run(DeviceCommands.fetchKey("local-tv", "ABC123"))

            assertSucceeds(output)
            assertTrue(Files.isRegularFile(cliHome.resolve(".ssh/local-tv_webos")))
        } finally {
            keyServer.stop(0)
        }
    }

    private fun listedDevice(name: String): Device? =
        DeviceListParser.parse(run(DeviceCommands.list()).stdout).find { it.name == name }

    private fun assertSucceeds(output: ProcessOutput) = assertEquals(output.stderr + output.stdout, 0, output.exitCode)

    private fun run(command: DeviceCommand): ProcessOutput = run(command.command, command.arguments, command.prompt)

    private fun generate(appDirectory: Path, properties: AppProperties): ProcessOutput =
        run(AresCommand.GENERATE, properties.toArguments() + appDirectory.toString())

    private fun run(command: AresCommand, arguments: List<String>, prompt: AresPrompt? = null): ProcessOutput {
        val commandLine = AresCli.getInstance().commandLine(command, arguments, workspace)
            .withEnvironment(mapOf("HOME" to cliHome.toString(), "APPDATA" to cliHome.toString()))
        val processHandler = CapturingProcessHandler(commandLine)
        prompt?.answerOn(processHandler)
        return processHandler.runProcess(TIMEOUT_MS)
    }

    private companion object {
        const val TIMEOUT_MS = 60_000
        const val KEY_SERVER_PORT = 9991
    }
}
