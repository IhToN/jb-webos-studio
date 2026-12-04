package com.atalgaba.jbwebosstudio.tizen.settings

import com.intellij.openapi.util.SystemInfo
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.nio.file.Files
import java.nio.file.Path

class TizenSettingsSectionTest : BasePlatformTestCase() {

    fun `test names the SDK that is used while no folder is set`() {
        val home = Files.createTempDirectory("home")
        val standaloneFolder = createSdk(home.resolve("tizen-studio"))

        val text = TizenSettingsSection.detectedSdkText("", listOf(home.resolve(".tizen-extension-platform"), standaloneFolder))

        assertEquals("Uses the Tizen SDK found in <code>$standaloneFolder</code>.", text)
    }

    fun `test points to the extension of Samsung when no SDK is found`() {
        val home = Files.createTempDirectory("home")

        val text = TizenSettingsSection.detectedSdkText(" ", listOf(home.resolve(".tizen-extension-platform")))

        // A message without parameters is shown as written, so a doubled apostrophe would be seen.
        assertTrue(text.startsWith("No Tizen SDK was found on this computer. Samsung's <a"))
        assertTrue("https://marketplace.visualstudio.com/items?itemName=tizen.vscode-tizen-csharp" in text)
    }

    fun `test says nothing about a folder that was typed`() {
        val home = Files.createTempDirectory("home")

        assertEquals("", TizenSettingsSection.detectedSdkText(home.resolve("elsewhere").toString(), listOf(home)))
    }

    private fun createSdk(folder: Path): Path {
        val tz = if (SystemInfo.isWindows) "tz.exe" else "tz"
        Files.createFile(Files.createDirectories(folder.resolve("tools/tizen-core")).resolve(tz))
        return folder
    }
}
