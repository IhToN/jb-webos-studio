package com.atalgaba.jbwebosstudio.webos.cli

import com.atalgaba.jbwebosstudio.cli.CliPrompt
import com.atalgaba.jbwebosstudio.webos.actions.AppProperties
import com.atalgaba.jbwebosstudio.webos.apps.AppInfo
import com.atalgaba.jbwebosstudio.webos.apps.AppPackages
import com.atalgaba.jbwebosstudio.webos.apps.DeviceAppCommands
import com.atalgaba.jbwebosstudio.webos.apps.InstalledApp
import com.atalgaba.jbwebosstudio.webos.apps.InstalledAppListParser
import com.atalgaba.jbwebosstudio.webos.apps.RunningAppListParser
import com.atalgaba.jbwebosstudio.webos.devices.Device
import com.atalgaba.jbwebosstudio.webos.devices.DeviceCommand
import com.atalgaba.jbwebosstudio.webos.devices.DeviceCommands
import com.atalgaba.jbwebosstudio.webos.devices.DeviceListParser
import com.atalgaba.jbwebosstudio.webos.devices.DeviceSettings
import com.atalgaba.jbwebosstudio.webos.inspect.InspectorUrlListener
import com.atalgaba.jbwebosstudio.webos.inspect.WebInspector
import com.atalgaba.jbwebosstudio.webos.project.WebOSProjectGenerator
import com.atalgaba.jbwebosstudio.webos.project.WebOSProjectSettings
import com.atalgaba.jbwebosstudio.webos.settings.WebOSSettings
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.execution.process.CapturingProcessHandler
import com.intellij.execution.process.OSProcessHandler
import com.intellij.execution.process.ProcessOutput
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.sun.net.httpserver.HttpServer
import java.io.IOException
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

