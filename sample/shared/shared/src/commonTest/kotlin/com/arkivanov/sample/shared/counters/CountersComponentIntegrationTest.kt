package com.arkivanov.sample.shared.counters

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.router.stack.active
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.resume
import com.arkivanov.sample.shared.counters.counter.DefaultCounterComponent
import com.arkivanov.sample.shared.dialog.DefaultDialogComponent
import com.badoo.reaktive.test.scheduler.TestScheduler
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@Suppress("TestFunctionName")
class CountersComponentIntegrationTest {

    private val lifecycle = LifecycleRegistry()

    private val component =
        DefaultCountersComponent(
            args = CountersComponent.Args(componentContext = DefaultComponentContext(lifecycle = lifecycle)),
            counterComponentFactory = DefaultCounterComponent.Factory(
                mainScheduler = TestScheduler(),
                dialogComponentFactory = DefaultDialogComponent.Factory(),
            ),
        )

    private val activeCounter get() = component.stack.active.instance
    private val activeCounterModel get() = activeCounter.model.value

    @BeforeTest
    fun before() {
        lifecycle.resume()
    }

    @Test
    fun WHEN_created_THEN_first_counter_active() {
        assertEquals("Counter 0", activeCounterModel.title)
    }

    @Test
    fun WHEN_onNextClicked_THEN_next_counter_active() {
        activeCounter.onNextClicked()

        assertEquals("Counter 1", activeCounterModel.title)
    }

    @Test
    fun GIVEN_back_stack_not_empty_WHEN_onPrevClicked_THEN_prev_counter_active() {
        activeCounter.onNextClicked()

        activeCounter.onPrevClicked()

        assertEquals("Counter 0", activeCounterModel.title)
    }
}
