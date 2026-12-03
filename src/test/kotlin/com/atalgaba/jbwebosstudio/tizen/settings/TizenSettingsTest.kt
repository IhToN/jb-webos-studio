package com.atalgaba.jbwebosstudio.tizen.settings

import com.atalgaba.jbwebosstudio.settings.PluginSettingsConfigurable
import com.intellij.openapi.util.SystemInfo
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.nio.file.Files
import java.nio.file.Path

class TizenSettingsTest : BasePlatformTestCase() {

    override fun tearDown() {
        try {
            TizenSettings.getInstance().loadState(TizenSettings.State())
        } finally {
            super.tearDown()
        }
    }

    fun `test a blank SDK path is stored as not set`() {
        val settings = TizenSettings.getInstance()

        settings.sdkPath = "   "

        assertNull(settings.sdkPath)
    }

    fun `test looks for the SDK in the first default folder that has one when none is set`() {
        val settings = TizenSettings.getInstance()
        settings.sdkPath = null
        val home = Files.createTempDirectory("home")
        val extensionFolder = home.resolve(".tizen-extension-platform")
        val standaloneFolder = home.resolve("tizen-sdk")
        Files.createFile(Files.createDirectories(standaloneFolder.resolve("tools/tizen-core")).resolve(tzName()))

        assertEquals(standaloneFolder, settings.sdkFolder(listOf(extensionFolder, standaloneFolder)))
    }

    fun `test looks for the SDK in the folder of the extension when no default folder has one`() {
        val settings = TizenSettings.getInstance()
        settings.sdkPath = null
        val home = Files.createTempDirectory("home")

        assertEquals(
            home.resolve(".tizen-extension-platform"),
            settings.sdkFolder(listOf(home.resolve(".tizen-extension-platform"), home.resolve("tizen-sdk"))),
        )
    }

    private fun tzName(): String = if (SystemInfo.isWindows) "tz.exe" else "tz"

    fun `test looks for the SDK in the configured folder`() {
        val settings = TizenSettings.getInstance()

        settings.sdkPath = " /opt/tizen-sdk "

        assertEquals(Path.of("/opt/tizen-sdk"), settings.sdkFolder())
    }

    fun `test settings page shows and applies the SDK folder`() {
        val settings = TizenSettings.getInstance()
        settings.sdkPath = "/opt/tizen-sdk"
        val configurable = PluginSettingsConfigurable()
        try {
            configurable.createComponent()
            configurable.reset()
            assertFalse(configurable.isModified)

            settings.sdkPath = "/somewhere/else"
            assertTrue(configurable.isModified)
            configurable.apply()

            assertEquals("/opt/tizen-sdk", settings.sdkPath)
        } finally {
            configurable.disposeUIResources()
        }
    }
}
