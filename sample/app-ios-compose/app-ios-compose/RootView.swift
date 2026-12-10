import SwiftUI
@_spi(com$arkivanov$decompose$ExperimentalDecomposeApi) import Shared

struct RootView: UIViewControllerRepresentable {
    let root: any RootComponent
    let navEventDispatcher: NavigationEventDispatcher

    func makeUIViewController(context: Context) -> UIViewController {
        let controller = Shared.root.rootViewController(
            root: root,
            navigationEventDispatcher: navEventDispatcher
        )
        controller.overrideUserInterfaceStyle = .light
        return controller
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {
    }
}
