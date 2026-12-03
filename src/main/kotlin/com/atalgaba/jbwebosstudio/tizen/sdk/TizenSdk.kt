package com.atalgaba.jbwebosstudio.tizen.sdk

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

/**
 * A Tizen SDK as Samsung's "Tizen Extension" for Visual Studio Code installs it.
 *
 * The extension keeps the SDK in `server/sdktools` under the folder the user chose for it, by default
 * [defaultFolder]. The command line tools are in `data/tools` of the SDK.
 */
internal class TizenSdk private constructor(private val root: Path, private val host: SdkHost) {
    private val tools: Path = root.resolve(TOOLS)

    /** The `tz` command, which creates, builds, signs, installs and runs applications. */
    val tz: Path
        get() = tools.resolve(TZ_DIRECTORY).resolve(executableName(TZ_NAME))

    /** The `sdb` command, which lists and connects devices. It is a single file among the tool folders. */
    val sdb: Path
        get() = tools.resolve(executableName(SDB_NAME))

    /** The program of [tool], or `null` when that tool is not installed. On macOS it is an application bundle. */
    fun tool(tool: TizenTool): Path? {
        val name = tool.directoryName
        val program = tools.resolve(name).resolve(if (host == SdkHost.MAC) "$name.app" else executableName(name))
        return program.takeIf { Files.exists(it) }
    }

    /** The folder of the background service of the SDK, next to which the SDK is installed. */
    val serviceFolder: Path?
        get() = root.parent

    /**
     * The command that starts the background service of the SDK, to be run from [serviceFolder], or `null` when
     * the SDK came without the service.
     *
     * Elsewhere it is the launcher script. On Windows the extension does not use that script but starts the
     * bundled Node.js itself, which leaves no command interpreter between the IDE and the service.
     */
    val serviceCommand: List<Path>?
        get() {
            val server = serviceFolder ?: return null
            if (host == SdkHost.WINDOWS) {
                val node = server.resolve("runtime").resolve("node.exe")
                val entry = server.resolve("dist").resolve("index.js")
                if (Files.isRegularFile(node) && Files.isRegularFile(entry)) return listOf(node, entry)
            }
            val launcher = server.resolve(if (host == SdkHost.WINDOWS) "run.cmd" else "run.sh")
            return if (Files.isRegularFile(launcher)) listOf(launcher) else null
        }

    /**
     * The connection the background service of the SDK recorded in `conn.json` next to the SDK, or `null` when
     * there is none. The service removes the file when it stops, but not when it is killed.
     */
    fun serviceConnection(): ServiceConnection? =
        try {
            val json = Json.parseToJsonElement(Files.readString(root.resolveSibling(SERVICE_CONNECTION_FILE))).jsonObject
            val port = json["port"]?.jsonPrimitive?.intOrNull
            val pid = json["pid"]?.jsonPrimitive?.longOrNull
            val token = json["token"]?.jsonPrimitive?.contentOrNull
            if (port != null && pid != null && token != null) ServiceConnection(port, token, pid) else null
        } catch (e: IOException) {
            null
        } catch (e: IllegalArgumentException) {
            // Not JSON, or not the object the service writes.
            null
        }

    /** Whether the background service of the SDK runs; the graphical tools show nothing without it. */
    fun isServiceRunning(isAlive: (Long) -> Boolean = { pid -> ProcessHandle.of(pid).map { it.isAlive }.orElse(false) }): Boolean =
        serviceConnection()?.let { isAlive(it.pid) } == true

    private fun executableName(name: String): String = if (host == SdkHost.WINDOWS) "$name.exe" else name

    companion object {
        private const val TZ_DIRECTORY = "tizen-core"
        private const val TZ_NAME = "tz"
        private const val SDB_NAME = "sdb"
        private const val SERVICE_CONNECTION_FILE = "conn.json"
        private val TOOLS: Path = Path.of("data", "tools")
        private val SDK_IN_EXTENSION_FOLDER: Path = Path.of("server", "sdktools")

        /** Where the Visual Studio Code extension installs the SDK unless the user chooses another folder. */
        fun defaultFolder(userHome: Path = Path.of(System.getProperty("user.home"))): Path =
            userHome.resolve(".tizen-extension-platform")

        /**
         * Finds the SDK in [folder], which is either the SDK itself or the folder the extension keeps it in.
         *
         * @return `null` when neither has the `tz` command
         */
        fun find(folder: Path, host: SdkHost = SdkHost.current()): TizenSdk? =
            sequenceOf(folder, folder.resolve(SDK_IN_EXTENSION_FOLDER))
                .map { TizenSdk(it, host) }
                .firstOrNull { Files.isRegularFile(it.tz) }
    }
}
