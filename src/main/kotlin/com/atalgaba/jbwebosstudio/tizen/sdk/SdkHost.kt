package com.atalgaba.jbwebosstudio.tizen.sdk

import com.intellij.openapi.util.SystemInfo

/** The operating system the SDK is installed on, which decides how its programs are named and started. */
internal enum class SdkHost {
    WINDOWS, MAC, LINUX;

    companion object {
        fun current(): SdkHost = when {
            SystemInfo.isWindows -> WINDOWS
            SystemInfo.isMac -> MAC
            else -> LINUX
        }
    }
}
