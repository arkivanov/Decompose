package com.arkivanov.sample.shared.multipane.list

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.Value
import com.badoo.reaktive.observable.Observable

interface ArticleListComponent {

    val models: Value<Model>

    fun onArticleClicked(article: Article)

    data class Model(
        val articles: List<Article>,
        val isToolbarVisible: Boolean,
        val selectedArticleId: Long?
    )

    data class Article(
        val id: Long,
        val title: String
    )

    data class Args(
        val componentContext: ComponentContext,
        val isToolbarVisible: Observable<Boolean>,
        val selectedArticleId: Observable<Long?>,
        val onArticleSelected: (articleId: Long) -> Unit,
    )

    fun interface Factory {
        operator fun invoke(args: Args): ArticleListComponent
    }
}
