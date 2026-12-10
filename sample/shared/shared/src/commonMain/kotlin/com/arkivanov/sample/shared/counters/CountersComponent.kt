package com.arkivanov.sample.shared.counters

import androidx.navigationevent.NavigationEventDispatcherOwner
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.sample.shared.counters.counter.CounterComponent
import kotlinx.coroutines.flow.StateFlow

interface CountersComponent : NavigationEventDispatcherOwner {

    val stack: StateFlow<ChildStack<*, CounterComponent>>

    fun onBackClicked()
    fun onBackClicked(toIndex: Int)
}
