package com.atalgaba.jbwebosstudio.cli

import com.atalgaba.jbwebosstudio.settings.AppSettings
import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.openapi.progress.EmptyProgressIndicator
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.junit.Assume.assumeNotNull
import java.nio.file.Files
import java.nio.file.Path

class AresCliTest : BasePlatformTestCase() {

    override fun tearDown() {
        try {
            AppSettings.getInstance().loadState(AppSettings.State())
        } finally {
            super.tearDown()
        }
    }

    fun `test reports a missing CLI folder as a configuration problem`() {
        AppSettings.getInstance().cliPath = null

        assertNotConfigured()
    }

    fun `test reports a folder without the CLI commands as a configuration problem`() {
        AppSettings.getInstance().cliPath = Files.createTempDirectory("not-a-cli").toString()

        assertNotConfigured()
    }

    /** Runs a stand-in `ares-setup-device` script with the Node.js found on this machine; skipped when there is none. */
    fun `test loads devices by running the CLI with the configured interpreter`() {
        val node = PathEnvironmentVariableUtil.findInPath("node")
        assumeNotNull(node)
        val settings = AppSettings.getInstance()
        settings.nodeInterpreterRefName = node!!.absolutePath
        settings.cliPath = createFakeCli(
            """console.log(JSON.stringify([{name: "tv", default: true, deviceinfo: {ip: "10.0.0.2", port: "9922", user: "prisoner"}}], null, 4));"""
        ).toString()

        val devices = AresCli.getInstance().loadDevices(EmptyProgressIndicator())

        assertEquals("tv", devices.single().name)
        assertEquals("prisoner@10.0.0.2:9922", devices.single().address)
    }

    private fun assertNotConfigured() {
        try {
            AresCli.getInstance().commandLine(AresCommand.PACKAGE, emptyList())
            fail("Expected an AresCliConfigurationException")
        } catch (expected: AresCliConfigurationException) {
            // The settings are incomplete, as the test set them up.
        }
    }

    private fun createFakeCli(setupDeviceScript: String): Path {
        val cliPath = Files.createTempDirectory("fake-cli")
        Files.createDirectories(cliPath.resolve("bin"))
        val directory = AresCliDirectory(cliPath)
        AresCommand.entries.forEach { Files.writeString(directory.script(it), "") }
        Files.writeString(directory.script(AresCommand.SETUP_DEVICE), setupDeviceScript)
        return cliPath
    }
}
