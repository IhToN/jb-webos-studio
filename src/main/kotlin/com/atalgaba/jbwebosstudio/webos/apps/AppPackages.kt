package com.atalgaba.jbwebosstudio.webos.apps

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.getLastModifiedTime
import kotlin.io.path.isRegularFile
import kotlin.io.path.name

/** Locates the `.ipk` files `ares-package` creates. */
internal object AppPackages {

    /**
     * Returns the newest package of [appInfo] in [directory], or `null` when there is none.
     *
     * `ares-package` names its output `<id>_<version>_<architecture>.ipk`; the architecture is `all` for web apps.
     */
    fun findNewest(directory: Path, appInfo: AppInfo): Path? {
        val prefix = "${appInfo.id}_${appInfo.version}_"
        return try {
            Files.list(directory).use { files ->
                files
                    .filter { it.isRegularFile() && it.extension == "ipk" && it.name.startsWith(prefix) }
                    .max(Comparator.comparing { it.getLastModifiedTime() })
                    .orElse(null)
            }
        } catch (e: IOException) {
            null
        }
    }
}
