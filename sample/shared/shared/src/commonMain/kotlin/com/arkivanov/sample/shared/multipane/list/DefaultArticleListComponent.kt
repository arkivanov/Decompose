package com.arkivanov.sample.shared.multipane.list

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.sample.shared.disposableScope
import com.arkivanov.sample.shared.multipane.database.ArticleDatabase
import com.arkivanov.sample.shared.multipane.database.ArticleEntity
import com.arkivanov.sample.shared.multipane.list.ArticleListComponent.Article
import com.arkivanov.sample.shared.multipane.list.ArticleListComponent.Model
import com.badoo.reaktive.disposable.scope.DisposableScope
import com.badoo.reaktive.observable.Observable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

internal class DefaultArticleListComponent(
    componentContext: ComponentContext,
    database: ArticleDatabase,
    isToolbarVisible: Observable<Boolean>,
    selectedArticleId: Observable<Long?>,
    private val onArticleSelected: (articleId: Long) -> Unit,
) : ArticleListComponent, ComponentContext by componentContext, DisposableScope by componentContext.disposableScope() {

    private val _models =
        MutableStateFlow(
            Model(
                articles = database.getArticles().map { it.toArticle() },
                isToolbarVisible = false,
                selectedArticleId = null
            )
        )

    override val models: StateFlow<Model> by ::_models

    init {
        isToolbarVisible.subscribeScoped { isVisible ->
            _models.update { it.copy(isToolbarVisible = isVisible) }
        }

        selectedArticleId.subscribeScoped { id ->
            _models.update { it.copy(selectedArticleId = id) }
        }
    }

    private fun ArticleEntity.toArticle(): Article =
        Article(
            id = id,
            title = title
        )

    override fun onArticleClicked(article: Article) {
        onArticleSelected(article.id)
    }
}
