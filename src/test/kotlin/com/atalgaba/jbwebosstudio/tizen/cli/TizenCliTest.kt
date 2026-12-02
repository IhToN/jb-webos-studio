package com.atalgaba.jbwebosstudio.tizen.cli

import com.atalgaba.jbwebosstudio.tizen.sdk.TizenSdk
import com.atalgaba.jbwebosstudio.tizen.settings.TizenSettings
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.nio.file.Files

class TizenCliTest : BasePlatformTestCase() {

    override fun tearDown() {
        try {
            TizenSettings.getInstance().loadState(TizenSettings.State())
        } finally {
            super.tearDown()
        }
    }

    fun `test runs the tz command of the configured SDK`() {
        val sdkFolder = Files.createTempDirectory("tizen-sdk")
        val toolFolder = Files.createDirectories(sdkFolder.resolve("data/tools/tizen-core"))
        Files.createFile(toolFolder.resolve("tz"))
        Files.createFile(toolFolder.resolve("tz.exe"))
        TizenSettings.getInstance().sdkPath = sdkFolder.toString()

        val commandLine = TizenCli.getInstance().commandLine(TzCommand.BUILD, listOf("--proj-dir", "/apps/hello"))

        assertEquals(TizenSdk.find(sdkFolder)!!.tz.toString(), commandLine.exePath)
        assertEquals(listOf("build", "--proj-dir", "/apps/hello"), commandLine.parametersList.list)
    }

    fun `test reports a folder without an SDK as a configuration problem`() {
        val folder = Files.createTempDirectory("not-an-sdk")
        TizenSettings.getInstance().sdkPath = folder.toString()

        try {
            TizenCli.getInstance().commandLine(TzCommand.BUILD, emptyList())
            fail("Expected a TizenSdkConfigurationException")
        } catch (expected: TizenSdkConfigurationException) {
            assertTrue(expected.message!!.contains(folder.toString()))
        }
    }
}
