package com.atalgaba.jbwebosstudio.webos.project

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.UIUtil

class WebOSProjectGeneratorPeerTest : BasePlatformTestCase() {
    private lateinit var peer: WebOSProjectGeneratorPeer
    private lateinit var fields: List<JBTextField>

    override fun setUp() {
        super.setUp()
        peer = WebOSProjectGeneratorPeer()
        fields = UIUtil.findComponentsOfType(peer.component, JBTextField::class.java)
    }

    fun `test starts with valid default values`() {
        assertEquals(WebOSProjectSettings("com.domain.app", "New App", "1.0.0"), peer.settings)
        assertNull(peer.validate())
    }

    fun `test returns what was typed without surrounding spaces`() {
        type(" com.acme.tv ", " Acme TV ", " 2.0.1 ")

        assertEquals(WebOSProjectSettings("com.acme.tv", "Acme TV", "2.0.1"), peer.settings)
    }

    fun `test rejects an invalid app id, an empty title and an incomplete version`() {
        type("Com Acme", "Acme TV", "1.0.0")
        assertSame(fields[0], peer.validate()!!.component)

        type("com.acme.tv", " ", "1.0.0")
        assertSame(fields[1], peer.validate()!!.component)

        type("com.acme.tv", "Acme TV", "1.0")
        assertSame(fields[2], peer.validate()!!.component)
    }

    fun `test tells the wizard when the values become invalid`() {
        val states = mutableListOf<Boolean>()
        peer.addSettingsListener(states::add)

        fields[2].text = "1"

        assertEquals(false, states.last())
    }

    private fun type(id: String, title: String, version: String) {
        fields[0].text = id
        fields[1].text = title
        fields[2].text = version
    }
}
