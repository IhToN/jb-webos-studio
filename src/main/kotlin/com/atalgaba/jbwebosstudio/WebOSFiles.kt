package com.atalgaba.jbwebosstudio

import com.intellij.openapi.vfs.VirtualFile

/** Recognises the files and folders webOS Studio actions apply to. */
internal object WebOSFiles {
    const val APP_INFO_FILE_NAME = "appinfo.json"
    private const val PACKAGE_EXTENSION = "ipk"

    fun isAppDirectory(file: VirtualFile): Boolean =
        file.isValid && file.isDirectory && file.findChild(APP_INFO_FILE_NAME) != null

    fun isPackageFile(file: VirtualFile): Boolean =
        file.isValid && !file.isDirectory && file.extension.equals(PACKAGE_EXTENSION, ignoreCase = true)
}
