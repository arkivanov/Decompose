package com.arkivanov.decompose.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import com.arkivanov.essenty.viewmodel.getOrCreate

internal fun ViewModelStore.child(key: String, recreate: Boolean = false): ViewModelStore =
    getOrCreate(key, ::ChildViewModelStoreHolder)
        .apply {
            if (recreate) {
                recreate()
            }
        }
        .viewModelStore

private class ChildViewModelStoreHolder : ViewModel() {
    var viewModelStore: ViewModelStore = ViewModelStore()
        private set

    override fun onCleared() {
        viewModelStore.clear()
    }

    fun recreate() {
        viewModelStore.clear()
        viewModelStore = ViewModelStore()
    }
}
