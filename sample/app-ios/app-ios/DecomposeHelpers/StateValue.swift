import SwiftUI
import KotlinCoroutineSupport

@propertyWrapper
struct StateValue<T>: DynamicProperty {
    @ObservedObject
    private var obj: ObservableValue<T>

    var wrappedValue: T { obj.value }

    init(_ flow: any KotlinTypedStateFlow<T>) {
        obj = ObservableValue(flow)
    }
}
