package com.arkivanov.sample.shared.multipane

import com.arkivanov.decompose.Child
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.router.panels.ChildPanels
import com.arkivanov.decompose.router.panels.ChildPanelsMode
import com.arkivanov.decompose.router.webhistory.WebNavigationOwner
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.sample.shared.multipane.MultiPaneComponent.Args
import com.arkivanov.sample.shared.multipane.author.ArticleAuthorComponent
import com.arkivanov.sample.shared.multipane.details.ArticleDetailsComponent
import com.arkivanov.sample.shared.multipane.details.FakeArticleDetailsComponent
import com.arkivanov.sample.shared.multipane.list.ArticleListComponent
import com.arkivanov.sample.shared.multipane.list.FakeArticleListComponent

@OptIn(ExperimentalDecomposeApi::class)
class FakeMultiPaneComponent(
    args: Args = Args(
        componentContext = DefaultComponentContext(),
        deepLinkUrl = null,
    ),
    isMultiPane: Boolean = false,
) : MultiPaneComponent,
    ComponentContext by args.componentContext,
    WebNavigationOwner.NoOp {

    override val panels: Value<ChildPanels<Any, ArticleListComponent, Any, ArticleDetailsComponent, Any, ArticleAuthorComponent>> =
        MutableValue(
            ChildPanels(
                main = Child.Created(configuration = Unit, instance = FakeArticleListComponent()),
                details = if (isMultiPane) Child.Created(configuration = Unit, instance = FakeArticleDetailsComponent()) else null,
                mode = if (isMultiPane) ChildPanelsMode.DUAL else ChildPanelsMode.SINGLE,
            )
        )

    override fun setMode(mode: ChildPanelsMode) {}
    override fun onBack() {}
}
