package com.arkivanov.sample.shared.sharedtransitions

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.webhistory.WebNavigationOwner
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.backhandler.BackHandlerOwner
import com.arkivanov.sample.shared.Url
import com.arkivanov.sample.shared.sharedtransitions.gallery.GalleryComponent
import com.arkivanov.sample.shared.sharedtransitions.photo.PhotoComponent

interface SharedTransitionsComponent : BackHandlerOwner, WebNavigationOwner {

    val stack: Value<ChildStack<*, Child>>

    fun onBack()

    sealed class Child {
        class GalleryChild(val component: GalleryComponent) : Child()
        class PhotoChild(val component: PhotoComponent) : Child()
    }

    data class Args(
        val componentContext: ComponentContext,
        val deepLinkUrl: Url?,
        val onFinished: () -> Unit,
    )

    fun interface Factory {
        operator fun invoke(args: Args): SharedTransitionsComponent
    }
}
