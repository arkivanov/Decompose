package com.arkivanov.sample.shared.sharedtransitions.thumbnail

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.sample.shared.sharedtransitions.Image

interface ThumbnailComponent {

    val image: Image

    fun onClicked()

    data class Args(
        val componentContext: ComponentContext,
        val image: Image,
        val onSelected: () -> Unit,
    )

    fun interface Factory {
        operator fun invoke(args: Args): ThumbnailComponent
    }
}
