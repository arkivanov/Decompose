package com.arkivanov.decompose.lifecycle

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleRegistry
import com.arkivanov.decompose.mainthread.checkMainThread
import com.arkivanov.essenty.lifecycle.LifecycleRegistryOwner
import com.arkivanov.essenty.lifecycle.moveTo

/**
 * Creates a [LifecycleRegistry] with the provided initial [state].
 * The returned [LifecycleRegistry] honors the
 * [DecomposeSettings.mainThreadCheckEnabled][com.arkivanov.decompose.DecomposeSettings.mainThreadCheckEnabled]
 * settings parameter for main thread checks and reports violations via
 * [DecomposeSettings.onDecomposeError][com.arkivanov.decompose.DecomposeSettings.onDecomposeError].
 */
fun LifecycleRegistry(state: Lifecycle.State = Lifecycle.State.INITIALIZED): LifecycleRegistry {
    val owner =
        // The damn LifecycleRegistry requires a LifecycleOwner pointing to the LifecycleRegistry itself (╯°□°)╯︵ ┻━┻
        object : LifecycleRegistryOwner {
            override val lifecycle: LifecycleRegistry = LifecycleRegistry.createUnsafe(this).moveTo(state)
        }

    var isObserverEnabled = false

    owner.lifecycle.addObserver(
        LifecycleEventObserver { _, _ ->
            if (isObserverEnabled) {
                checkMainThread()
            }

            // The damn LifecycleRegistry holds a WeakReference to the LifecycleOwner, we need a strong one (╯°□°)╯︵ ┻━┻
            owner.hashCode()
        },
    )

    isObserverEnabled = true

    return owner.lifecycle
}
