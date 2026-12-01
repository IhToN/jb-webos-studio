package com.atalgaba.jbwebosstudio.webos.settings

import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.RoamingType
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service

/**
 * The webOS settings of the plugin, kept for the whole IDE.
 *
 * Both values are paths on this machine, so they are not shared through Settings Sync.
 * The state name and option names match the ones used before 0.2.0 to keep existing settings.
 */
@Service(Service.Level.APP)
@State(
    name = "com.atalgaba.jbwebosstudio.settings.AppSettingsState",
    storages = [Storage("WebOSStudioSettingsPlugin.xml", roamingType = RoamingType.DISABLED)],
)
internal class WebOSSettings : SimplePersistentStateComponent<WebOSSettings.State>(State()) {

    class State : BaseState() {
        var aresCliPath by string()
        var nodeExePath by string()
    }

    /** Folder of the installed `@webos-tools/cli` package. */
    var cliPath: String?
        get() = state.aresCliPath
        set(value) {
            state.aresCliPath = value?.trim()?.ifEmpty { null }
        }

    /** Reference name of the Node.js interpreter, or `null` to use the project one. */
    var nodeInterpreterRefName: String?
        get() = state.nodeExePath
        set(value) {
            state.nodeExePath = value?.ifEmpty { null }
        }

    companion object {
        fun getInstance(): WebOSSettings = service()
    }
}
