package com.atalgaba.jbwebosstudio.tizen.run

import com.atalgaba.jbwebosstudio.tizen.settings.TizenSettings
import com.intellij.execution.RunManager
import com.intellij.execution.configurations.runConfigurationType
import com.intellij.execution.executors.DefaultRunExecutor
import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessListener
import com.intellij.execution.runners.ExecutionEnvironmentBuilder
import com.intellij.execution.runners.ProgramRunner
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.util.Key
import com.intellij.openapi.util.SystemInfo
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.PosixFilePermissions
import java.util.Collections

/**
 * Runs the configuration against a stand-in SDK whose `tz` is a shell script that prints its arguments; the tests
 * are skipped on Windows, which cannot run it.
 */
class TizenAppRunStateTest : BasePlatformTestCase() {
    private lateinit var appDirectory: Path

    override fun setUp() {
        super.setUp()
        appDirectory = Files.createDirectories(Files.createTempDirectory("workspace").toRealPath().resolve("hello"))
        Files.writeString(
            appDirectory.resolve("config.xml"),
            """<widget xmlns="http://www.w3.org/ns/widgets" xmlns:tizen="http://tizen.org/ns/widgets"/>""",
        )
    }

    override fun tearDown() {
        try {
            TizenSettings.getInstance().loadState(TizenSettings.State())
        } finally {
            super.tearDown()
        }
    }

    fun `test builds packs installs and launches on the chosen device`() {
        if (SystemInfo.isWindows) return
        useFakeSdk()

        val result = run(deviceSerial = "192.168.1.20:26101")

        assertEquals(0, result.exitCode)
        assertEquals(
            listOf(
                "tz build --proj-dir $appDirectory",
                "tz pack --proj-dir $appDirectory",
                "tz install --serial 192.168.1.20:26101 --proj-dir $appDirectory",
                "tz run --serial 192.168.1.20:26101 --proj-dir $appDirectory",
            ),
            result.commands,
        )
    }

    fun `test records the chosen certificate profile before building`() {
        if (SystemInfo.isWindows) return
        useFakeSdk()

        val result = run(deviceSerial = null, signingProfile = "tv-samsung")

        assertEquals(0, result.exitCode)
        assertEquals("tz set --signing-profile tv-samsung --proj-dir $appDirectory", result.commands.first())
        assertEquals(5, result.commands.size)
    }

    fun `test launches in debug mode on the only connected device`() {
        if (SystemInfo.isWindows) return
        useFakeSdk()

        val result = run(deviceSerial = null, openWebInspector = true)

        assertEquals(0, result.exitCode)
        assertEquals("tz install --proj-dir $appDirectory", result.commands[2])
        assertEquals("tz run --debug-mode --proj-dir $appDirectory", result.commands[3])
    }

    fun `test starts the app folder in the simulator without packaging it`() {
        if (SystemInfo.isWindows) return
        useFakeSdk()

        val result = run(deviceSerial = "tv", openWebInspector = true, runInSimulator = true)

        assertEquals(0, result.exitCode)
        assertEquals(listOf("tz run --simulator --proj-dir $appDirectory"), result.commands)
    }

    fun `test does not install when packaging fails`() {
        if (SystemInfo.isWindows) return
        useFakeSdk(failingCommand = "pack")

        val result = run(deviceSerial = "tv")

        assertEquals(1, result.exitCode)
        assertEquals(listOf("tz build --proj-dir $appDirectory", "tz pack --proj-dir $appDirectory"), result.commands)
    }

    fun `test fails without running anything when there is no SDK`() {
        TizenSettings.getInstance().sdkPath = Files.createTempDirectory("not-an-sdk").toString()

        val result = run(deviceSerial = null)

        assertTrue(result.exitCode != 0)
        assertEmpty(result.commands)
    }

    /** The fake `tz` prints `tz <arguments>` and exits with 1 for [failingCommand], like the real one on an error. */
    private fun useFakeSdk(failingCommand: String? = null) {
        val sdkFolder = Files.createTempDirectory("fake-tizen-sdk")
        val tz = Files.createDirectories(sdkFolder.resolve("data/tools/tizen-core")).resolve("tz")
        Files.writeString(tz, "#!/bin/sh\necho \"tz $*\"\n[ \"$1\" = \"${failingCommand.orEmpty()}\" ] && exit 1\nexit 0\n")
        Files.setPosixFilePermissions(tz, PosixFilePermissions.fromString("rwxr-xr-x"))
        TizenSettings.getInstance().sdkPath = sdkFolder.toString()
    }

    private fun run(
        deviceSerial: String?,
        openWebInspector: Boolean = false,
        runInSimulator: Boolean = false,
        signingProfile: String? = null,
    ): Result {
        val settings = RunManager.getInstance(project)
            .createConfiguration("hello", runConfigurationType<TizenAppConfigurationType>())
        val configuration = settings.configuration as TizenAppRunConfiguration
        configuration.appDirectory = appDirectory.toString()
        configuration.deviceSerial = deviceSerial
        configuration.signingProfile = signingProfile
        configuration.openWebInspector = openWebInspector
        configuration.runInSimulator = runInSimulator

        val executor = DefaultRunExecutor.getRunExecutorInstance()
        val runner = ProgramRunner.getRunner(executor.id, configuration)
        assertNotNull("No runner can run a Tizen App configuration", runner)
        val environment = ExecutionEnvironmentBuilder.create(executor, settings).build()
        val executionResult = configuration.getState(executor, environment).execute(executor, runner!!)!!
        Disposer.register(testRootDisposable, executionResult.executionConsole)

        val commands = Collections.synchronizedList(mutableListOf<String>())
        val processHandler = executionResult.processHandler
        processHandler.addProcessListener(object : ProcessListener {
            override fun onTextAvailable(event: ProcessEvent, outputType: Key<*>) {
                event.text.lines().map { it.trim() }.filter { it.startsWith("tz ") }.forEach { commands += it }
            }
        })
        processHandler.startNotify()
        assertTrue("The run did not finish in time", processHandler.waitFor(TIMEOUT_MS))
        return Result(processHandler.exitCode ?: -1, commands.toList())
    }

    private class Result(val exitCode: Int, val commands: List<String>)

    private companion object {
        const val TIMEOUT_MS = 30_000L
    }
}
