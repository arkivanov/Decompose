package com.arkivanov.sample.shared.multipane.details

import com.arkivanov.sample.shared.multipane.details.ArticleDetailsComponent.Article
import com.arkivanov.sample.shared.multipane.details.ArticleDetailsComponent.Model
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PreviewArticleDetailsComponent(
    isToolbarVisible: Boolean = false,
) : ArticleDetailsComponent {

    override val models: StateFlow<Model> =
        MutableStateFlow(
            Model(
                isToolbarVisible = isToolbarVisible,
                article = Article(
                    title = "Article 1",
                    authorId = 1,
                    authorName = "John Smith",
                    text = "Article 1 ".repeat(50),
                ),
            )
        )

    override fun onAuthorClicked() {}
    override fun onCloseClicked() {}
}
