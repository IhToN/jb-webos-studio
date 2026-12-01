package com.atalgaba.jbwebosstudio.webos.cli

import com.intellij.execution.process.ProcessOutput
import org.junit.Assert.assertEquals
import org.junit.Test

class AresOutputTest {

    @Test
    fun `gives the reason without the cli prefix`() {
        val output = ProcessOutput("", "ares-setup-device ERR! [Tips]: The specified value already exists <DEVICE_NAME> : tv2\n", 255, false, false)

        assertEquals("The specified value already exists <DEVICE_NAME> : tv2", AresOutput.errorMessage(output))
    }

    @Test
    fun `keeps every reason and drops the informational lines`() {
        val output = ProcessOutput(
            "[Info] Set target device : emulator\n",
            "ares-install ERR! [syscall failure]: connect ECONNREFUSED 127.0.0.1:6622\n" +
                "ares-install ERR! [Tips]: Connection refused. Please check the device IP address or the port number\n",
            255, false, false,
        )

        assertEquals(
            "connect ECONNREFUSED 127.0.0.1:6622\nConnection refused. Please check the device IP address or the port number",
            AresOutput.errorMessage(output),
        )
    }

    @Test
    fun `falls back to everything printed when the cli gives no reason`() {
        val output = ProcessOutput("partial output\n", "node: something broke\n", 1, false, false)

        assertEquals("node: something broke\npartial output", AresOutput.errorMessage(output))
    }
}
