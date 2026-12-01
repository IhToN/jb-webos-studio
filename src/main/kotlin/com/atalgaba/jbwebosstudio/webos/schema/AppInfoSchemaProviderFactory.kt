package com.atalgaba.jbwebosstudio.webos.schema

import com.atalgaba.jbwebosstudio.webos.WebOSFiles
import com.atalgaba.jbwebosstudio.WebOSStudioBundle
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.jetbrains.jsonSchema.extension.JsonSchemaFileProvider
import com.jetbrains.jsonSchema.extension.JsonSchemaProviderFactory
import com.jetbrains.jsonSchema.extension.SchemaType

/** Gives every `appinfo.json` file completion, documentation and validation from the bundled schema. */
internal class AppInfoSchemaProviderFactory : JsonSchemaProviderFactory {
    override fun getProviders(project: Project): List<JsonSchemaFileProvider> = listOf(AppInfoSchemaProvider())
}

internal class AppInfoSchemaProvider : JsonSchemaFileProvider {
    override fun isAvailable(file: VirtualFile): Boolean = file.name == WebOSFiles.APP_INFO_FILE_NAME

    override fun getName(): String = WebOSStudioBundle.message("schema.appinfo.name")

    override fun getSchemaFile(): VirtualFile? =
        JsonSchemaProviderFactory.getResourceFile(AppInfoSchemaProvider::class.java, SCHEMA_PATH)

    override fun getSchemaType(): SchemaType = SchemaType.embeddedSchema

    private companion object {
        const val SCHEMA_PATH = "/schemas/appinfo.schema.json"
    }
}
