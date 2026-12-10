package com.arkivanov.decompose

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.defaultViewModelProviderFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.plus
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.savedstate.SavedStateRegistryOwner
import com.arkivanov.decompose.viewmodel.ViewModelStoreHost
import com.arkivanov.decompose.viewmodel.baseViewModelCreationExtras
import com.arkivanov.decompose.viewmodel.child
import com.arkivanov.essenty.statekeeper.stateKeeper
import kotlinx.serialization.builtins.serializer

/**
 * Creates a new instance of [ComponentContext] and attaches it to the
 * host [T] (e.g., an Android `Activity`).
 * The host [T] must implement the following AndroidX interfaces:
 * [SavedStateRegistryOwner], [NavigationEventDispatcherOwner], [ViewModelStoreOwner], [LifecycleOwner].
 *
 * There must be only one instance of [ComponentContext] per host [T].
 *
 * @param viewModelCreationExtras a provider of additional `ViewModel` [CreationExtras]. Default is [CreationExtras.Empty].
 * Pay attention not to leak any Activity-scoped objects.
 * @param discardSavedState a flag indicating whether any previously saved state should be discarded or not,
 * default value is `false`. Can be useful for handling deep links in `onCreate`, so that the navigation state
 * is not restored and initial state from the deep link is applied instead.
 * @param isStateSavingAllowed called before saving the state. When `true` then the state will be saved,
 * otherwise it won't. Default value is `true`.
 */
fun <T> T.componentContext(
    viewModelCreationExtras: () -> CreationExtras = { CreationExtras.Empty },
    discardSavedState: Boolean = false,
    isStateSavingAllowed: () -> Boolean = { true },
): ComponentContext
    where T : SavedStateRegistryOwner,
          T : NavigationEventDispatcherOwner,
          T : ViewModelStoreOwner,
          T : LifecycleOwner =
    componentContext(
        viewModelCreationExtras = viewModelCreationExtras,
        discardSavedState = discardSavedState,
        isStateSavingAllowed = isStateSavingAllowed,
        navigationEventDispatcher = navigationEventDispatcher,
    )

internal fun <T> T.componentContext(
    viewModelCreationExtras: () -> CreationExtras,
    discardSavedState: Boolean,
    isStateSavingAllowed: () -> Boolean,
    navigationEventDispatcher: NavigationEventDispatcher?,
): ComponentContext where T : SavedStateRegistryOwner, T : ViewModelStoreOwner, T : LifecycleOwner {
    val stateKeeper = stateKeeper(discardSavedState = discardSavedState, isSavingAllowed = isStateSavingAllowed)
    val marker = stateKeeper.consume(key = KEY_STATE_MARKER, strategy = String.serializer())
    stateKeeper.register(key = KEY_STATE_MARKER, strategy = String.serializer()) { "marker" }

    return ComponentContext(
        lifecycle = lifecycle,
        stateKeeper = stateKeeper,
        viewModelStoreHost = ViewModelStoreHost(
            store = viewModelStore.child(key = "decompose.DefaultComponentContextViewModelStore", recreate = marker == null),
            factory = this::defaultViewModelProviderFactory,
            extras = { baseViewModelCreationExtras() + viewModelCreationExtras() },
        ),
        navigationEventDispatcher = navigationEventDispatcher ?: NavigationEventDispatcher(),
    )
}

private const val KEY_STATE_MARKER = "DefaultComponentContext_state_marker"
