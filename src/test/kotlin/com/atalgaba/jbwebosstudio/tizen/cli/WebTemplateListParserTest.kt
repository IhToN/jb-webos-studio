package com.atalgaba.jbwebosstudio.tizen.cli

import org.junit.Assert.assertEquals
import org.junit.Test

class WebTemplateListParserTest {

    @Test
    fun `groups the templates by platform with the newest version first`() {
        val output = """
            tv-samsung-9.0:
              Basic_Empty [web_app]
              jQuery Mobile_NavigationView [web_app]

            tv-samsung-10.0:
              Basic_Empty [web_app]
              Basic_Tizen_Blank [web_app]
        """.trimIndent()

        val templates = WebTemplateListParser.parse(output)

        assertEquals(listOf("tv-samsung-10.0", "tv-samsung-9.0"), templates.keys.toList())
        assertEquals(listOf("Basic_Empty", "Basic_Tizen_Blank"), templates["tv-samsung-10.0"])
        assertEquals(listOf("Basic_Empty", "jQuery Mobile_NavigationView"), templates["tv-samsung-9.0"])
    }

    @Test
    fun `an SDK without a platform has no templates`() {
        assertEquals(emptyMap<String, List<String>>(), WebTemplateListParser.parse("No web template available\n"))
    }
}
