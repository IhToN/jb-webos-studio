package com.atalgaba.jbwebosstudio.tizen.cli

import org.junit.Assert.assertEquals
import org.junit.Test

class SigningProfileListParserTest {

    @Test
    fun `reads the profile names and skips their certificates`() {
        val output = """
            Current Active Profile: tv-samsung

            tv-samsung
              Author      : /keys/author.p12
              Distributor : /keys/distributor.p12
              Distributor2: 

            emulator only
              Author      : /keys/test.p12
              Distributor : /sdk/tizen-distributor-signer.p12
              Distributor2: 
        """.trimIndent()

        assertEquals(listOf("tv-samsung", "emulator only"), SigningProfileListParser.parse(output))
    }

    @Test
    fun `finds no profiles in empty output`() {
        assertEquals(emptyList<String>(), SigningProfileListParser.parse("\n"))
    }
}
