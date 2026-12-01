package com.atalgaba.jbwebosstudio.webos.apps

/** An app installed on a device, as printed by `ares-install --listfull`. */
internal data class InstalledApp(
    val id: String,
    val title: String? = null,
    val version: String? = null,
)
