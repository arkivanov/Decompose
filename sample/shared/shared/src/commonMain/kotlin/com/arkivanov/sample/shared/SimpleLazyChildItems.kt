package com.arkivanov.sample.shared

import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.router.items.ChildItems
import com.arkivanov.decompose.router.items.ChildItems.ActiveItem
import com.arkivanov.decompose.router.items.Items.ActiveLifecycleState
import com.arkivanov.decompose.router.items.ItemsNavigation
import com.arkivanov.decompose.router.items.ItemsNavigator
import com.arkivanov.decompose.router.items.LazyChildItems
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalDecomposeApi::class)
class SimpleLazyChildItems<C : Any, T : Any>(
    state: Map<C, T>,
) : LazyChildItems<C, T>(), ItemsNavigator<C> by ItemsNavigation() {

    private val _state =
        MutableStateFlow(
            ChildItems(
                items = state.keys.toList(),
                activeItems = state.mapValues { [_, instance] -> ActiveItem(instance, ActiveLifecycleState.CREATED) },
            )
        )

    override val state: StateFlow<ChildItems<C, T>> by ::_state

    override fun get(configuration: C): T =
        _state.value.activeItems.getValue(configuration).instance
}
