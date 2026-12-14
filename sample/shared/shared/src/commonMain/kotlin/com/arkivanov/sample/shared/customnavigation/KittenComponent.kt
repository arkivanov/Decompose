package com.arkivanov.sample.shared.customnavigation

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.Value
import com.arkivanov.sample.shared.ImageResourceId

interface KittenComponent {

    val model: Value<Model>

    data class Model(
        val imageResourceId: ImageResourceId,
        val text: String,
    )

    data class Args(
        val componentContext: ComponentContext,
        val imageResourceId: ImageResourceId,
    )

    fun interface Factory {
        operator fun invoke(args: Args): KittenComponent
    }
}
