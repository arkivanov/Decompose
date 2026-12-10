package com.arkivanov.sample.shared.multipane.list

import com.arkivanov.sample.shared.multipane.list.ArticleListComponent.Article
import com.arkivanov.sample.shared.multipane.list.ArticleListComponent.Model
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PreviewArticleListComponent(
    isToolbarVisible: Boolean = false,
) : ArticleListComponent {

    override val models: StateFlow<Model> =
        MutableStateFlow(
            Model(
                articles = List(10) { index ->
                    Article(id = index.toLong(), title = "Article $index")
                },
                isToolbarVisible = isToolbarVisible,
                selectedArticleId = null,
            )
        )

    override fun onArticleClicked(article: Article) {}
}
