package com.arkivanov.sample.shared.root

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.webhistory.WebNavigationOwner
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.backhandler.BackHandlerOwner
import com.arkivanov.sample.shared.Url
import com.arkivanov.sample.shared.customnavigation.CustomNavigationComponent
import com.arkivanov.sample.shared.dynamicfeatures.DynamicFeaturesComponent
import com.arkivanov.sample.shared.pages.PagesComponent
import com.arkivanov.sample.shared.sharedtransitions.SharedTransitionsComponent
import com.arkivanov.sample.shared.tabs.TabsComponent
import kotlin.experimental.ExperimentalObjCName
import kotlin.native.ObjCName

interface RootComponent : BackHandlerOwner, WebNavigationOwner {

    val stack: Value<ChildStack<*, Child>>

    fun onBackClicked()
    fun onBackClicked(toIndex: Int)

    sealed class Child {
        class TabsChild(val component: TabsComponent) : Child() // /tabs
        class DynamicFeaturesChild(val component: DynamicFeaturesComponent) : Child()
        class CustomNavigationChild(val component: CustomNavigationComponent) : Child()
        class PagesChild(val component: PagesComponent) : Child()
        class SharedTransitionsChild(val component: SharedTransitionsComponent) : Child() // /transitions
    }

    data class Args(
        val componentContext: ComponentContext,
        val deepLinkUrl: Url?,
    )

    fun interface Factory {
        // Each Factory.invoke has the same Objective-C name, and Kotlin/Native adds underscores to make the names
        // different. The Swift apps call this method with a name that does not change.
        @OptIn(ExperimentalObjCName::class)
        @ObjCName("create")
        operator fun invoke(args: Args): RootComponent
    }
}
