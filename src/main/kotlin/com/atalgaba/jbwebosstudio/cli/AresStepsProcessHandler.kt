package com.atalgaba.jbwebosstudio.cli

import com.intellij.execution.ExecutionException
import com.intellij.execution.process.ColoredProcessHandler
import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessHandler
import com.intellij.execution.process.ProcessListener
import com.intellij.execution.process.ProcessOutputTypes
import com.intellij.openapi.util.Key
import com.intellij.util.concurrency.AppExecutorUtil
import java.io.OutputStream

/**
 * Runs CLI commands one after another as a single process, so a console shows them as one run.
 *
 * The run stops at the first step that fails and ends with that step's exit code.
 */
internal class AresStepsProcessHandler(private val steps: List<AresStep>) : ProcessHandler() {
    @Volatile
    private var currentStepProcess: ProcessHandler? = null

    @Volatile
    private var stopRequested = false

    override fun startNotify() {
        super.startNotify()
        AppExecutorUtil.getAppExecutorService().execute { notifyProcessTerminated(runSteps()) }
    }

    private fun runSteps(): Int {
        for (step in steps) {
            if (stopRequested) return FAILURE_EXIT_CODE
            notifyTextAvailable(step.title + "\n", ProcessOutputTypes.SYSTEM)
            val exitCode = try {
                run(step)
            } catch (e: ExecutionException) {
                notifyTextAvailable(e.localizedMessage + "\n", ProcessOutputTypes.STDERR)
                FAILURE_EXIT_CODE
            }
            if (exitCode != 0) return exitCode
        }
        return 0
    }

    private fun run(step: AresStep): Int {
        val stepProcess = ColoredProcessHandler(step.createCommandLine())
        stepProcess.addProcessListener(object : ProcessListener {
            override fun onTextAvailable(event: ProcessEvent, outputType: Key<*>) {
                if (outputType !== ProcessOutputTypes.SYSTEM) notifyTextAvailable(event.text, outputType)
            }
        })
        currentStepProcess = stepProcess
        stepProcess.startNotify()
        if (stopRequested) stepProcess.destroyProcess()
        stepProcess.waitFor()
        return stepProcess.exitCode ?: FAILURE_EXIT_CODE
    }

    override fun destroyProcessImpl() {
        stopRequested = true
        currentStepProcess?.destroyProcess()
    }

    override fun detachProcessImpl() = destroyProcessImpl()

    override fun detachIsDefault(): Boolean = false

    override fun getProcessInput(): OutputStream? = null

    private companion object {
        const val FAILURE_EXIT_CODE = 1
    }
}
