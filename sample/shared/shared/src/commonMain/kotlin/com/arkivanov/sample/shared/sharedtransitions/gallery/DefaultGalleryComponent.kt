package com.arkivanov.sample.shared.sharedtransitions.gallery

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.router.children.transientNavStateSaver
import com.arkivanov.decompose.router.items.Items
import com.arkivanov.decompose.router.items.ItemsNavigation
import com.arkivanov.decompose.router.items.LazyChildItems
import com.arkivanov.decompose.router.items.childItems
import com.arkivanov.sample.shared.sharedtransitions.Image
import com.arkivanov.sample.shared.sharedtransitions.gallery.GalleryComponent.Args
import com.arkivanov.sample.shared.sharedtransitions.thumbnail.ThumbnailComponent

@OptIn(ExperimentalDecomposeApi::class)
class DefaultGalleryComponent(
    private val args: Args,
    private val thumbnailComponentFactory: ThumbnailComponent.Factory,
) : GalleryComponent, ComponentContext by args.componentContext {

    private val nav = ItemsNavigation<Image>()

    override val items: LazyChildItems<Image, ThumbnailComponent> =
        childItems(
            source = nav,
            stateSaver = transientNavStateSaver(),
            initialItems = { Items(items = args.images) },
            childFactory = ::child,
        )

    private fun child(image: Image, ctx: ComponentContext): ThumbnailComponent =
        thumbnailComponentFactory(
            ThumbnailComponent.Args(
                componentContext = ctx,
                image = image,
                onSelected = { args.onImageSelected(image.id) },
            ),
        )

    override fun onCloseClicked() {
        args.onFinished()
    }

    class Factory(
        private val thumbnailComponentFactory: ThumbnailComponent.Factory,
    ) : GalleryComponent.Factory {
        override fun invoke(args: Args): DefaultGalleryComponent =
            DefaultGalleryComponent(args, thumbnailComponentFactory)
    }
}
