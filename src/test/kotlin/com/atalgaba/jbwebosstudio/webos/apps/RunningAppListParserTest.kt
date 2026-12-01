package com.atalgaba.jbwebosstudio.webos.apps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RunningAppListParserTest {

    @Test
    fun `parses the output of ares-launch --running`() {
        assertEquals(setOf("com.domain.app", "com.other.app"), RunningAppListParser.parse("com.domain.app\ncom.other.app\n"))
    }

    @Test
    fun `drops the display number`() {
        assertEquals(setOf("com.domain.app"), RunningAppListParser.parse("com.domain.app - display 0\r\n"))
    }

    @Test
    fun `ignores lines that are not an app id`() {
        assertTrue(RunningAppListParser.parse("").isEmpty())
        assertTrue(RunningAppListParser.parse("ares-launch ERR! [Tips]: Connection refused").isEmpty())
    }
}
