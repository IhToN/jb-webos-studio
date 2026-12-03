package com.atalgaba.jbwebosstudio.tizen.actions

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.ActionPlaces
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.impl.SimpleDataContext
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class TizenAppDeviceActionTest : BasePlatformTestCase() {

    fun `test is offered on the folder of a Tizen app and on its config`() {
        val config = myFixture.addFileToProject("tv/config.xml", TIZEN_CONFIG).virtualFile

        ACTION_IDS.forEach { id ->
            assertTrue(id, isOffered(id, config.parent))
            assertTrue(id, isOffered(id, config))
        }
    }

    fun `test is not offered on other files of the app`() {
        myFixture.addFileToProject("tv/config.xml", TIZEN_CONFIG)
        val page = myFixture.addFileToProject("tv/index.html", "<html></html>").virtualFile

        ACTION_IDS.forEach { id -> assertFalse(id, isOffered(id, page)) }
    }

    fun `test is not offered on a widget that is not a Tizen app`() {
        val config = myFixture.addFileToProject(
            "widget/config.xml",
            """<widget xmlns="http://www.w3.org/ns/widgets" id="http://example.org/widget"/>""",
        ).virtualFile

        ACTION_IDS.forEach { id ->
            assertFalse(id, isOffered(id, config.parent))
            assertFalse(id, isOffered(id, config))
        }
    }

    private fun isOffered(actionId: String, file: VirtualFile): Boolean {
        val action = ActionManager.getInstance().getAction(actionId)
        val context = SimpleDataContext.builder()
            .add(CommonDataKeys.PROJECT, project)
            .add(CommonDataKeys.VIRTUAL_FILE, file)
            .build()
        val event = AnActionEvent.createFromDataContext(ActionPlaces.PROJECT_VIEW_POPUP, null, context)
        action.update(event)
        return event.presentation.isEnabledAndVisible
    }

    private companion object {
        val ACTION_IDS = listOf("tizen.app.uninstall", "tizen.app.inspect")

        const val TIZEN_CONFIG =
            """<widget xmlns="http://www.w3.org/ns/widgets" xmlns:tizen="http://tizen.org/ns/widgets" id="http://example.org/tv"/>"""
    }
}
