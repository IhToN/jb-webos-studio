package com.atalgaba.jbwebosstudio.tizen.project

import com.atalgaba.jbwebosstudio.tizen.run.TizenAppConfigurationType
import com.atalgaba.jbwebosstudio.tizen.run.TizenAppRunConfiguration
import com.atalgaba.jbwebosstudio.tizen.settings.TizenSettings
import com.intellij.execution.RunManager
import com.intellij.execution.configurations.runConfigurationType
import com.intellij.notification.Notification
import com.intellij.notification.Notifications
import com.intellij.openapi.extensions.ExtensionPointName
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.util.SystemInfo
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.DirectoryProjectGenerator
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermissions

/**
 * Creates projects with a stand-in SDK whose `tz` is a shell script; the tests that run it are skipped on
 * Windows, which cannot.
 */
class TizenProjectGeneratorTest : BasePlatformTestCase() {
    private val notifications = mutableListOf<Notification>()
    private val settings = TizenProjectSettings("Hello", "tv-samsung-10.0", "Basic_Empty")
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
            PlatformTestUtil.dispatchAllEventsInIdeEventQueue()
            val editors = FileEditorManager.getInstance(project)
            editors.openFiles.forEach(editors::closeFile)
            val runManager = RunManager.getInstance(project)
            runManager.allSettings.forEach(runManager::removeConfiguration)
            TizenSettings.getInstance().loadState(TizenSettings.State())
        } finally {
            super.tearDown()
        }
    }

    fun `test is offered in the new project wizard`() {
        val generators = ExtensionPointName<DirectoryProjectGenerator<*>>("com.intellij.directoryProjectGenerator")
            .extensionList
            .filterIsInstance<TizenProjectGenerator>()

        assertEquals("Tizen TV App", generators.single().name)
    }

    fun `test copies the app the SDK creates into the project folder and adds a run configuration`() {
        if (SystemInfo.isWindows) return
        useFakeSdk(CREATE_APP)

        TizenProjectGenerator().generateProject(project, projectFolder, settings, module)

        assertEquals(
            "new --template Basic_Empty --project-name Hello --type web --profile tv-samsung-10.0",
            String(projectFolder.findChild("arguments")!!.contentsToByteArray()).trim(),
        )
        assertNotNull(projectFolder.findChild("config.xml"))
        val configuration = RunManager.getInstance(project)
            .getConfigurationSettingsList(runConfigurationType<TizenAppConfigurationType>())
            .single().configuration as TizenAppRunConfiguration
        assertEquals("my tv app", configuration.name)
        assertEquals(projectFolder.path, configuration.appDirectory)
        assertEmpty(notifications)
        PlatformTestUtil.dispatchAllEventsInIdeEventQueue()
        assertEquals(listOf("config.xml"), FileEditorManager.getInstance(project).openFiles.map { it.name })
    }

    fun `test says why the app could not be created`() {
        if (SystemInfo.isWindows) return
        useFakeSdk("echo 'tz: error: failed to fetch template' >&2\nexit 1\n")

        TizenProjectGenerator().generateProject(project, projectFolder, settings, module)

        assertEquals("tz: error: failed to fetch template", notifications.single().content)
        assertTrue(RunManager.getInstance(project).allSettings.isEmpty())
    }

    fun `test explains a missing SDK`() {
        TizenSettings.getInstance().sdkPath = Files.createTempDirectory("not-an-sdk").toString()

        TizenProjectGenerator().generateProject(project, projectFolder, settings, module)

        assertTrue(notifications.single().content.contains("No Tizen SDK"))
    }

    private fun useFakeSdk(script: String) {
        val sdkFolder = Files.createTempDirectory("fake-tizen-sdk")
        val tz = Files.createDirectories(sdkFolder.resolve("data/tools/tizen-core")).resolve("tz")
        Files.writeString(tz, "#!/bin/sh\n$script")
        Files.setPosixFilePermissions(tz, PosixFilePermissions.fromString("rwxr-xr-x"))
        TizenSettings.getInstance().sdkPath = sdkFolder.toString()
    }

    private companion object {
        /**
         * Like `tz new`: creates a folder named after the app in the folder given last, with a `config.xml`. It
         * also records its other arguments there, so the test can see them.
         */
        const val CREATE_APP = "for last; do :; done\n" +
            "mkdir \"\$last/Hello\" || exit 1\n" +
            "echo '<widget xmlns:tizen=\"http://tizen.org/ns/widgets\"/>' > \"\$last/Hello/config.xml\"\n" +
            "echo \"\$*\" | sed \"s# --ws-dir \$last##\" > \"\$last/Hello/arguments\"\n"
    }
}
