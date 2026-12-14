package com.arkivanov.sample.shared.multipane.author

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.update
import com.arkivanov.essenty.lifecycle.reaktive.disposableScope
import com.arkivanov.sample.shared.multipane.author.ArticleAuthorComponent.Args
import com.arkivanov.sample.shared.multipane.author.ArticleAuthorComponent.Author
import com.arkivanov.sample.shared.multipane.author.ArticleAuthorComponent.Model
import com.arkivanov.sample.shared.multipane.database.ArticleDatabase
import com.arkivanov.sample.shared.multipane.database.AuthorEntity
import com.badoo.reaktive.disposable.scope.DisposableScope

internal class DefaultArticleAuthorComponent(
    private val args: Args,
    database: ArticleDatabase,
) : ArticleAuthorComponent, ComponentContext by args.componentContext, DisposableScope by args.componentContext.disposableScope() {

    private val _models =
        MutableValue(
            Model(
                isToolbarVisible = false,
                isCloseButtonVisible = false,
                author = database.getArticle(id = args.articleId).author.toAuthor(),
            )
        )

    override val models: Value<Model> = _models

    init {
        args.isToolbarVisible.subscribeScoped { isVisible ->
            _models.update { it.copy(isToolbarVisible = isVisible) }
        }

        args.isCloseButtonVisible.subscribeScoped { isVisible ->
            _models.update { it.copy(isCloseButtonVisible = isVisible) }
        }
    }

    private fun AuthorEntity.toAuthor(): Author =
        Author(
            name = name,
            bio = bio,
        )

    override fun onCloseClicked() {
        args.onFinished()
    }

    class Factory(
        private val database: ArticleDatabase,
    ) : ArticleAuthorComponent.Factory {
        override fun invoke(args: Args): DefaultArticleAuthorComponent =
            DefaultArticleAuthorComponent(args, database)
    }
}
