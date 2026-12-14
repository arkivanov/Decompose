package com.arkivanov.sample.shared.cards

import com.arkivanov.decompose.Child
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.sample.shared.cards.card.CardComponent
import com.arkivanov.sample.shared.cards.card.FakeCardComponent

class FakeCardsComponent(
    args: CardsComponent.Args = CardsComponent.Args(componentContext = DefaultComponentContext()),
) : CardsComponent, ComponentContext by args.componentContext {

    override val stack: Value<ChildStack<*, CardComponent>> =
        MutableValue(
            ChildStack(
                active = Child.Created(
                    configuration = 1,
                    instance = FakeCardComponent(color = 0xFFFF0000),
                ),
                backStack = listOf(
                    Child.Created(
                        configuration = 2,
                        instance = FakeCardComponent(color = 0xFF0000FF),
                    )
                ),
            )
        )

    override fun onCardSwiped(index: Int) {}
    override fun onAddClicked() {}
    override fun onRemoveClicked() {}
}
