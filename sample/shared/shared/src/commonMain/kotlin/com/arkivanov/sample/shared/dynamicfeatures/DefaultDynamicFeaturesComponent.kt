package com.arkivanov.sample.shared.dynamicfeatures

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.value.Value
import com.arkivanov.sample.shared.dynamicfeatures.DynamicFeaturesComponent.Args
import com.arkivanov.sample.shared.dynamicfeatures.DynamicFeaturesComponent.Child
import com.arkivanov.sample.shared.dynamicfeatures.DynamicFeaturesComponent.Child.Feature1Child
import com.arkivanov.sample.shared.dynamicfeatures.DynamicFeaturesComponent.Child.Feature2Child
import com.arkivanov.sample.shared.dynamicfeatures.dynamicfeature.DynamicFeatureComponent
import com.arkivanov.sample.shared.dynamicfeatures.feature1.Feature1
import com.arkivanov.sample.shared.dynamicfeatures.feature2.Feature2
import kotlinx.serialization.Serializable
import kotlin.random.Random

internal class DefaultDynamicFeaturesComponent(
    private val args: Args,
    private val dynamicFeatureComponentFactory: DynamicFeatureComponent.Factory,
) : DynamicFeaturesComponent, ComponentContext by args.componentContext {

    private val navigation = StackNavigation<Config>()

    private val _stack =
        childStack(
            source = navigation,
            serializer = Config.serializer(),
            initialConfiguration = Config.Feature1,
            handleBackButton = true,
            childFactory = ::child,
        )

    override val stack: Value<ChildStack<*, Child>> = _stack

    private fun child(config: Config, componentContext: ComponentContext): Child =
        when (config) {
            is Config.Feature1 -> Feature1Child(feature1(componentContext))
            is Config.Feature2 -> Feature2Child(feature2(config, componentContext))
        }

    private fun feature1(componentContext: ComponentContext): DynamicFeatureComponent<Feature1> =
        dynamicFeatureComponentFactory(
            DynamicFeatureComponent.Args(
                componentContext = componentContext,
                name = "feature1Impl",
                factory = { featureComponentContext ->
                    Feature1(
                        componentContext = featureComponentContext,
                        onFeature2 = { navigation.pushNew(Config.Feature2(magicNumber = Random.nextInt())) },
                    )
                },
            ),
        )

    private fun feature2(config: Config.Feature2, componentContext: ComponentContext): DynamicFeatureComponent<Feature2> =
        dynamicFeatureComponentFactory(
            DynamicFeatureComponent.Args(
                componentContext = componentContext,
                name = "feature2Impl",
                factory = { featureComponentContext ->
                    Feature2(
                        componentContext = featureComponentContext,
                        magicNumber = config.magicNumber,
                        onFinished = navigation::pop,
                    )
                },
            ),
        )

    override fun onCloseClicked() {
        args.onFinished()
    }

    @Serializable
    private sealed interface Config {
        @Serializable
        data object Feature1 : Config

        @Serializable
        data class Feature2(val magicNumber: Int) : Config
    }

    class Factory(
        private val dynamicFeatureComponentFactory: DynamicFeatureComponent.Factory,
    ) : DynamicFeaturesComponent.Factory {
        override fun invoke(args: Args): DefaultDynamicFeaturesComponent =
            DefaultDynamicFeaturesComponent(args, dynamicFeatureComponentFactory)
    }
}
