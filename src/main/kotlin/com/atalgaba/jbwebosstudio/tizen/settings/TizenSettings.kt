package com.atalgaba.jbwebosstudio.tizen.settings

import com.atalgaba.jbwebosstudio.tizen.sdk.TizenSdk
import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.RoamingType
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import java.nio.file.InvalidPathException
import java.nio.file.Path

/**
 * The Tizen settings of the plugin, kept for the whole IDE.
 *
 * The value is a path on this machine, so it is not shared through Settings Sync.
 */
@Service(Service.Level.APP)
@State(
    name = "com.atalgaba.jbwebosstudio.tizen.TizenSettings",
    storages = [Storage("BigScreenStudioTizen.xml", roamingType = RoamingType.DISABLED)],
)
internal class TizenSettings : SimplePersistentStateComponent<TizenSettings.State>(State()) {

    class State : BaseState() {
        var sdkPath by string()
    }

    /** Folder of the Tizen SDK, or `null` to use the one found in the folders Samsung's tools install to. */
    var sdkPath: String?
        get() = state.sdkPath
        set(value) {
            state.sdkPath = value?.trim()?.ifEmpty { null }
        }

    /**
     * The folder to look for the SDK in: the configured one, or when none is set the first default folder that
     * has an SDK. Without any SDK it is the folder of the Visual Studio Code extension.
     */
    fun sdkFolder(defaultFolders: List<Path> = TizenSdk.defaultFolders()): Path? {
        val configuredPath = sdkPath
            ?: return defaultFolders.firstOrNull { TizenSdk.find(it) != null } ?: defaultFolders.firstOrNull()
        return try {
            Path.of(configuredPath)
        } catch (e: InvalidPathException) {
            null
        }
    }

    companion object {
        fun getInstance(): TizenSettings = service()
    }
}
