package com.arkivanov.sample.shared.cards.card

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.Value

interface CardComponent {

    val model: Value<Model>

    data class Model(
        val color: Long,
        val title: String,
        val status: String = "",
        val text: String = "",
    )

    data class Args(
        val componentContext: ComponentContext,
        val color: Long,
        val number: Int,
    )

    fun interface Factory {
        operator fun invoke(args: Args): CardComponent
    }
}
