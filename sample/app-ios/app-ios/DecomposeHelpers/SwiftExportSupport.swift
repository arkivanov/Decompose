@_spi(com$arkivanov$decompose$ExperimentalDecomposeApi) import Shared
@_spi(com$arkivanov$decompose$ExperimentalDecomposeApi) import Decompose
import ExportedKotlinPackages
import KotlinRuntimeSupport

typealias RootComponent = Shared.root.RootComponent
typealias DefaultRootComponent = Shared.root.DefaultRootComponent
typealias TabsComponent = Shared.tabs.TabsComponent
typealias TabsComponentChild = Shared.tabs.TabsComponent.Child
typealias MenuComponent = Shared.menu.MenuComponent
typealias CountersComponent = Shared.counters.CountersComponent
typealias CounterComponent = Shared.counters.counter.CounterComponent
typealias CounterComponentModel = Shared.counters.counter.CounterComponent.Model
typealias DialogComponent = Shared.dialog.DialogComponent
typealias MultiPaneComponent = Shared.multipane.MultiPaneComponent
typealias ArticleListComponent = Shared.multipane.list.ArticleListComponent
typealias ArticleListComponentModel = Shared.multipane.list.ArticleListComponent.Model
typealias ArticleDetailsComponent = Shared.multipane.details.ArticleDetailsComponent
typealias ArticleDetailsComponentModel = Shared.multipane.details.ArticleDetailsComponent.Model
typealias ArticleAuthorComponent = Shared.multipane.author.ArticleAuthorComponent
typealias ArticleAuthorComponentModel = Shared.multipane.author.ArticleAuthorComponent.Model
typealias CustomNavigationComponent = Shared.customnavigation.CustomNavigationComponent
typealias CustomNavigationComponentChildren = Shared.customnavigation.CustomNavigationComponent.Children
typealias CustomNavigationComponentMode = Shared.customnavigation.CustomNavigationComponent.Mode
typealias KittenComponent = Shared.customnavigation.KittenComponent
typealias KittenComponentModel = Shared.customnavigation.KittenComponent.Model
typealias Child = ExportedKotlinPackages.com.arkivanov.decompose.Child
typealias ChildStack = ExportedKotlinPackages.com.arkivanov.decompose.router.stack.ChildStack
typealias ChildSlot = ExportedKotlinPackages.com.arkivanov.decompose.router.slot.ChildSlot
typealias ChildPanels = ExportedKotlinPackages.com.arkivanov.decompose.router.panels.ChildPanels
typealias ChildPanelsMode = ExportedKotlinPackages.com.arkivanov.decompose.router.panels.ChildPanelsMode

typealias PreviewRootComponent = Shared.root.PreviewRootComponent
typealias PreviewTabsComponent = Shared.tabs.PreviewTabsComponent
typealias PreviewMenuComponent = Shared.menu.PreviewMenuComponent
typealias PreviewCountersComponent = Shared.counters.PreviewCountersComponent
typealias PreviewCounterComponent = Shared.counters.counter.PreviewCounterComponent
typealias PreviewMultiPaneComponent = Shared.multipane.PreviewMultiPaneComponent
typealias PreviewArticleListComponent = Shared.multipane.list.PreviewArticleListComponent
typealias PreviewArticleDetailsComponent = Shared.multipane.details.PreviewArticleDetailsComponent
typealias PreviewKittenComponent = Shared.customnavigation.PreviewKittenComponent

extension Child.Created {
    func instance<T>() -> T {
        return (instance as any _KotlinBridgeable) as! T
    }
}
