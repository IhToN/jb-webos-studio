package com.atalgaba.jbwebosstudio.cli

import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessListener
import com.intellij.openapi.util.Key
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.junit.Assume.assumeNotNull
import java.util.Collections

/** Runs small scripts with the Node.js found on this machine; the tests are skipped when there is none. */
class AresStepsProcessHandlerTest : BasePlatformTestCase() {
    private lateinit var nodePath: String

    override fun setUp() {
        super.setUp()
        val node = PathEnvironmentVariableUtil.findInPath("node")
        assumeNotNull(node)
        nodePath = node!!.absolutePath
    }

    fun `test runs every step in order`() {
        val result = run(nodeStep("First", "console.log('one')"), nodeStep("Second", "console.log('two')"))

        assertEquals(0, result.exitCode)
        assertEquals(listOf("First", "one", "Second", "two"), result.lines)
    }

    fun `test stops at the first failing step and reports its exit code`() {
        val result = run(nodeStep("First", "process.exit(3)"), nodeStep("Second", "console.log('two')"))

        assertEquals(3, result.exitCode)
        assertEquals(listOf("First"), result.lines)
    }

    fun `test reports a step that cannot be started`() {
        val unstartable = AresStep("Install") { throw ExecutionException("No package was created") }

        val result = run(unstartable, nodeStep("Launch", "console.log('launched')"))

        assertTrue(result.exitCode != 0)
        assertEquals(listOf("Install", "No package was created"), result.lines)
    }

    fun `test creates a command line only when its step starts`() {
        val created = Collections.synchronizedList(mutableListOf<String>())
        val first = AresStep("First") {
            created += "first"
            nodeCommandLine("process.exit(1)")
        }
        val second = AresStep("Second") {
            created += "second"
            nodeCommandLine("")
        }

        run(first, second)

        assertEquals(listOf("first"), created)
    }

    private fun nodeStep(title: String, script: String) = AresStep(title) { nodeCommandLine(script) }

    private fun nodeCommandLine(script: String) = GeneralCommandLine(nodePath, "-e", script)

    private fun run(vararg steps: AresStep): Result {
        val lines = Collections.synchronizedList(mutableListOf<String>())
        val handler = AresStepsProcessHandler(steps.toList())
        handler.addProcessListener(object : ProcessListener {
            override fun onTextAvailable(event: ProcessEvent, outputType: Key<*>) {
                event.text.lines().filter { it.isNotBlank() }.forEach { lines += it.trim() }
            }
        })
        handler.startNotify()
        assertTrue("The steps did not finish in time", handler.waitFor(TIMEOUT_MS))
        return Result(handler.exitCode ?: -1, lines.toList())
    }

    private class Result(val exitCode: Int, val lines: List<String>)

    private companion object {
        const val TIMEOUT_MS = 30_000L
    }
}
