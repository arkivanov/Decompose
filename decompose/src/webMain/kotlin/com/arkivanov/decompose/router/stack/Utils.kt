package com.arkivanov.decompose.router.stack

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
