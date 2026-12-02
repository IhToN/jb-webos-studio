package com.atalgaba.jbwebosstudio.tizen.sdk

import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.intellij.execution.ExecutionException
import java.io.IOException
import java.net.ConnectException
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

/**
 * Tells a freshly started service where its SDK is, the way Samsung's Visual Studio Code extension does after
 * starting it. Until then the service answers the graphical tools with errors.
 *
 * This is an undocumented call of the service (seen in version 10.4.15). `restoreOnly` limits it to finding the
 * installed SDK: nothing is downloaded or installed. If a later SDK changes the call, starting the service fails
 * with the error below and the tools need Visual Studio Code again.
 */
internal object TizenServiceInitializer {
    private const val PATH = "/api/v1/sdk-init"
    private val CONNECT_TIMEOUT: Duration = Duration.ofSeconds(5)
    private const val CONNECT_ATTEMPTS = 5
    private const val CONNECT_RETRY_DELAY_MS = 300L
    private val REQUEST_TIMEOUT: Duration = Duration.ofSeconds(60)

    @Throws(ExecutionException::class)
    fun initialize(connection: ServiceConnection, host: SdkHost = SdkHost.current()) {
        val request = HttpRequest.newBuilder(URI("http", null, "127.0.0.1", connection.port, PATH, null, null))
            .timeout(REQUEST_TIMEOUT)
            .header("Authorization", "Bearer ${connection.token}")
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(requestBody(host)))
            .build()
        val client = HttpClient.newBuilder()
            // The default asks to upgrade to HTTP/2, and the service answers any upgrade that is not a WebSocket
            // with "405 Method Not Allowed".
            .version(HttpClient.Version.HTTP_1_1)
            // The service is on this machine, so a proxy must not get the request.
            .proxy(HttpClient.Builder.NO_PROXY)
            .connectTimeout(CONNECT_TIMEOUT)
            .build()
        val status = try {
            send(client, request)
        } catch (e: IOException) {
            throw ExecutionException(WebOSStudioBundle.message("tizen.service.error.init", reason(e)), e)
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            throw ExecutionException(WebOSStudioBundle.message("tizen.service.error.init", reason(e)), e)
        }
        if (status != 200) {
            throw ExecutionException(WebOSStudioBundle.message("tizen.service.error.init", "HTTP $status"))
        }
    }

    /** A service that has only just recorded its connection may not accept requests yet, so a refusal is retried. */
    private fun send(client: HttpClient, request: HttpRequest): Int {
        var attempt = 1
        while (true) {
            try {
                return client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode()
            } catch (e: ConnectException) {
                if (attempt++ >= CONNECT_ATTEMPTS) throw e
                Thread.sleep(CONNECT_RETRY_DELAY_MS)
            }
        }
    }

    /** Some connection errors carry no message. */
    private fun reason(e: Exception): String = e.localizedMessage ?: e.javaClass.simpleName

    /** The service rejects a platform other than its own, named the way Node.js names it. */
    fun requestBody(host: SdkHost): String {
        val platform = when (host) {
            SdkHost.WINDOWS -> "win32"
            SdkHost.MAC -> "darwin"
            SdkHost.LINUX -> "linux"
        }
        return """{"platform":"$platform","restoreOnly":true}"""
    }
}
