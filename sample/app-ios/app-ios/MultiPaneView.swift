import SwiftUI

@_spi(com$arkivanov$decompose$ExperimentalDecomposeApi) import Shared
@_spi(com$arkivanov$decompose$ExperimentalDecomposeApi) import Decompose

private let listPaneWeight = CGFloat(0.3)
private let detailsPaneWeight = CGFloat(0.4)
private let authorPaneWeight = CGFloat(0.3)

struct MultiPaneView: View {
    private let component: any MultiPaneComponent

    @StateValue
    private var panels: ChildPanels

    private var mode: ChildPanelsMode { panels.mode }
    private var listComponent: any ArticleListComponent { panels.main.instance() }
    private var detailsComponent: (any ArticleDetailsComponent)? { panels.details?.instance() }
    private var authorComponent: (any ArticleAuthorComponent)? { panels.extra?.instance() }

    init(_ component: any MultiPaneComponent) {
        self.component = component
        _panels = StateValue(component.panels)
    }

    var body: some View {
        ZStack(alignment: .top) {
            ListPane(
                listComponent: listComponent,
                mode: mode,
                isVisible: (mode != .SINGLE) || (detailsComponent == nil)
            )

            DetailsPane(
                detailsComponent: detailsComponent,
                mode: mode
            )

            AuthorPane(
                authorComponent: authorComponent,
                mode: mode
            )
        }
        .onAppear { component.setMode(mode: requiredMode()) }
        .onReceive(NotificationCenter.default.publisher(for: UIDevice.orientationDidChangeNotification)) { _ in
            component.setMode(mode: requiredMode())
        }
    }
}

struct ListPane: View {
    let listComponent: any ArticleListComponent
    let mode: ChildPanelsMode
    let isVisible: Bool

    var body: some View {
        GeometryReader { metrics in
            HStack {
                ArticleListView(listComponent)
                    .frame(width: mode == .SINGLE ? metrics.size.width : metrics.size.width * listPaneWeight)

                if mode != .SINGLE {
                    Spacer().frame(width: metrics.size.width * (detailsPaneWeight + authorPaneWeight))
                }
            }
        }.opacity(isVisible ? 1 : 0)
    }
}

struct DetailsPane: View {
    let detailsComponent: (any ArticleDetailsComponent)?
    let mode: ChildPanelsMode

    var body: some View {
        if detailsComponent != nil {
            GeometryReader { metrics in
                HStack {
                    if mode != .SINGLE {
                        Spacer().frame(width: metrics.size.width * listPaneWeight)
                    }

                    let width = switch mode {
                    case .SINGLE: metrics.size.width
                    case .DUAL: metrics.size.width * (detailsPaneWeight + authorPaneWeight)
                    case .TRIPLE: metrics.size.width * detailsPaneWeight
                    }

                    ArticleDetailsView(detailsComponent!)
                        .frame(width: width)
                        .background(.background)

                    if mode == .TRIPLE {
                        Spacer().frame(width: metrics.size.width * authorPaneWeight)
                    }
                }
            }
        } else {
            EmptyView()
        }
    }
}

struct AuthorPane: View {
    let authorComponent: (any ArticleAuthorComponent)?
    let mode: ChildPanelsMode

    var body: some View {
        if authorComponent != nil {
            GeometryReader { metrics in
                HStack {
                    if mode != .SINGLE {
                        Spacer().frame(width: metrics.size.width * listPaneWeight)
                    }

                    if mode == .TRIPLE {
                        Spacer().frame(width: metrics.size.width * detailsPaneWeight)
                    }

                    let width = switch mode {
                    case .SINGLE: metrics.size.width
                    case .DUAL: metrics.size.width * (detailsPaneWeight + authorPaneWeight)
                    case .TRIPLE: metrics.size.width * authorPaneWeight
                    }

                    ArticleAuthorView(authorComponent!)
                        .frame(width: width)
                        .background(.background)
                }
            }
        } else {
            EmptyView()
        }
    }
}

private func requiredMode() -> ChildPanelsMode {
    if UIDevice.current.userInterfaceIdiom == .pad {
        return UIDevice.current.orientation.isLandscape ? .TRIPLE : .DUAL
    } else {
        return UIDevice.current.orientation.isLandscape ? .DUAL : .SINGLE
    }
}

struct MultiPaneView_Previews: PreviewProvider {
    static var previews: some View {
        MultiPaneView(PreviewMultiPaneComponent(isMultiPane: true))
    }
}
