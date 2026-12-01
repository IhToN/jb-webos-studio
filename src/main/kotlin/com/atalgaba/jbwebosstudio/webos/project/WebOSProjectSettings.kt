package com.atalgaba.jbwebosstudio.webos.project

import com.atalgaba.jbwebosstudio.webos.actions.AppProperties

/** What the New Project wizard asks about a webOS app; the app folder is the project folder. */
internal data class WebOSProjectSettings(
    val id: String = AppProperties.DEFAULT_ID,
    val title: String = AppProperties.DEFAULT_TITLE,
    val version: String = AppProperties.DEFAULT_VERSION,
) {
    fun toAppProperties(directoryName: String) = AppProperties(directoryName, id, title, version)
}
