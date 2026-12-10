package com.arkivanov.sample.shared.sharedtransitions

import androidx.navigationevent.NavigationEventDispatcherOwner
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.webhistory.WebNavigationOwner
import com.arkivanov.sample.shared.sharedtransitions.gallery.GalleryComponent
import com.arkivanov.sample.shared.sharedtransitions.photo.PhotoComponent
import kotlinx.coroutines.flow.StateFlow

interface SharedTransitionsComponent : NavigationEventDispatcherOwner, WebNavigationOwner {

    val stack: StateFlow<ChildStack<*, Child>>

    fun onBack()

    sealed class Child {
        class GalleryChild(val component: GalleryComponent) : Child()
        class PhotoChild(val component: PhotoComponent) : Child()
    }
}
