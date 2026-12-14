package com.arkivanov.sample.shared.counters.counter

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.value.Value
import com.arkivanov.sample.shared.dialog.DialogComponent

interface CounterComponent {

    val model: Value<Model>
    val dialogSlot: Value<ChildSlot<*, DialogComponent>>

    fun onInfoClicked()

    fun onNextClicked()

    fun onPrevClicked()

    data class Model(
        val title: String = "",
        val text: String = "",
        val isBackEnabled: Boolean = false,
    )

    data class Args(
        val componentContext: ComponentContext,
        val title: String,
        val isBackEnabled: Boolean,
        val onNext: () -> Unit,
        val onPrev: () -> Unit,
    )

    fun interface Factory {
        operator fun invoke(args: Args): CounterComponent
    }
}
