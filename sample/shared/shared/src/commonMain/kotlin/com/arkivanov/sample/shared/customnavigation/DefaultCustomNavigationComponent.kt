package com.arkivanov.sample.shared.customnavigation

import com.arkivanov.decompose.Child
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.children.ChildNavState
import com.arkivanov.decompose.router.children.NavState
import com.arkivanov.decompose.router.children.SimpleChildNavState
import com.arkivanov.decompose.router.children.SimpleNavigation
import com.arkivanov.decompose.router.children.children
import com.arkivanov.decompose.value.Value
import com.arkivanov.sample.shared.ImageResourceId
import com.arkivanov.sample.shared.customnavigation.CustomNavigationComponent.Args
import com.arkivanov.sample.shared.customnavigation.CustomNavigationComponent.Children
import com.arkivanov.sample.shared.customnavigation.CustomNavigationComponent.Mode
import kotlinx.serialization.Serializable

class DefaultCustomNavigationComponent(
    private val args: Args,
    private val kittenComponentFactory: KittenComponent.Factory,
) : CustomNavigationComponent, ComponentContext by args.componentContext {

    private val navigation = SimpleNavigation<(NavigationState) -> NavigationState>()

    private val _children: Value<Children<Config, KittenComponent>> =
        children(
            source = navigation,
            stateSerializer = NavigationState.serializer(),
            key = "carousel",
            initialState = {
                NavigationState(
                    configurations = ImageResourceId.entries.map(::Config),
                    index = 0,
                    mode = Mode.CAROUSEL,
                )
            },
            navTransformer = { state, transformer -> transformer(state) },
            stateMapper = { state, children ->
                Children(
                    items = children.map { it as Child.Created },
                    index = state.index,
                    mode = state.mode,
                )
            },
            backTransformer = {
                it.takeIf { it.index > 0 }?.let { state ->
                    { state.copy(index = state.index - 1) }
                }
            },
            childFactory = { config, componentContext ->
                kittenComponentFactory(
                    KittenComponent.Args(
                        componentContext = componentContext,
                        imageResourceId = config.imageResourceId,
                    ),
                )
            },
        )

    override val children: Value<Children<*, KittenComponent>> = _children

    override fun onSwitchToPagerClicked() {
        navigation.navigate { state ->
            state.copy(mode = Mode.PAGER)
        }
    }

    override fun onSwitchToCarouselClicked() {
        navigation.navigate { state ->
            state.copy(mode = Mode.CAROUSEL)
        }
    }

    override fun onForwardClicked() {
        navigation.navigate { state ->
            state.copy(index = (state.index + 1) % state.configurations.size)
        }
    }

    override fun onBackwardClicked() {
        navigation.navigate { state ->
            val size = state.configurations.size
            state.copy(index = (size + state.index - 1) % size)
        }
    }

    override fun onShuffleClicked() {
        navigation.navigate { state ->
            state.copy(configurations = state.configurations.shuffled())
        }
    }

    override fun onCloseClicked() {
        args.onFinished()
    }

    @Serializable
    private data class Config(val imageResourceId: ImageResourceId)

    @Serializable
    private data class NavigationState(
        val configurations: List<Config>,
        val index: Int,
        val mode: Mode,
    ) : NavState<Config> {

        override val children: List<SimpleChildNavState<Config>> by lazy {
            configurations.mapIndexed { index, config ->
                SimpleChildNavState(
                    configuration = config,
                    status = if (index == this.index) ChildNavState.Status.RESUMED else ChildNavState.Status.CREATED,
                )
            }
        }
    }

    class Factory(
        private val kittenComponentFactory: KittenComponent.Factory,
    ) : CustomNavigationComponent.Factory {
        override fun invoke(args: Args): DefaultCustomNavigationComponent =
            DefaultCustomNavigationComponent(args, kittenComponentFactory)
    }
}
