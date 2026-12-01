package com.atalgaba.jbwebosstudio.webos.devices

import com.atalgaba.jbwebosstudio.webos.cli.AresCliDirectory
import com.atalgaba.jbwebosstudio.webos.cli.AresCommand
import com.atalgaba.jbwebosstudio.webos.settings.WebOSSettings
import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.nio.file.Files
import java.nio.file.Path

/**
 * Runs the device commands against a stand-in CLI that records its arguments, using the Node.js found on this
 * machine; the tests pass without checking anything when there is none.
 */
class DeviceManagerTest : BasePlatformTestCase() {
    private val nodePath: String? = PathEnvironmentVariableUtil.findInPath("node")?.absolutePath
    private lateinit var cliPath: Path
    private lateinit var argumentsFile: Path

    override fun setUp() {
        super.setUp()
        if (nodePath == null) return
        cliPath = Files.createTempDirectory("fake-cli")
        argumentsFile = cliPath.resolve("arguments.json")
        Files.createDirectories(cliPath.resolve("bin"))
        AresCommand.entries.forEach { Files.writeString(AresCliDirectory(cliPath).script(it), "") }
        WebOSSettings.getInstance().nodeInterpreterRefName = nodePath
        WebOSSettings.getInstance().cliPath = cliPath.toString()
    }

    override fun tearDown() {
        try {
            WebOSSettings.getInstance().loadState(WebOSSettings.State())
        } finally {
            super.tearDown()
        }
    }

    fun `test adds a device with its connection details`() {
        if (nodePath == null) return
        script(AresCommand.SETUP_DEVICE, RECORD_ARGUMENTS)

        DeviceManager.getInstance().add(DeviceSettings("living room", "192.168.0.10", 9922, "prisoner", "Living room TV"))

        assertEquals(
            """["--add","living room","--info","host=192.168.0.10","--info","port=9922","--info","username=prisoner","--info","description=Living room TV"]""",
            recordedArguments(),
        )
    }

    fun `test changes a device by its name`() {
        if (nodePath == null) return
        script(AresCommand.SETUP_DEVICE, RECORD_ARGUMENTS)

        DeviceManager.getInstance().modify(DeviceSettings("tv", "192.168.0.99"))

        assertTrue(recordedArguments().startsWith("""["--modify","tv","--info","host=192.168.0.99""""))
    }

    fun `test removes a device and sets the default one`() {
        if (nodePath == null) return
        script(AresCommand.SETUP_DEVICE, RECORD_ARGUMENTS)

        DeviceManager.getInstance().remove("tv")
        assertEquals("""["--remove","tv"]""", recordedArguments())

        DeviceManager.getInstance().setDefault("living room")
        assertEquals("""["--default","living room"]""", recordedArguments())
    }

    fun `test reports why the cli refused`() {
        if (nodePath == null) return
        script(
            AresCommand.SETUP_DEVICE,
            "console.error('ares-setup-device ERR! [Tips]: Cannot remove the device <emulator>'); process.exit(255);",
        )

        try {
            DeviceManager.getInstance().remove("emulator")
            fail("Expected an ExecutionException")
        } catch (expected: ExecutionException) {
            assertEquals("Cannot remove the device <emulator>", expected.message)
        }
    }

    fun `test types the passphrase once the cli asks for it`() {
        if (nodePath == null) return
        script(AresCommand.NOVACOM, ASK_PASSPHRASE_LIKE_THE_CLI)

        DeviceManager.getInstance().fetchKey("tv", "ABC123")

        assertEquals("""{"arguments":["--device","tv","--getkey"],"passphrase":"ABC123"}""", recordedArguments())
    }

    private fun script(command: AresCommand, body: String) {
        val prelude = "const record = value => require('fs').writeFileSync(${quoted(argumentsFile)}, JSON.stringify(value));\n"
        Files.writeString(AresCliDirectory(cliPath).script(command), prelude + body)
    }

    private fun recordedArguments(): String = Files.readString(argumentsFile)

    private fun quoted(path: Path): String = "'" + path.toString().replace("\\", "\\\\") + "'"

    private companion object {
        const val RECORD_ARGUMENTS = "record(process.argv.slice(2));"

        /**
         * Mimics `ares-novacom --getkey`: input typed before the question is thrown away, the question has no line
         * break, and the command ends once it is answered.
         */
        const val ASK_PASSPHRASE_LIKE_THE_CLI =
            "process.stdin.on('data', () => {});\n" +
                "setTimeout(() => {\n" +
                "  process.stdin.setEncoding('utf8');\n" +
                "  process.stdout.write('input passphrase:');\n" +
                "  process.stdin.on('data', text => {\n" +
                "    record({arguments: process.argv.slice(2), passphrase: text.toString().trim()});\n" +
                "    process.exit(0);\n" +
                "  });\n" +
                "}, 300);\n"
    }
}
