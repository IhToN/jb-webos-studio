package com.atalgaba.jbwebosstudio.tizen.sdk

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.KillableProcessHandler
import com.intellij.execution.process.ProcessHandler
import com.intellij.openapi.Disposable
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.util.net.NetUtils
import java.nio.file.Path

/**
 * Keeps the background service of the Tizen SDK running for the graphical tools.
 *
 * Visual Studio Code starts that service for itself. When none runs, this starts the same script the extension
 * does and initialises the service like the extension, so the tools also work without Visual Studio Code. A
 * service started here is stopped when the IDE closes; one that was already running is left alone.
 *
 * @param initialize makes a started service usable; replaced in tests, which have no real service
 */
@Service(Service.Level.APP)
internal class TizenSdkService(
    private val initialize: (ServiceConnection) -> Unit = { TizenServiceInitializer.initialize(it) },
) : Disposable {
    private var startedService: ProcessHandler? = null

    /**
     * Returns once the service of [sdk] runs, starting it when needed. Blocks, so call it from a background thread.
     *
     * @throws ExecutionException when the service cannot be started or does not come up in time
     */
    @Synchronized
    @Throws(ExecutionException::class)
    fun ensureRunning(sdk: TizenSdk, timeoutMs: Long = START_TIMEOUT_MS) {
        if (sdk.isServiceRunning()) return
        val command = sdk.serviceCommand
            ?: throw ExecutionException(WebOSStudioBundle.message("tizen.service.error.no.launcher"))

        stop()
        // Stopped softly, the service removes its connection file and closes what it opened.
        val service = KillableProcessHandler(commandLine(command, sdk.serviceFolder))
        startedService = service
        service.startNotify()

        val deadline = System.currentTimeMillis() + timeoutMs
        while (!sdk.isServiceRunning()) {
            if (service.isProcessTerminated) {
                throw ExecutionException(WebOSStudioBundle.message("tizen.service.error.exited", service.exitCode ?: -1))
            }
            if (System.currentTimeMillis() > deadline) {
                stop()
                throw ExecutionException(WebOSStudioBundle.message("tizen.service.error.timeout"))
            }
            Thread.sleep(POLL_INTERVAL_MS)
        }
        try {
            sdk.serviceConnection()?.let(initialize)
        } catch (e: ExecutionException) {
            stop()
            throw e
        }
    }

    @Synchronized
    private fun stop() {
        startedService?.destroyProcess()
        startedService = null
    }

    override fun dispose() = stop()

    companion object {
        private const val START_TIMEOUT_MS = 30_000L
        private const val POLL_INTERVAL_MS = 200L

        fun getInstance(): TizenSdkService = service()

        /**
         * The variable that gives the service its port. A service started with it also keeps running when the
         * last tool closes; without it the service stops as soon as no client is connected, and the extension
         * keeps it alive by staying connected. Undocumented, seen in version 10.4.15.
         */
        const val PORT_VARIABLE = "TIZEN_SERVER_PORT"

        /**
         * The service is started the way the extension does it: [command], run from [folder].
         *
         * Started with a port, the service prints its token. Nothing listens to that output, so the token does
         * not reach the IDE log.
         */
        fun commandLine(command: List<Path>, folder: Path?, port: Int = NetUtils.findAvailableSocketPort()): GeneralCommandLine =
            GeneralCommandLine(command.map { it.toString() })
                .withWorkDirectory(folder?.toFile())
                .withEnvironment(PORT_VARIABLE, port.toString())
                .withCharset(Charsets.UTF_8)
    }
}
