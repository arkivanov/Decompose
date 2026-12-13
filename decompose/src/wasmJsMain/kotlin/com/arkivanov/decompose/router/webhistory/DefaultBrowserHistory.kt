package com.arkivanov.decompose.router.webhistory

import kotlinx.browser.window

@ExperimentalWasmJsInterop
internal class DefaultBrowserHistory(
    override val schemaVersion: String?
) : BrowserHistory {

    override val state: String? get() = window.history.state?.toString()

    override fun go(delta: Int) {
        window.history.go(delta = delta)
    }

    override fun pushState(data: String?, url: String?) {
        window.history.pushState(data = data?.toJsString(), title = "", url = url)
    }

    override fun replaceState(data: String?, url: String?) {
        window.history.replaceState(data = data?.toJsString(), title = "", url = url)
    }

    override fun setOnPopStateListener(listener: (state: String?) -> Unit) {
        window.onpopstate = { listener(it.state?.toString()) }
    }
}
