package com.arkivanov.sample.shared

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.flowWithLifecycle
import kotlinx.coroutines.ExperimentalForInheritanceCoroutinesApi
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

internal fun String.snakeCase(): String =
    buildString {
        for (c in this@snakeCase) {
            if (c.isUpperCase() && isNotEmpty()) {
                append('_')
            }

            append(c.lowercaseChar())
        }
    }

internal fun <T> StateFlow<T>.collect(lifecycle: Lifecycle, collector: FlowCollector<T>) {
    lifecycle.coroutineScope.launch {
        flowWithLifecycle(lifecycle).collect(collector)
    }
}

internal fun <T : Any, R : Any> StateFlow<T>.mapState(mapper: (T) -> R): StateFlow<R> =
    MappedStateFlow(this, mapper)

@OptIn(ExperimentalForInheritanceCoroutinesApi::class)
private class MappedStateFlow<T : Any, out R : Any>(
    private val upstream: StateFlow<T>,
    private val mapper: (T) -> R,
) : StateFlow<R> {
    private val lastValues by lazy { MutableStateFlow(upstream.value to mapper(upstream.value)) } // AtomicReference is experimental
    override val value: R get() = mapCached(upstream.value)
    override val replayCache: List<R> get() = listOf(value)

    private fun mapCached(value: T): R =
        lastValues.updateAndGet { if (value !== it.first) value to mapper(value) else it }.second

    override suspend fun collect(collector: FlowCollector<R>): Nothing {
        upstream.collect { collector.emit(mapCached(it)) }
    }
}
