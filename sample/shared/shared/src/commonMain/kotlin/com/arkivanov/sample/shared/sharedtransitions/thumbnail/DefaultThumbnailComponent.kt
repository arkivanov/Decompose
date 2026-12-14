package com.arkivanov.sample.shared.sharedtransitions.thumbnail

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.sample.shared.sharedtransitions.Image
import com.arkivanov.sample.shared.sharedtransitions.thumbnail.ThumbnailComponent.Args

class DefaultThumbnailComponent(
    private val args: Args,
) : ThumbnailComponent, ComponentContext by args.componentContext {

    override val image: Image get() = args.image

    override fun onClicked() {
        args.onSelected()
    }

    class Factory : ThumbnailComponent.Factory {
        override fun invoke(args: Args): DefaultThumbnailComponent =
            DefaultThumbnailComponent(args)
    }
}
