package com.atalgaba.jbwebosstudio.webos.actions

import com.atalgaba.jbwebosstudio.webos.apps.DeviceAppsDialog
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAwareAction

/** Opens the list of apps installed on a device. */
internal class ManageDeviceAppsAction : DumbAwareAction() {
    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(event: AnActionEvent) {
        event.presentation.isEnabledAndVisible = event.project != null
    }

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        DeviceAppsDialog(project).show()
    }
}
