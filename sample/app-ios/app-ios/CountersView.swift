import SwiftUI

struct CountersView: View {
    private let counters: any CountersComponent

    @StateValue
    private var stack: ChildStack

    private var activeChild: Child.Created { stack.active }

    init(_ counters: any CountersComponent) {
        self.counters = counters
        _stack = StateValue(counters.stack)
    }

    var body: some View {
        CounterView(activeChild.instance())
            .id(activeChild.key)
    }
}

struct CountersView_Previews: PreviewProvider {
    static var previews: some View {
        CountersView(PreviewCountersComponent())
    }
}
