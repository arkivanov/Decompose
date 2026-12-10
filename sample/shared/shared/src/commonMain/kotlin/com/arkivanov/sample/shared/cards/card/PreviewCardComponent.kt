package com.arkivanov.sample.shared.cards.card

import com.arkivanov.sample.shared.cards.card.CardComponent.Model
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PreviewCardComponent(
    color: Long = 0xFFFF0000,
) : CardComponent {

    override val model: StateFlow<Model> =
        MutableStateFlow(
            Model(
                color = color,
                title = "1",
                status = "Status: Resumed",
                text = "Count: 10",
            )
        )
}
