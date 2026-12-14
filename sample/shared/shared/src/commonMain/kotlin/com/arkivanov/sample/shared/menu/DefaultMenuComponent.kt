package com.arkivanov.sample.shared.menu

import com.arkivanov.sample.shared.menu.MenuComponent.Args

class DefaultMenuComponent(
    override val args: Args,
) : MenuComponent {

    class Factory : MenuComponent.Factory {
        override fun invoke(args: Args): DefaultMenuComponent =
            DefaultMenuComponent(args)
    }
}
