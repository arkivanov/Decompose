package com.arkivanov.sample.shared.multipane.list

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.update
import com.arkivanov.essenty.lifecycle.reaktive.disposableScope
import com.arkivanov.sample.shared.multipane.database.ArticleDatabase
import com.arkivanov.sample.shared.multipane.database.ArticleEntity
import com.arkivanov.sample.shared.multipane.list.ArticleListComponent.Args
import com.arkivanov.sample.shared.multipane.list.ArticleListComponent.Article
import com.arkivanov.sample.shared.multipane.list.ArticleListComponent.Model
import com.badoo.reaktive.disposable.scope.DisposableScope

internal class DefaultArticleListComponent(
    private val args: Args,
    database: ArticleDatabase,
) : ArticleListComponent, ComponentContext by args.componentContext, DisposableScope by args.componentContext.disposableScope() {

    private val _models =
        MutableValue(
            Model(
                articles = database.getArticles().map { it.toArticle() },
                isToolbarVisible = false,
                selectedArticleId = null
            )
        )

    override val models: Value<Model> = _models

    init {
        args.isToolbarVisible.subscribeScoped { isVisible ->
            _models.update { it.copy(isToolbarVisible = isVisible) }
        }

        args.selectedArticleId.subscribeScoped { id ->
            _models.update { it.copy(selectedArticleId = id) }
        }
    }

    private fun ArticleEntity.toArticle(): Article =
        Article(
            id = id,
            title = title
        )

    override fun onArticleClicked(article: Article) {
        args.onArticleSelected(article.id)
    }

    class Factory(
        private val database: ArticleDatabase,
    ) : ArticleListComponent.Factory {
        override fun invoke(args: Args): DefaultArticleListComponent =
            DefaultArticleListComponent(args, database)
    }
}
