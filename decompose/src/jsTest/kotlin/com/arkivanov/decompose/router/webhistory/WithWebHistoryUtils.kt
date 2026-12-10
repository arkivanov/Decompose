package com.arkivanov.decompose.router.webhistory

import com.arkivanov.decompose.HostComponentContext
import com.arkivanov.essenty.statekeeper.StateKeeper
import kotlinx.coroutines.flow.StateFlow

internal fun <T : WebNavigationOwner> withWebHistory(
    schemaVersion: String?,
    componentFactory: (StateKeeper, deepLink: String?) -> T,
): StateFlow<T> =
    withWebHistory(
        schemaVersion = schemaVersion,
        createComponentContext = { savedState -> HostComponentContext(savedState = savedState) },
        destroyComponentContext = HostComponentContext::destroy,
        componentFactory = { ctx, deepLink -> componentFactory(ctx.stateKeeper, deepLink) },
    )
