package com.arkivanov.sample.shared

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import react.ChildrenBuilder
import react.FC
import react.StateInstance
import react.useEffectOnce
import react.useState

internal fun <T : Any> StateFlow<T>.useAsState(): StateInstance<T> {
    val state = useState { value }
    val (_, set) = state

    useEffectOnce {
        val scope = CoroutineScope(Dispatchers.Main.immediate)

        scope.launch {
            collect { set(it) }
        }

        cleanup { scope.cancel() }
    }

    return state
}

internal fun <T : Any> ChildrenBuilder.componentContent(component: T, content: FC<RProps<T>>) {
    content {
        this.component = component
        key = component.uniqueKey()
    }
}
