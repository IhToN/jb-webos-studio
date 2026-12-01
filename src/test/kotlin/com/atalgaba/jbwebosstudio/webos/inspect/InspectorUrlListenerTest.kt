package com.atalgaba.jbwebosstudio.webos.inspect

import com.intellij.execution.process.NopProcessHandler
import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessOutputTypes
import org.junit.Assert.assertEquals
import org.junit.Test

class InspectorUrlListenerTest {
    private val opened = mutableListOf<String>()
    private val listener = InspectorUrlListener(opened::add)

    @Test
    fun `opens the address once the whole line has arrived`() {
        print("[Info] Set target device : tv\nApplication Debugging - http://local")
        assertEquals(emptyList<String>(), opened)

        print("host:64755/devtools/inspector.html\n")

        assertEquals(listOf("http://localhost:64755/devtools/inspector.html"), opened)
    }

    @Test
    fun `opens the address only once`() {
        print("Application Debugging - http://localhost:1/a\n")
        print("Application Debugging - http://localhost:2/b\n")

        assertEquals(listOf("http://localhost:1/a"), opened)
    }

    @Test
    fun `opens nothing for other output`() {
        print("Launched application com.domain.app\n")

        assertEquals(emptyList<String>(), opened)
    }

    private fun print(text: String) {
        listener.onTextAvailable(ProcessEvent(NopProcessHandler(), text), ProcessOutputTypes.STDOUT)
    }
}
