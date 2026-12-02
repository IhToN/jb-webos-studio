package com.atalgaba.jbwebosstudio.tizen.project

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

        assertNotNull(peer.validate())
    }

    fun `test app names have only letters and digits`() {
        assertTrue(TizenProjectSettings.isValidName("TizenApp2"))
        assertFalse(TizenProjectSettings.isValidName("my app"))
        assertFalse(TizenProjectSettings.isValidName("2fast"))
        assertFalse(TizenProjectSettings.isValidName(""))
    }

    private fun createPeer(templates: Map<String, List<String>>): TizenProjectGeneratorPeer {
        val peer = TizenProjectGeneratorPeer { templates }
        // The templates are shown on the UI thread after they were loaded in the background.
        val deadline = System.currentTimeMillis() + 10_000
        while (peer.isBackgroundJobRunning && System.currentTimeMillis() < deadline) {
            PlatformTestUtil.dispatchAllEventsInIdeEventQueue()
            Thread.sleep(20)
        }
        return peer
    }
}
