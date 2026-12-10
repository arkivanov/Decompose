package com.arkivanov.sample.shared.cards.card

import kotlinx.coroutines.flow.StateFlow

interface CardComponent {

    val model: StateFlow<Model>

    data class Model(
        val color: Long,
        val title: String,
        val status: String = "",
        val text: String = "",
    )
}
