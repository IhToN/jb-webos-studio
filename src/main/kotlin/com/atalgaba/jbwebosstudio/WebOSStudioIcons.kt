package com.atalgaba.jbwebosstudio

import com.intellij.openapi.util.IconLoader
import javax.swing.Icon

internal object WebOSStudioIcons {
    @JvmField
    val WebOS: Icon = IconLoader.getIcon("/icons/wOS.svg", WebOSStudioIcons::class.java)

    @JvmField
    val Tizen: Icon = IconLoader.getIcon("/icons/tizen.svg", WebOSStudioIcons::class.java)
}
