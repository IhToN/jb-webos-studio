package com.atalgaba.jbwebosstudio.webos.apps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files
import java.nio.file.Path

class AppInfoTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `reads the id and version`() {
        val appDirectory = appDirectoryWith("""{"id": "com.domain.app", "version": "2.1.0", "title": "First App", "main": "index.html"}""")

        assertEquals(AppInfo("com.domain.app", "2.1.0"), AppInfo.read(appDirectory))
    }

    @Test
    fun `uses the webOS default version when there is none`() {
        val appDirectory = appDirectoryWith("""{"id": "com.domain.app"}""")

        assertEquals("1.0.0", AppInfo.read(appDirectory)?.version)
    }

    @Test
    fun `is missing for a folder without appinfo json`() {
        assertNull(AppInfo.read(temporaryFolder.root.toPath()))
    }

    @Test
    fun `is missing when the file is not valid or has no id`() {
        assertNull(AppInfo.read(appDirectoryWith("not json")))
        assertNull(AppInfo.read(appDirectoryWith("""{"version": "1.0.0"}""")))
        assertNull(AppInfo.read(appDirectoryWith("""{"id": " "}""")))
    }

    private fun appDirectoryWith(appInfoContent: String): Path {
        val appDirectory = temporaryFolder.newFolder().toPath()
        Files.writeString(appDirectory.resolve("appinfo.json"), appInfoContent)
        return appDirectory
    }
}
