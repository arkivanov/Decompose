package com.arkivanov.sample.shared.sharedtransitions.gallery

import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.router.items.LazyChildItems
import com.arkivanov.sample.shared.ImageResourceId
import com.arkivanov.sample.shared.SimpleLazyChildItems
import com.arkivanov.sample.shared.sharedtransitions.Image
import com.arkivanov.sample.shared.sharedtransitions.thumbnail.FakeThumbnailComponent
import com.arkivanov.sample.shared.sharedtransitions.thumbnail.ThumbnailComponent

class FakeGalleryComponent : GalleryComponent {

    @OptIn(ExperimentalDecomposeApi::class)
    override val items: LazyChildItems<Image, ThumbnailComponent> =
        SimpleLazyChildItems(
            List(10) { index ->
                FakeThumbnailComponent(
                    image = Image(
                        id = index,
                        resourceId = ImageResourceId.entries[index % ImageResourceId.entries.size],
                    ),
                )
            }.associateBy { it.image },
        )

    override fun onCloseClicked() {}
}
