package com.atalgaba.jbwebosstudio.tizen.cli

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Path

class TzCommandLinesTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `runs tz with the command name before its arguments`() {
        val tz = Path.of("sdk", "tz")

        val commandLine = TzCommandLines.create(tz, TzCommand.RUN, listOf("--simulator", "--proj-dir", "/apps/hello"))

        assertEquals(tz.toString(), commandLine.exePath)
        assertEquals(listOf("run", "--simulator", "--proj-dir", "/apps/hello"), commandLine.parametersList.list)
    }

    @Test
    fun `keeps arguments with spaces as single arguments`() {
        val projectDirectory = "/home/me/my projects/first app"

        val commandLine = TzCommandLines.create(Path.of("tz"), TzCommand.PACK, listOf("--proj-dir", projectDirectory))

        assertEquals(listOf("pack", "--proj-dir", projectDirectory), commandLine.parametersList.list)
    }

    @Test
    fun `sets the working directory`() {
        val workingDirectory = temporaryFolder.root.toPath()

        val commandLine = TzCommandLines.create(Path.of("tz"), TzCommand.BUILD, emptyList(), workingDirectory)

        assertEquals(workingDirectory.toFile(), commandLine.workDirectory)
    }
}
