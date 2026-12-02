package com.atalgaba.jbwebosstudio.tizen.actions

import com.atalgaba.jbwebosstudio.tizen.devices.TizenDevicesDialog
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAwareAction

/** Opens the list of devices the Tizen SDK is connected to. */
internal class ManageTizenDevicesAction : DumbAwareAction() {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(event: AnActionEvent) {
        event.presentation.isEnabledAndVisible = event.project != null
    }

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        TizenDevicesDialog(project).show()
    }
}
