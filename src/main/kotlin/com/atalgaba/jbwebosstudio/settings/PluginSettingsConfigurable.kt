package com.atalgaba.jbwebosstudio.settings

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.atalgaba.jbwebosstudio.tizen.settings.TizenSettingsSection
import com.atalgaba.jbwebosstudio.webos.settings.WebOSSettingsSection
import com.intellij.openapi.options.BoundConfigurable
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.dsl.builder.panel

/** The plugin's page under Settings | Tools. Every supported platform adds its own section to it. */
internal class PluginSettingsConfigurable : BoundConfigurable(WebOSStudioBundle.message("settings.display.name")) {
    override fun createPanel(): DialogPanel = panel {
        WebOSSettingsSection.addTo(this)
        TizenSettingsSection.addTo(this)
    }
}
