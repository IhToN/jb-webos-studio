package com.atalgaba.jbwebosstudio.tizen.run

import com.intellij.execution.RunManager
import com.intellij.execution.actions.ConfigurationContext
import com.intellij.execution.configurations.RuntimeConfigurationError
import com.intellij.execution.configurations.runConfigurationType
import com.intellij.openapi.project.DumbService
import com.intellij.openapi.util.JDOMUtil
import com.intellij.psi.PsiElement
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.jdom.Element
import java.nio.file.Files
import java.nio.file.Path

class TizenAppRunConfigurationTest : BasePlatformTestCase() {

    fun `test runs on a device without the web inspector unless told otherwise`() {
        val configuration = createConfiguration()

        assertFalse(configuration.runInSimulator)
        assertFalse(configuration.openWebInspector)
    }

    fun `test blank values are stored as not set`() {
        val configuration = createConfiguration()

        configuration.appDirectory = "  "
        configuration.deviceSerial = ""
        configuration.signingProfile = " "

        assertNull(configuration.appDirectory)
        assertNull(configuration.deviceSerial)
        assertNull(configuration.signingProfile)
    }

    fun `test keeps its settings when saved and loaded`() {
        val saved = createConfiguration().apply {
            appDirectory = "/projects/app"
            deviceSerial = " 192.168.1.20:26101 "
            signingProfile = " tv-samsung "
            openWebInspector = true
            runInSimulator = true
        }
        val element = Element("configuration")
        saved.writeExternal(element)

        val loaded = createConfiguration()
        loaded.readExternal(JDOMUtil.load(JDOMUtil.write(element)))

        assertEquals("/projects/app", loaded.appDirectory)
        assertEquals("192.168.1.20:26101", loaded.deviceSerial)
        assertEquals("tv-samsung", loaded.signingProfile)
        assertTrue(loaded.openWebInspector)
        assertTrue(loaded.runInSimulator)
    }

    fun `test is invalid without an app folder`() {
        assertInvalid(createConfiguration())
    }

    fun `test is invalid when the folder has no config xml`() {
        val configuration = createConfiguration().apply { appDirectory = Files.createTempDirectory("empty").toString() }

        assertInvalid(configuration)
    }

    fun `test is invalid when config xml is not of a Tizen app`() {
        val directory = Files.createTempDirectory("widget")
        Files.writeString(directory.resolve("config.xml"), """<widget xmlns="http://www.w3.org/ns/widgets"/>""")

        assertInvalid(createConfiguration().apply { appDirectory = directory.toString() })
    }

    fun `test is valid for a folder with a Tizen config xml`() {
        val appDirectory = createAppDirectory()
        val configuration = createConfiguration().apply { this.appDirectory = appDirectory.toString() }

        configuration.checkConfiguration()

        assertEquals(appDirectory, configuration.requireAppDirectory())
    }

    fun `test can be edited and run while the ide is indexing`() {
        assertTrue(DumbService.isDumbAware(createConfiguration().type))
    }

    fun `test is named after the app folder`() {
        val appDirectory = createAppDirectory()
        val configuration = createConfiguration().apply { this.appDirectory = appDirectory.toString() }

        assertEquals(appDirectory.fileName.toString(), configuration.suggestedName())
    }

    fun `test can be created from an app folder`() {
        val config = myFixture.addFileToProject("first-app/config.xml", TIZEN_CONFIG)

        val configuration = createFromContext(config.containingDirectory)

        assertNotNull(configuration)
        assertEquals(config.virtualFile.parent.path, configuration!!.appDirectory)
        assertEquals("first-app", configuration.name)
    }

    fun `test can be created from config xml`() {
        val config = myFixture.addFileToProject("first-app/config.xml", TIZEN_CONFIG)

        assertEquals(config.virtualFile.parent.path, createFromContext(config)?.appDirectory)
    }

    fun `test is not offered for other files or widgets`() {
        val file = myFixture.addFileToProject("other/index.html", "")
        val widget = myFixture.addFileToProject("widget/config.xml", """<widget xmlns="http://www.w3.org/ns/widgets"/>""")

        assertNull(createFromContext(file))
        assertNull(createFromContext(file.containingDirectory))
        assertNull(createFromContext(widget))
        assertNull(createFromContext(widget.containingDirectory))
    }

    private fun createConfiguration(): TizenAppRunConfiguration =
        RunManager.getInstance(project)
            .createConfiguration("app", runConfigurationType<TizenAppConfigurationType>())
            .configuration as TizenAppRunConfiguration

    private fun createFromContext(element: PsiElement): TizenAppRunConfiguration? =
        TizenAppRunConfigurationProducer()
            .createConfigurationFromContext(ConfigurationContext(element))
            ?.configuration as? TizenAppRunConfiguration

    private fun createAppDirectory(): Path {
        val appDirectory = Files.createTempDirectory("app")
        Files.writeString(appDirectory.resolve("config.xml"), TIZEN_CONFIG)
        return appDirectory
    }

    private fun assertInvalid(configuration: TizenAppRunConfiguration) {
        try {
            configuration.checkConfiguration()
            fail("Expected a RuntimeConfigurationError")
        } catch (expected: RuntimeConfigurationError) {
            // The configuration is incomplete, as the test set it up.
        }
    }

    private companion object {
        const val TIZEN_CONFIG =
            """<widget xmlns="http://www.w3.org/ns/widgets" xmlns:tizen="http://tizen.org/ns/widgets" id="http://domain/app"/>"""
    }
}
