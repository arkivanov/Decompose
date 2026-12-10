package com.arkivanov.sample.shared.multipane.author

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.sample.shared.disposableScope
import com.arkivanov.sample.shared.multipane.author.ArticleAuthorComponent.Author
import com.arkivanov.sample.shared.multipane.author.ArticleAuthorComponent.Model
import com.arkivanov.sample.shared.multipane.database.ArticleDatabase
import com.arkivanov.sample.shared.multipane.database.AuthorEntity
import com.badoo.reaktive.disposable.scope.DisposableScope
import com.badoo.reaktive.observable.Observable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

internal class DefaultArticleAuthorComponent(
    componentContext: ComponentContext,
    database: ArticleDatabase,
    articleId: Long,
    isToolbarVisible: Observable<Boolean>,
    isCloseButtonVisible: Observable<Boolean>,
    private val onFinished: () -> Unit,
) : ArticleAuthorComponent, ComponentContext by componentContext, DisposableScope by componentContext.disposableScope() {

    private val _models =
        MutableStateFlow(
            Model(
                isToolbarVisible = false,
                isCloseButtonVisible = false,
                author = database.getArticle(id = articleId).author.toAuthor(),
            )
        )

    override val models: StateFlow<Model> by ::_models

    init {
        isToolbarVisible.subscribeScoped { isVisible ->
            _models.update { it.copy(isToolbarVisible = isVisible) }
        }

        isCloseButtonVisible.subscribeScoped { isVisible ->
            _models.update { it.copy(isCloseButtonVisible = isVisible) }
        }
    }

    private fun AuthorEntity.toAuthor(): Author =
        Author(
            name = name,
            bio = bio,
        )

    override fun onCloseClicked() {
        onFinished()
    }
}
