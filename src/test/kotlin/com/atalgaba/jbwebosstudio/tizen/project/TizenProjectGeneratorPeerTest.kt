package com.atalgaba.jbwebosstudio.tizen.project

import com.atalgaba.jbwebosstudio.tizen.cli.TizenSdkConfigurationException
import com.intellij.execution.ExecutionException
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class TizenProjectGeneratorPeerTest : BasePlatformTestCase() {

    fun `test offers the newest platform and its first template once the SDK has answered`() {
        val peer = createPeer(mapOf("tv-samsung-10.0" to listOf("Basic_Empty", "Basic_Tizen_Blank"), "tv-samsung-9.0" to listOf("Caph")))

        assertNull(peer.validate())
        assertEquals(TizenProjectSettings("TizenApp", "tv-samsung-10.0", "Basic_Empty"), peer.settings)
        assertFalse(peer.isBackgroundJobRunning)
    }

    fun `test cannot create anything when the SDK has no templates`() {
        val peer = createPeer(emptyMap())

        assertEquals(
            "No web app templates were found. Install a TV version with the Package Manager of the Tizen SDK.",
            peer.validate()?.message,
        )
    }

    fun `test says that the SDK was not found instead of that it has no templates`() {
        val peer = createPeer { throw TizenSdkConfigurationException("No Tizen SDK with the tz command was found in '/sdk'.") }

        assertEquals("No Tizen SDK with the tz command was found in '/sdk'.", peer.validate()?.message)
        assertFalse(peer.isBackgroundJobRunning)
    }

    fun `test says why the SDK could not list its templates`() {
        val peer = createPeer { throw ExecutionException("tz: error: broken") }

        assertEquals("The Tizen SDK could not list its templates: tz: error: broken", peer.validate()?.message)
    }

    fun `test app names have only letters and digits`() {
        assertTrue(TizenProjectSettings.isValidName("TizenApp2"))
        assertFalse(TizenProjectSettings.isValidName("my app"))
        assertFalse(TizenProjectSettings.isValidName("2fast"))
        assertFalse(TizenProjectSettings.isValidName(""))
    }

    private fun createPeer(templates: Map<String, List<String>>): TizenProjectGeneratorPeer = createPeer { templates }

    private fun createPeer(loadTemplates: () -> Map<String, List<String>>): TizenProjectGeneratorPeer {
        val peer = TizenProjectGeneratorPeer(loadTemplates)
        // The templates are shown on the UI thread after they were loaded in the background.
        val deadline = System.currentTimeMillis() + 10_000
        while (peer.isBackgroundJobRunning && System.currentTimeMillis() < deadline) {
            PlatformTestUtil.dispatchAllEventsInIdeEventQueue()
            Thread.sleep(20)
        }
        return peer
    }
}
