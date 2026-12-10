import SwiftUI

@_spi(com$arkivanov$decompose$ExperimentalDecomposeApi) import Shared

struct RootView: View {
    private let root: any RootComponent

    init(_ root: any RootComponent) {
        self.root = root
    }

    var body: some View {
        StackView(
            stackValue: StateValue(root.stack),
            getTitle: { _ in "Heh" },
            onBack: root.onBackClicked
        ) { (child: RootComponent.Child) in
            switch child.sealedType() {
            case .tabsChild(let child):
                TabsView(child.value.component)
            case .customNavigationChild(let child):
                CustomNavigationView(child.value.component)
            case .pagesChild, .sharedTransitionsChild:
                EmptyView()
            }
        }
    }
}

struct RootView_Previews: PreviewProvider {
    static var previews: some View {
        RootView(PreviewRootComponent())
    }
}
