package com.arkivanov.decompose

import androidx.fragment.app.Fragment
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.navigationevent.NavigationEventDispatcher
import com.arkivanov.decompose.navigationevent.child

/**
 * Creates a new instance of [ComponentContext] and attaches it to this [Fragment].
 *
 * There must be only one instance of [ComponentContext] per hosting [Fragment].
 *
 * @param viewModelCreationExtras a provider of additional `ViewModel` [CreationExtras]. Default is [CreationExtras.Empty].
 * Pay attention not to leak any Fragment-scoped objects.
 * @param discardSavedState a flag indicating whether any previously saved state should be discarded or not.
 * Can be useful for handling deep links in `onCreate`, so that the navigation state
 * is not restored and initial state from the deep link is applied instead. Default value is `false`.
 * @param isStateSavingAllowed called before saving the state. When `true` then the state will be saved,
 * otherwise it won't. Default value is `true`.
 * @param navigationEventDispatcher an optional [NavigationEventDispatcher] for navigation event handling,
 * or `null` if navigation event handling is not required. For a [Fragment][androidx.fragment.app.Fragment],
 * can be obtained via `requireActivity().navigationEventDispatcher`.
 */
fun Fragment.componentContext(
    viewModelCreationExtras: () -> CreationExtras = { CreationExtras.Empty },
    discardSavedState: Boolean = false,
    isStateSavingAllowed: () -> Boolean = { true },
    navigationEventDispatcher: NavigationEventDispatcher? = requireActivity().navigationEventDispatcher,
): ComponentContext =
    componentContext(
        viewModelCreationExtras = viewModelCreationExtras,
        discardSavedState = discardSavedState,
        isStateSavingAllowed = isStateSavingAllowed,
        navigationEventDispatcher = navigationEventDispatcher?.child(lifecycle = lifecycle),
    )
