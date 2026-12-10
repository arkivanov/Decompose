package com.arkivanov.decompose.extensions.android

import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.flowWithLifecycle
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

internal inline fun ViewGroup.forEachChild(block: (View) -> Unit) {
    for (i in 0 until childCount) {
        block(getChildAt(i))
    }
}

internal fun <T> StateFlow<T>.collect(lifecycle: Lifecycle, collector: FlowCollector<T>) {
    lifecycle.coroutineScope.launch {
        flowWithLifecycle(lifecycle).collect(collector)
    }
}
