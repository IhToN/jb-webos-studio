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
            "tizen.tools" to "Tizen SDK",
            "tizen.tools.packageManager" to "Package Manager",
            "tizen.tools.certificateManager" to "Certificate Manager",
            "tizen.tools.deviceManager" to "Device Manager",
            "tizen.tools.emulatorManager" to "Emulator Manager",
        )

        expectedTexts.forEach { (id, text) ->
            val action = ActionManager.getInstance().getAction(id)
            assertNotNull("Action $id is not registered", action)
            assertEquals(text, action.templatePresentation.text)
        }
    }
}
