package com.atalgaba.jbwebosstudio.webos.schema

import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.jetbrains.jsonSchema.impl.inspections.JsonSchemaComplianceInspection

class AppInfoSchemaTest : BasePlatformTestCase() {

    override fun setUp() {
        super.setUp()
        myFixture.enableInspections(JsonSchemaComplianceInspection())
    }

    fun `test applies to appinfo json files only`() {
        val provider = AppInfoSchemaProvider()

        assertTrue(provider.isAvailable(myFixture.configureByText("appinfo.json", "{}").virtualFile))
        assertFalse(provider.isAvailable(myFixture.configureByText("package.json", "{}").virtualFile))
    }

    fun `test finds the bundled schema`() {
        assertNotNull(AppInfoSchemaProvider().schemaFile)
    }

    fun `test accepts the app the cli generates`() {
        assertEquals(emptyList<String>(), problems(GENERATED_APP))
    }

    fun `test reports a version that is not three numbers`() {
        assertEquals(1, problems(GENERATED_APP.replace("\"1.0.0\"", "\"1.0\"")).size)
    }

    fun `test reports a missing mandatory property`() {
        val problems = problems("""{"id": "com.domain.app", "title": "App", "type": "web", "main": "index.html", "icon": "icon.png"}""")

        assertEquals(1, problems.size)
        assertTrue(problems.single(), problems.single().contains("version"))
    }

    fun `test reports an app id in a reserved domain`() {
        assertEquals(1, problems(GENERATED_APP.replace("com.domain.app", "com.webos.app.mine")).size)
    }

    fun `test reports an unknown app type and resolution`() {
        val app = GENERATED_APP.replace("\"web\"", "\"native\"").replace("\"icon.png\"", "\"icon.png\", \"resolution\": \"3840x2160\"")

        assertEquals(2, problems(app).size)
    }

    fun `test completes the property names`() {
        myFixture.configureByText("appinfo.json", "{\"<caret>\"}")

        myFixture.completeBasic()

        val names = myFixture.lookupElementStrings.orEmpty()
        assertTrue(names.toString(), names.containsAll(listOf("id", "version", "resolution")))
    }

    /** Returns the descriptions of the problems the schema reports in an `appinfo.json` with this [content]. */
    private fun problems(content: String): List<String> {
        myFixture.configureByText("appinfo.json", content)
        return myFixture.doHighlighting(HighlightSeverity.WARNING).mapNotNull { it.description }
    }

    private companion object {
        /** What `ares-generate` of `@webos-tools/cli` 3.2.6 writes for the basic template. */
        const val GENERATED_APP = """{
  "id": "com.domain.app",
  "version": "1.0.0",
  "vendor": "My Company",
  "type": "web",
  "main": "index.html",
  "title": "new app",
  "icon": "icon.png"
}"""
    }
}
