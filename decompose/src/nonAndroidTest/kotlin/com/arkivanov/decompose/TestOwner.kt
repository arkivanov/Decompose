package com.arkivanov.decompose

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.savedstate.SavedState
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.savedState
import com.arkivanov.decompose.savedstate.SavedStateSerializer
import com.arkivanov.decompose.testutils.serializeAndDeserialize

class TestOwner(
    savedState: SavedState = savedState(),
    override val viewModelStore: ViewModelStore = ViewModelStore(),
) : LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner, NavigationEventDispatcherOwner {
    private val savedStateRegistryController: SavedStateRegistryController = SavedStateRegistryController.create(this)
    override val lifecycle: LifecycleRegistry = LifecycleRegistry(this)
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
    override val navigationEventDispatcher: NavigationEventDispatcher = NavigationEventDispatcher()

    var isChangingConfigurations: Boolean = true

    init {
        savedStateRegistryController.performRestore(savedState)
        lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun recreate(isChangingConfigurations: Boolean = true): TestOwner {
        this.isChangingConfigurations = isChangingConfigurations
        val bundle = savedState()
        savedStateRegistryController.performSave(bundle)
        val savedState = bundle.serializeAndDeserialize(SavedStateSerializer)
        lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)

        return if (isChangingConfigurations) {
            TestOwner(savedState = savedState, viewModelStore = viewModelStore)
        } else {
            viewModelStore.clear()
            TestOwner(savedState = savedState)
        }
    }
}
