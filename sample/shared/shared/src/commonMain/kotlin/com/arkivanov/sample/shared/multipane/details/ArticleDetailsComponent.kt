package com.arkivanov.sample.shared.multipane.details

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.Value
import com.badoo.reaktive.observable.Observable

interface ArticleDetailsComponent {

    val models: Value<Model>

    fun onAuthorClicked()
    fun onCloseClicked()

    data class Model(
        val isToolbarVisible: Boolean,
        val article: Article
    )

    data class Article(
        val title: String,
        val authorId: Long,
        val authorName: String,
        val text: String
    )

    data class Args(
        val componentContext: ComponentContext,
        val articleId: Long,
        val isToolbarVisible: Observable<Boolean>,
        val onAuthorRequested: () -> Unit,
        val onFinished: () -> Unit,
    )

    fun interface Factory {
        operator fun invoke(args: Args): ArticleDetailsComponent
    }
}
