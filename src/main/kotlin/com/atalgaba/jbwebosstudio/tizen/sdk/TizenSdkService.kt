package com.atalgaba.jbwebosstudio.tizen.sdk

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.KillableProcessHandler
import com.intellij.execution.process.ProcessHandler
import com.intellij.openapi.Disposable
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import java.nio.file.Path

/**
 * Keeps the background service of the Tizen SDK running for the graphical tools.
 *
 * Visual Studio Code starts that service for itself and stops it when it closes. When none runs, this starts the
 * same script the extension does, so the tools also work without Visual Studio Code. A service started here is
 * stopped when the IDE closes; one that was already running is left alone.
 */
@Service(Service.Level.APP)
internal class TizenSdkService : Disposable {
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
        val launcher = sdk.serviceLauncher
            ?: throw ExecutionException(WebOSStudioBundle.message("tizen.service.error.no.launcher"))

        stop()
        // Stopped softly, the service removes its connection file and closes what it opened.
        val service = KillableProcessHandler(commandLine(launcher))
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

        /** The service is started the way the extension does it: its launcher script, run from its own folder. */
        fun commandLine(launcher: Path): GeneralCommandLine =
            GeneralCommandLine(launcher.toString())
                .withWorkDirectory(launcher.parent?.toFile())
                .withCharset(Charsets.UTF_8)
    }
}
