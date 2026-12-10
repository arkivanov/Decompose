package com.arkivanov.sample.shared.root

import androidx.navigationevent.NavigationEventDispatcherOwner
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.webhistory.WebNavigationOwner
import com.arkivanov.sample.shared.customnavigation.CustomNavigationComponent
import com.arkivanov.sample.shared.pages.PagesComponent
import com.arkivanov.sample.shared.sharedtransitions.SharedTransitionsComponent
import com.arkivanov.sample.shared.tabs.TabsComponent
import kotlinx.coroutines.flow.StateFlow

interface RootComponent : NavigationEventDispatcherOwner, WebNavigationOwner {

    val stack: StateFlow<ChildStack<*, Child>>

    fun onBackClicked()
    fun onBackClicked(toIndex: Int)

    sealed class Child {
        class TabsChild(val component: TabsComponent) : Child() // /tabs
        class CustomNavigationChild(val component: CustomNavigationComponent) : Child()
        class PagesChild(val component: PagesComponent) : Child()
        class SharedTransitionsChild(val component: SharedTransitionsComponent) : Child() // /transitions
    }
}
