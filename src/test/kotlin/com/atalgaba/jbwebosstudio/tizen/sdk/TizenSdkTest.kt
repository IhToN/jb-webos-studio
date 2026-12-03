package com.atalgaba.jbwebosstudio.tizen.sdk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files
import java.nio.file.Path

class TizenSdkTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `finds the SDK in the folder of the Visual Studio Code extension`() {
        val extensionFolder = temporaryFolder.root.toPath()
        val tz = createFile(extensionFolder.resolve("server/sdktools/data/tools/tizen-core/tz"))

        val sdk = TizenSdk.find(extensionFolder, SdkHost.LINUX)

        assertEquals(tz, sdk?.tz)
    }

    @Test
    fun `finds the SDK when its own folder is given`() {
        val sdkFolder = temporaryFolder.root.toPath()
        val tz = createFile(sdkFolder.resolve("data/tools/tizen-core/tz"))

        val sdk = TizenSdk.find(sdkFolder, SdkHost.LINUX)

        assertEquals(tz, sdk?.tz)
    }

    @Test
    fun `finds an SDK installed without the extension`() {
        val sdkFolder = temporaryFolder.root.toPath()
        val tz = createFile(sdkFolder.resolve("tools/tizen-core/tz"))

        val sdk = TizenSdk.find(sdkFolder, SdkHost.LINUX)!!

        assertEquals(tz, sdk.tz)
        assertEquals(sdkFolder.resolve("tools/sdb"), sdk.sdb)
    }

    @Test
    fun `an SDK installed without the extension has no service`() {
        val sdkFolder = temporaryFolder.root.toPath().resolve("home/tizen-sdk")
        createFile(sdkFolder.resolve("tools/tizen-core/tz"))
        // What the extension would leave next to its own SDK must not be taken for the service of this one.
        createFile(sdkFolder.resolveSibling("run.sh"))
        Files.writeString(sdkFolder.resolveSibling("conn.json"), """{"port": 1, "token": "secret", "pid": 1}""")

        val sdk = TizenSdk.find(sdkFolder, SdkHost.LINUX)!!

        assertNull(sdk.serviceFolder)
        assertNull(sdk.serviceCommand)
        assertNull(sdk.serviceConnection())
        assertFalse(sdk.isServiceRunning { true })
    }

    @Test
    fun `prefers the SDK of the extension in a folder that has both`() {
        val folder = temporaryFolder.root.toPath()
        createFile(folder.resolve("tools/tizen-core/tz"))
        val tz = createFile(folder.resolve("server/sdktools/data/tools/tizen-core/tz"))

        assertEquals(tz, TizenSdk.find(folder, SdkHost.LINUX)?.tz)
    }

    @Test
    fun `looks in the folders the tools of Samsung install to when none is set`() {
        val home = Path.of("/home/me")

        assertEquals(
            listOf(home.resolve(".tizen-extension-platform"), home.resolve("tizen-sdk"), home.resolve("tizen-studio")),
            TizenSdk.defaultFolders(home),
        )
    }

    @Test
    fun `looks for an exe file on Windows`() {
        val sdkFolder = temporaryFolder.root.toPath()
        createFile(sdkFolder.resolve("data/tools/tizen-core/tz"))
        val tz = createFile(sdkFolder.resolve("data/tools/tizen-core/tz.exe"))

        val sdk = TizenSdk.find(sdkFolder, SdkHost.WINDOWS)

        assertEquals(tz, sdk?.tz)
    }

    @Test
    fun `finds nothing in a folder without the tz command`() {
        val folder = temporaryFolder.root.toPath()
        Files.createDirectories(folder.resolve("data/tools/tizen-core/tz"))

        assertNull(TizenSdk.find(folder, SdkHost.LINUX))
    }

    @Test
    fun `the default folder is the one the extension uses in the user home`() {
        assertEquals(
            Path.of("/home/me/.tizen-extension-platform"),
            TizenSdk.defaultFolder(Path.of("/home/me")),
        )
    }

    @Test
    fun `sdb is a file among the tool folders`() {
        assertEquals(sdkFolder().resolve("data/tools/sdb"), createSdk(SdkHost.MAC).sdb)
        assertEquals(sdkFolder().resolve("data/tools/sdb.exe"), createSdk(SdkHost.WINDOWS).sdb)
    }

    @Test
    fun `a tool is an application bundle on macOS`() {
        val sdk = createSdk(SdkHost.MAC)
        val bundle = Files.createDirectories(sdkFolder().resolve("data/tools/package-manager/package-manager.app"))

        assertEquals(bundle, sdk.tool(TizenTool.PACKAGE_MANAGER))
    }

    @Test
    fun `a tool is an executable named after its folder elsewhere`() {
        val linux = createFile(sdkFolder().resolve("data/tools/device-manager/device-manager"))
        val windows = createFile(sdkFolder().resolve("data/tools/device-manager/device-manager.exe"))

        assertEquals(linux, createSdk(SdkHost.LINUX).tool(TizenTool.DEVICE_MANAGER))
        assertEquals(windows, createSdk(SdkHost.WINDOWS).tool(TizenTool.DEVICE_MANAGER))
    }

    @Test
    fun `a tool that is not installed is not found`() {
        assertNull(createSdk(SdkHost.MAC).tool(TizenTool.EMULATOR_MANAGER))
    }

    @Test
    fun `a standalone SDK keeps each tool in a folder of its own on macOS`() {
        val folder = temporaryFolder.root.toPath().resolve("tizen-sdk")
        val sdk = createStandaloneSdk(folder, SdkHost.MAC)
        val bundles = mapOf(
            TizenTool.PACKAGE_MANAGER to "package-manager/package-manager.app",
            TizenTool.CERTIFICATE_MANAGER to "tools/certificate-manager/certificate-manager.app",
            TizenTool.DEVICE_MANAGER to "tools/device-manager/bin/device-manager.app",
            TizenTool.EMULATOR_MANAGER to "tools/emulator/bin/emulator-manager.app",
        ).mapValues { (_, path) -> Files.createDirectories(folder.resolve(path)) }

        bundles.forEach { (tool, bundle) -> assertEquals(bundle, sdk.tool(tool)) }
    }

    @Test
    fun `a standalone SDK has executables elsewhere`() {
        val folder = temporaryFolder.root.toPath().resolve("tizen-sdk")
        val linuxDevices = createFile(folder.resolve("tools/device-manager/bin/device-manager"))
        val linuxPackages = createFile(folder.resolve("package-manager/package-manager.bin"))
        val windowsEmulators = createFile(folder.resolve("tools/emulator/bin/emulator-manager.exe"))
        val windowsPackages = createFile(folder.resolve("package-manager/package-manager.exe"))

        val linux = createStandaloneSdk(folder, SdkHost.LINUX)
        val windows = createStandaloneSdk(folder, SdkHost.WINDOWS)

        assertEquals(linuxDevices, linux.tool(TizenTool.DEVICE_MANAGER))
        assertEquals(linuxPackages, linux.tool(TizenTool.PACKAGE_MANAGER))
        assertEquals(windowsEmulators, windows.tool(TizenTool.EMULATOR_MANAGER))
        assertEquals(windowsPackages, windows.tool(TizenTool.PACKAGE_MANAGER))
    }

    @Test
    fun `a standalone SDK does not have the tools where the extension keeps them`() {
        val folder = temporaryFolder.root.toPath().resolve("tizen-sdk")
        Files.createDirectories(folder.resolve("tools/device-manager/device-manager.app"))

        assertNull(createStandaloneSdk(folder, SdkHost.MAC).tool(TizenTool.DEVICE_MANAGER))
    }

    @Test
    fun `only the SDK of the extension has a service`() {
        assertTrue(createSdk(SdkHost.LINUX).hasService)
        assertFalse(createStandaloneSdk(temporaryFolder.root.toPath().resolve("tizen-sdk"), SdkHost.LINUX).hasService)
    }

    @Test
    fun `the service runs when the process it recorded is alive`() {
        val sdk = createSdk(SdkHost.LINUX)
        Files.writeString(temporaryFolder.root.toPath().resolve("server/conn.json"), """{"port": 54503, "token": "secret", "pid": 4242}""")

        assertTrue(sdk.isServiceRunning { pid -> pid == 4242L })
        assertFalse(sdk.isServiceRunning { false })
    }

    @Test
    fun `the service does not run without a readable connection file`() {
        val sdk = createSdk(SdkHost.LINUX)
        assertFalse(sdk.isServiceRunning { true })

        Files.writeString(temporaryFolder.root.toPath().resolve("server/conn.json"), "not json")
        assertFalse(sdk.isServiceRunning { true })

        Files.writeString(temporaryFolder.root.toPath().resolve("server/conn.json"), """{"port": 54503}""")
        assertFalse(sdk.isServiceRunning { true })
    }

    @Test
    fun `reads how to reach the service without showing its token`() {
        val sdk = createSdk(SdkHost.LINUX)
        Files.writeString(
            temporaryFolder.root.toPath().resolve("server/conn.json"),
            """{"port": 54503, "token": "secret", "pid": 4242, "startedAt": "2026-12-02T08:45:37.537Z"}""",
        )

        val connection = sdk.serviceConnection()!!

        assertEquals(54503, connection.port)
        assertEquals("secret", connection.token)
        assertEquals(4242L, connection.pid)
        assertFalse("secret" in connection.toString())
    }

    @Test
    fun `the service is started with the script next to the SDK`() {
        val shell = createFile(serverFolder().resolve("run.sh"))

        assertEquals(listOf(shell), createSdk(SdkHost.MAC).serviceCommand)
        assertEquals(listOf(shell), createSdk(SdkHost.LINUX).serviceCommand)
    }

    @Test
    fun `the service is started with its own Node on Windows`() {
        createFile(serverFolder().resolve("run.cmd"))
        val node = createFile(serverFolder().resolve("runtime/node.exe"))
        val entry = createFile(serverFolder().resolve("dist/index.js"))

        assertEquals(listOf(node, entry), createSdk(SdkHost.WINDOWS).serviceCommand)
    }

    @Test
    fun `the service is started with the command script on Windows when its Node is missing`() {
        val batch = createFile(serverFolder().resolve("run.cmd"))
        createFile(serverFolder().resolve("dist/index.js"))

        assertEquals(listOf(batch), createSdk(SdkHost.WINDOWS).serviceCommand)
    }

    @Test
    fun `an SDK without the service has no command that starts it`() {
        createFile(serverFolder().resolve("run.cmd"))

        assertNull(createSdk(SdkHost.LINUX).serviceCommand)
        assertNull(createSdk(SdkHost.MAC).serviceCommand)
    }

    @Test
    fun `the service is in the folder the SDK is installed next to`() {
        assertEquals(serverFolder(), createSdk(SdkHost.LINUX).serviceFolder)
    }

    private fun serverFolder(): Path = temporaryFolder.root.toPath().resolve("server")

    private fun sdkFolder(): Path = temporaryFolder.root.toPath().resolve("server/sdktools")

    /** An SDK laid out the way the Visual Studio Code extension installs it. */
    private fun createSdk(host: SdkHost): TizenSdk {
        val tz = sdkFolder().resolve("data/tools/tizen-core").resolve(if (host == SdkHost.WINDOWS) "tz.exe" else "tz")
        if (!Files.exists(tz)) createFile(tz)
        return TizenSdk.find(temporaryFolder.root.toPath(), host)!!
    }

    /** An SDK laid out the way Samsung's installers do it without the extension. */
    private fun createStandaloneSdk(folder: Path, host: SdkHost): TizenSdk {
        val tz = folder.resolve("tools/tizen-core").resolve(if (host == SdkHost.WINDOWS) "tz.exe" else "tz")
        if (!Files.exists(tz)) createFile(tz)
        return TizenSdk.find(folder, host)!!
    }

    private fun createFile(path: Path): Path {
        Files.createDirectories(path.parent)
        return Files.createFile(path)
    }
}
