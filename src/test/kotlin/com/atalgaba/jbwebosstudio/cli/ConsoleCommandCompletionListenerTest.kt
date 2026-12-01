package com.atalgaba.jbwebosstudio.cli

import com.intellij.execution.process.NopProcessHandler
import com.intellij.execution.process.ProcessEvent
import com.intellij.notification.Notification
import com.intellij.notification.Notifications
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class ConsoleCommandCompletionListenerTest : BasePlatformTestCase() {
    private val notifications = mutableListOf<Notification>()
    private lateinit var listener: ConsoleCommandCompletionListener

    override fun setUp() {
        super.setUp()
        project.messageBus.connect(testRootDisposable).subscribe(
            Notifications.TOPIC,
            object : Notifications {
                override fun notify(notification: Notification) {
                    notifications += notification
                }
            },
        )
        listener = ConsoleCommandCompletionListener(project, "Inspect com.domain.app", null)
    }

    fun `test reports a command that failed by itself`() {
        listener.processTerminated(ProcessEvent(NopProcessHandler(), 255))

        assertEquals(1, notifications.size)
        assertEquals("Inspect com.domain.app failed", notifications.single().title)
    }

    fun `test stays quiet when the command succeeded`() {
        listener.processTerminated(ProcessEvent(NopProcessHandler(), 0))

        assertEquals(0, notifications.size)
    }

    fun `test stays quiet when the ide ended the command`() {
        val handler = NopProcessHandler()

        listener.processWillTerminate(ProcessEvent(handler), true)
        listener.processTerminated(ProcessEvent(handler, 137))

        assertEquals(0, notifications.size)
    }
}
