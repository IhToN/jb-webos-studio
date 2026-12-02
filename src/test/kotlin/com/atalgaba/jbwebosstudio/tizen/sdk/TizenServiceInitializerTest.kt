package com.atalgaba.jbwebosstudio.tizen.sdk

import com.intellij.execution.ExecutionException
import com.sun.net.httpserver.HttpServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.net.InetAddress
import java.net.InetSocketAddress

/** Calls a stand-in service: a local HTTP server that records the request and answers with a chosen status. */
class TizenServiceInitializerTest {
    private lateinit var server: HttpServer
    private var status = 200
    private val requests = mutableListOf<String>()

    @Before
    fun startServer() {
        server = HttpServer.create(InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0)
        server.createContext("/") { exchange ->
            val body = String(exchange.requestBody.readAllBytes(), Charsets.UTF_8)
            requests += "${exchange.requestMethod} ${exchange.requestURI} ${exchange.requestHeaders.getFirst("Authorization")} $body"
            // The real service refuses a request that asks for an upgrade, as an HTTP/2 capable client does.
            val refused = exchange.requestHeaders.containsKey("Upgrade")
            exchange.sendResponseHeaders(if (refused) 405 else status, -1)
            exchange.close()
        }
        server.start()
    }

    @After
    fun stopServer() = server.stop(0)

    @Test
    fun `asks the service to find its SDK without installing anything`() {
        TizenServiceInitializer.initialize(connection(), SdkHost.MAC)

        assertEquals(
            listOf("""POST /api/v1/sdk-init Bearer secret {"platform":"darwin","restoreOnly":true}"""),
            requests,
        )
    }

    @Test
    fun `names the platform the way the service expects`() {
        assertEquals("""{"platform":"win32","restoreOnly":true}""", TizenServiceInitializer.requestBody(SdkHost.WINDOWS))
        assertEquals("""{"platform":"linux","restoreOnly":true}""", TizenServiceInitializer.requestBody(SdkHost.LINUX))
    }

    @Test
    fun `fails when the service refuses the call`() {
        status = 500

        assertFails { TizenServiceInitializer.initialize(connection(), SdkHost.MAC) }
    }

    @Test
    fun `fails when nothing listens on the port`() {
        val port = server.address.port
        server.stop(0)

        assertFails { TizenServiceInitializer.initialize(ServiceConnection(port, "secret", 1), SdkHost.MAC) }
    }

    private fun connection() = ServiceConnection(server.address.port, "secret", 1)

    private fun assertFails(call: () -> Unit) {
        try {
            call()
            fail("Expected an ExecutionException")
        } catch (expected: ExecutionException) {
            // The service did not accept the call, as the test set it up.
        }
    }
}
