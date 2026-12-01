package com.atalgaba.jbwebosstudio.webos.devices

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.intellij.openapi.ui.DialogPanel
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.dsl.builder.COLUMNS_MEDIUM
import com.intellij.ui.dsl.builder.COLUMNS_TINY
import com.intellij.ui.dsl.builder.bindText
import com.intellij.ui.dsl.builder.columns
import com.intellij.ui.dsl.builder.panel
import java.awt.Component

/**
 * Asks for the connection details of a device.
 *
 * @param existing the device to change, or `null` to register a new one
 * @param takenNames names a new device cannot use
 */
internal class DeviceFormDialog(
    parent: Component,
    private val existing: DeviceSettings?,
    private val takenNames: Set<String>,
) : DialogWrapper(parent, false) {
    private var name = existing?.name.orEmpty()
    private var host = existing?.host.orEmpty()
    private var port = (existing?.port ?: DeviceSettings.DEFAULT_PORT).toString()
    private var username = existing?.username ?: DeviceSettings.DEFAULT_USERNAME
    private var description = existing?.description.orEmpty()

    val settings: DeviceSettings
        get() = DeviceSettings(name.trim(), host.trim(), port.trim().toInt(), username.trim(), description.trim())

    init {
        title = WebOSStudioBundle.message(if (existing == null) "dialog.device.add.title" else "dialog.device.edit.title")
        init()
    }

    override fun createCenterPanel(): DialogPanel = panel {
        row(WebOSStudioBundle.message("dialog.device.name.label")) {
            textField()
                .columns(COLUMNS_MEDIUM)
                .bindText(::name)
                .enabled(existing == null)
                .also { if (existing == null) it.focused() }
                .validationOnApply { validateName(it.text.trim())?.let(::error) }
        }
        row(WebOSStudioBundle.message("dialog.device.host.label")) {
            textField()
                .columns(COLUMNS_MEDIUM)
                .bindText(::host)
                .also { if (existing != null) it.focused() }
                .validationOnApply {
                    if (it.text.isNotBlank()) null else error(WebOSStudioBundle.message("dialog.device.host.empty"))
                }
        }
        row(WebOSStudioBundle.message("dialog.device.port.label")) {
            textField()
                .columns(COLUMNS_TINY)
                .bindText(::port)
                .validationOnApply {
                    if (DeviceSettings.isValidPort(it.text.trim())) null
                    else error(WebOSStudioBundle.message("dialog.device.port.invalid"))
                }
        }
        row(WebOSStudioBundle.message("dialog.device.username.label")) {
            textField()
                .columns(COLUMNS_MEDIUM)
                .bindText(::username)
                .validationOnApply {
                    if (it.text.isNotBlank()) null else error(WebOSStudioBundle.message("dialog.device.username.empty"))
                }
        }
        row(WebOSStudioBundle.message("dialog.device.description.label")) {
            textField()
                .columns(COLUMNS_MEDIUM)
                .bindText(::description)
        }
    }

    private fun validateName(name: String): String? = when {
        existing != null -> null
        !DeviceSettings.isValidName(name) -> WebOSStudioBundle.message("dialog.device.name.invalid")
        name in takenNames -> WebOSStudioBundle.message("dialog.device.name.taken", name)
        else -> null
    }
}
