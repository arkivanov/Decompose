package com.arkivanov.sample.shared.multipane.list

import kotlinx.coroutines.flow.StateFlow

interface ArticleListComponent {

    val models: StateFlow<Model>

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
}
