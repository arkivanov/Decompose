package com.arkivanov.sample.shared.counters

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.HostComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.sample.shared.counters.counter.CounterComponent
import com.arkivanov.sample.shared.counters.counter.PreviewCounterComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PreviewCountersComponent : CountersComponent, ComponentContext by HostComponentContext() {

    override val stack: StateFlow<ChildStack<*, CounterComponent>> =
        MutableStateFlow(
            ChildStack(
                configuration = Unit,
                instance = PreviewCounterComponent(),
            ),
        )

    override fun onBackClicked() {}
    override fun onBackClicked(toIndex: Int) {}
}
