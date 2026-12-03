package com.atalgaba.jbwebosstudio.tizen.sdk

import java.nio.file.Path

/**
 * The graphical tools of the SDK.
 *
 * In the SDK of the Visual Studio Code extension each is a program in a tool folder named after it, and shows what
 * the background service of the SDK tells it, so it only works while that service runs; see [TizenSdkService].
 *
 * An SDK installed without the extension has older tools of the same names. They work on their own, and each is
 * in a folder of its own choosing.
 *
 * @param directoryName the name of the tool, and of its folder in the SDK of the extension
 * @param standaloneFolder the folder of the tool in an SDK installed without the extension, from the SDK folder
 * @param standaloneLinuxName the file name of the tool on Linux in such an SDK
 */
internal enum class TizenTool(
    val directoryName: String,
    val standaloneFolder: Path,
    val standaloneLinuxName: String = directoryName,
) {
    PACKAGE_MANAGER("package-manager", Path.of("package-manager"), "package-manager.bin"),
    CERTIFICATE_MANAGER("certificate-manager", Path.of("tools", "certificate-manager")),
    DEVICE_MANAGER("device-manager", Path.of("tools", "device-manager", "bin")),
    EMULATOR_MANAGER("emulator-manager", Path.of("tools", "emulator", "bin")),
}
