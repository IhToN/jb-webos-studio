package com.atalgaba.jbwebosstudio.webos.apps

import com.atalgaba.jbwebosstudio.webos.WebOSFiles
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

/** The parts of an app's `appinfo.json` that BigScreen Studio needs. */
@Serializable
internal data class AppInfo(
    val id: String,
    val version: String = DEFAULT_VERSION,
) {
    companion object {
        /** The version webOS assumes when `appinfo.json` has none. */
        const val DEFAULT_VERSION = "1.0.0"

        private val json = Json { ignoreUnknownKeys = true; isLenient = true }

        /** Reads `appinfo.json` from [appDirectory], or returns `null` when it is missing or has no valid app ID. */
        fun read(appDirectory: Path): AppInfo? {
            val appInfo = try {
                json.decodeFromString(serializer(), Files.readString(appDirectory.resolve(WebOSFiles.APP_INFO_FILE_NAME)))
            } catch (e: IOException) {
                return null
            } catch (e: SerializationException) {
                return null
            } catch (e: IllegalArgumentException) {
                return null
            }
            return appInfo.takeIf { it.id.isNotBlank() }
        }
    }
}
