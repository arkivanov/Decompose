package com.arkivanov.decompose.router.stack

import com.arkivanov.decompose.Cancellation
import com.arkivanov.decompose.value.Value

internal fun <T> List<T>.startsWith(other: List<T>): Boolean {
    if (other.size > size) {
        return false
    }

    for (i in other.indices) {
        if (this[i] != other[i]) {
            return false
        }
    }

    return true
}

internal fun <T : Any> Value<T>.subscribe(observer: (new: T, old: T) -> Unit): Cancellation {
    var old = value

    return subscribe callback@{ new ->
        val tmp = old
        old = new
        observer(new, tmp)
    }
}
