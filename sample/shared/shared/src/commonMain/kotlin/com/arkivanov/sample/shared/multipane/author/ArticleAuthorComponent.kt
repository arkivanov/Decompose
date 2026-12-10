package com.arkivanov.sample.shared.multipane.author

import kotlinx.coroutines.flow.StateFlow

interface ArticleAuthorComponent {

    val models: StateFlow<Model>

    fun onCloseClicked()

    data class Model(
        val isToolbarVisible: Boolean,
        val isCloseButtonVisible: Boolean,
        val author: Author,
    )

    data class Author(
        val name: String,
        val bio: String,
    )
}
