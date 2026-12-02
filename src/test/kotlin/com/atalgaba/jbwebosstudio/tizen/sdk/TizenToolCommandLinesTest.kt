package com.atalgaba.jbwebosstudio.tizen.sdk

import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.file.Path

class TizenToolCommandLinesTest {

    @Test
    fun `opens the application bundle on macOS`() {
        val bundle = Path.of("sdk", "package-manager", "package-manager.app")

        val commandLine = TizenToolCommandLines.create(bundle, SdkHost.MAC)

        assertEquals("open", commandLine.exePath)
        assertEquals(listOf(bundle.toString()), commandLine.parametersList.list)
    }

    @Test
    fun `runs the executable from its folder elsewhere`() {
        val program = Path.of("sdk", "package-manager", "package-manager")

        val commandLine = TizenToolCommandLines.create(program, SdkHost.LINUX)

        assertEquals(program.toString(), commandLine.exePath)
        assertEquals(program.parent.toFile(), commandLine.workDirectory)
    }
}
