package com.atalgaba.jbwebosstudio.tizen.cli

import java.nio.file.Path

/** The arguments of the `tz` commands that take an app from its folder to a device or the simulator. */
internal object TzArguments {

    fun build(appDirectory: Path): List<String> = project(appDirectory)

    /**
     * Records [profile] in the project file of the app as the certificate profile that signs its packages.
     * `tz pack` has no option of its own for this.
     */
    fun setSigningProfile(appDirectory: Path, profile: String): List<String> =
        listOf("--signing-profile", profile) + project(appDirectory)

    /** Lists the certificate profiles of the SDK. */
    fun listSigningProfiles(): List<String> = listOf("list")

    /** Creates the signed package in the build folder of the app. */
    fun pack(appDirectory: Path): List<String> = project(appDirectory)

    /** @param serial the device to install on, or `null` for the only connected one */
    fun install(appDirectory: Path, serial: String?): List<String> = device(serial) + project(appDirectory)

    /** @param debug launches the app in debug mode and opens the web inspector */
    fun run(appDirectory: Path, serial: String?, debug: Boolean): List<String> = buildList {
        if (debug) add("--debug-mode")
        addAll(device(serial))
        addAll(project(appDirectory))
    }

    /** The simulator runs the app folder as it is, so the app needs no build or package. */
    fun runInSimulator(appDirectory: Path): List<String> = listOf("--simulator") + project(appDirectory)

    private fun project(appDirectory: Path): List<String> = listOf("--proj-dir", appDirectory.toString())

    private fun device(serial: String?): List<String> = serial?.let { listOf("--serial", it) }.orEmpty()
}
