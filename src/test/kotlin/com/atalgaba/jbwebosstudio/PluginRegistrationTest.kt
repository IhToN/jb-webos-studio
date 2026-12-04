package com.atalgaba.jbwebosstudio

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.ActionPlaces
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class PluginRegistrationTest : BasePlatformTestCase() {

    fun `test actions take their text from the bundle`() {
        val expectedTexts = mapOf(
            "com.atalgaba.jbwebosstudio.actions.GroupedActions" to "BigScreen Studio",
            "webos.ares.generate" to "Create Web App…",
            "webos.ares.package" to "Create Package (.ipk)",
            "webos.ares.install" to "Install Package on Device…",
            "webos.devices.manage" to "webOS Devices…",
            "webos.tools" to "webOS TV",
            "tizen.tools" to "Tizen TV",
            "tizen.devices.manage" to "Devices…",
            "tizen.tools.packageManager" to "Package Manager",
            "tizen.tools.certificateManager" to "Certificate Manager",
            "tizen.tools.deviceManager" to "Device Manager",
            "tizen.tools.emulatorManager" to "Emulator Manager",
            "tizen.app.inspect" to "Open Web Inspector for Tizen App",
            "tizen.app.uninstall" to "Uninstall Tizen App from Device",
        )

        expectedTexts.forEach { (id, text) ->
            val action = ActionManager.getInstance().getAction(id)
            assertNotNull("Action $id is not registered", action)
            assertEquals(text, action.templatePresentation.text)
        }
    }

    fun `test webos actions drop the platform name inside its tools submenu`() {
        val expectedTexts = mapOf("webos.devices.manage" to "Devices…", "webos.apps.manage" to "Apps on Device…")

        expectedTexts.forEach { (id, text) ->
            val action = ActionManager.getInstance().getAction(id)
            val presentation = action.templatePresentation.clone()
            action.applyTextOverride(ActionPlaces.MAIN_MENU, presentation)
            assertEquals(text, presentation.text)
        }
    }

    fun `test each platform has one submenu in the tools menu`() {
        val toolsMenu = ActionManager.getInstance().getAction("ToolsMenu") as DefaultActionGroup
        val children = toolsMenu.getChildren(null).map { ActionManager.getInstance().getId(it) }

        assertContainsElements(children, "webos.tools", "tizen.tools")
        assertDoesntContain(children, "webos.devices.manage", "webos.apps.manage")
    }

    fun `test the Tizen submenu starts with the Device Manager of the SDK and ends with the device list of the plugin`() {
        val submenu = ActionManager.getInstance().getAction("tizen.tools") as DefaultActionGroup
        val children = submenu.getChildren(null).mapNotNull { ActionManager.getInstance().getId(it) }

        assertEquals("tizen.tools.deviceManager", children.first())
        assertEquals("tizen.devices.manage", children.last())
    }
}
