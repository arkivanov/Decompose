package com.arkivanov.sample.shared.customnavigation

import com.arkivanov.sample.shared.ImageResourceId
import com.arkivanov.sample.shared.customnavigation.KittenComponent.Model
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PreviewKittenComponent : KittenComponent {

    override val model: StateFlow<Model> = MutableStateFlow(Model(imageResourceId = ImageResourceId.CAT_1, text = "Kitten"))
}
