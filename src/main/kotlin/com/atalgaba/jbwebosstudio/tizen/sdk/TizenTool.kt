package com.atalgaba.jbwebosstudio.tizen.sdk

/**
 * The graphical tools of the SDK. Each is a program of its own in a folder named after it.
 *
 * They show what the background service of the SDK tells them, so they only work while it runs; see
 * [TizenSdkService].
 */
internal enum class TizenTool(val directoryName: String) {
    PACKAGE_MANAGER("package-manager"),
    CERTIFICATE_MANAGER("certificate-manager"),
    DEVICE_MANAGER("device-manager"),
    EMULATOR_MANAGER("emulator-manager"),
}
