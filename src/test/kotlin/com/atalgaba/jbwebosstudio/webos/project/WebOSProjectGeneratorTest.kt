package com.atalgaba.jbwebosstudio.webos.project

import com.atalgaba.jbwebosstudio.webos.cli.AresCliDirectory
import com.atalgaba.jbwebosstudio.webos.cli.AresCommand
import com.atalgaba.jbwebosstudio.webos.run.WebOSAppConfigurationType
import com.atalgaba.jbwebosstudio.webos.run.WebOSAppRunConfiguration
import com.atalgaba.jbwebosstudio.webos.settings.WebOSSettings
import com.intellij.execution.RunManager
import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.execution.configurations.runConfigurationType
import com.intellij.notification.Notification
import com.intellij.notification.Notifications
import com.intellij.openapi.extensions.ExtensionPointName
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.DirectoryProjectGenerator
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.nio.file.Files

/**
 * Creates projects with a stand-in CLI, using the Node.js found on this machine; the tests that need it pass
 * without checking anything when there is none.
 */
class WebOSProjectGeneratorTest : BasePlatformTestCase() {
    private val nodePath: String? = PathEnvironmentVariableUtil.findInPath("node")?.absolutePath
    private val notifications = mutableListOf<Notification>()
    private lateinit var projectFolder: VirtualFile

    override fun setUp() {
        super.setUp()
        val folder = Files.createDirectories(Files.createTempDirectory("projects").toRealPath().resolve("my tv app"))
        projectFolder = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(folder)!!
        project.messageBus.connect(testRootDisposable).subscribe(
            Notifications.TOPIC,
            object : Notifications {
                override fun notify(notification: Notification) {
                    notifications += notification
                }
            },
        )
    }

    override fun tearDown() {
        try {
            closeOpenedFiles()
            val runManager = RunManager.getInstance(project)
            runManager.allSettings.forEach(runManager::removeConfiguration)
            WebOSSettings.getInstance().loadState(WebOSSettings.State())
        } finally {
            super.tearDown()
        }
    }

    fun `test is offered in the new project wizard`() {
        val generators = ExtensionPointName<DirectoryProjectGenerator<*>>("com.intellij.directoryProjectGenerator")
            .extensionList
            .filterIsInstance<WebOSProjectGenerator>()

        assertEquals(1, generators.size)
        assertEquals("webOS App", generators.single().name)
    }

    fun `test tells the cli to write into the folder the wizard created`() {
        assertEquals(
            listOf("--overwrite", "--property", "id=com.acme.tv", "--property", "title=Acme TV", "--property", "version=2.0.1", projectFolder.path),
            WebOSProjectGenerator.arguments(projectFolder, WebOSProjectSettings("com.acme.tv", "Acme TV", "2.0.1")),
        )
    }

    fun `test creates the app and a run configuration for it`() {
        if (nodePath == null) return
        useFakeCli(WRITE_APP_INFO)

        WebOSProjectGenerator().generateProject(project, projectFolder, WebOSProjectSettings(), module)

        assertNotNull(projectFolder.findChild("appinfo.json"))
        val configuration = RunManager.getInstance(project)
            .getConfigurationSettingsList(runConfigurationType<WebOSAppConfigurationType>())
            .single().configuration as WebOSAppRunConfiguration
        assertEquals("my tv app", configuration.name)
        assertEquals(projectFolder.path, configuration.appDirectory)
        assertEquals(0, notifications.size)
        PlatformTestUtil.dispatchAllEventsInIdeEventQueue()
        assertEquals(listOf("appinfo.json"), FileEditorManager.getInstance(project).openFiles.map { it.name })
    }

    fun `test says why the app could not be created`() {
        if (nodePath == null) return
        useFakeCli("console.error('ares-generate ERR! [Tips]: Invalid value <id>'); process.exit(255);")

        WebOSProjectGenerator().generateProject(project, projectFolder, WebOSProjectSettings(), module)

        assertEquals("Invalid value <id>", notifications.single().content)
        assertTrue(RunManager.getInstance(project).allSettings.isEmpty())
    }

    fun `test explains a cli that is not configured`() {
        WebOSProjectGenerator().generateProject(project, projectFolder, WebOSProjectSettings(), module)

        assertEquals(1, notifications.size)
        assertTrue(notifications.single().content, notifications.single().content.contains("Settings | Tools | BigScreen Studio"))
    }

    /** The generator opens `appinfo.json` once the IDE is idle; its editor must be released before the test ends. */
    private fun closeOpenedFiles() {
        PlatformTestUtil.dispatchAllEventsInIdeEventQueue()
        val editors = FileEditorManager.getInstance(project)
        editors.openFiles.forEach(editors::closeFile)
    }

    private fun useFakeCli(generateScript: String) {
        val cliPath = Files.createTempDirectory("fake-cli")
        Files.createDirectories(cliPath.resolve("bin"))
        AresCommand.entries.forEach { Files.writeString(AresCliDirectory(cliPath).script(it), "") }
        Files.writeString(AresCliDirectory(cliPath).script(AresCommand.GENERATE), generateScript)
        WebOSSettings.getInstance().nodeInterpreterRefName = nodePath
        WebOSSettings.getInstance().cliPath = cliPath.toString()
    }

    private companion object {
        /** Mimics `ares-generate`: writes `appinfo.json` into the folder given as the last argument. */
        const val WRITE_APP_INFO =
            "const folder = process.argv[process.argv.length - 1];\n" +
                "require('fs').writeFileSync(require('path').join(folder, 'appinfo.json'), '{\"id\": \"com.domain.app\"}');\n"
    }
}
