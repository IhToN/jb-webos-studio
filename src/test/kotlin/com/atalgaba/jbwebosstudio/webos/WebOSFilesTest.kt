package com.atalgaba.jbwebosstudio.webos

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class WebOSFilesTest : BasePlatformTestCase() {

    fun `test a folder with appinfo json is an app directory`() {
        val appInfo = myFixture.addFileToProject("app/appinfo.json", "{}").virtualFile

        assertTrue(WebOSFiles.isAppDirectory(appInfo.parent))
        assertFalse(WebOSFiles.isAppDirectory(appInfo))
    }

    fun `test a folder without appinfo json is not an app directory`() {
        val file = myFixture.addFileToProject("other/index.html", "").virtualFile

        assertFalse(WebOSFiles.isAppDirectory(file.parent))
    }

    fun `test only ipk files are package files`() {
        val ipk = myFixture.addFileToProject("com.domain.app_1.0.0_all.ipk", "").virtualFile
        val upperCase = myFixture.addFileToProject("APP.IPK", "").virtualFile
        val other = myFixture.addFileToProject("app.zip", "").virtualFile

        assertTrue(WebOSFiles.isPackageFile(ipk))
        assertTrue(WebOSFiles.isPackageFile(upperCase))
        assertFalse(WebOSFiles.isPackageFile(other))
        assertFalse(WebOSFiles.isPackageFile(ipk.parent))
    }
}
