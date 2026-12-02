package com.atalgaba.jbwebosstudio.tizen.settings

import com.atalgaba.jbwebosstudio.settings.PluginSettingsConfigurable
import com.atalgaba.jbwebosstudio.tizen.sdk.TizenSdk
import com.intellij.testFramework.fixtures.BasePlatformTestCase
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

    fun `test looks for the SDK in the default folder when none is set`() {
        val settings = TizenSettings.getInstance()

        settings.sdkPath = null

        assertEquals(TizenSdk.defaultFolder(), settings.sdkFolder())
    }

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
