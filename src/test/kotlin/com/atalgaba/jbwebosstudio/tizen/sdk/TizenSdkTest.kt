package com.atalgaba.jbwebosstudio.tizen.sdk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files
import java.nio.file.Path

class TizenSdkTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `finds the SDK in the folder of the Visual Studio Code extension`() {
        val extensionFolder = temporaryFolder.root.toPath()
        val tz = createFile(extensionFolder.resolve("server/sdktools/data/tools/tizen-core/tz"))

        val sdk = TizenSdk.find(extensionFolder, windows = false)

        assertEquals(tz, sdk?.tz)
    }

    @Test
    fun `finds the SDK when its own folder is given`() {
        val sdkFolder = temporaryFolder.root.toPath()
        val tz = createFile(sdkFolder.resolve("data/tools/tizen-core/tz"))

        val sdk = TizenSdk.find(sdkFolder, windows = false)

        assertEquals(tz, sdk?.tz)
    }

    @Test
    fun `looks for an exe file on Windows`() {
        val sdkFolder = temporaryFolder.root.toPath()
        createFile(sdkFolder.resolve("data/tools/tizen-core/tz"))
        val tz = createFile(sdkFolder.resolve("data/tools/tizen-core/tz.exe"))

        val sdk = TizenSdk.find(sdkFolder, windows = true)

        assertEquals(tz, sdk?.tz)
    }

    @Test
    fun `finds nothing in a folder without the tz command`() {
        val folder = temporaryFolder.root.toPath()
        Files.createDirectories(folder.resolve("data/tools/tizen-core/tz"))

        assertNull(TizenSdk.find(folder, windows = false))
    }

    @Test
    fun `the default folder is the one the extension uses in the user home`() {
        assertEquals(
            Path.of("/home/me/.tizen-extension-platform"),
            TizenSdk.defaultFolder(Path.of("/home/me")),
        )
    }

    private fun createFile(path: Path): Path {
        Files.createDirectories(path.parent)
        return Files.createFile(path)
    }
}
