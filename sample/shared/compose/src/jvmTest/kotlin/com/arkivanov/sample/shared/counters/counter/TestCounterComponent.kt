package com.arkivanov.sample.shared.counters.counter

import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.sample.shared.counters.counter.CounterComponent.Model
import com.arkivanov.sample.shared.dialog.DialogComponent
import kotlinx.coroutines.flow.MutableStateFlow

class TestCounterComponent(model: Model = Model()) : CounterComponent {

    override val model: MutableStateFlow<Model> = MutableStateFlow(model)
    override val dialogSlot: MutableStateFlow<ChildSlot<Any, DialogComponent>> = MutableStateFlow(ChildSlot())

    var isNextClicked: Boolean = false
    var isPrevClicked: Boolean = false

    override fun onInfoClicked() {}

    override fun onNextClicked() {
        isNextClicked = true
    }

    override fun onPrevClicked() {
        isPrevClicked = true
    }
}
