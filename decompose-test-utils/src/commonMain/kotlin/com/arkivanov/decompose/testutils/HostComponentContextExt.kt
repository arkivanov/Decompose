package com.arkivanov.decompose.testutils

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelStore
import com.arkivanov.decompose.HostComponentContext
import com.arkivanov.decompose.viewmodel.ViewModelStoreHost
import com.arkivanov.essenty.lifecycle.moveToCreated
import com.arkivanov.essenty.lifecycle.moveToDestroyed

fun HostComponentContext.recreate(isConfigurationChange: Boolean = false): HostComponentContext {
    val oldLifecycleState = lifecycle.currentState

    if (oldLifecycleState == Lifecycle.State.INITIALIZED) {
        lifecycle.moveToCreated()
    }

    val savedState = stateKeeper.saveAndRestoreState(isConfigurationChange = isConfigurationChange)

    if (!isConfigurationChange) {
        viewModelStore.clear()
    }

    val newViewModelStore = if (isConfigurationChange) viewModelStore else ViewModelStore()

    lifecycle.moveToDestroyed()

    return HostComponentContext(
        lifecycleState = oldLifecycleState,
        savedState = savedState,
        viewModelStoreHost = ViewModelStoreHost(
            store = newViewModelStore,
            factory = this::defaultViewModelProviderFactory,
            extras = this::defaultViewModelCreationExtras,
        ),
    )
}
