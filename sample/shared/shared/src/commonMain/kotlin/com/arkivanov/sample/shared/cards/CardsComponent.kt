package com.arkivanov.sample.shared.cards

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.sample.shared.cards.card.CardComponent
import kotlinx.coroutines.flow.StateFlow

interface CardsComponent {

    val stack: StateFlow<ChildStack<*, CardComponent>>

    fun onCardSwiped(index: Int)
    fun onAddClicked()
    fun onRemoveClicked()
}
