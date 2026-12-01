package com.atalgaba.jbwebosstudio.webos.apps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.FileTime

class AppPackagesTest {
    private val appInfo = AppInfo("com.domain.app", "1.0.0")

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val directory: Path
        get() = temporaryFolder.root.toPath()

    @Test
    fun `finds the package of the app`() {
        val appPackage = createPackage("com.domain.app_1.0.0_all.ipk")

        assertEquals(appPackage, AppPackages.findNewest(directory, appInfo))
    }

    @Test
    fun `ignores packages of other apps and versions`() {
        createPackage("com.domain.other_1.0.0_all.ipk")
        createPackage("com.domain.app_0.9.0_all.ipk")
        createPackage("com.domain.app_1.0.0_all.zip")

        assertNull(AppPackages.findNewest(directory, appInfo))
    }

    @Test
    fun `prefers the most recently built package`() {
        createPackage("com.domain.app_1.0.0_all.ipk", modifiedAtMillis = 1_000)
        val newest = createPackage("com.domain.app_1.0.0_arm.ipk", modifiedAtMillis = 2_000)

        assertEquals(newest, AppPackages.findNewest(directory, appInfo))
    }

    @Test
    fun `finds nothing in a folder that does not exist`() {
        assertNull(AppPackages.findNewest(directory.resolve("missing"), appInfo))
    }

    private fun createPackage(name: String, modifiedAtMillis: Long? = null): Path {
        val file = Files.createFile(directory.resolve(name))
        modifiedAtMillis?.let { Files.setLastModifiedTime(file, FileTime.fromMillis(it)) }
        return file
    }
}
