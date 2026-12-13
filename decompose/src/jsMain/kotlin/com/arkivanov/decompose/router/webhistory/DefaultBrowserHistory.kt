package com.arkivanov.decompose.router.webhistory

import kotlinx.browser.window

internal class DefaultBrowserHistory(
    override val schemaVersion: String?,
) : BrowserHistory {

    override val state: String? get() = window.history.state?.unsafeCast<String>()

    override fun go(delta: Int) {
        window.history.go(delta = delta)
    }

    override fun pushState(data: String?, url: String?) {
        window.history.pushState(data = data, title = "", url = url)
    }

    override fun replaceState(data: String?, url: String?) {
        window.history.replaceState(data = data, title = "", url = url)
    }

    override fun setOnPopStateListener(listener: (state: String?) -> Unit) {
        window.onpopstate = { listener(it.state?.unsafeCast<String>()) }
    }
}
