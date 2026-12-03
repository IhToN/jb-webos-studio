package com.atalgaba.jbwebosstudio.tizen.actions

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.notifications.WebOSNotifier
import com.atalgaba.jbwebosstudio.tizen.cli.TizenCli
import com.atalgaba.jbwebosstudio.tizen.cli.TizenSdkConfigurationException
import com.atalgaba.jbwebosstudio.tizen.sdk.TizenSdk
import com.atalgaba.jbwebosstudio.tizen.sdk.TizenSdkService
import com.atalgaba.jbwebosstudio.tizen.sdk.TizenTool
import com.atalgaba.jbwebosstudio.tizen.sdk.TizenToolCommandLines
import com.intellij.execution.ExecutionException
import com.intellij.ide.BrowserUtil
import com.intellij.notification.NotificationAction
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.project.Project

/**
 * Opens a graphical tool of the Tizen SDK installed on this machine.
 *
 * The tools are Samsung's own programs; the plugin only starts them, and the service of the SDK when they depend
 * on one.
 * When the SDK is missing, the user is pointed to the Visual Studio Code extension that installs it.
 */
internal abstract class OpenTizenToolAction(private val tool: TizenTool) : DumbAwareAction() {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(event: AnActionEvent) {
        event.presentation.isEnabledAndVisible = event.project != null
    }

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val toolName = templatePresentation.text
        // Starting the service of the SDK can take a few seconds.
        object : Task.Backgroundable(project, WebOSStudioBundle.message("tizen.service.progress.title")) {
            override fun run(indicator: ProgressIndicator) = open(project, toolName)
        }.queue()
    }

    private fun open(project: Project, toolName: String) {
        val sdk = try {
            TizenCli.getInstance().sdk()
        } catch (e: TizenSdkConfigurationException) {
            reportMissingSdk(project, e.localizedMessage)
            return
        }
        when (val problem = start(sdk)) {
            null -> Unit
            is Problem.ToolMissing -> WebOSNotifier.error(
                project,
                WebOSStudioBundle.message("tizen.notification.tool.missing.title", toolName),
                WebOSStudioBundle.message("tizen.notification.tool.missing.content"),
            )
            is Problem.StartFailed -> WebOSNotifier.error(
                project,
                WebOSStudioBundle.message("tizen.notification.tool.failed.title", toolName),
                problem.reason,
            )
        }
    }

    private fun start(sdk: TizenSdk): Problem? {
        val program = sdk.tool(tool) ?: return Problem.ToolMissing
        return try {
            if (sdk.hasService) TizenSdkService.getInstance().ensureRunning(sdk)
            TizenToolCommandLines.create(program).createProcess()
            null
        } catch (e: ExecutionException) {
            Problem.StartFailed(e.localizedMessage)
        }
    }

    private fun reportMissingSdk(project: Project, reason: String) {
        WebOSNotifier.error(
            project,
            WebOSStudioBundle.message("tizen.notification.sdk.not.found.title"),
            WebOSStudioBundle.message("tizen.notification.sdk.not.found.hint", reason),
            listOf(
                NotificationAction.createSimple(WebOSStudioBundle.message("tizen.notification.action.get.extension")) {
                    BrowserUtil.browse(TIZEN_EXTENSION_URL)
                },
                WebOSNotifier.configureAction(project),
            ),
        )
    }

    private sealed interface Problem {
        data object ToolMissing : Problem
        class StartFailed(val reason: String) : Problem
    }

    private companion object {
        const val TIZEN_EXTENSION_URL = "https://marketplace.visualstudio.com/items?itemName=tizen.vscode-tizen-csharp"
    }
}

internal class OpenPackageManagerAction : OpenTizenToolAction(TizenTool.PACKAGE_MANAGER)

internal class OpenCertificateManagerAction : OpenTizenToolAction(TizenTool.CERTIFICATE_MANAGER)

internal class OpenDeviceManagerAction : OpenTizenToolAction(TizenTool.DEVICE_MANAGER)

internal class OpenEmulatorManagerAction : OpenTizenToolAction(TizenTool.EMULATOR_MANAGER)
