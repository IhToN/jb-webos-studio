package com.atalgaba.jbwebosstudio.notifications

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.settings.PluginSettingsConfigurable
import com.intellij.notification.Notification
import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationType
import com.intellij.openapi.options.ShowSettingsUtil
import com.intellij.openapi.project.Project
import org.jetbrains.annotations.Nls

internal object WebOSNotifier {
    private const val GROUP_ID = "webOSStudio.BalloonGroup"

    fun warning(project: Project, title: @Nls String, content: @Nls String) {
        Notification(GROUP_ID, title, content, NotificationType.WARNING).notify(project)
    }

    fun error(project: Project, title: @Nls String, content: @Nls String, actions: List<NotificationAction> = emptyList()) {
        val notification = Notification(GROUP_ID, title, content, NotificationType.ERROR)
        actions.forEach(notification::addAction)
        notification.notify(project)
    }

    /** An action that opens the plugin's settings page. */
    fun configureAction(project: Project): NotificationAction =
        NotificationAction.createSimpleExpiring(WebOSStudioBundle.message("notification.action.configure")) {
            ShowSettingsUtil.getInstance().showSettingsDialog(project, PluginSettingsConfigurable::class.java)
        }

    /** Reports a problem the user fixes in Settings, and offers to open them. */
    fun configurationError(project: Project, content: @Nls String) {
        Notification(
            GROUP_ID,
            WebOSStudioBundle.message("notification.cli.not.configured.title"),
            content,
            NotificationType.ERROR,
        ).addAction(configureAction(project)).notify(project)
    }
}
