package com.arkivanov.sample.shared.tabs

import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.webhistory.WebNavigationOwner
import com.arkivanov.sample.shared.counters.PreviewCountersComponent
import com.arkivanov.sample.shared.tabs.TabsComponent.Child.CountersChild
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalDecomposeApi::class)
class PreviewTabsComponent : TabsComponent, WebNavigationOwner.NoOp {

    override val stack: StateFlow<ChildStack<*, TabsComponent.Child>> =
        MutableStateFlow(
            ChildStack(
                configuration = Unit,
                instance = CountersChild(PreviewCountersComponent()),
            )
        )

    override fun onMenuTabClicked() {}
    override fun onCountersTabClicked() {}
    override fun onCardsTabClicked() {}
    override fun onMultiPaneTabClicked() {}
}
