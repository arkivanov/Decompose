package com.arkivanov.decompose.testutils

import com.arkivanov.decompose.Child
import com.arkivanov.essenty.statekeeper.SerializableContainer
import com.arkivanov.essenty.statekeeper.StateKeeper
import com.arkivanov.essenty.statekeeper.StateKeeperDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import kotlin.reflect.KProperty

@PublishedApi
internal val json =
    Json {
        allowStructuredMapKeys = true
    }

inline fun <reified T : Any> StateKeeper.register(key: String, noinline supplier: () -> T?) {
    register(key = key, strategy = serializer<T>(), supplier = supplier)
}

inline fun <reified T : Any> StateKeeper.consume(key: String): T? =
    consume(key = key, strategy = serializer<T>())

inline fun <reified T> T.serializeAndDeserialize(): T =
    serializeAndDeserialize(serializer<T>())

fun <T> T.serializeAndDeserialize(serializer: KSerializer<T>): T {
    return json.decodeFromString(serializer, json.encodeToString(serializer, this))
}

fun StateKeeperDispatcher.recreate(isConfigurationChange: Boolean = false): StateKeeperDispatcher =
    StateKeeperDispatcher(
        savedState = saveAndRestoreState(isConfigurationChange = isConfigurationChange),
    )

fun StateKeeperDispatcher.saveAndRestoreState(isConfigurationChange: Boolean = false): SerializableContainer =
    save().let { if (isConfigurationChange) it else it.serializeAndDeserialize() }

operator fun <T : Any> StateFlow<T>.getValue(thisRef: Any?, property: KProperty<*>): T = value

val List<Child<*, *>>.keys: List<String> get() = map { it.key }
