package com.atalgaba.jbwebosstudio.webos.cli

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files
import java.nio.file.Path

class AresCommandLinesTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `runs the command script with node`() {
        val cliPath = Path.of("cli")

        val commandLine = AresCommandLines.create(
            "/usr/bin/node", AresCliDirectory(cliPath), AresCommand.INSTALL, listOf("--device", "tv", "app.ipk"),
        )

        assertEquals("/usr/bin/node", commandLine.exePath)
        assertEquals(
            listOf(cliPath.resolve("bin/ares-install.js").toString(), "--device", "tv", "app.ipk"),
            commandLine.parametersList.list,
        )
    }

    @Test
    fun `keeps arguments with spaces as single arguments`() {
        val appDirectory = "/home/me/my projects/first app"

        val commandLine = AresCommandLines.create(
            "node", AresCliDirectory(Path.of("cli")), AresCommand.GENERATE, listOf("--property", "title=First App", appDirectory),
        )

        assertEquals(listOf("--property", "title=First App", appDirectory), commandLine.parametersList.list.drop(1))
    }

    @Test
    fun `sets the working directory`() {
        val workingDirectory = temporaryFolder.root.toPath()

        val commandLine = AresCommandLines.create(
            "node", AresCliDirectory(Path.of("cli")), AresCommand.PACKAGE, emptyList(), workingDirectory,
        )

        assertEquals(workingDirectory.toFile(), commandLine.workDirectory)
    }

    @Test
    fun `a folder is a CLI directory only when it has every command script`() {
        val cliPath = temporaryFolder.newFolder("cli").toPath()
        val directory = AresCliDirectory(cliPath)
        assertFalse(directory.isValid())

        Files.createDirectories(cliPath.resolve("bin"))
        AresCommand.entries.forEach { Files.createFile(directory.script(it)) }

        assertTrue(directory.isValid())
    }
}
