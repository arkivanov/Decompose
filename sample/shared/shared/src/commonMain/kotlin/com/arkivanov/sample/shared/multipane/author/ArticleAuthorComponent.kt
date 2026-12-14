package com.arkivanov.sample.shared.multipane.author

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.Value
import com.badoo.reaktive.observable.Observable

interface ArticleAuthorComponent {

    val models: Value<Model>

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

    data class Args(
        val componentContext: ComponentContext,
        val articleId: Long,
        val isToolbarVisible: Observable<Boolean>,
        val isCloseButtonVisible: Observable<Boolean>,
        val onFinished: () -> Unit,
    )

    fun interface Factory {
        operator fun invoke(args: Args): ArticleAuthorComponent
    }
}
