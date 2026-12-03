package com.atalgaba.jbwebosstudio.tizen.cli

import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.file.Path

class TzArgumentsTest {
    private val appDirectory = Path.of("apps", "hello")

    @Test
    fun `builds and packs the app folder`() {
        assertEquals(listOf("--proj-dir", appDirectory.toString()), TzArguments.build(appDirectory))
        assertEquals(listOf("--proj-dir", appDirectory.toString()), TzArguments.pack(appDirectory))
    }

    @Test
    fun `installs on the device with the given serial`() {
        assertEquals(
            listOf("--serial", "192.168.1.20:26101", "--proj-dir", appDirectory.toString()),
            TzArguments.install(appDirectory, "192.168.1.20:26101"),
        )
    }

    @Test
    fun `leaves the device to tz when no serial is given`() {
        assertEquals(listOf("--proj-dir", appDirectory.toString()), TzArguments.install(appDirectory, null))
        assertEquals(listOf("--proj-dir", appDirectory.toString()), TzArguments.run(appDirectory, null, debug = false))
    }

    @Test
    fun `launches in debug mode when the web inspector is wanted`() {
        assertEquals(
            listOf("--debug-mode", "--serial", "tv", "--proj-dir", appDirectory.toString()),
            TzArguments.run(appDirectory, "tv", debug = true),
        )
    }

    @Test
    fun `records the certificate profile in the project of the app`() {
        assertEquals(
            listOf("--signing-profile", "tv-samsung", "--proj-dir", appDirectory.toString()),
            TzArguments.setSigningProfile(appDirectory, "tv-samsung"),
        )
    }

    @Test
    fun `creates a web app from a template in a parent folder`() {
        assertEquals(
            listOf(
                "--template", "Basic_Empty", "--project-name", "Hello", "--type", "web",
                "--profile", "tv-samsung-10.0", "--ws-dir", "apps",
            ),
            TzArguments.newWebApp(Path.of("apps"), "Hello", "Basic_Empty", "tv-samsung-10.0"),
        )
    }

    @Test
    fun `starts the app folder in the simulator`() {
        assertEquals(
            listOf("--simulator", "--proj-dir", appDirectory.toString()),
            TzArguments.runInSimulator(appDirectory),
        )
    }

    @Test
    fun `uninstalls the app of the folder from the device with the given serial`() {
        assertEquals(
            listOf("--serial", "192.168.1.20:26101", "--proj-dir", appDirectory.toString()),
            TzArguments.uninstall(appDirectory, "192.168.1.20:26101"),
        )
        assertEquals(listOf("--proj-dir", appDirectory.toString()), TzArguments.uninstall(appDirectory, null))
    }
}
