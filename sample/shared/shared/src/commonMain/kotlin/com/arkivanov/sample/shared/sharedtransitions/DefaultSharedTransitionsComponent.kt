package com.arkivanov.sample.shared.sharedtransitions

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.childStackWebNavigation
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.router.webhistory.WebNavigation
import com.arkivanov.decompose.value.Value
import com.arkivanov.sample.shared.ImageResourceId
import com.arkivanov.sample.shared.Url
import com.arkivanov.sample.shared.consumePathSegment
import com.arkivanov.sample.shared.path
import com.arkivanov.sample.shared.pathSegmentOf
import com.arkivanov.sample.shared.sharedtransitions.SharedTransitionsComponent.Args
import com.arkivanov.sample.shared.sharedtransitions.SharedTransitionsComponent.Child
import com.arkivanov.sample.shared.sharedtransitions.SharedTransitionsComponent.Child.GalleryChild
import com.arkivanov.sample.shared.sharedtransitions.SharedTransitionsComponent.Child.PhotoChild
import com.arkivanov.sample.shared.sharedtransitions.gallery.GalleryComponent
import com.arkivanov.sample.shared.sharedtransitions.photo.PhotoComponent
import kotlinx.serialization.Serializable

class DefaultSharedTransitionsComponent(
    private val args: Args,
    private val galleryComponentFactory: GalleryComponent.Factory,
    private val photoComponentFactory: PhotoComponent.Factory,
) : SharedTransitionsComponent, ComponentContext by args.componentContext {

    private val images =
        List(100) { index ->
            Image(
                id = index,
                resourceId = ImageResourceId.entries[index % ImageResourceId.entries.size],
            )
        }

    private val nav = StackNavigation<Config>()

    private val _stack =
        childStack(
            source = nav,
            serializer = Config.serializer(),
            initialStack = { getInitialStack(args.deepLinkUrl) },
            handleBackButton = true,
            childFactory = ::child,
        )

    override val stack: Value<ChildStack<*, Child>> = _stack

    @OptIn(ExperimentalDecomposeApi::class)
    override val webNavigation: WebNavigation<*> =
        childStackWebNavigation(
            navigator = nav,
            stack = _stack,
            serializer = Config.serializer(),
            pathMapper = { it.configuration.path() },
            parametersMapper = { child ->
                when (val config = child.configuration) {
                    is Config.Gallery -> emptyMap()
                    is Config.Photo -> mapOf("id" to config.id.toString())
                }
            },
        )

    private fun child(config: Config, ctx: ComponentContext): Child =
        when (config) {
            is Config.Gallery ->
                GalleryChild(
                    galleryComponentFactory(
                        GalleryComponent.Args(
                            componentContext = ctx,
                            images = images,
                            onImageSelected = { nav.pushNew(Config.Photo(id = it)) },
                            onFinished = args.onFinished,
                        ),
                    )
                )

            is Config.Photo ->
                PhotoChild(
                    photoComponentFactory(
                        PhotoComponent.Args(
                            image = images.first { it.id == config.id },
                            onFinished = nav::pop,
                        ),
                    )
                )
        }

    override fun onBack() {
        nav.pop()
    }

    private fun getInitialStack(deepLinkUrl: Url?): List<Config> {
        if (deepLinkUrl == null) {
            return listOf(Config.Gallery)
        }

        val (path) = deepLinkUrl.consumePathSegment()

        return when (path) {
            pathSegmentOf<Config.Photo>() ->
                listOfNotNull(
                    Config.Gallery,
                    deepLinkUrl.parameters["id"]?.toIntOrNull()?.let { Config.Photo(id = it) },
                )

            else -> listOf(Config.Gallery)
        }
    }

    @Serializable
    private sealed interface Config {
        @Serializable
        data object Gallery : Config

        @Serializable
        data class Photo(val id: Int) : Config
    }

    class Factory(
        private val galleryComponentFactory: GalleryComponent.Factory,
        private val photoComponentFactory: PhotoComponent.Factory,
    ) : SharedTransitionsComponent.Factory {
        override fun invoke(args: Args): DefaultSharedTransitionsComponent =
            DefaultSharedTransitionsComponent(args, galleryComponentFactory, photoComponentFactory)
    }
}