/**
 * Runs the commands the plugin builds against a real `@webos-tools/cli`.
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
        WebOSSettings.getInstance().cliPath = cliDirectory
        WebOSSettings.getInstance().nodeInterpreterRefName = node!!.absolutePath
        cliHome = Files.createTempDirectory("cli-home")
        workspace = Files.createTempDirectory("work space").toRealPath()
    }

    override fun tearDown() {
        try {
            WebOSSettings.getInstance().loadState(WebOSSettings.State())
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

    fun `test creates a project in the folder the wizard made and keeps its other files`() {
        if (!cliAvailable) return
        val projectFolder = Files.createDirectories(workspace.resolve("my tv app/.idea")).parent
        Files.writeString(projectFolder.resolve(".idea/workspace.xml"), "<project/>")
        val baseDir = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(projectFolder)!!

        val output = run(
            AresCommand.GENERATE,
            WebOSProjectGenerator.arguments(baseDir, WebOSProjectSettings("com.acme.tv", "Acme TV", "2.0.1")),
        )

        assertSucceeds(output)
        assertEquals(AppInfo("com.acme.tv", "2.0.1"), AppInfo.read(projectFolder))
        assertEquals("<project/>", Files.readString(projectFolder.resolve(".idea/workspace.xml")))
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

    fun `test lists, launches, closes and uninstalls the apps of a tv`() {
        if (!cliAvailable) return
        val tv = startStandInTv()
        try {
            assertEquals(
                listOf(InstalledApp("com.domain.app", "First App", "1.2.0"), InstalledApp("com.example.weather", "Weather", "0.4.1")),
                installedApps(),
            )
            assertEquals(setOf("com.example.weather"), runningApps())

            assertSucceeds(run(DeviceAppCommands.launch("com.domain.app", STAND_IN_TV)))
            assertEquals(setOf("com.example.weather", "com.domain.app"), runningApps())

            assertSucceeds(run(DeviceAppCommands.close("com.domain.app", STAND_IN_TV)))
            assertEquals(setOf("com.example.weather"), runningApps())

            assertSucceeds(run(DeviceAppCommands.remove("com.example.weather", STAND_IN_TV)))
            assertEquals(listOf("com.domain.app"), installedApps().map { it.id })
        } finally {
            tv.destroy()
        }
    }

    fun `test explains why an app cannot be closed`() {
        if (!cliAvailable) return
        val tv = startStandInTv()
        try {
            val output = run(DeviceAppCommands.close("com.domain.app", STAND_IN_TV))

            assertTrue(output.exitCode != 0)
            assertEquals(
                "luna-send command failed <com.domain.app is not running>\n" +
                    "Please check the list of running apps using ares-launch -r",
                AresOutput.errorMessage(output),
            )
        } finally {
            tv.destroy()
        }
    }

    fun `test starts a web inspector session and announces its address`() {
        if (!cliAvailable) return
        val tv = startStandInTv()
        val commandLine = AresCli.getInstance()
            .commandLine(AresCommand.INSPECT, WebInspector.arguments("com.domain.app", STAND_IN_TV), workspace)
            .withEnvironment(mapOf("HOME" to cliHome.toString(), "APPDATA" to cliHome.toString()))
        val session = OSProcessHandler(commandLine)
        val address = CompletableFuture<String>()
        session.addProcessListener(InspectorUrlListener(address::complete))
        try {
            session.startNotify()

            val url = address.get(TIMEOUT_MS.toLong(), TimeUnit.MILLISECONDS)

            assertTrue(url, Regex("http://localhost:\\d+/devtools/inspector\\.html\\?ws=localhost/devtools/page/com\\.domain\\.app").matches(url))
            assertFalse("The session must last until it is stopped", session.isProcessTerminated)
            assertEquals(setOf("com.example.weather", "com.domain.app"), runningApps())
        } finally {
            session.destroyProcess()
            tv.destroy()
        }
    }

    private fun installedApps(): List<InstalledApp> =
        InstalledAppListParser.parse(run(DeviceAppCommands.listInstalled(STAND_IN_TV)).stdout)

    private fun runningApps(): Set<String> =
        RunningAppListParser.parse(run(DeviceAppCommands.listRunning(STAND_IN_TV)).stdout)

    /** Starts an SSH server that answers like a TV and registers it in the CLI under [STAND_IN_TV]. */
    private fun startStandInTv(): Process {
        val script = Files.createTempFile("stand-in-tv", ".js")
        javaClass.getResourceAsStream("/stand-in-tv.js")!!.use { Files.write(script, it.readAllBytes()) }
        val port = ServerSocket(0).use { it.localPort }
        val tv = GeneralCommandLine(
            WebOSSettings.getInstance().nodeInterpreterRefName,
            script.toString(),
            WebOSSettings.getInstance().cliPath,
            port.toString(),
        ).createProcess()
        assertEquals("ready", tv.inputStream.bufferedReader().readLine())
        val connection = listOf("host=127.0.0.1", "port=$port", "username=prisoner", "password=stand-in")
        assertSucceeds(run(AresCommand.SETUP_DEVICE, listOf("--add", STAND_IN_TV) + connection.flatMap { listOf("--info", it) }))
        return tv
    }

    private fun listedDevice(name: String): Device? =
        DeviceListParser.parse(run(DeviceCommands.list()).stdout).find { it.name == name }

    private fun assertSucceeds(output: ProcessOutput) = assertEquals(output.stderr + output.stdout, 0, output.exitCode)

    private fun run(command: DeviceCommand): ProcessOutput = run(command.command, command.arguments, command.prompt)

    private fun generate(appDirectory: Path, properties: AppProperties): ProcessOutput =
        run(AresCommand.GENERATE, properties.toArguments() + appDirectory.toString())

    private fun run(command: AresCommand, arguments: List<String>, prompt: CliPrompt? = null): ProcessOutput {
        val commandLine = AresCli.getInstance().commandLine(command, arguments, workspace)
            .withEnvironment(mapOf("HOME" to cliHome.toString(), "APPDATA" to cliHome.toString()))
        val processHandler = CapturingProcessHandler(commandLine)
        prompt?.answerOn(processHandler)
        return processHandler.runProcess(TIMEOUT_MS)
    }

    private companion object {
        const val TIMEOUT_MS = 60_000
        const val KEY_SERVER_PORT = 9991
        const val STAND_IN_TV = "stand-in-tv"
    }
}
