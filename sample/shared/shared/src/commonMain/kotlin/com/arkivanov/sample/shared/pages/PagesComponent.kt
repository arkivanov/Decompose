package com.arkivanov.sample.shared.pages

import com.arkivanov.decompose.router.pages.ChildPages
import com.arkivanov.decompose.router.webhistory.WebNavigationOwner
import com.arkivanov.sample.shared.customnavigation.KittenComponent
import kotlinx.coroutines.flow.StateFlow

interface PagesComponent : WebNavigationOwner {

    val pages: StateFlow<ChildPages<*, KittenComponent>>

    fun selectPage(index: Int)
    fun selectNext()
    fun selectPrev()
    fun onCloseClicked()
}
