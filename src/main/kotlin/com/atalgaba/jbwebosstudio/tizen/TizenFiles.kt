package com.atalgaba.jbwebosstudio.tizen

import com.intellij.openapi.vfs.VirtualFile
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

/** Recognises the files and folders the Tizen actions apply to. */
internal object TizenFiles {
    const val CONFIG_FILE_NAME = "config.xml"

    /** `config.xml` is the manifest of any W3C widget; a Tizen one declares this namespace. */
    private const val TIZEN_NAMESPACE = "http://tizen.org/ns/widgets"

    fun isAppDirectory(file: VirtualFile): Boolean =
        file.isValid && file.isDirectory && file.findChild(CONFIG_FILE_NAME)?.let(::isTizenConfig) == true

    fun isAppDirectory(directory: Path): Boolean {
        val config = directory.resolve(CONFIG_FILE_NAME)
        return try {
            Files.isRegularFile(config) && TIZEN_NAMESPACE in Files.readString(config)
        } catch (e: IOException) {
            false
        }
    }

    fun isTizenConfig(file: VirtualFile): Boolean =
        try {
            file.isValid && !file.isDirectory && file.name == CONFIG_FILE_NAME &&
                TIZEN_NAMESPACE in String(file.contentsToByteArray(), Charsets.UTF_8)
        } catch (e: IOException) {
            false
        }
}
