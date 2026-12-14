package com.arkivanov.sample.shared.dialog

import com.arkivanov.sample.shared.dialog.DialogComponent.Args

class DefaultDialogComponent(
    private val args: Args,
) : DialogComponent {

    override val title: String get() = args.title
    override val message: String get() = args.message

    override fun onDismissClicked() {
        args.onDismissed()
    }

    class Factory : DialogComponent.Factory {
        override fun invoke(args: Args): DefaultDialogComponent =
            DefaultDialogComponent(args)
    }
}
