package com.arkivanov.decompose

import kotlinx.coroutines.ExperimentalForInheritanceCoroutinesApi
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.updateAndGet

internal suspend fun <T : Any> StateFlow<T>.collectLatest(observer: suspend (new: T, old: T) -> Unit) {
    var old = value

    collectLatest { new ->
        val tmp = old
        old = new
        observer(new, tmp)
    }
}

@ExperimentalDecomposeApi
internal fun <T : Any, R : Any> StateFlow<T>.mapState(mapper: (T) -> R): StateFlow<R> =
    MappedStateFlow(this, mapper)

@ExperimentalDecomposeApi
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
