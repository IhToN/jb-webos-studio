package com.atalgaba.jbwebosstudio.webos.inspect

/** Reads what `ares-inspect` prints. */
internal object InspectorOutput {
    private val APP_INSPECTOR_URL = Regex("Application Debugging - (https?://\\S+)")

    /** Returns the address of the Web Inspector when [text] is the line that announces it, otherwise `null`. */
    fun url(text: String): String? = APP_INSPECTOR_URL.find(text)?.groupValues?.get(1)
}
