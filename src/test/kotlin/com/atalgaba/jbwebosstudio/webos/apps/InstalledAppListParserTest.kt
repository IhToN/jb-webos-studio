package com.atalgaba.jbwebosstudio.webos.apps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InstalledAppListParserTest {

    @Test
    fun `parses the output of ares-install --listfull`() {
        assertEquals(
            listOf(
                InstalledApp("com.domain.app", "First App", "1.2.0"),
                InstalledApp("com.other.app", "Other", "0.0.1"),
            ),
            InstalledAppListParser.parse(LIST_FULL_OUTPUT),
        )
    }

    @Test
    fun `ignores the values of nested objects`() {
        val output = "id : com.domain.app\nwindowGroup\n-title : Nested\n-id : nested.id\ntitle : First App"

        assertEquals(listOf(InstalledApp("com.domain.app", "First App")), InstalledAppListParser.parse(output))
    }

    @Test
    fun `keeps an app that has no title or version`() {
        assertEquals(listOf(InstalledApp("com.domain.app")), InstalledAppListParser.parse("id : com.domain.app\ntitle : "))
    }

    @Test
    fun `reads windows line endings`() {
        val output = "id : com.domain.app\r\nversion : 1.0.0\r\n"

        assertEquals(listOf(InstalledApp("com.domain.app", version = "1.0.0")), InstalledAppListParser.parse(output))
    }

    @Test
    fun `returns no apps for output without a list`() {
        assertTrue(InstalledAppListParser.parse("").isEmpty())
        assertTrue(InstalledAppListParser.parse("title : Lost\nares-install ERR! [Tips]: Connection refused").isEmpty())
    }

    private companion object {
        /** Built with the formatter of `@webos-tools/cli` 3.2.6. */
        val LIST_FULL_OUTPUT = """
            id : com.domain.app
            version : 1.2.0
            type : web
            title : First App
            vendor : My Company
            folderPath : /media/developer/apps/usr/palm/applications/com.domain.app
            removable : true
            mimeTypes
            -mime : a
            nested
            -a : 1

            id : com.other.app
            version : 0.0.1
            title : Other
        """.trimIndent()
    }
}
