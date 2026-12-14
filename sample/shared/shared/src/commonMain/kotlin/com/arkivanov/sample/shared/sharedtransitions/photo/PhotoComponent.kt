package com.arkivanov.sample.shared.sharedtransitions.photo

import com.arkivanov.sample.shared.sharedtransitions.Image

interface PhotoComponent {

    val image: Image

    fun onCloseClicked()

    data class Args(
        val image: Image,
        val onFinished: () -> Unit,
    )

    fun interface Factory {
        operator fun invoke(args: Args): PhotoComponent
    }
}
