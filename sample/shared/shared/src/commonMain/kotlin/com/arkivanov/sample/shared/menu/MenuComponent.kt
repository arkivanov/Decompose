package com.arkivanov.sample.shared.menu

interface MenuComponent {

    val args: Args

    data class Args(
        val onDynamicFeaturesItemSelected: () -> Unit,
        val onCustomNavigationItemSelected: () -> Unit,
        val onPagesItemSelected: () -> Unit,
        val onSharedTransitionsItemSelected: () -> Unit,
    )

    fun interface Factory {
        operator fun invoke(args: Args): MenuComponent
    }
}
