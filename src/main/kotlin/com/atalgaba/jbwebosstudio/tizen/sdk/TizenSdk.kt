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
 * A Tizen SDK with the `tz` command, however it was installed.
 *
 * Samsung's "Tizen Extension" for Visual Studio Code keeps the SDK in `server/sdktools` under the folder the user
 * chose for it, by default [defaultFolder], with the command line tools in `data/tools` and the background service
 * of the SDK next to it. An SDK installed without an IDE, with Samsung's command line installer or its `tizen-sdk`
 * command, has the tools in `tools` of its folder and comes without that service.
 *
 * @param tools the folder of the command line tools
 * @param serviceFolder the folder of the background service, or `null` when the SDK has none
 */
internal class TizenSdk private constructor(
    private val tools: Path,
    /** The folder of the background service of the SDK, or `null` when the SDK came without it. */
    val serviceFolder: Path?,
    private val host: SdkHost,
) {

    /** The `tz` command, which creates, builds, signs, installs and runs applications. */
    val tz: Path
        get() = tools.resolve(TZ_DIRECTORY).resolve(executableName(TZ_NAME))

    /** The `sdb` command, which lists and connects devices. It is a single file among the tool folders. */
    val sdb: Path
        get() = tools.resolve(executableName(SDB_NAME))

    /** Whether the graphical tools of the SDK need its background service; the ones of a standalone SDK do not. */
    val hasService: Boolean
        get() = serviceFolder != null

    /**
     * The program of [tool], or `null` when that tool is not installed. On macOS it is an application bundle.
     *
     * The SDK of the extension keeps every tool in a tool folder of its name. A standalone SDK keeps each
     * where [TizenTool.standaloneFolder] says.
     */
    fun tool(tool: TizenTool): Path? {
        val name = tool.directoryName
        val program = if (hasService) {
            tools.resolve(name).resolve(programName(name, name))
        } else {
            tools.resolveSibling(tool.standaloneFolder).resolve(programName(name, tool.standaloneLinuxName))
        }
        return program.takeIf { Files.exists(it) }
    }

    private fun programName(name: String, linuxName: String): String =
        when (host) {
            SdkHost.MAC -> "$name.app"
            SdkHost.WINDOWS -> "$name.exe"
            else -> linuxName
        }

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
     * The connection the background service of the SDK recorded in `conn.json` in its folder, or `null` when
     * there is none. The service removes the file when it stops, but not when it is killed.
     */
    fun serviceConnection(): ServiceConnection? =
        try {
            val file = serviceFolder?.resolve(SERVICE_CONNECTION_FILE) ?: return null
            val json = Json.parseToJsonElement(Files.readString(file)).jsonObject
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
        private val SDK_IN_EXTENSION_FOLDER: Path = Path.of("server", "sdktools")
        private val TOOLS_OF_EXTENSION_SDK: Path = Path.of("data", "tools")
        private const val TOOLS_OF_STANDALONE_SDK = "tools"

        /** Where the Visual Studio Code extension installs the SDK unless the user chooses another folder. */
        fun defaultFolder(userHome: Path = userHome()): Path = userHome.resolve(".tizen-extension-platform")

        /**
         * The folders an SDK is looked for in when none is set: the one of the extension first, then the ones
         * Samsung's `tizen-sdk` command and its command line installer install to.
         */
        fun defaultFolders(userHome: Path = userHome()): List<Path> =
            listOf(defaultFolder(userHome), userHome.resolve("tizen-sdk"), userHome.resolve("tizen-studio"))

        /**
         * Finds the SDK in [folder]: the folder the extension keeps its SDK in, that SDK itself, or the folder
         * of an SDK installed without the extension.
         *
         * @return `null` when none of them has the `tz` command
         */
        fun find(folder: Path, host: SdkHost = SdkHost.current()): TizenSdk? {
            val extensionSdk = folder.resolve(SDK_IN_EXTENSION_FOLDER)
            return sequenceOf(
                TizenSdk(extensionSdk.resolve(TOOLS_OF_EXTENSION_SDK), extensionSdk.parent, host),
                TizenSdk(folder.resolve(TOOLS_OF_EXTENSION_SDK), folder.parent, host),
                TizenSdk(folder.resolve(TOOLS_OF_STANDALONE_SDK), null, host),
            ).firstOrNull { Files.isRegularFile(it.tz) }
        }

        private fun userHome(): Path = Path.of(System.getProperty("user.home"))
    }
}
