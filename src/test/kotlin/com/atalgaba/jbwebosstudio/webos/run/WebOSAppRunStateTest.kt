package com.atalgaba.jbwebosstudio.webos.run

import com.atalgaba.jbwebosstudio.webos.cli.AresCliDirectory
import com.atalgaba.jbwebosstudio.webos.cli.AresCommand
import com.atalgaba.jbwebosstudio.webos.settings.WebOSSettings
import com.intellij.execution.RunManager
import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.execution.configurations.runConfigurationType
import com.intellij.execution.executors.DefaultRunExecutor
import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessListener
import com.intellij.execution.runners.ExecutionEnvironmentBuilder
import com.intellij.execution.runners.ProgramRunner
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.util.Key
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.nio.file.Files
import java.nio.file.Path
import java.util.Collections

/**
 * Runs the configuration against a stand-in CLI whose commands print their arguments, using the Node.js found on
 * this machine; the tests are skipped when there is none.
 */
class WebOSAppRunStateTest : BasePlatformTestCase() {
    private lateinit var workspace: Path
    private lateinit var appDirectory: Path
    private val nodePath: String? = PathEnvironmentVariableUtil.findInPath("node")?.absolutePath

    override fun setUp() {
        super.setUp()
        if (nodePath == null) return
        workspace = Files.createTempDirectory("workspace").toRealPath()
        appDirectory = Files.createDirectories(workspace.resolve("first-app"))
        Files.writeString(appDirectory.resolve("appinfo.json"), """{"id": "com.domain.app", "version": "1.0.0"}""")
        WebOSSettings.getInstance().nodeInterpreterRefName = nodePath
    }

    override fun tearDown() {
        try {
            WebOSSettings.getInstance().loadState(WebOSSettings.State())
        } finally {
            super.tearDown()
        }
    }

    fun `test packages installs and launches on the chosen device`() {
        if (nodePath == null) return
        useFakeCli(packageScript = CREATE_PACKAGE_SCRIPT)

        val result = run(deviceName = "tv", launchAfterInstall = true)

        val appPackage = workspace.resolve("com.domain.app_1.0.0_all.ipk")
        assertEquals(0, result.exitCode)
        assertEquals(
            listOf(
                "ares-package $appDirectory --outdir $workspace",
                "ares-install --device tv $appPackage",
                "ares-launch --device tv com.domain.app",
            ),
            result.commands,
        )
    }

    fun `test uses the default device and skips launching when not asked to`() {
        if (nodePath == null) return
        useFakeCli(packageScript = CREATE_PACKAGE_SCRIPT)

        val result = run(deviceName = null, launchAfterInstall = false)

        assertEquals(0, result.exitCode)
        assertEquals(
            listOf(
                "ares-package $appDirectory --outdir $workspace",
                "ares-install ${workspace.resolve("com.domain.app_1.0.0_all.ipk")}",
            ),
            result.commands,
        )
    }

    fun `test opens the web inspector instead of only launching`() {
        if (nodePath == null) return
        useFakeCli(packageScript = CREATE_PACKAGE_SCRIPT)

        val result = run(deviceName = "tv", launchAfterInstall = true, inspectAfterLaunch = true)

        assertEquals(0, result.exitCode)
        assertEquals("ares-inspect --device tv --app com.domain.app", result.commands.last())
        assertEquals(3, result.commands.size)
    }

    fun `test does not inspect an app it does not launch`() {
        if (nodePath == null) return
        useFakeCli(packageScript = CREATE_PACKAGE_SCRIPT)

        val result = run(deviceName = null, launchAfterInstall = false, inspectAfterLaunch = true)

        assertEquals(0, result.exitCode)
        assertEquals(2, result.commands.size)
    }

    fun `test starts the app folder in the simulator without packaging it`() {
        if (nodePath == null) return
        useFakeCli(packageScript = CREATE_PACKAGE_SCRIPT)

        val result = run(deviceName = "tv", launchAfterInstall = true, simulator = Simulator("24", "/sdk/simulators"))

        assertEquals(0, result.exitCode)
        assertEquals(listOf("ares-launch --simulator 24 --simulator-path /sdk/simulators $appDirectory"), result.commands)
    }

