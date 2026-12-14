package com.arkivanov.sample.shared.counters

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.popTo
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.value.Value
import com.arkivanov.sample.shared.counters.CountersComponent.Args
import com.arkivanov.sample.shared.counters.counter.CounterComponent
import kotlinx.serialization.Serializable

internal class DefaultCountersComponent(
    args: Args,
    private val counterComponentFactory: CounterComponent.Factory,
) : CountersComponent, ComponentContext by args.componentContext {

    private val navigation = StackNavigation<Config>()

    private val _stack =
        childStack(
            source = navigation,
            serializer = Config.serializer(),
            initialConfiguration = Config(index = 0, isBackEnabled = false),
            childFactory = ::child,
        )

    override val stack: Value<ChildStack<*, CounterComponent>> = _stack

    private fun child(
        config: Config,
        componentContext: ComponentContext,
    ): CounterComponent =
        counterComponentFactory(
            CounterComponent.Args(
                componentContext = componentContext,
                title = "Counter ${config.index}",
                isBackEnabled = config.isBackEnabled,
                onNext = { navigation.pushNew(Config(index = config.index + 1, isBackEnabled = true)) },
                onPrev = navigation::pop,
            ),
        )

    override fun onBackClicked() {
        navigation.pop()
    }

    override fun onBackClicked(toIndex: Int) {
        navigation.popTo(index = toIndex)
    }

    @Serializable
    private data class Config(
        val index: Int,
        val isBackEnabled: Boolean,
    )

    class Factory(
        private val counterComponentFactory: CounterComponent.Factory,
    ) : CountersComponent.Factory {
        override fun invoke(args: Args): DefaultCountersComponent =
            DefaultCountersComponent(args, counterComponentFactory)
    }
}
