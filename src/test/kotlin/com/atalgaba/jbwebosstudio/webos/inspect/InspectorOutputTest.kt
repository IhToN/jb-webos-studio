package com.atalgaba.jbwebosstudio.webos.inspect

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InspectorOutputTest {

    @Test
    fun `reads the address ares-inspect announces`() {
        assertEquals(
            "http://localhost:64755/devtools/inspector.html?ws=localhost/devtools/page/com.domain.app",
            InspectorOutput.url(
                "[Info] Set target device : tv\n" +
                    "Application Debugging - http://localhost:64755/devtools/inspector.html?ws=localhost/devtools/page/com.domain.app\n",
            ),
        )
    }

    @Test
    fun `finds no address in other output`() {
        assertNull(InspectorOutput.url("[Info] Set target device : tv\n"))
        assertNull(InspectorOutput.url("ares-inspect ERR! [Tips]: Connection refused http://localhost:1\n"))
    }
}
