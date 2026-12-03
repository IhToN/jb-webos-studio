package com.atalgaba.jbwebosstudio.tizen.sdk

import com.intellij.execution.ExecutionException
import com.intellij.openapi.util.SystemInfo
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.PosixFilePermissions

/**
 * Starts stand-in services: shell scripts in the place of the launcher of the SDK. The tests are skipped on
 * Windows, which cannot run them.
 */
class TizenSdkServiceTest : BasePlatformTestCase() {
    private lateinit var extensionFolder: Path
    private lateinit var service: TizenSdkService
    private val initialized = mutableListOf<ServiceConnection>()
    private var initializationError: ExecutionException? = null

    override fun setUp() {
        super.setUp()
        extensionFolder = Files.createTempDirectory("tizen-extension")
        Files.createFile(Files.createDirectories(extensionFolder.resolve("server/sdktools/data/tools/tizen-core")).resolve("tz"))
        service = TizenSdkService { connection ->
            initializationError?.let { throw it }
            initialized += connection
        }
    }

    override fun tearDown() {
        try {
            service.dispose()
        } finally {
            super.tearDown()
        }
    }

    fun `test starts the service and stops it when disposed`() {
        if (SystemInfo.isWindows) return
        val sdk = createSdk(RECORD_AND_STAY)
        assertFalse(sdk.isServiceRunning())

        service.ensureRunning(sdk, TIMEOUT_MS)
        assertTrue(sdk.isServiceRunning())

        service.dispose()
        waitUntil { !sdk.isServiceRunning() }
    }

    fun `test gives the service a port and initialises it once it is up`() {
        if (SystemInfo.isWindows) return
        val sdk = createSdk(RECORD_AND_STAY)

        service.ensureRunning(sdk, TIMEOUT_MS)

        val connection = initialized.single()
        assertTrue(connection.port > 0)
        assertEquals("secret", connection.token)
        assertEquals(sdk.serviceConnection()!!.pid, connection.pid)
    }

    fun `test stops the service when it cannot be initialised`() {
        if (SystemInfo.isWindows) return
        val sdk = createSdk(RECORD_AND_STAY)
        initializationError = ExecutionException("no such call")

        try {
            service.ensureRunning(sdk, TIMEOUT_MS)
            fail("Expected an ExecutionException")
        } catch (expected: ExecutionException) {
            assertEquals("no such call", expected.message)
        }
        waitUntil { !sdk.isServiceRunning() }
    }

    fun `test leaves a running service alone`() {
        if (SystemInfo.isWindows) return
        val sdk = createSdk("#!/bin/sh\necho started >> \"$(dirname \"$0\")/starts\"\n")
        // The test's own process stands in for a service somebody else started.
        Files.writeString(
            extensionFolder.resolve("server/conn.json"),
            """{"port": 1, "token": "secret", "pid": ${ProcessHandle.current().pid()}}""",
        )

        service.ensureRunning(sdk, TIMEOUT_MS)

        assertFalse(Files.exists(extensionFolder.resolve("server/starts")))
        assertEmpty(initialized)
    }

    fun `test fails when the service stops before it is ready`() {
        if (SystemInfo.isWindows) return
        val sdk = createSdk("#!/bin/sh\nexit 3\n")

        assertStartFails(sdk)
    }

    fun `test fails when the SDK has no launcher`() {
        val sdk = TizenSdk.find(extensionFolder, SdkHost.LINUX)!!

        assertStartFails(sdk)
    }

    fun `test runs the command from the folder of the service with a port`() {
        val server = extensionFolder.resolve("server")
        val command = listOf(server.resolve("runtime/node.exe"), server.resolve("dist/index.js"))

        val commandLine = TizenSdkService.commandLine(command, server, 4711)

        assertEquals(command[0].toString(), commandLine.exePath)
        assertEquals(listOf(command[1].toString()), commandLine.parametersList.list)
        assertEquals(server.toFile(), commandLine.workDirectory)
        assertEquals("4711", commandLine.environment[TizenSdkService.PORT_VARIABLE])
    }

    private fun assertStartFails(sdk: TizenSdk) {
        try {
            service.ensureRunning(sdk, TIMEOUT_MS)
            fail("Expected an ExecutionException")
        } catch (expected: ExecutionException) {
            assertFalse(sdk.isServiceRunning())
        }
    }

    private fun createSdk(launcherScript: String): TizenSdk {
        val launcher = extensionFolder.resolve("server/run.sh")
        Files.writeString(launcher, launcherScript)
        Files.setPosixFilePermissions(launcher, PosixFilePermissions.fromString("rwxr-xr-x"))
        return TizenSdk.find(extensionFolder, SdkHost.LINUX)!!
    }

    private fun waitUntil(condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + TIMEOUT_MS
        while (!condition()) {
            assertTrue("The condition was not met in time", System.currentTimeMillis() < deadline)
            Thread.sleep(50)
        }
    }

    private companion object {
        const val TIMEOUT_MS = 10_000L

        /**
         * Like the real service: records the port it was given and its process ID in `conn.json`, then keeps
         * running until it is stopped.
         */
        const val RECORD_AND_STAY = "#!/bin/sh\n" +
            "echo \"{\\\"port\\\": \$TIZEN_SERVER_PORT, \\\"token\\\": \\\"secret\\\", \\\"pid\\\": $$}\"" +
            " > \"$(dirname \"$0\")/conn.json\"\nexec sleep 60\n"
    }
}
