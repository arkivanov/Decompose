package com.arkivanov.decompose.router.webhistory

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.JsonString
import com.arkivanov.decompose.decodeSavedState
import com.arkivanov.decompose.saveState
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.statekeeper.SerializableContainer
import com.arkivanov.essenty.statekeeper.StateKeeperDispatcherOwner
import kotlinx.browser.sessionStorage
import kotlinx.browser.window
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.w3c.dom.get
import org.w3c.dom.set

/**
 * Enables Web browser history navigation for the root [WebNavigationOwner]
 * returned by [componentFactory] function.
 *
 * @param schemaVersion an optional navigation schema version (can be an application/build version),
 * used to discard the saved navigation state on version mismatch to prevent crashes.
 * @param createComponentContext a function that creates a new component context [Ctx].
 * @param destroyComponentContext a function that destroys the provided component context [Ctx].
 * @param componentFactory a function that accepts a component context [Ctx] and an optional deep
 * link string and creates and returns a root [WebNavigationOwner] of type [T].
 * Can be called more than once when the provided [schemaVersion] doesn't match the previously
 * saved browser history state.
 * @return an observable [Value] of the root component of type [T] created and returned by [componentFactory].
 */
@OptIn(ExperimentalWasmJsInterop::class)
@ExperimentalDecomposeApi
fun <Ctx, T : WebNavigationOwner> withWebHistory(
    schemaVersion: String?,
    createComponentContext: (savedState: SerializableContainer?) -> Ctx,
    destroyComponentContext: (Ctx) -> Unit,
    componentFactory: (Ctx, deepLink: String?) -> T,
): StateFlow<T> where Ctx : LifecycleOwner, Ctx : StateKeeperDispatcherOwner {
    fun clearSavedState() {
        sessionStorage.removeItem(KEY_SAVED_STATE)
        sessionStorage.removeItem(KEY_SAVED_URL)
    }

    val savedUrl = sessionStorage[KEY_SAVED_URL]
    val isNewUrl = window.location.href != savedUrl
    val savedState = sessionStorage[KEY_SAVED_STATE]?.takeUnless { isNewUrl }?.let(::JsonString)?.decodeSavedState(version = schemaVersion)
    clearSavedState()
    var componentContext = createComponentContext(savedState)

    fun saveState() {
        sessionStorage[KEY_SAVED_STATE] = componentContext.stateKeeper.saveState(version = schemaVersion).value
        sessionStorage[KEY_SAVED_URL] = window.location.href
    }

    window.onbeforeunload =
        {
            saveState()
            null
        }

    window.onpagehide =
        {
            saveState()
            null
        }

    window.onpageshow =
        { event ->
            if (event.persisted) {
                clearSavedState()
            }
            null
        }

    val browserHistory = DefaultBrowserHistory(schemaVersion = schemaVersion)
    val root = MutableStateFlow(componentFactory(componentContext, window.location.href.takeIf { isNewUrl || (savedState == null) }))

    fun subscribe() {
        componentContext.lifecycleScope.launch {
            enableWebHistory(
                navigation = root.value.webNavigation,
                browserHistory = browserHistory,
                onRecreate = {
                    destroyComponentContext(componentContext)
                    componentContext = createComponentContext(null)
                    root.value = componentFactory(componentContext, window.location.href)
                    subscribe()
                },
            )
        }
    }

    subscribe()

    return root
}

private const val KEY_SAVED_STATE = "decompose_saved_state"
private const val KEY_SAVED_URL = "decompose_saved_url"