    fun `test lets the cli find a simulator it has used before`() {
        if (nodePath == null) return
        useFakeCli(packageScript = CREATE_PACKAGE_SCRIPT)

        val result = run(deviceName = null, launchAfterInstall = true, simulator = Simulator("6.0", null))

        assertEquals(listOf("ares-launch --simulator 6.0 $appDirectory"), result.commands)
    }

    fun `test does not install when packaging fails`() {
        if (nodePath == null) return
        useFakeCli(packageScript = "process.exit(255);")

        val result = run(deviceName = "tv", launchAfterInstall = true)

        assertEquals(255, result.exitCode)
        assertEquals(listOf("ares-package $appDirectory --outdir $workspace"), result.commands)
    }

    fun `test fails when packaging leaves no package`() {
        if (nodePath == null) return
        useFakeCli(packageScript = "")

        val result = run(deviceName = "tv", launchAfterInstall = true)

        assertTrue(result.exitCode != 0)
        assertEquals(1, result.commands.size)
    }

    /** Every fake command prints `<command> <arguments>`; `ares-package` then runs [packageScript]. */
    private fun useFakeCli(packageScript: String) {
        val cliPath = Files.createTempDirectory("fake-cli")
        Files.createDirectories(cliPath.resolve("bin"))
        val directory = AresCliDirectory(cliPath)
        AresCommand.entries.forEach { command ->
            val printCommand = "console.log(['${command.commandName}', ...process.argv.slice(2)].join(' '));\n"
            val script = if (command == AresCommand.PACKAGE) printCommand + packageScript else printCommand
            Files.writeString(directory.script(command), script)
        }
        WebOSSettings.getInstance().cliPath = cliPath.toString()
    }

    private fun run(
        deviceName: String?,
        launchAfterInstall: Boolean,
        inspectAfterLaunch: Boolean = false,
        simulator: Simulator? = null,
    ): Result {
        val settings = RunManager.getInstance(project)
            .createConfiguration("first-app", runConfigurationType<WebOSAppConfigurationType>())
        val configuration = settings.configuration as WebOSAppRunConfiguration
        configuration.appDirectory = appDirectory.toString()
        configuration.deviceName = deviceName
        configuration.launchAfterInstall = launchAfterInstall
        configuration.inspectAfterLaunch = inspectAfterLaunch
        configuration.runInSimulator = simulator != null
        configuration.simulatorVersion = simulator?.version
        configuration.simulatorDirectory = simulator?.directory

        val executor = DefaultRunExecutor.getRunExecutorInstance()
        val runner = ProgramRunner.getRunner(executor.id, configuration)
        assertNotNull("No runner can run a webOS App configuration", runner)
        val environment = ExecutionEnvironmentBuilder.create(executor, settings).build()
        val executionResult = configuration.getState(executor, environment).execute(executor, runner!!)!!
        Disposer.register(testRootDisposable, executionResult.executionConsole)

        val commands = Collections.synchronizedList(mutableListOf<String>())
        val processHandler = executionResult.processHandler
        processHandler.addProcessListener(object : ProcessListener {
            override fun onTextAvailable(event: ProcessEvent, outputType: Key<*>) {
                event.text.lines().map { it.trim() }.filter { it.startsWith("ares-") }.forEach { commands += it }
            }
        })
        processHandler.startNotify()
        assertTrue("The run did not finish in time", processHandler.waitFor(TIMEOUT_MS))
        return Result(processHandler.exitCode ?: -1, commands.toList())
    }

    private class Result(val exitCode: Int, val commands: List<String>)

    private class Simulator(val version: String, val directory: String?)

    private companion object {
        const val TIMEOUT_MS = 30_000L

        /** Mimics `ares-package`: writes `<id>_<version>_all.ipk` into the folder given after `--outdir`. */
        const val CREATE_PACKAGE_SCRIPT =
            "const outdir = process.argv[process.argv.indexOf('--outdir') + 1];\n" +
                "require('fs').writeFileSync(require('path').join(outdir, 'com.domain.app_1.0.0_all.ipk'), '');\n"
    }
}
