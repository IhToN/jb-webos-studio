package com.atalgaba.jbwebosstudio

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class PluginRegistrationTest : BasePlatformTestCase() {

    fun `test actions take their text from the bundle`() {
        val expectedTexts = mapOf(
            "com.atalgaba.jbwebosstudio.actions.GroupedActions" to "BigScreen Studio",
            "webos.ares.generate" to "Create Web App…",
            "webos.ares.package" to "Create Package (.ipk)",
            "webos.ares.install" to "Install Package on Device…",
            "webos.devices.manage" to "webOS Devices…",
        )

        expectedTexts.forEach { (id, text) ->
            val action = ActionManager.getInstance().getAction(id)
            assertNotNull("Action $id is not registered", action)
            assertEquals(text, action.templatePresentation.text)
        }
    }
}
