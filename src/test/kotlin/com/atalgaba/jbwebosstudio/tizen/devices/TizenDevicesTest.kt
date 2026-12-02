package com.atalgaba.jbwebosstudio.tizen.devices

import com.atalgaba.jbwebosstudio.tizen.settings.TizenSettings
import com.intellij.execution.ExecutionException
import com.intellij.openapi.util.SystemInfo
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.PosixFilePermissions

/** Runs a stand-in `sdb`: a shell script in a stand-in SDK. The tests are skipped on Windows, which cannot run it. */
class TizenDevicesTest : BasePlatformTestCase() {
    private lateinit var sdkFolder: Path

    override fun setUp() {
        super.setUp()
        sdkFolder = Files.createTempDirectory("fake-tizen-sdk")
        Files.createFile(Files.createDirectories(sdkFolder.resolve("data/tools/tizen-core")).resolve("tz"))
        TizenSettings.getInstance().sdkPath = sdkFolder.toString()
    }

    override fun tearDown() {
        try {
            TizenSettings.getInstance().loadState(TizenSettings.State())
        } finally {
            super.tearDown()
        }
    }

    fun `test lists the devices sdb reports`() {
        if (SystemInfo.isWindows) return
        useFakeSdb("echo 'List of devices attached '\nprintf '192.168.1.20:26101\\tdevice\\tTV\\n'\n")

        assertEquals(listOf(TizenDevice("192.168.1.20:26101", "device", "TV")), TizenDevices.getInstance().list())
    }

    fun `test passes the address to connect and the serial to disconnect`() {
        if (SystemInfo.isWindows) return
        useFakeSdb("echo \"\$*\" >> \"\$(dirname \"\$0\")/calls\"\n")

        TizenDevices.getInstance().connect("192.168.1.20")
        TizenDevices.getInstance().disconnect("192.168.1.20:26101")

        assertEquals(
            listOf("connect 192.168.1.20", "disconnect 192.168.1.20:26101"),
            Files.readAllLines(sdkFolder.resolve("data/tools/calls")),
        )
    }

    fun `test reports the error sdb prints although it exits with zero`() {
        if (SystemInfo.isWindows) return
        useFakeSdb("echo \"error: failed to connect to remote target '10.0.0.9'\"\nexit 0\n")

        try {
            TizenDevices.getInstance().connect("10.0.0.9")
            fail("Expected an ExecutionException")
        } catch (expected: ExecutionException) {
            assertEquals("Failed to connect to remote target '10.0.0.9'", expected.message)
        }
    }

    fun `test turns a missing SDK into a message`() {
        TizenSettings.getInstance().sdkPath = Files.createTempDirectory("not-an-sdk").toString()

        assertNotNull(TizenDevices.failureOf { TizenDevices.getInstance().list() })
        assertNull(TizenDevices.failureOf { })
    }

    private fun useFakeSdb(script: String) {
        val sdb = sdkFolder.resolve("data/tools/sdb")
        Files.writeString(sdb, "#!/bin/sh\n$script")
        Files.setPosixFilePermissions(sdb, PosixFilePermissions.fromString("rwxr-xr-x"))
    }
}
