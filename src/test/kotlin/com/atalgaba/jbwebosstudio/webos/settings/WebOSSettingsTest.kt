package com.atalgaba.jbwebosstudio.webos.settings

import com.atalgaba.jbwebosstudio.settings.PluginSettingsConfigurable
import com.intellij.openapi.util.JDOMUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.util.xmlb.XmlSerializer

class WebOSSettingsTest : BasePlatformTestCase() {

    override fun tearDown() {
        try {
            WebOSSettings.getInstance().loadState(WebOSSettings.State())
        } finally {
            super.tearDown()
        }
    }

    fun `test reads settings saved by versions before 0_2_0`() {
        val saved = JDOMUtil.load(
            """
            <component name="com.atalgaba.jbwebosstudio.settings.AppSettingsState">
              <option name="aresCliPath" value="/opt/webos-cli" />
              <option name="nodeExePath" value="/usr/bin/node" />
            </component>
            """.trimIndent()
        )

        val state = XmlSerializer.deserialize(saved, WebOSSettings.State::class.java)

        assertEquals("/opt/webos-cli", state.aresCliPath)
        assertEquals("/usr/bin/node", state.nodeExePath)
    }

    fun `test blank paths are stored as not set`() {
        val settings = WebOSSettings.getInstance()

        settings.cliPath = "   "
        settings.nodeInterpreterRefName = ""

        assertNull(settings.cliPath)
        assertNull(settings.nodeInterpreterRefName)
    }

    fun `test settings page shows and applies the CLI folder`() {
        val settings = WebOSSettings.getInstance()
        settings.cliPath = "/opt/webos-cli"
        val configurable = PluginSettingsConfigurable()
        try {
            configurable.createComponent()
            configurable.reset()
            assertFalse(configurable.isModified)

            settings.cliPath = "/somewhere/else"
            assertTrue(configurable.isModified)
            configurable.apply()

            assertEquals("/opt/webos-cli", settings.cliPath)
        } finally {
            configurable.disposeUIResources()
        }
    }
}
