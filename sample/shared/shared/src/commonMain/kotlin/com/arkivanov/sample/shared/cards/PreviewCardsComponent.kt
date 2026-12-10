package com.arkivanov.sample.shared.cards

import com.arkivanov.decompose.Child
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.sample.shared.cards.card.CardComponent
import com.arkivanov.sample.shared.cards.card.PreviewCardComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PreviewCardsComponent : CardsComponent {

    override val stack: StateFlow<ChildStack<*, CardComponent>> =
        MutableStateFlow(
            ChildStack(
                active = Child.Created(
                    configuration = 1,
                    instance = PreviewCardComponent(color = 0xFFFF0000),
                ),
                backStack = listOf(
                    Child.Created(
                        configuration = 2,
                        instance = PreviewCardComponent(color = 0xFF0000FF),
                    )
                ),
            )
        )

    override fun onCardSwiped(index: Int) {}
    override fun onAddClicked() {}
    override fun onRemoveClicked() {}
}
