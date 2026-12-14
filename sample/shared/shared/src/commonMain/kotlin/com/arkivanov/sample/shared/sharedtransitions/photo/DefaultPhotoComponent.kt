package com.arkivanov.sample.shared.sharedtransitions.photo

import com.arkivanov.sample.shared.sharedtransitions.Image
import com.arkivanov.sample.shared.sharedtransitions.photo.PhotoComponent.Args

class DefaultPhotoComponent(
    private val args: Args,
) : PhotoComponent {

    override val image: Image get() = args.image

    override fun onCloseClicked() {
        args.onFinished()
    }

    class Factory : PhotoComponent.Factory {
        override fun invoke(args: Args): DefaultPhotoComponent =
            DefaultPhotoComponent(args)
    }
}
