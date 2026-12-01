package com.atalgaba.jbwebosstudio.webos.actions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppPropertiesTest {

    @Test
    fun `passes each property as its own argument`() {
        val properties = AppProperties("app", "com.domain.app", "First App", "1.0.0")

        assertEquals(
            listOf("--property", "id=com.domain.app", "--property", "title=First App", "--property", "version=1.0.0"),
            properties.toArguments(),
        )
    }

    @Test
    fun `accepts folder names with spaces and hyphens`() {
        assertTrue(AppProperties.isValidDirectoryName("app"))
        assertTrue(AppProperties.isValidDirectoryName("second-app"))
        assertTrue(AppProperties.isValidDirectoryName("my first app"))
    }

    @Test
    fun `rejects folder names that are empty, relative or contain a path separator`() {
        assertFalse(AppProperties.isValidDirectoryName(""))
        assertFalse(AppProperties.isValidDirectoryName("  "))
        assertFalse(AppProperties.isValidDirectoryName(".."))
        assertFalse(AppProperties.isValidDirectoryName("apps/first"))
    }

    @Test
    fun `accepts reverse-domain app ids`() {
        assertTrue(AppProperties.isValidId("com.domain.app"))
        assertTrue(AppProperties.isValidId("com.my-company.app2"))
    }

    @Test
    fun `rejects app ids with uppercase letters, spaces or a leading separator`() {
        assertFalse(AppProperties.isValidId("com.Domain.app"))
        assertFalse(AppProperties.isValidId("com.domain app"))
        assertFalse(AppProperties.isValidId(".com.domain.app"))
        assertFalse(AppProperties.isValidId(""))
    }

    @Test
    fun `accepts only three-part numeric versions`() {
        assertTrue(AppProperties.isValidVersion("1.0.0"))
        assertFalse(AppProperties.isValidVersion("1.0"))
        assertFalse(AppProperties.isValidVersion("1.0.0-beta"))
    }
}
