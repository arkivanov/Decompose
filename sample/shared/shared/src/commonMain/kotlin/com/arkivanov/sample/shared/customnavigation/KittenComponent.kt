package com.arkivanov.sample.shared.customnavigation

import com.arkivanov.sample.shared.ImageResourceId
import kotlinx.coroutines.flow.StateFlow

interface KittenComponent {

    val model: StateFlow<Model>

    data class Model(
        val imageResourceId: ImageResourceId,
        val text: String,
    )
}
