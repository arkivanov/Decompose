import SwiftUI
@_spi(com$arkivanov$decompose$ExperimentalDecomposeApi) import Decompose
import Shared
@_spi(com$arkivanov$decompose$ExperimentalDecomposeApi) import SharedLogic
import ExportedKotlinPackages

typealias RootComponent = Shared.root.RootComponent
typealias DefaultRootComponent = SharedLogic.root.DefaultRootComponent
typealias NavigationEventDispatcher = ExportedKotlinPackages.androidx.navigationevent.NavigationEventDispatcher

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self)
    var appDelegate: AppDelegate

    var body: some Scene {
        WindowGroup {
            RootView(
                root: appDelegate.root,
                navEventDispatcher: appDelegate.componentContext.navigationEventDispatcher
            )
            .ignoresSafeArea(.all)
        }
    }
}

class AppDelegate: NSObject, UIApplicationDelegate {
    var componentContext: HostComponentContext = HostComponentContext()
    lazy var root: any RootComponent = DefaultRootComponent(
        componentContext: attachToApplication(componentContext),
        deepLinkUrl: nil
    )

    func application(_ application: UIApplication, shouldSaveSecureApplicationState coder: NSCoder) -> Bool {
        save(coder: coder, state: componentContext.stateKeeper.save())
        return true
    }

    func application(_ application: UIApplication, shouldRestoreSecureApplicationState coder: NSCoder) -> Bool {
        componentContext = HostComponentContext(savedState: restore(coder: coder))
        return true
    }
}
