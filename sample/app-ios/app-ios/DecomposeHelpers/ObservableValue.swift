import SwiftUI
import KotlinCoroutineSupport

public class ObservableValue<T>: ObservableObject {
    @Published
    var value: T

    private var task: Task<Void, Never>?

    init(_ flow: any KotlinTypedStateFlow<T>) {
        self.value = flow.value
        self.task = Task { @MainActor [weak self] in
            do {
                for try await next in flow.asAsyncSequence() {
                    self?.value = next
                }
            } catch {
            }
        }
    }

    deinit {
        task?.cancel()
    }
}
