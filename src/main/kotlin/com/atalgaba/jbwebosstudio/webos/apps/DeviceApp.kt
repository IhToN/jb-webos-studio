package com.atalgaba.jbwebosstudio.webos.apps

/** An app installed on a device and whether it is running there now. */
internal data class DeviceApp(val app: InstalledApp, val running: Boolean) {
    val id: String
        get() = app.id

    /** The title of the app, or its id when it has none. */
    val displayName: String
        get() = app.title ?: app.id
}
