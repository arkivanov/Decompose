package com.arkivanov.sample.shared.multipane.details

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.update
import com.arkivanov.essenty.lifecycle.reaktive.disposableScope
import com.arkivanov.sample.shared.multipane.database.ArticleDatabase
import com.arkivanov.sample.shared.multipane.database.ArticleEntity
import com.arkivanov.sample.shared.multipane.details.ArticleDetailsComponent.Args
import com.arkivanov.sample.shared.multipane.details.ArticleDetailsComponent.Article
import com.arkivanov.sample.shared.multipane.details.ArticleDetailsComponent.Model
import com.badoo.reaktive.disposable.scope.DisposableScope

internal class DefaultArticleDetailsComponent(
    private val args: Args,
    database: ArticleDatabase,
) : ArticleDetailsComponent, ComponentContext by args.componentContext, DisposableScope by args.componentContext.disposableScope() {

    private val _models =
        MutableValue(
            Model(
                isToolbarVisible = false,
                article = database.getArticle(id = args.articleId).toArticle()
            )
        )

    override val models: Value<Model> = _models

    init {
        args.isToolbarVisible.subscribeScoped { isVisible ->
            _models.update { it.copy(isToolbarVisible = isVisible) }
        }
    }

    private fun ArticleEntity.toArticle(): Article =
        Article(
            title = title,
            authorId = author.id,
            authorName = author.name,
            text = text
        )

    override fun onAuthorClicked() {
        args.onAuthorRequested()
    }

    override fun onCloseClicked() {
        args.onFinished()
    }

    class Factory(
        private val database: ArticleDatabase,
    ) : ArticleDetailsComponent.Factory {
        override fun invoke(args: Args): DefaultArticleDetailsComponent =
            DefaultArticleDetailsComponent(args, database)
    }
}
