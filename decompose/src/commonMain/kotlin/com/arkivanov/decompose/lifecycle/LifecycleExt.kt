package com.arkivanov.decompose.lifecycle

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.isDestroyed
import com.arkivanov.essenty.lifecycle.moveTo
import com.arkivanov.essenty.lifecycle.moveToDestroyed

internal fun Lifecycle.attach(registry: LifecycleRegistry) {
    if (isDestroyed) {
        registry.moveToDestroyed()
    } else {
        addObserver(LifecycleEventObserver { _, event -> registry.moveTo(event.targetState) })
    }
}
