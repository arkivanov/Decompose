package com.arkivanov.decompose.router.webhistory

import com.arkivanov.decompose.router.webhistory.WebNavigation.HistoryItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.NothingSerializer

internal object NoOpWebNavigation : WebNavigation<Nothing> {

    @OptIn(ExperimentalSerializationApi::class)
    override val serializer: KSerializer<Nothing> get() = NothingSerializer()

    override val history: StateFlow<List<HistoryItem<Nothing>>> = MutableStateFlow(emptyList())

    override fun onBeforeNavigate(): Boolean = true

    override fun navigate(history: List<Nothing>) {
        // No-op
    }
}
