package com.atalgaba.jbwebosstudio.webos.run

import com.intellij.execution.RunManager
import com.intellij.execution.actions.ConfigurationContext
import com.intellij.execution.configurations.RuntimeConfigurationError
import com.intellij.execution.configurations.runConfigurationType
import com.intellij.openapi.util.JDOMUtil
import com.intellij.psi.PsiElement
import com.intellij.openapi.project.DumbService
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.jdom.Element
import java.nio.file.Files
import java.nio.file.Path

class WebOSAppRunConfigurationTest : BasePlatformTestCase() {

    fun `test launches after installing unless told otherwise`() {
        assertTrue(createConfiguration().launchAfterInstall)
    }

    fun `test does not open the web inspector unless told to`() {
        assertFalse(createConfiguration().inspectAfterLaunch)
    }

    fun `test blank values are stored as not set`() {
        val configuration = createConfiguration()

        configuration.appDirectory = "  "
        configuration.deviceName = ""

        assertNull(configuration.appDirectory)
        assertNull(configuration.deviceName)
    }

    fun `test keeps its settings when saved and loaded`() {
        val saved = createConfiguration().apply {
            appDirectory = "/projects/app"
            deviceName = "tv"
            launchAfterInstall = false
            inspectAfterLaunch = true
            runInSimulator = true
            simulatorVersion = " 24 "
            simulatorDirectory = "/sdk/simulators"
        }
        val element = Element("configuration")
        saved.writeExternal(element)

        val loaded = createConfiguration()
        loaded.readExternal(JDOMUtil.load(JDOMUtil.write(element)))

        assertEquals("/projects/app", loaded.appDirectory)
        assertEquals("tv", loaded.deviceName)
        assertFalse(loaded.launchAfterInstall)
        assertTrue(loaded.inspectAfterLaunch)
        assertTrue(loaded.runInSimulator)
        assertEquals("24", loaded.simulatorVersion)
        assertEquals("/sdk/simulators", loaded.simulatorDirectory)
    }

    fun `test is invalid without an app folder`() {
        assertInvalid(createConfiguration())
    }

    fun `test is invalid when the folder has no appinfo json`() {
        val configuration = createConfiguration().apply { appDirectory = Files.createTempDirectory("empty").toString() }

        assertInvalid(configuration)
    }

    fun `test is valid for a folder with an app id`() {
        val configuration = createConfiguration().apply { appDirectory = createAppDirectory().toString() }

        configuration.checkConfiguration()

        assertEquals("com.domain.app", configuration.requireApp().second.id)
    }

    fun `test can be edited and run while the ide is indexing`() {
        assertTrue(DumbService.isDumbAware(createConfiguration().type))
    }

    fun `test runs on a device unless told otherwise`() {
        assertFalse(createConfiguration().runInSimulator)
    }

    fun `test is invalid for the simulator without a webos tv version`() {
        val configuration = createConfiguration().apply {
            appDirectory = createAppDirectory().toString()
            runInSimulator = true
        }

        assertInvalid(configuration)

        configuration.simulatorVersion = "24"
        configuration.checkConfiguration()
    }

    fun `test is named after the app folder`() {
        val appDirectory = createAppDirectory()
        val configuration = createConfiguration().apply { this.appDirectory = appDirectory.toString() }

        assertEquals(appDirectory.fileName.toString(), configuration.suggestedName())
    }

    fun `test can be created from an app folder`() {
        val appInfo = myFixture.addFileToProject("first-app/appinfo.json", """{"id": "com.domain.app"}""")

        val configuration = createFromContext(appInfo.containingDirectory)

        assertNotNull(configuration)
        assertEquals(appInfo.virtualFile.parent.path, configuration!!.appDirectory)
        assertEquals("first-app", configuration.name)
    }

    fun `test can be created from appinfo json`() {
        val appInfo = myFixture.addFileToProject("first-app/appinfo.json", """{"id": "com.domain.app"}""")

        assertEquals(appInfo.virtualFile.parent.path, createFromContext(appInfo)?.appDirectory)
    }

    fun `test is not offered for other files`() {
        val file = myFixture.addFileToProject("other/index.html", "")

        assertNull(createFromContext(file))
        assertNull(createFromContext(file.containingDirectory))
    }

    private fun createConfiguration(): WebOSAppRunConfiguration =
        RunManager.getInstance(project)
            .createConfiguration("app", runConfigurationType<WebOSAppConfigurationType>())
            .configuration as WebOSAppRunConfiguration

    private fun createFromContext(element: PsiElement): WebOSAppRunConfiguration? =
        WebOSAppRunConfigurationProducer()
            .createConfigurationFromContext(ConfigurationContext(element))
            ?.configuration as? WebOSAppRunConfiguration

    private fun createAppDirectory(): Path {
        val appDirectory = Files.createTempDirectory("app")
        Files.writeString(appDirectory.resolve("appinfo.json"), """{"id": "com.domain.app", "version": "1.0.0"}""")
        return appDirectory
    }

    private fun assertInvalid(configuration: WebOSAppRunConfiguration) {
        try {
            configuration.checkConfiguration()
            fail("Expected a RuntimeConfigurationError")
        } catch (expected: RuntimeConfigurationError) {
            // The configuration is incomplete, as the test set it up.
        }
    }
}
