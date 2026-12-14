package com.arkivanov.sample.shared.dialog

interface DialogComponent {

    val title: String
    val message: String

    fun onDismissClicked()

    data class Args(
        val title: String,
        val message: String,
        val onDismissed: () -> Unit,
    )

    fun interface Factory {
        operator fun invoke(args: Args): DialogComponent
    }
}
