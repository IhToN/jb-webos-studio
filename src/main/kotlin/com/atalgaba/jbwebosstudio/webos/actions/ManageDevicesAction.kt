package com.atalgaba.jbwebosstudio.webos.actions

import com.atalgaba.jbwebosstudio.webos.devices.DevicesDialog
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAwareAction

/** Opens the list of devices registered in the CLI. */
internal class ManageDevicesAction : DumbAwareAction() {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(event: AnActionEvent) {
        event.presentation.isEnabledAndVisible = event.project != null
    }

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        DevicesDialog(project).show()
    }
}
