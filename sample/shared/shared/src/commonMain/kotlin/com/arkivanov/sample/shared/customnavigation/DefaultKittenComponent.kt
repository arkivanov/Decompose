package com.arkivanov.sample.shared.customnavigation

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.addObserver
import com.arkivanov.essenty.viewmodel.retainedCloseable
import com.arkivanov.sample.shared.ImageResourceId
import com.arkivanov.sample.shared.customnavigation.KittenComponent.Model
import com.arkivanov.sample.shared.mapState
import com.badoo.reaktive.disposable.Disposable
import com.badoo.reaktive.observable.observableInterval
import com.badoo.reaktive.observable.subscribe
import com.badoo.reaktive.scheduler.mainScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlin.time.Duration.Companion.milliseconds

class DefaultKittenComponent(
    componentContext: ComponentContext,
    private val imageResourceId: ImageResourceId,
) : KittenComponent, ComponentContext by componentContext {

    private val handler =
        retainedCloseable(key = "handler") {
            Handler(initialState = stateKeeper.consume(key = KEY_STATE, strategy = State.serializer()) ?: State())
        }

    override val model: StateFlow<Model> = handler.state.mapState { it.toModel() }

    init {
        lifecycle.addObserver(
            onStart = handler::resume,
            onStop = handler::pause,
        )

        stateKeeper.register(key = KEY_STATE, strategy = State.serializer()) { handler.state.value }
    }

    private fun State.toModel(): Model =
        Model(
            imageResourceId = imageResourceId,
            text = count.toString().padStart(length = 3, padChar = '0'),
        )

    private companion object {
        private const val KEY_STATE = "STATE"
    }

    @Serializable
    private data class State(
        val count: Int = 0,
    )

    private class Handler(initialState: State) : AutoCloseable {
        private val _state = MutableStateFlow(initialState)
        val state: StateFlow<State> by ::_state

        private var disposable: Disposable? = null

        fun resume() {
            disposable?.dispose()

            disposable =
                observableInterval(period = 250.milliseconds, scheduler = mainScheduler).subscribe {
                    _state.update { it.copy(count = it.count + 1) }
                }
        }

        fun pause() {
            disposable?.dispose()
            disposable = null
        }

        override fun close() {
            pause()
        }
    }
}
